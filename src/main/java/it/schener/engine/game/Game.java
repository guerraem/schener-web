package it.schener.engine.game;

import it.schener.engine.board.Board;
import it.schener.engine.board.BoardLayout;
import it.schener.engine.board.BoardView;
import it.schener.engine.board.CardPair;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;
import it.schener.engine.board.RoadChange;
import it.schener.engine.board.RoadWorks;
import it.schener.engine.board.TerrainTile;
import it.schener.engine.card.CardPile;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.City;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.card.SpecialCard;
import it.schener.engine.card.TerrainCard;
import it.schener.engine.card.TerrainCatalog;
import it.schener.engine.card.TerrainFeature;
import it.schener.engine.game.RuleViolation.Reason;
import it.schener.engine.movement.MoveBonus;
import it.schener.engine.movement.PathFinder;
import it.schener.engine.movement.Route;
import it.schener.engine.movement.TravelConditions;
import it.schener.engine.special.EffectContext;
import it.schener.engine.special.SpecialEffect;
import it.schener.engine.special.SpecialEffects;
import it.schener.engine.special.SpecialTarget;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * A match of Schenèr. This is the only class that changes the state of the match: every public method
 * that takes a player is an action of that player, checks the rules first and throws
 * {@link RuleViolation} if the action is not allowed.
 *
 * <p>When an action needs a further choice, a {@link Decision} becomes pending and must be answered
 * before anything else. {@link #awaitedPlayer()} always tells who has to act.</p>
 *
 * <p>The class is not thread safe.</p>
 */
public final class Game {

    private final GameMode mode;
    private final List<Player> players;
    private final Board board;
    private final CardPile<TerrainCard> terrainPile;
    private final CardPile<SpecialCard> specialPile;
    private final EffectContext effectContext = new Effects();

    private final Deque<Decision> decisions = new ArrayDeque<>();
    private final List<GameEvent> events = new ArrayList<>();
    private int round = 1;
    private int currentIndex;
    private Turn turn = new Turn();
    /** Changes made in the previous turn, which the current player cannot undo. */
    private List<RoadChange> previousChanges = List.of();
    /** A move that waits for an answer about the inn. */
    private Route interruptedRoute;
    private GameResult result;

    /**
     * Sets up a match.
     *
     * @param setups players in turn order
     * @param random source of all the randomness, so that tests can repeat a match
     */
    public Game(GameMode mode, List<PlayerSetup> setups, RandomGenerator random) {
        if (setups.stream().map(PlayerSetup::color).distinct().count() != setups.size()) {
            throw new IllegalArgumentException("Every player needs a different colour");
        }
        this.mode = mode;
        this.board = new Board(BoardLayout.forPlayers(setups.size()));
        this.players = setups.stream().map(setup -> new Player(setup, random)).toList();
        this.terrainPile = new CardPile<>(TerrainCatalog.allCards(), random);
        this.specialPile = new CardPile<>(isAdvanced() ? Arrays.asList(SpecialCard.values()) : List.of(), random);
        layOutCards(random);
        log(GameEvent.Type.GAME_STARTED, currentPlayer().color(), null);
        log(GameEvent.Type.TURN_STARTED, currentPlayer().color(), null);
    }

    private void layOutCards(RandomGenerator random) {
        BoardLayout layout = board.layout();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            board.placeCharacter(player.color(), layout.characters().get(i));
            board.placeCargo(layout.cargo().get(i), player.drawCargo().orElseThrow());
        }
        for (int row = 0; row < layout.rows(); row++) {
            for (int column = 0; column < layout.columns(); column++) {
                Position position = new Position(row, column);
                if (board.cityAt(position).isEmpty() && board.charactersAt(position).isEmpty()) {
                    board.placeTerrain(position,
                            new TerrainTile(terrainPile.draw().orElseThrow(), random.nextBoolean()));
                }
            }
        }
    }

    // ================================================================== state

    public GameMode mode() {
        return mode;
    }

    public BoardView board() {
        return board;
    }

    /** Players in turn order. */
    public List<Player> players() {
        return players;
    }

    public Player player(PlayerColor color) {
        return players.stream().filter(player -> player.color() == color).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(color + " is not playing"));
    }

    public Player currentPlayer() {
        return players.get(currentIndex);
    }

    public int round() {
        return round;
    }

    /** True once somebody has delivered all their cargo: the match ends with this round. */
    public boolean isLastRound() {
        return players.stream().anyMatch(Player::hasDeliveredAll);
    }

    public boolean isOver() {
        return result != null;
    }

    public Optional<GameResult> result() {
        return Optional.ofNullable(result);
    }

    public Optional<Decision> pendingDecision() {
        return Optional.ofNullable(decisions.peekFirst());
    }

    /** Who has to act now: the owner of the pending decision or the current player. */
    public Optional<PlayerColor> awaitedPlayer() {
        if (isOver()) {
            return Optional.empty();
        }
        return Optional.of(pendingDecision().map(Decision::player).orElse(currentPlayer().color()));
    }

    public boolean hasMovedThisTurn() {
        return turn.hasMoved();
    }

    public boolean hasChangedRoadThisTurn() {
        return turn.hasChangedRoad();
    }

    /** Cards the current player can move this turn. */
    public int movementAllowance() {
        return travelConditions().allowance();
    }

    public int terrainCardsLeft() {
        return terrainPile.deckSize();
    }

    /** The visible card on top of the terrain discards. */
    public Optional<TerrainCard> topTerrainDiscard() {
        return terrainPile.topDiscard();
    }

    public int specialCardsLeft() {
        return specialPile.deckSize();
    }

    public List<GameEvent> events() {
        return Collections.unmodifiableList(events);
    }

    /** What the current player can do; nothing while a decision is pending. */
    public LegalActions legalActions() {
        if (isOver() || !decisions.isEmpty()) {
            return LegalActions.NONE;
        }
        Player player = currentPlayer();
        Position position = board.positionOf(player.color());
        Collection<Route> routes = turn.hasMoved() ? List.of() : routes();
        List<Position> swapPlaces = turn.hasMoved() || !routes.isEmpty() ? List.of() : adjacentTerrain(position);
        boolean canChangeRoad = !turn.hasChangedRoad();
        RoadWorks roadWorks = roadWorks();
        return new LegalActions(routes, swapPlaces,
                canChangeRoad ? roadWorks.rotatableCards() : List.of(),
                canChangeRoad ? roadWorks.swappableCards() : List.of(),
                board.cargoOf(player.color(), position),
                board.cityNextTo(position).filter(player::carriesCargoFor),
                playableSpecialCards(player),
                turn.hasMoved() || routes.isEmpty() && swapPlaces.isEmpty());
    }

    // ================================================================== actions of the turn

    /** Moves the character along the road and leaves a new terrain card behind. */
    public void move(PlayerColor player, Position destination) {
        requireTurnOf(player);
        require(!turn.hasMoved(), Reason.ALREADY_MOVED);
        Route route = routes().stream()
                .filter(candidate -> candidate.destination().equals(destination))
                .findFirst()
                .orElseThrow(() -> new RuleViolation(Reason.UNREACHABLE));
        continueMove(route, 0);
    }

    /** Swaps places with an adjacent card. Allowed only when there is no road to follow. */
    public void swapPlace(PlayerColor player, Position destination) {
        requireTurnOf(player);
        require(!turn.hasMoved(), Reason.ALREADY_MOVED);
        require(routes().isEmpty(), Reason.NOT_BLOCKED);
        Position origin = board.positionOf(player);
        require(adjacentTerrain(origin).contains(destination), Reason.UNREACHABLE);

        TerrainTile tile = board.removeTerrain(destination);
        board.placeCharacter(player, destination);
        if (board.charactersAt(origin).isEmpty()) {
            board.placeTerrain(origin, tile);
        } else {
            terrainPile.discard(tile.card());
        }
        turn.markMoved();
        log(GameEvent.Type.SWAPPED_PLACE, player, null, List.of(origin, destination));
    }

    public void rotateCard(PlayerColor player, Position position) {
        requireTurnOf(player);
        require(!turn.hasChangedRoad(), Reason.ROAD_ALREADY_CHANGED);
        RoadWorks roadWorks = roadWorks();
        require(roadWorks.rotatableCards().contains(position), Reason.CHANGE_NOT_ALLOWED);

        turn.remember(roadWorks.rotate(position));
        turn.markRoadChanged();
        log(GameEvent.Type.CARD_ROTATED, player, null, List.of(position));
    }

    public void swapCards(PlayerColor player, CardPair pair) {
        requireTurnOf(player);
        require(!turn.hasChangedRoad(), Reason.ROAD_ALREADY_CHANGED);
        RoadWorks roadWorks = roadWorks();
        require(roadWorks.swappableCards().contains(pair), Reason.CHANGE_NOT_ALLOWED);

        turn.remember(roadWorks.swap(pair));
        turn.markRoadChanged();
        log(GameEvent.Type.CARDS_SWAPPED, player, null, List.of(pair.first(), pair.second()));
    }

    /** Free action. The next player then places the next cargo on the opposite side. */
    public void pickUpCargo(PlayerColor player, CargoSpot spot) {
        requireTurnOf(player);
        require(board.cargoOf(player, board.positionOf(player)).contains(spot), Reason.NO_CARGO_HERE);

        CargoCard cargo = board.removeCargo(spot);
        player(player).load(cargo);
        log(GameEvent.Type.CARGO_PICKED_UP, player, cargo.type().name());
        player(player).drawCargo().ifPresent(next -> decisions.addLast(new Decision.PlaceCargo(
                nextPlayer().color(), next, board.freeSpots(spot.side().opposite()))));
    }

    /** Free action. Delivers all the cargo for the adjacent city. */
    public void deliverCargo(PlayerColor player) {
        requireTurnOf(player);
        Player carrier = player(player);
        City city = board.cityNextTo(board.positionOf(player)).filter(carrier::carriesCargoFor)
                .orElseThrow(() -> new RuleViolation(Reason.NOTHING_TO_DELIVER));

        boolean wasLastRound = isLastRound();
        carrier.unloadAt(city)
                .forEach(cargo -> log(GameEvent.Type.CARGO_DELIVERED, player, cargo.type().name()));
        if (isLastRound() && !wasLastRound) {
            log(GameEvent.Type.LAST_ROUND, player, null);
        }
        drawSpecialCard(carrier);
    }

    public void playSpecialCard(PlayerColor player, SpecialCard card, SpecialTarget target) {
        requireTurnOf(player);
        require(player(player).hand().contains(card), Reason.CARD_NOT_IN_HAND);
        require(!turn.hasUsedSpecialCard(player), Reason.SPECIAL_ALREADY_PLAYED);
        SpecialEffect effect = SpecialEffects.of(card);
        require(effect.targets(effectContext).contains(target), Reason.INVALID_TARGET);

        useSpecialCard(player, card);
        effect.apply(effectContext, target);
    }

    public void endTurn(PlayerColor player) {
        requireTurnOf(player);
        require(legalActions().canEndTurn(), Reason.MUST_MOVE_FIRST);

        boolean endOfRound = currentIndex == players.size() - 1;
        if (endOfRound && isLastRound()) {
            result = GameResult.of(players);
            log(GameEvent.Type.GAME_OVER, result.winner(), null);
            return;
        }
        if (endOfRound) {
            round++;
        }
        previousChanges = turn.roadChanges();
        turn = new Turn();
        currentIndex = (currentIndex + 1) % players.size();
        log(GameEvent.Type.TURN_STARTED, currentPlayer().color(), null);
    }

    // ================================================================== answers to decisions

    /** Answers {@link Decision.OrientTerrain}. */
    public void orientTerrain(PlayerColor player, boolean rotate) {
        Decision.OrientTerrain decision = answer(player, Decision.OrientTerrain.class);
        if (rotate) {
            board.rotateTerrain(decision.position());
        }
    }

    /** Answers {@link Decision.PlaceCargo}. */
    public void placeCargo(PlayerColor player, CargoSpot spot) {
        Decision.PlaceCargo decision = expect(player, Decision.PlaceCargo.class);
        require(decision.spots().contains(spot), Reason.INVALID_CHOICE);
        decisions.removeFirst();
        board.placeCargo(spot, decision.cargo());
        log(GameEvent.Type.CARGO_PLACED, player, decision.cargo().owner().name());
    }

    /** Answers {@link Decision.DiscardSpecial}. */
    public void discardSpecialCard(PlayerColor player, SpecialCard card) {
        expect(player, Decision.DiscardSpecial.class);
        require(player(player).hand().contains(card), Reason.CARD_NOT_IN_HAND);
        decisions.removeFirst();
        player(player).giveUp(card);
        specialPile.discard(card);
        log(GameEvent.Type.SPECIAL_DISCARDED, player, card.name());
    }

    /** Answers {@link Decision.StopAtInn}. */
    public void answerInn(PlayerColor player, boolean stop) {
        Decision.StopAtInn decision = answer(player, Decision.StopAtInn.class);
        Route route = interruptedRoute;
        interruptedRoute = null;
        int step = route.steps().indexOf(decision.position());
        if (stop) {
            useSpecialCard(player, SpecialCard.INN);
            log(GameEvent.Type.STOPPED_AT_INN, decision.traveller(), player.name());
            finishMove(route.steps().subList(0, step + 1));
        } else {
            turn.markInnDeclined(player);
            continueMove(route, step);
        }
    }

    // ================================================================== internals

    private boolean isAdvanced() {
        return mode == GameMode.ADVANCED;
    }

    private Player nextPlayer() {
        return players.get((currentIndex + 1) % players.size());
    }

    private RoadWorks roadWorks() {
        return new RoadWorks(board, previousChanges);
    }

    private TravelConditions travelConditions() {
        return TravelConditions.of(currentPlayer().carried().size(), isAdvanced(), turn.bonuses());
    }

    private Collection<Route> routes() {
        return PathFinder.routes(board, board.positionOf(currentPlayer().color()), travelConditions());
    }

    private List<Position> adjacentTerrain(Position position) {
        return position.neighbours().stream().filter(p -> board.terrainAt(p).isPresent()).toList();
    }

    /** Follows a route from a step on, unless somebody on the way can stop the traveller with the inn. */
    private void continueMove(Route route, int fromStep) {
        PlayerColor traveller = currentPlayer().color();
        List<Position> crossed = route.crossed();
        for (Position position : crossed.subList(fromStep, crossed.size())) {
            for (PlayerColor host : board.charactersAt(position)) {
                if (turn.canUseInn(host) && player(host).hand().contains(SpecialCard.INN)) {
                    interruptedRoute = route;
                    decisions.addLast(new Decision.StopAtInn(host, traveller, position));
                    return;
                }
            }
        }
        finishMove(route.steps());
    }

    private void finishMove(List<Position> steps) {
        Player player = currentPlayer();
        Position origin = board.positionOf(player.color());
        Position destination = steps.getLast();

        Optional<TerrainTile> replaced = board.terrainAt(destination);
        if (replaced.isPresent()) {
            terrainPile.discard(board.removeTerrain(destination).card());
        }
        board.placeCharacter(player.color(), destination);
        turn.markMoved();
        List<Position> path = new ArrayList<>(List.of(origin));
        path.addAll(steps);
        log(GameEvent.Type.MOVED, player.color(), null, path);

        if (board.charactersAt(origin).isEmpty()) {
            placeNextTerrain(origin);
        }
        if (isAdvanced() && replaced.map(TerrainTile::feature).filter(TerrainFeature::givesSpecialCard).isPresent()) {
            drawSpecialCard(player);
        }
    }

    /** Draws a terrain card; the current player chooses its orientation if it makes a difference. */
    private void placeNextTerrain(Position position) {
        TerrainTile tile = new TerrainTile(terrainPile.draw().orElseThrow(), false);
        board.placeTerrain(position, tile);
        if (tile.orientationMatters()) {
            decisions.addLast(new Decision.OrientTerrain(currentPlayer().color(), position));
        }
    }

    private void drawSpecialCard(Player player) {
        if (!isAdvanced()) {
            return;
        }
        specialPile.draw().ifPresent(card -> {
            player.take(card);
            log(GameEvent.Type.SPECIAL_DRAWN, player.color(), null);
            if (player.hasTooManySpecialCards()) {
                decisions.addLast(new Decision.DiscardSpecial(player.color()));
            }
        });
    }

    private void useSpecialCard(PlayerColor player, SpecialCard card) {
        player(player).giveUp(card);
        specialPile.discard(card);
        turn.markSpecialCardUsed(player);
        log(GameEvent.Type.SPECIAL_PLAYED, player, card.name());
    }

    private Map<SpecialCard, List<SpecialTarget>> playableSpecialCards(Player player) {
        Map<SpecialCard, List<SpecialTarget>> playable = new EnumMap<>(SpecialCard.class);
        if (!turn.hasUsedSpecialCard(player.color())) {
            for (SpecialCard card : player.hand()) {
                List<SpecialTarget> targets = SpecialEffects.of(card).targets(effectContext);
                if (!targets.isEmpty()) {
                    playable.put(card, targets);
                }
            }
        }
        return playable;
    }

    private void requireTurnOf(PlayerColor player) {
        require(!isOver(), Reason.GAME_OVER);
        require(currentPlayer().color() == player, Reason.NOT_YOUR_TURN);
        require(decisions.isEmpty(), Reason.DECISION_PENDING);
    }

    /** Checks that the pending decision is of a given type and belongs to the player. */
    private <D extends Decision> D expect(PlayerColor player, Class<D> type) {
        Decision decision = pendingDecision().filter(type::isInstance)
                .orElseThrow(() -> new RuleViolation(Reason.NO_SUCH_DECISION));
        require(decision.player() == player, Reason.NOT_YOUR_TURN);
        return type.cast(decision);
    }

    private <D extends Decision> D answer(PlayerColor player, Class<D> type) {
        D decision = expect(player, type);
        decisions.removeFirst();
        return decision;
    }

    private static void require(boolean condition, Reason reason) {
        if (!condition) {
            throw new RuleViolation(reason);
        }
    }

    private void log(GameEvent.Type type, PlayerColor player, String detail) {
        log(type, player, detail, List.of());
    }

    private void log(GameEvent.Type type, PlayerColor player, String detail, List<Position> path) {
        events.add(new GameEvent(events.size() + 1, type, player, detail, path));
    }

    /** What the special cards can do to this match. */
    private final class Effects implements EffectContext {

        @Override
        public Board board() {
            return board;
        }

        @Override
        public RoadWorks roadWorks() {
            return Game.this.roadWorks();
        }

        @Override
        public boolean hasMoved() {
            return turn.hasMoved();
        }

        @Override
        public boolean hasCargoLeft(PlayerColor owner) {
            return player(owner).cargoLeftInDeck() > 0;
        }

        @Override
        public void grant(MoveBonus bonus) {
            turn.grant(bonus);
        }

        @Override
        public void remember(RoadChange change) {
            turn.remember(change);
        }

        @Override
        public void replaceTerrain(Position position) {
            terrainPile.discard(board.removeTerrain(position).card());
            placeNextTerrain(position);
        }

        @Override
        public void replaceCargo(CargoSpot spot) {
            CargoCard removed = board.removeCargo(spot);
            Player owner = player(removed.owner());
            board.placeCargo(spot, owner.drawCargo().orElseThrow());
            owner.returnCargoToDeck(removed);
        }
    }
}
