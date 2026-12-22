package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.board.Board;
import it.schener.engine.board.Position;
import it.schener.engine.board.TerrainTile;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.CargoType;
import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.card.SpecialCard;
import it.schener.engine.card.TerrainCard;
import it.schener.engine.card.TerrainCatalog;
import it.schener.engine.game.RuleViolation.Reason;
import it.schener.engine.movement.Route;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;

import java.util.List;
import java.util.Random;

/**
 * Base of the tests about the flow of a match. It prepares a two-player advanced match where every card
 * is a crossroads, so that each test only has to change what it is about.
 *
 * <p>Purple plays first and starts in the bottom left corner; green starts in the bottom right one.</p>
 */
abstract class GameScenario {

    protected static final PlayerColor PURPLE = PlayerColor.PURPLE;
    protected static final PlayerColor GREEN = PlayerColor.GREEN;

    protected Game game;
    protected Board board;
    private int nextCardId = 1000;

    @BeforeEach
    void prepareCrossroadsEverywhere() {
        game = newGame(GameMode.ADVANCED, PURPLE, GREEN);
        board = (Board) game.board();
        for (Position position : List.copyOf(board.terrain().keySet())) {
            put("cross", position);
        }
    }

    protected static Game newGame(GameMode mode, PlayerColor... colors) {
        return new Game(mode, List.of(colors).stream().map(c -> new PlayerSetup(c, Figure.MALE)).toList(),
                new Random(7));
    }

    protected static Position at(int row, int column) {
        return new Position(row, column);
    }

    /** Puts a new copy of a terrain card on a space. */
    protected void put(String design, Position position) {
        TerrainCard card = TerrainCatalog.allCards().stream()
                .filter(c -> c.design().equals(design)).findFirst().orElseThrow();
        if (board.terrainAt(position).isPresent()) {
            board.removeTerrain(position);
        }
        board.placeTerrain(position, new TerrainTile(
                new TerrainCard(nextCardId++, design, card.openings(), card.feature(), card.tollSide()), false));
    }

    protected String designAt(Position position) {
        return board.terrainAt(position).orElseThrow().card().design();
    }

    /** Closes the row above the bottom one, so the bottom row is the only road. */
    protected void leaveOnlyTheBottomRoad() {
        for (int column = 0; column < 5; column++) {
            put("straight-ew", at(3, column));
        }
    }

    /** Puts a character on another space, leaving a crossroads behind. */
    protected void standOn(PlayerColor player, Position position) {
        Position origin = board.positionOf(player);
        board.removeTerrain(position);
        board.placeCharacter(player, position);
        put("cross", origin);
    }

    protected void load(PlayerColor player, CargoType... types) {
        for (CargoType type : types) {
            game.player(player).load(new CargoCard(player, type));
        }
    }

    protected void give(PlayerColor player, SpecialCard... cards) {
        List.of(cards).forEach(game.player(player)::take);
    }

    /** Moves and accepts the new terrain card as it comes. */
    protected void moveTo(PlayerColor player, Position destination) {
        assertTrue(canReach(destination), "cannot reach " + destination);
        game.move(player, destination);
        while (game.pendingDecision().orElse(null) instanceof Decision.OrientTerrain) {
            game.orientTerrain(player, false);
        }
    }

    protected boolean canReach(Position destination) {
        return game.legalActions().routes().stream().map(Route::destination).anyMatch(destination::equals);
    }

    protected void playSimpleTurn(PlayerColor player, Position destination) {
        moveTo(player, destination);
        game.endTurn(player);
    }

    protected static void assertRefused(Reason reason, Executable action) {
        assertEquals(reason, assertThrows(RuleViolation.class, action).reason());
    }
}
