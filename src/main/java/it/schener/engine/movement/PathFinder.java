package it.schener.engine.movement;

import it.schener.engine.board.BoardView;
import it.schener.engine.board.Position;
import it.schener.engine.board.TerrainTile;
import it.schener.engine.card.Direction;
import it.schener.engine.card.TerrainFeature;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The "Moving along the road" section of the rules. It explores every continuous road from the
 * character and keeps the best route to each card: the one that crosses fewer characters (they could
 * stop the traveller with the inn) and then the shortest one.
 */
public final class PathFinder {

    private static final Comparator<Route> BEST_FIRST = Comparator.comparingInt(Route::othersCrossed)
            .thenComparingInt(Route::cost)
            .thenComparingInt(route -> route.steps().size());

    private final BoardView board;
    private final TravelConditions conditions;
    private final Map<Position, Route> best = new TreeMap<>();
    private final Deque<Position> path = new ArrayDeque<>();
    private Position start;

    private PathFinder(BoardView board, TravelConditions conditions) {
        this.board = board;
        this.conditions = conditions;
    }

    /** The best route to every card that can be reached from a space. */
    public static Collection<Route> routes(BoardView board, Position from, TravelConditions conditions) {
        PathFinder finder = new PathFinder(board, conditions);
        finder.start = from;
        for (Direction direction : Direction.values()) {
            // the character stands on its own card, which is open on all sides
            finder.enter(from.step(direction), direction.opposite(), 0, 0);
        }
        return List.copyOf(finder.best.values());
    }

    /** Tries to enter a space through one of its sides, records the route and goes on from there. */
    private void enter(Position position, Direction entrySide, int spent, int othersCrossed) {
        if (position.equals(start) || path.contains(position) || !isOpen(position, entrySide)) {
            return;
        }
        Optional<TerrainTile> tile = board.terrainAt(position);
        TerrainFeature feature = activeFeature(tile);
        if (!feature.canEnter(conditions.load(), path.isEmpty())) {
            return;
        }
        boolean customs = feature == TerrainFeature.CUSTOMS;
        boolean tollPaid = customs && tile.orElseThrow().hasTollOn(entrySide);
        int cost = spent + feature.cost() + (tollPaid ? 1 : 0);
        if (cost > conditions.allowance()) {
            return;
        }

        path.addLast(position);
        best.merge(position, new Route(List.copyOf(path), cost, othersCrossed),
                (known, found) -> BEST_FIRST.compare(found, known) < 0 ? found : known);
        if (!feature.forcesStop()) {
            int others = othersCrossed + board.charactersAt(position).size();
            for (Direction exit : Direction.values()) {
                if (exit != entrySide && isOpen(position, exit)) {
                    boolean tollOnExit = customs && !tollPaid && tile.orElseThrow().hasTollOn(exit);
                    enter(position.step(exit), exit.opposite(), cost + (tollOnExit ? 1 : 0), others);
                }
            }
        }
        path.removeLast();
    }

    private boolean isOpen(Position position, Direction side) {
        boolean openedByCaravan = conditions.openNormalCards()
                && board.terrainAt(position).filter(t -> t.feature() == TerrainFeature.NONE).isPresent();
        return openedByCaravan || board.isOpen(position, side);
    }

    /** The element that counts for this traveller, if any. */
    private TerrainFeature activeFeature(Optional<TerrainTile> tile) {
        TerrainFeature feature = tile.map(TerrainTile::feature).orElse(TerrainFeature.NONE);
        boolean ignored = !conditions.terrainEffects() || conditions.ignoreObstacles() && feature.isObstacle();
        return ignored ? TerrainFeature.NONE : feature;
    }
}
