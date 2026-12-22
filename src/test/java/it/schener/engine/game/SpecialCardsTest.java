package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.board.BoardSide;
import it.schener.engine.board.CardPair;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.CargoType;
import it.schener.engine.card.SpecialCard;
import it.schener.engine.game.RuleViolation.Reason;
import it.schener.engine.special.SpecialTarget;

import org.junit.jupiter.api.Test;

import java.util.List;

/** Rules of the section "Special cards". */
class SpecialCardsTest extends GameScenario {

    private static final SpecialTarget NO_TARGET = new SpecialTarget.None();

    @Test
    void a_delivery_gives_one_special_card_no_matter_how_many_cargo() {
        standOn(PURPLE, at(2, 0));
        load(PURPLE, CargoType.FLOUR, CargoType.FOOD);
        game.deliverCargo(PURPLE);
        assertEquals(1, game.player(PURPLE).hand().size());
    }

    @Test
    void whoever_draws_a_third_special_card_must_discard_one() {
        give(PURPLE, SpecialCard.HORSE, SpecialCard.MAP);
        put("merchant-left", at(3, 0));
        game.move(PURPLE, at(3, 0));
        while (game.pendingDecision().orElseThrow() instanceof Decision.OrientTerrain) {
            game.orientTerrain(PURPLE, false);
        }
        assertInstanceOf(Decision.DiscardSpecial.class, game.pendingDecision().orElseThrow());
        game.discardSpecialCard(PURPLE, SpecialCard.HORSE);
        assertEquals(2, game.player(PURPLE).hand().size());
        assertFalse(game.player(PURPLE).hand().contains(SpecialCard.HORSE));
    }

    @Test
    void only_one_special_card_can_be_played_per_turn() {
        give(PURPLE, SpecialCard.HORSE, SpecialCard.MULE);
        game.playSpecialCard(PURPLE, SpecialCard.HORSE, NO_TARGET);
        assertRefused(Reason.SPECIAL_ALREADY_PLAYED,
                () -> game.playSpecialCard(PURPLE, SpecialCard.MULE, NO_TARGET));
    }

    @Test
    void a_card_must_be_in_hand_to_be_played() {
        assertRefused(Reason.CARD_NOT_IN_HAND, () -> game.playSpecialCard(PURPLE, SpecialCard.HORSE, NO_TARGET));
    }

    @Test
    void cards_that_help_the_move_cannot_be_played_after_it() {
        give(PURPLE, SpecialCard.HORSE);
        moveTo(PURPLE, at(3, 0));
        assertRefused(Reason.INVALID_TARGET, () -> game.playSpecialCard(PURPLE, SpecialCard.HORSE, NO_TARGET));
    }

    @Test
    void the_horse_adds_one_space_for_this_turn_only() {
        give(PURPLE, SpecialCard.HORSE);
        game.playSpecialCard(PURPLE, SpecialCard.HORSE, NO_TARGET);
        assertEquals(6, game.movementAllowance());
        playSimpleTurn(PURPLE, at(3, 0));
        playSimpleTurn(GREEN, at(3, 4));
        assertEquals(5, game.movementAllowance());
    }

    @Test
    void the_mule_carries_all_the_cargo() {
        load(PURPLE, CargoType.TIMBER, CargoType.FLOUR);
        give(PURPLE, SpecialCard.MULE);
        assertEquals(3, game.movementAllowance());
        game.playSpecialCard(PURPLE, SpecialCard.MULE, NO_TARGET);
        assertEquals(5, game.movementAllowance());
    }

    @Test
    void the_wheel_ignores_obstacles() {
        leaveOnlyTheBottomRoad();
        put("ford", at(4, 1));
        assertFalse(canReach(at(4, 2)));
        give(PURPLE, SpecialCard.WHEEL);
        game.playSpecialCard(PURPLE, SpecialCard.WHEEL, NO_TARGET);
        assertTrue(canReach(at(4, 2)));
    }

    @Test
    void the_caravan_opens_every_normal_card() {
        put("straight-ew", at(3, 0));
        assertFalse(canReach(at(3, 0)) && game.legalActions().routes().stream()
                .anyMatch(route -> route.destination().equals(at(3, 0)) && route.cost() == 1));
        give(PURPLE, SpecialCard.CARAVAN);
        game.playSpecialCard(PURPLE, SpecialCard.CARAVAN, NO_TARGET);
        assertTrue(game.legalActions().routes().stream()
                .anyMatch(route -> route.destination().equals(at(3, 0)) && route.cost() == 1));
    }

    @Test
    void the_map_allows_one_more_swap() {
        give(PURPLE, SpecialCard.MAP);
        game.swapCards(PURPLE, new CardPair(at(0, 0), at(0, 1)));
        put("ford", at(0, 1));
        game.playSpecialCard(PURPLE, SpecialCard.MAP, new SpecialTarget.Cards(new CardPair(at(0, 1), at(0, 2))));
        assertEquals("ford", designAt(at(0, 2)));
    }

    @Test
    void the_cart_replaces_a_waiting_cargo_with_the_next_of_its_deck() {
        CargoSpot spot = new CargoSpot(BoardSide.TOP, 0);
        CargoCard before = board.cargo().get(spot);
        give(PURPLE, SpecialCard.CART);
        game.playSpecialCard(PURPLE, SpecialCard.CART, new SpecialTarget.Cargo(spot));
        assertEquals(GREEN, board.cargo().get(spot).owner());
        assertNotEquals(before, board.cargo().get(spot));
        assertEquals(4, game.player(GREEN).cargoLeftInDeck());
    }

    @Test
    void the_signpost_moves_a_waiting_cargo_by_one_space() {
        CargoSpot from = new CargoSpot(BoardSide.TOP, 0);
        CargoSpot to = new CargoSpot(BoardSide.TOP, 1);
        give(PURPLE, SpecialCard.SIGNPOST);
        assertRefused(Reason.INVALID_TARGET, () -> game.playSpecialCard(PURPLE, SpecialCard.SIGNPOST,
                new SpecialTarget.CargoShift(from, new CargoSpot(BoardSide.TOP, 2))));
        game.playSpecialCard(PURPLE, SpecialCard.SIGNPOST, new SpecialTarget.CargoShift(from, to));
        assertTrue(board.cargo().containsKey(to));
        assertFalse(board.cargo().containsKey(from));
    }

    @Test
    void the_decrees_replace_a_card_with_an_obstacle() {
        put("ford", at(1, 1));
        give(PURPLE, SpecialCard.DECREES);
        assertRefused(Reason.INVALID_TARGET, () -> game.playSpecialCard(PURPLE, SpecialCard.DECREES,
                new SpecialTarget.Terrain(at(1, 2))));
        game.playSpecialCard(PURPLE, SpecialCard.DECREES, new SpecialTarget.Terrain(at(1, 1)));
        assertEquals("ford", game.topTerrainDiscard().orElseThrow().design());
        assertTrue(board.terrainAt(at(1, 1)).isPresent());
    }

    @Test
    void the_inn_stops_a_traveller_who_crosses_the_space() {
        leaveOnlyTheBottomRoad();
        standOn(GREEN, at(4, 2));
        give(GREEN, SpecialCard.INN);
        game.move(PURPLE, at(4, 3));
        assertEquals(GREEN, game.awaitedPlayer().orElseThrow());
        game.answerInn(GREEN, true);
        assertEquals(at(4, 2), board.positionOf(PURPLE));
        assertTrue(game.player(GREEN).hand().isEmpty());
        assertTrue(game.hasMovedThisTurn());
    }

    @Test
    void the_owner_of_the_inn_can_let_the_traveller_pass() {
        leaveOnlyTheBottomRoad();
        standOn(GREEN, at(4, 2));
        give(GREEN, SpecialCard.INN);
        game.move(PURPLE, at(4, 3));
        game.answerInn(GREEN, false);
        assertEquals(at(4, 3), board.positionOf(PURPLE));
        assertEquals(List.of(SpecialCard.INN), game.player(GREEN).hand());
    }

    @Test
    void the_inn_cannot_be_played_in_ones_own_turn() {
        give(PURPLE, SpecialCard.INN);
        assertRefused(Reason.INVALID_TARGET, () -> game.playSpecialCard(PURPLE, SpecialCard.INN, NO_TARGET));
    }
}
