package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.card.CargoCard;
import it.schener.engine.card.CargoType;
import it.schener.engine.card.City;
import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.card.SpecialCard;
import it.schener.engine.game.RuleViolation.Reason;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Rules of the section "End of the game". */
class EndOfTheGameTest extends GameScenario {

    @Test
    void the_round_is_completed_after_the_fifth_delivery() {
        standOn(PURPLE, at(2, 0));
        load(PURPLE, fiveFoods());
        game.deliverCargo(PURPLE);
        assertTrue(game.isLastRound());
        playSimpleTurn(PURPLE, at(1, 0));
        assertFalse(game.isOver());
        playSimpleTurn(GREEN, at(3, 4));
        assertTrue(game.isOver());
        assertEquals(PURPLE, game.result().orElseThrow().winner());
    }

    @Test
    void nobody_can_act_after_the_end() {
        load(GREEN, fiveFoods());
        standOn(GREEN, at(2, 4));
        playSimpleTurn(PURPLE, at(3, 0));
        game.deliverCargo(GREEN);
        playSimpleTurn(GREEN, at(1, 4));
        assertTrue(game.awaitedPlayer().isEmpty());
        assertRefused(Reason.GAME_OVER, () -> game.endTurn(PURPLE));
    }

    @Test
    void a_tie_goes_to_whoever_plays_last_in_the_round() {
        assertEquals(GREEN, GameResult.of(List.of(finished(PURPLE), finished(GREEN))).winner());
    }

    @Test
    void in_advanced_mode_a_tie_goes_first_to_whoever_had_more_special_cards() {
        Player first = finished(PURPLE, SpecialCard.HORSE);
        assertEquals(PURPLE, GameResult.of(List.of(first, finished(GREEN))).winner());
    }

    private static Player finished(PlayerColor color, SpecialCard... hand) {
        Player player = new Player(new PlayerSetup(color, Figure.MALE), new Random(1));
        List.of(hand).forEach(player::take);
        for (CargoType type : fiveFoods()) {
            player.load(new CargoCard(color, type));
        }
        player.unloadAt(City.FELTRE);
        return player;
    }

    private static CargoType[] fiveFoods() {
        CargoType[] foods = new CargoType[Player.CARGO_TO_WIN];
        Arrays.fill(foods, CargoType.FOOD);
        return foods;
    }
}
