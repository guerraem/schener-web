package it.schener.engine.board;

/** Two adjacent spaces whose cards can be swapped. The order in which they are given does not matter. */
public record CardPair(Position first, Position second) {

    public CardPair {
        if (first.compareTo(second) > 0) {
            Position swap = first;
            first = second;
            second = swap;
        }
    }
}
