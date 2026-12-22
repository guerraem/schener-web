package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.board.BoardView;
import it.schener.engine.board.Position;
import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Plays many whole matches at random and checks that nothing impossible ever happens. */
class FullMatchTest {

    private static final int MATCHES = 60;
    private static final int MAX_ACTIONS = 60_000;

    @ParameterizedTest
    @CsvSource({"2,BASIC", "3,BASIC", "4,BASIC", "2,ADVANCED", "3,ADVANCED", "4,ADVANCED"})
    void random_matches_reach_a_valid_end(int players, GameMode mode) {
        Set<GameEvent.Type> seen = EnumSet.noneOf(GameEvent.Type.class);
        for (int seed = 0; seed < MATCHES; seed++) {
            Random random = new Random(seed);
            Game game = new Game(mode, setups(players), random);
            RandomPlayer robot = new RandomPlayer(random);
            for (int i = 0; !game.isOver(); i++) {
                assertTrue(i < MAX_ACTIONS, "match " + seed + " does not end");
                robot.act(game);
                checkCards(game);
            }
            PlayerColor winner = game.result().orElseThrow().winner();
            assertTrue(game.player(winner).hasDeliveredAll());
            assertFalse(game.awaitedPlayer().isPresent());
            game.events().forEach(event -> seen.add(event.type()));
        }
        if (mode == GameMode.ADVANCED) {
            assertEquals(EnumSet.allOf(GameEvent.Type.class), seen);
        }
    }

    private static List<PlayerSetup> setups(int players) {
        return Arrays.stream(PlayerColor.values()).limit(players)
                .map(color -> new PlayerSetup(color, Figure.MALE)).toList();
    }

    private static void checkCards(Game game) {
        BoardView board = game.board();
        for (int row = 0; row < board.layout().rows(); row++) {
            for (int column = 0; column < board.layout().columns(); column++) {
                Position position = new Position(row, column);
                int kinds = (board.terrainAt(position).isPresent() ? 1 : 0)
                        + (board.cityAt(position).isPresent() ? 1 : 0)
                        + (board.charactersAt(position).isEmpty() ? 0 : 1);
                assertEquals(1, kinds, "space " + position);
            }
        }
        for (Player player : game.players()) {
            long waiting = board.cargo().values().stream().filter(c -> c.owner() == player.color()).count()
                    + game.pendingDecision().filter(Decision.PlaceCargo.class::isInstance)
                            .map(d -> ((Decision.PlaceCargo) d).cargo().owner() == player.color() ? 1 : 0).orElse(0);
            assertEquals(5, waiting + player.carried().size() + player.delivered().size() + player.cargoLeftInDeck());
            assertTrue(waiting <= 1);
            assertTrue(player.hand().size() <= 2 || game.pendingDecision().isPresent());
        }
    }
}
