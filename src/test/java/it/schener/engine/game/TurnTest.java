package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.game.RuleViolation.Reason;

import org.junit.jupiter.api.Test;

/** Rules of the section "Player turn". */
class TurnTest extends GameScenario {

    @Test
    void a_player_cannot_end_the_turn_without_moving() {
        assertRefused(Reason.MUST_MOVE_FIRST, () -> game.endTurn(PURPLE));
    }

    @Test
    void a_player_cannot_act_in_the_turn_of_another() {
        assertRefused(Reason.NOT_YOUR_TURN, () -> game.move(GREEN, at(3, 4)));
    }

    @Test
    void a_player_can_move_only_once_per_turn() {
        moveTo(PURPLE, at(3, 0));
        assertRefused(Reason.ALREADY_MOVED, () -> game.move(PURPLE, at(2, 0)));
        assertTrue(game.legalActions().routes().isEmpty());
    }

    @Test
    void the_road_can_be_changed_before_or_after_moving() {
        moveTo(PURPLE, at(3, 0));
        game.rotateCard(PURPLE, at(0, 0));
        assertTrue(game.hasChangedRoadThisTurn());
    }

    @Test
    void the_turn_passes_to_the_next_player_and_the_round_grows_after_the_last_one() {
        playSimpleTurn(PURPLE, at(3, 0));
        assertEquals(GREEN, game.currentPlayer().color());
        assertEquals(1, game.round());
        playSimpleTurn(GREEN, at(3, 4));
        assertEquals(PURPLE, game.currentPlayer().color());
        assertEquals(2, game.round());
    }
}
