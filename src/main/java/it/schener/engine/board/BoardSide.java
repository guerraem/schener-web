package it.schener.engine.board;

/** The two long sides of the board, where the cargo waits. */
public enum BoardSide {
    TOP, BOTTOM;

    public BoardSide opposite() {
        return this == TOP ? BOTTOM : TOP;
    }
}
