package it.schener.engine.card;

public enum Direction {
    NORTH(-1, 0), EAST(0, 1), SOUTH(1, 0), WEST(0, -1);

    private final int rowStep;
    private final int columnStep;

    Direction(int rowStep, int columnStep) {
        this.rowStep = rowStep;
        this.columnStep = columnStep;
    }

    public int rowStep() {
        return rowStep;
    }

    public int columnStep() {
        return columnStep;
    }

    public Direction opposite() {
        return values()[(ordinal() + 2) % 4];
    }
}
