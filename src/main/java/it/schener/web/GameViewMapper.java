package it.schener.web;

import it.schener.engine.board.BoardView;
import it.schener.engine.board.Position;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.CargoType;
import it.schener.engine.card.City;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.Decision;
import it.schener.engine.game.Game;
import it.schener.engine.game.GameEvent;
import it.schener.engine.game.GameResult;
import it.schener.engine.game.LegalActions;
import it.schener.engine.game.Player;
import it.schener.engine.special.SpecialTarget;
import it.schener.web.dto.GameView;
import it.schener.web.dto.LobbyView;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds what each browser can see, hiding the special cards of the other players. */
@Component
class GameViewMapper {

    private static final Map<CargoType, Set<City>> DESTINATIONS = destinations();

    private static final int EVENTS_SHOWN = 40;

    LobbyView toLobby(GameSession session) {
        return new LobbyView(session.id(), session.gameMode(), session.size(), session.game().isPresent(),
                session.expiresAt(),
                session.seats().stream().map(seat -> new LobbyView.Guest(seat.name(), seat.color())).toList());
    }

    GameView toView(GameSession session, String token) {
        Game game = session.game().orElse(null);
        return new GameView(session.id(), session.generation(), session.version(), session.expiresAt(),
                session.playMode(), session.gameMode(), session.size(), DESTINATIONS,
                session.seats().stream().map(seat -> playerView(seat, token, game)).toList(),
                game == null ? null : tableView(session, game, token));
    }

    private GameView.PlayerView playerView(Seat seat, String token, Game game) {
        boolean mine = seat.token().equals(token);
        if (game == null) {
            return new GameView.PlayerView(seat.name(), seat.color(), seat.figure(), mine, List.of(), List.of(), 0, 0);
        }
        Player player = game.player(seat.color());
        return new GameView.PlayerView(seat.name(), seat.color(), seat.figure(), mine, types(player.carried()),
                types(player.delivered()), player.cargoLeftInDeck(), player.hand().size());
    }

    private GameView.TableView tableView(GameSession session, Game game, String token) {
        BoardView board = game.board();
        PlayerColor awaited = game.awaitedPlayer().orElse(null);
        boolean myTurn = awaited != null && session.controls(token, awaited);
        // on a shared device the visible hand is that of who must act
        PlayerColor handOwner = myTurn ? awaited : session.seats().stream()
                .filter(seat -> seat.token().equals(token)).map(Seat::color).findFirst().orElseThrow();
        List<GameEvent> events = game.events();
        return new GameView.TableView(board.layout().rows(), board.layout().columns(), cells(board),
                board.cargo().entrySet().stream()
                        .map(entry -> new GameView.CargoView(entry.getKey(), entry.getValue().owner(),
                                entry.getValue().type()))
                        .toList(),
                game.terrainCardsLeft(),
                game.topTerrainDiscard().map(card -> card.design()).orElse(null),
                game.specialCardsLeft(), game.round(), game.isLastRound(), game.currentPlayer().color(), awaited,
                myTurn, game.hasMovedThisTurn(), game.hasChangedRoadThisTurn(), game.movementAllowance(),
                List.copyOf(game.player(handOwner).hand()), handOwner,
                game.pendingDecision().map(decision -> decisionView(decision, myTurn)).orElse(null),
                myTurn && game.pendingDecision().isEmpty() ? actionsView(game.legalActions()) : null,
                game.result().map(GameResult::ranking).orElse(null),
                List.copyOf(events.subList(Math.max(0, events.size() - EVENTS_SHOWN), events.size())));
    }

    private static List<GameView.CellView> cells(BoardView board) {
        List<GameView.CellView> cells = new ArrayList<>();
        board.terrain().forEach((position, tile) -> cells.add(new GameView.CellView(position.row(),
                position.column(), tile.card().design(), tile.rotated(), null, List.of())));
        board.layout().cities().forEach((city, position) -> cells.add(
                new GameView.CellView(position.row(), position.column(), null, false, city, List.of())));
        for (int row = 0; row < board.layout().rows(); row++) {
            for (int column = 0; column < board.layout().columns(); column++) {
                List<PlayerColor> characters = board.charactersAt(new Position(row, column));
                if (!characters.isEmpty()) {
                    cells.add(new GameView.CellView(row, column, null, false, null, characters));
                }
            }
        }
        cells.sort(Comparator.comparingInt(GameView.CellView::row).thenComparingInt(GameView.CellView::column));
        return cells;
    }

    private static GameView.DecisionView decisionView(Decision decision, boolean mine) {
        PlayerColor player = decision.player();
        return switch (decision) {
            case Decision.OrientTerrain d ->
                    new GameView.DecisionView("ORIENT_TERRAIN", player, d.position(), null, List.of(), null);
            case Decision.PlaceCargo d ->
                    new GameView.DecisionView("PLACE_CARGO", player, null, d.cargo(), d.spots(), null);
            case Decision.DiscardSpecial d ->
                    new GameView.DecisionView("DISCARD_SPECIAL", player, null, null, List.of(), null);
            case Decision.StopAtInn d when mine ->
                    new GameView.DecisionView("STOP_AT_INN", player, d.position(), null, List.of(), d.traveller());
            // the others must not learn that the player holds the inn
            case Decision.StopAtInn d -> new GameView.DecisionView("SECRET", player, null, null, List.of(), null);
        };
    }

    private static GameView.ActionsView actionsView(LegalActions actions) {
        return new GameView.ActionsView(
                actions.routes().stream()
                        .map(route -> new GameView.RouteView(route.destination(), route.steps(), route.cost()))
                        .toList(),
                actions.swapPlaces(), actions.rotatable(), actions.swappable(), actions.pickUps(),
                actions.deliveryCity().orElse(null),
                actions.specialCards().entrySet().stream()
                        .map(entry -> new GameView.SpecialView(entry.getKey(),
                                entry.getValue().stream().map(GameViewMapper::targetView).toList()))
                        .toList(),
                actions.canEndTurn());
    }

    private static GameView.TargetView targetView(SpecialTarget target) {
        return switch (target) {
            case SpecialTarget.None t -> new GameView.TargetView(null, null, null, null);
            case SpecialTarget.Cards t ->
                    new GameView.TargetView(t.pair().first(), t.pair().second(), null, null);
            case SpecialTarget.Terrain t -> new GameView.TargetView(t.position(), null, null, null);
            case SpecialTarget.Cargo t -> new GameView.TargetView(null, null, t.spot(), null);
            case SpecialTarget.CargoShift t -> new GameView.TargetView(null, null, t.from(), t.to());
        };
    }

    private static List<CargoType> types(List<CargoCard> cargo) {
        return cargo.stream().map(CargoCard::type).toList();
    }

    private static Map<CargoType, Set<City>> destinations() {
        Map<CargoType, Set<City>> destinations = new EnumMap<>(CargoType.class);
        for (CargoType type : CargoType.values()) {
            destinations.put(type, type.destinations());
        }
        return destinations;
    }
}
