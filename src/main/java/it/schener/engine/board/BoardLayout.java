package it.schener.engine.board;

import it.schener.engine.card.City;

import java.util.List;
import java.util.Map;

/**
 * The setup diagrams of the rulebook. Players are listed in turn order, from left to right.
 *
 * @param rows       rows of the grid
 * @param columns    columns of the grid
 * @param cities     where the cities are; with two players they stand just outside the grid
 * @param characters starting space of each player
 * @param cargo      place of the first cargo of each player
 */
public record BoardLayout(int rows, int columns, Map<City, Position> cities,
                          List<Position> characters, List<CargoSpot> cargo) {

    private static final int ROWS = 5;
    private static final int CITY_ROW = 2;

    public static BoardLayout forPlayers(int players) {
        return switch (players) {
            case 2 -> create(5, -1, 5, List.of(0, 4), List.of(4, 0));
            case 3 -> create(6, 0, 5, List.of(1, 3, 5), List.of(0, 2, 4));
            case 4 -> create(7, 0, 6, List.of(1, 2, 4, 5), List.of(4, 5, 1, 2));
            default -> throw new IllegalArgumentException("The game is for 2 to 4 players");
        };
    }

    private static BoardLayout create(int columns, int primieroColumn, int feltreColumn,
                                      List<Integer> characterColumns, List<Integer> cargoColumns) {
        return new BoardLayout(ROWS, columns,
                Map.of(City.PRIMIERO, new Position(CITY_ROW, primieroColumn),
                       City.FELTRE, new Position(CITY_ROW, feltreColumn)),
                characterColumns.stream().map(column -> new Position(ROWS - 1, column)).toList(),
                cargoColumns.stream().map(column -> new CargoSpot(BoardSide.TOP, column)).toList());
    }

    public boolean isInsideGrid(Position position) {
        return position.row() >= 0 && position.row() < rows
                && position.column() >= 0 && position.column() < columns;
    }

    public boolean isValid(CargoSpot spot) {
        return spot.column() >= 0 && spot.column() < columns;
    }

    /** The space of the grid that touches a cargo spot. */
    public Position nextTo(CargoSpot spot) {
        return new Position(spot.side() == BoardSide.TOP ? 0 : rows - 1, spot.column());
    }
}
