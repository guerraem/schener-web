package it.schener.engine.board;

import it.schener.engine.card.Direction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/** The "Changing the road" section of the rules: rotating a card or swapping two adjacent ones. */
public final class RoadWorks {

    private final Board board;
    private final Set<RoadChange> protectedChanges;

    /**
     * @param protectedChanges changes just made by another player, which cannot be undone
     */
    public RoadWorks(Board board, Collection<RoadChange> protectedChanges) {
        this.board = board;
        this.protectedChanges = Set.copyOf(protectedChanges);
    }

    public List<Position> rotatableCards() {
        return board.terrain().keySet().stream()
                .filter(position -> !protectedChanges.contains(rotationOf(position)))
                .toList();
    }

    /** Pairs of terrain cards that share a side. Characters and cities cannot be swapped. */
    public List<CardPair> swappableCards() {
        List<CardPair> pairs = new ArrayList<>();
        for (Position position : board.terrain().keySet()) {
            for (Direction direction : List.of(Direction.EAST, Direction.SOUTH)) {
                Position other = position.step(direction);
                if (board.terrainAt(other).isPresent()) {
                    CardPair pair = new CardPair(position, other);
                    if (!protectedChanges.contains(swapOf(pair))) {
                        pairs.add(pair);
                    }
                }
            }
        }
        return pairs;
    }

    public RoadChange rotate(Position position) {
        RoadChange change = rotationOf(position);
        board.rotateTerrain(position);
        return change;
    }

    public RoadChange swap(CardPair pair) {
        RoadChange change = swapOf(pair);
        board.swapTerrain(pair);
        return change;
    }

    private RoadChange rotationOf(Position position) {
        return new RoadChange.Rotation(cardId(position));
    }

    private RoadChange swapOf(CardPair pair) {
        return new RoadChange.Swap(Set.of(cardId(pair.first()), cardId(pair.second())));
    }

    private int cardId(Position position) {
        return board.terrainAt(position).orElseThrow().card().id();
    }
}
