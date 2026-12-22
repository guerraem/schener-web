package it.schener.engine.board;

import it.schener.engine.card.Direction;

import java.util.Arrays;
import java.util.List;

/** A space of the grid. Row 0 is the top row. */
public record Position(int row, int column) implements Comparable<Position> {

    public Position step(Direction direction) {
        return new Position(row + direction.rowStep(), column + direction.columnStep());
    }

    public List<Position> neighbours() {
        return Arrays.stream(Direction.values()).map(this::step).toList();
    }

    @Override
    public int compareTo(Position other) {
        return row != other.row ? Integer.compare(row, other.row) : Integer.compare(column, other.column);
    }
}
