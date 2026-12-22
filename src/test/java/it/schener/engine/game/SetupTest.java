package it.schener.engine.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.schener.engine.board.BoardLayout;
import it.schener.engine.board.BoardSide;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.card.City;
import it.schener.engine.card.PlayerColor;

import org.junit.jupiter.api.Test;

import java.util.List;

/** Rules of the section "Setup". */
class SetupTest extends GameScenario {

    @Test
    void two_players_start_in_the_bottom_corners_of_a_5_by_5_grid() {
        BoardLayout layout = BoardLayout.forPlayers(2);
        assertEquals(5, layout.columns());
        assertEquals(List.of(at(4, 0), at(4, 4)), layout.characters());
    }

    @Test
    void with_two_players_the_cities_stand_outside_the_grid() {
        BoardLayout layout = BoardLayout.forPlayers(2);
        assertEquals(at(2, -1), layout.cities().get(City.PRIMIERO));
        assertEquals(at(2, 5), layout.cities().get(City.FELTRE));
        assertEquals(23, board.terrain().size());
    }

    @Test
    void with_three_players_the_cities_take_two_spaces_of_a_6_column_grid() {
        Game three = newGame(GameMode.BASIC, PURPLE, PlayerColor.YELLOW, GREEN);
        assertEquals(6, three.board().layout().columns());
        assertEquals(City.PRIMIERO, three.board().cityAt(at(2, 0)).orElseThrow());
        assertEquals(City.FELTRE, three.board().cityAt(at(2, 5)).orElseThrow());
        assertEquals(25, three.board().terrain().size());
    }

    @Test
    void with_four_players_the_grid_has_7_columns() {
        Game four = newGame(GameMode.BASIC, GREEN, PURPLE, PlayerColor.YELLOW, PlayerColor.ORANGE);
        assertEquals(7, four.board().layout().columns());
        assertEquals(29, four.board().terrain().size());
        assertEquals(4, four.board().cargo().size());
    }

    @Test
    void the_first_cargo_of_each_player_waits_above_the_opposite_corner() {
        assertEquals(PURPLE, board.cargo().get(new CargoSpot(BoardSide.TOP, 4)).owner());
        assertEquals(GREEN, board.cargo().get(new CargoSpot(BoardSide.TOP, 0)).owner());
        assertEquals(4, game.player(PURPLE).cargoLeftInDeck());
    }

    @Test
    void basic_mode_leaves_the_special_cards_in_the_box() {
        assertEquals(0, newGame(GameMode.BASIC, PURPLE, GREEN).specialCardsLeft());
        assertEquals(9, game.specialCardsLeft());
    }

    @Test
    void two_players_cannot_choose_the_same_colour() {
        assertThrows(IllegalArgumentException.class, () -> newGame(GameMode.BASIC, GREEN, GREEN));
    }

    @Test
    void a_match_needs_from_two_to_four_players() {
        assertThrows(IllegalArgumentException.class, () -> newGame(GameMode.BASIC, GREEN));
    }
}
