package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.card.CargoType;
import it.schener.engine.game.RuleViolation.Reason;

import org.junit.jupiter.api.Test;

import java.util.List;

/** Rules of the section "Moving along the road". */
class MovingTest extends GameScenario {

    @Test
    void the_character_takes_the_place_of_the_destination_card() {
        put("ford", at(3, 0));
        moveTo(PURPLE, at(3, 0));
        assertEquals(at(3, 0), board.positionOf(PURPLE));
        assertTrue(board.terrainAt(at(3, 0)).isEmpty());
        assertEquals("ford", game.topTerrainDiscard().orElseThrow().design());
    }

    @Test
    void a_new_terrain_card_fills_the_space_left_empty() {
        int cardsLeft = game.terrainCardsLeft();
        moveTo(PURPLE, at(3, 0));
        assertTrue(board.terrainAt(at(4, 0)).isPresent());
        assertEquals(cardsLeft - 1, game.terrainCardsLeft());
    }

    @Test
    void two_characters_can_share_a_space_and_the_last_to_arrive_is_on_top() {
        standOn(GREEN, at(4, 1));
        moveTo(PURPLE, at(4, 1));
        assertEquals(List.of(GREEN, PURPLE), board.charactersAt(at(4, 1)));
    }

    @Test
    void leaving_a_shared_space_does_not_add_a_terrain_card() {
        standOn(GREEN, at(4, 1));
        playSimpleTurn(PURPLE, at(4, 1));
        moveTo(GREEN, at(4, 2));
        assertEquals(List.of(PURPLE), board.charactersAt(at(4, 1)));
        assertTrue(board.terrainAt(at(4, 1)).isEmpty());
    }

    @Test
    void a_blocked_character_swaps_places_with_an_adjacent_card() {
        put("straight-ew", at(3, 0));
        put("straight-ns", at(4, 1));
        assertTrue(game.legalActions().routes().isEmpty());
        assertEquals(2, game.legalActions().swapPlaces().size());
        game.swapPlace(PURPLE, at(3, 0));
        assertEquals(at(3, 0), board.positionOf(PURPLE));
        assertEquals("straight-ew", designAt(at(4, 0)));
        game.endTurn(PURPLE);
    }

    @Test
    void a_character_with_a_road_to_follow_cannot_swap_places() {
        assertRefused(Reason.NOT_BLOCKED, () -> game.swapPlace(PURPLE, at(3, 0)));
    }

    @Test
    void whoever_carries_five_cargo_can_only_swap_places() {
        load(PURPLE, CargoType.values());
        assertEquals(0, game.movementAllowance());
        assertFalse(game.legalActions().swapPlaces().isEmpty());
    }

    @Test
    void ending_on_the_merchant_gives_a_special_card() {
        put("merchant-left", at(3, 0));
        moveTo(PURPLE, at(3, 0));
        assertEquals(1, game.player(PURPLE).hand().size());
    }

    @Test
    void passing_by_the_merchant_gives_nothing() {
        leaveOnlyTheBottomRoad();
        put("merchant-left", at(4, 1));
        moveTo(PURPLE, at(4, 2));
        assertTrue(game.player(PURPLE).hand().isEmpty());
    }
}
