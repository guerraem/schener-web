package it.schener.engine.board;

/** A place for a cargo card outside the grid, above or below a column. */
public record CargoSpot(BoardSide side, int column) {

    public CargoSpot shifted(int columns) {
        return new CargoSpot(side, column + columns);
    }
}
