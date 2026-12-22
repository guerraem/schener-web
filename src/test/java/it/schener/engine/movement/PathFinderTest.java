package it.schener.engine.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.board.Board;
import it.schener.engine.board.BoardLayout;
import it.schener.engine.board.Position;
import it.schener.engine.board.TerrainTile;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.card.TerrainCard;
import it.schener.engine.card.TerrainCatalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Uses the middle row of the two-player board as a road: P is the character, columns go from 0 to 4. */
class PathFinderTest {

    private static final Map<String, TerrainCard> CARDS = TerrainCatalog.allCards().stream()
            .collect(Collectors.toMap(TerrainCard::design, Function.identity(), (a, b) -> a));

    private Board board;

    @BeforeEach
    void fillWithVerticalRoads() {
        board = new Board(BoardLayout.forPlayers(2));
        board.placeCharacter(PlayerColor.GREEN, at(0));
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 5; column++) {
                if (row != 2 || column != 0) {
                    board.placeTerrain(new Position(row, column), tile(row == 2 ? "straight-ew" : "straight-ns", false));
                }
            }
        }
    }

    @Test
    void moves_five_cards_minus_the_cargo_carried() {
        assertTrue(reaches(at(4), travel(0)));
        assertTrue(reaches(at(3), travel(2)));
        assertFalse(reaches(at(4), travel(2)));
        assertTrue(routes(travel(5)).isEmpty());
    }

    @Test
    void never_enters_a_city() {
        Position primiero = new Position(2, -1);
        assertFalse(reaches(primiero, travel(0)));
    }

    @Test
    void the_road_must_be_open_on_both_sides() {
        put(2, "straight-ns", false);
        assertTrue(reaches(at(1), travel(0)));
        assertFalse(reaches(at(2), travel(0)));
    }

    @Test
    void crosses_other_characters_and_can_stop_on_them() {
        board.removeTerrain(at(2));
        board.placeCharacter(PlayerColor.PURPLE, at(2));
        assertTrue(reaches(at(2), travel(0)));
        assertEquals(1, routes(travel(0)).get(at(3)).othersCrossed());
    }

    @Test
    void narrow_pass_is_closed_with_more_than_one_cargo() {
        put(2, "narrow-ew", false);
        assertTrue(reaches(at(3), travel(1)));
        assertFalse(reaches(at(2), travel(2)));
        assertTrue(reaches(at(2), travel(2, MoveBonus.IGNORE_LOAD)));
        assertTrue(reaches(at(2), travel(2, MoveBonus.IGNORE_OBSTACLES)));
    }

    @Test
    void ford_stops_the_traveller() {
        put(2, "ford", false);
        assertTrue(reaches(at(2), travel(0)));
        assertFalse(reaches(at(3), travel(0)));
        assertTrue(reaches(at(3), travel(0, MoveBonus.IGNORE_OBSTACLES)));
    }

    @Test
    void landslide_can_only_be_the_first_card() {
        put(2, "landslide", false);
        assertFalse(reaches(at(2), travel(0)));
        put(1, "landslide", false);
        assertTrue(reaches(at(1), travel(0)));
        assertFalse(reaches(at(2), travel(0)));
        put(2, "straight-ew", false);
        assertTrue(reaches(at(4), travel(0)));
    }

    @Test
    void red_line_counts_when_entering_or_leaving_through_it() {
        put(2, "customs-esw-w", false);
        assertEquals(3, routes(travel(0)).get(at(2)).cost());
        assertEquals(4, routes(travel(0)).get(at(3)).cost());
        put(2, "customs-esw-e", false);
        assertEquals(2, routes(travel(0)).get(at(2)).cost());
        assertEquals(4, routes(travel(0)).get(at(3)).cost());
        assertEquals(3, routes(travel(0, MoveBonus.IGNORE_OBSTACLES)).get(at(3)).cost());
    }

    @Test
    void red_line_does_not_count_when_it_is_not_crossed() {
        put(2, "customs-esw-e", false);
        board.removeTerrain(new Position(3, 2));
        board.placeTerrain(new Position(3, 2), tile("cross", false));
        assertEquals(3, routes(travel(0)).get(new Position(3, 2)).cost());
    }

    @Test
    void paved_road_is_free() {
        put(1, "paved-esw", false);
        assertEquals(3, routes(travel(0)).get(at(4)).cost());
        assertTrue(reaches(at(1), travel(5)));
    }

    @Test
    void basic_mode_ignores_the_elements() {
        put(1, "ford", false);
        put(2, "landslide", false);
        put(3, "narrow-ew", false);
        TravelConditions basic = TravelConditions.of(1, false, Set.of());
        assertEquals(4, routes(basic).get(at(4)).cost());
    }

    @Test
    void horse_adds_one_step() {
        assertFalse(reaches(at(4), travel(2)));
        assertTrue(reaches(at(4), travel(2, MoveBonus.EXTRA_STEP)));
    }

    @Test
    void caravan_opens_normal_cards_only() {
        put(1, "straight-ns", false);
        assertFalse(reaches(at(1), travel(0)));
        assertTrue(reaches(at(1), travel(0, MoveBonus.OPEN_NORMAL_CARDS)));
        put(1, "narrow-ns", false);
        // the narrow pass keeps its own roads: it can only be entered from above, going around
        assertEquals(3, routes(travel(0, MoveBonus.OPEN_NORMAL_CARDS)).get(at(1)).cost());
    }

    @Test
    void rotated_cards_open_on_the_opposite_sides() {
        put(1, "bend-es", false);
        assertFalse(reaches(at(1), travel(0)));
        put(1, "bend-es", true);
        assertTrue(reaches(at(1), travel(0)));
        assertTrue(reaches(new Position(1, 1), travel(0)));
    }

    private static Position at(int column) {
        return new Position(2, column);
    }

    private static TerrainTile tile(String design, boolean rotated) {
        return new TerrainTile(CARDS.get(design), rotated);
    }

    private void put(int column, String design, boolean rotated) {
        board.removeTerrain(at(column));
        board.placeTerrain(at(column), tile(design, rotated));
    }

    private static TravelConditions travel(int carried, MoveBonus... bonuses) {
        Set<MoveBonus> set = EnumSet.noneOf(MoveBonus.class);
        set.addAll(Set.of(bonuses));
        return TravelConditions.of(carried, true, set);
    }

    private Map<Position, Route> routes(TravelConditions conditions) {
        return PathFinder.routes(board, at(0), conditions).stream()
                .collect(Collectors.toMap(Route::destination, Function.identity()));
    }

    private boolean reaches(Position position, TravelConditions conditions) {
        return routes(conditions).containsKey(position);
    }
}
