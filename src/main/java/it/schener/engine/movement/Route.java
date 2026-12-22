package it.schener.engine.movement;

import it.schener.engine.board.Position;

import java.util.List;

/**
 * A legal way to reach a card.
 *
 * @param steps         cards crossed, ending with the destination (the starting space is not included)
 * @param cost          movement spent
 * @param othersCrossed number of characters passed through before the destination
 */
public record Route(List<Position> steps, int cost, int othersCrossed) {

    public Route {
        steps = List.copyOf(steps);
    }

    public Position destination() {
        return steps.getLast();
    }

    /** Spaces crossed before the destination. */
    public List<Position> crossed() {
        return steps.subList(0, steps.size() - 1);
    }
}
