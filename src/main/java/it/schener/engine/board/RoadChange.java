package it.schener.engine.board;

import java.util.Set;

/**
 * A change made to the road, remembered by the cards involved. Repeating the same change on the same
 * cards undoes it, so "you cannot undo a change just made by another player" becomes a comparison.
 */
public sealed interface RoadChange {

    record Rotation(int cardId) implements RoadChange {
    }

    record Swap(Set<Integer> cardIds) implements RoadChange {
    }
}
