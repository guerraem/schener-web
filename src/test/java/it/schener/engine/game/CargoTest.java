package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.board.BoardSide;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.CargoType;
import it.schener.engine.card.City;
import it.schener.engine.game.RuleViolation.Reason;

import org.junit.jupiter.api.Test;

import java.util.List;

/** Rules of the section "Picking up and delivering cargo". */
class CargoTest extends GameScenario {

    private static final CargoSpot PURPLE_SPOT = new CargoSpot(BoardSide.TOP, 4);

    @Test
    void cargo_is_picked_up_from_an_adjacent_card() {
        standOn(PURPLE, at(0, 4));
        game.pickUpCargo(PURPLE, PURPLE_SPOT);
        assertEquals(1, game.player(PURPLE).carried().size());
        assertEquals(4, game.movementAllowance());
    }

    @Test
    void cargo_out_of_reach_or_of_another_player_cannot_be_picked_up() {
        assertRefused(Reason.NO_CARGO_HERE, () -> game.pickUpCargo(PURPLE, PURPLE_SPOT));
        standOn(PURPLE, at(0, 0));
        assertRefused(Reason.NO_CARGO_HERE, () -> game.pickUpCargo(PURPLE, new CargoSpot(BoardSide.TOP, 0)));
    }

    @Test
    void the_next_player_places_the_new_cargo_on_the_opposite_side() {
        standOn(PURPLE, at(0, 4));
        game.pickUpCargo(PURPLE, PURPLE_SPOT);
        assertEquals(GREEN, game.awaitedPlayer().orElseThrow());
        assertRefused(Reason.INVALID_CHOICE, () -> game.placeCargo(GREEN, new CargoSpot(BoardSide.TOP, 2)));
        game.placeCargo(GREEN, new CargoSpot(BoardSide.BOTTOM, 2));
        assertEquals(PURPLE, board.cargo().get(new CargoSpot(BoardSide.BOTTOM, 2)).owner());
        assertEquals(PURPLE, game.awaitedPlayer().orElseThrow());
    }

    @Test
    void nothing_else_can_be_done_until_the_new_cargo_is_placed() {
        standOn(PURPLE, at(0, 4));
        game.pickUpCargo(PURPLE, PURPLE_SPOT);
        assertRefused(Reason.DECISION_PENDING, () -> game.move(PURPLE, at(1, 4)));
        assertRefused(Reason.NOT_YOUR_TURN, () -> game.placeCargo(PURPLE, new CargoSpot(BoardSide.BOTTOM, 2)));
    }

    @Test
    void all_the_cargo_for_a_city_is_delivered_together() {
        standOn(PURPLE, at(2, 0));
        load(PURPLE, CargoType.FLOUR, CargoType.TEXTILES, CargoType.TIMBER);
        game.deliverCargo(PURPLE);
        assertEquals(2, game.player(PURPLE).delivered().size());
        assertEquals(List.of(new CargoCard(PURPLE, CargoType.TIMBER)), game.player(PURPLE).carried());
    }

    @Test
    void timber_and_minerals_go_to_feltre() {
        standOn(PURPLE, at(2, 4));
        load(PURPLE, CargoType.TIMBER, CargoType.MINERALS, CargoType.FLOUR, CargoType.TEXTILES);
        game.deliverCargo(PURPLE);
        assertEquals(List.of(CargoType.TIMBER, CargoType.MINERALS),
                game.player(PURPLE).delivered().stream().map(CargoCard::type).toList());
    }

    @Test
    void food_can_be_delivered_to_either_city() {
        assertTrue(CargoType.FOOD.canBeDeliveredTo(City.PRIMIERO));
        assertTrue(CargoType.FOOD.canBeDeliveredTo(City.FELTRE));
    }

    @Test
    void nothing_can_be_delivered_away_from_the_right_city() {
        load(PURPLE, CargoType.TIMBER);
        assertRefused(Reason.NOTHING_TO_DELIVER, () -> game.deliverCargo(PURPLE));
        standOn(PURPLE, at(2, 0));
        assertRefused(Reason.NOTHING_TO_DELIVER, () -> game.deliverCargo(PURPLE));
    }
}
