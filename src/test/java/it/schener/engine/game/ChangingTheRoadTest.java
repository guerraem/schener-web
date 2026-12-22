package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.board.CardPair;
import it.schener.engine.card.Direction;
import it.schener.engine.game.RuleViolation.Reason;

import org.junit.jupiter.api.Test;

/** Rules of the section "Changing the road". */
class ChangingTheRoadTest extends GameScenario {

    private static final CardPair PAIR = new CardPair(at(1, 1), at(1, 2));

    @Test
    void rotating_a_card_turns_it_by_180_degrees() {
        put("bend-es", at(1, 1));
        game.rotateCard(PURPLE, at(1, 1));
        assertTrue(board.isOpen(at(1, 1), Direction.WEST));
        assertTrue(board.isOpen(at(1, 1), Direction.NORTH));
        assertFalse(board.isOpen(at(1, 1), Direction.EAST));
    }

    @Test
    void swapping_two_adjacent_cards_exchanges_their_places() {
        put("bend-es", at(1, 1));
        put("straight-ns", at(1, 2));
        game.swapCards(PURPLE, PAIR);
        assertEquals("straight-ns", designAt(at(1, 1)));
        assertEquals("bend-es", designAt(at(1, 2)));
    }

    @Test
    void cards_on_a_diagonal_are_not_adjacent() {
        assertRefused(Reason.CHANGE_NOT_ALLOWED, () -> game.swapCards(PURPLE, new CardPair(at(1, 1), at(2, 2))));
    }

    @Test
    void whoever_swaps_two_cards_cannot_also_rotate_one() {
        game.swapCards(PURPLE, PAIR);
        assertRefused(Reason.ROAD_ALREADY_CHANGED, () -> game.rotateCard(PURPLE, at(1, 1)));
    }

    @Test
    void characters_cannot_be_rotated_or_swapped() {
        assertRefused(Reason.CHANGE_NOT_ALLOWED, () -> game.rotateCard(PURPLE, at(4, 0)));
        assertRefused(Reason.CHANGE_NOT_ALLOWED, () -> game.swapCards(PURPLE, new CardPair(at(4, 0), at(4, 1))));
    }

    @Test
    void a_swap_just_made_by_an_opponent_cannot_be_undone() {
        game.swapCards(PURPLE, PAIR);
        playSimpleTurn(PURPLE, at(4, 1));
        assertRefused(Reason.CHANGE_NOT_ALLOWED, () -> game.swapCards(GREEN, PAIR));
    }

    @Test
    void one_of_the_cards_just_swapped_can_be_swapped_with_another_card() {
        game.swapCards(PURPLE, PAIR);
        playSimpleTurn(PURPLE, at(4, 1));
        game.swapCards(GREEN, new CardPair(at(1, 2), at(1, 3)));
        assertTrue(game.hasChangedRoadThisTurn());
    }

    @Test
    void a_card_just_rotated_by_an_opponent_can_be_swapped_but_not_rotated_back() {
        game.rotateCard(PURPLE, at(1, 1));
        playSimpleTurn(PURPLE, at(4, 1));
        assertRefused(Reason.CHANGE_NOT_ALLOWED, () -> game.rotateCard(GREEN, at(1, 1)));
        game.swapCards(GREEN, PAIR);
        assertTrue(game.hasChangedRoadThisTurn());
    }

    @Test
    void an_older_change_can_be_undone() {
        game.rotateCard(PURPLE, at(1, 1));
        playSimpleTurn(PURPLE, at(4, 1));
        playSimpleTurn(GREEN, at(4, 3));
        game.rotateCard(PURPLE, at(1, 1));
        assertTrue(game.hasChangedRoadThisTurn());
    }
}
