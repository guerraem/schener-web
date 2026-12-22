package it.schener.engine.card;

import java.util.Set;

/**
 * One of the 37 terrain cards, as printed (not rotated).
 *
 * @param id       unique number of the physical card
 * @param design   name of the drawing; several cards share the same one
 * @param openings sides reached by the road
 * @param feature  element drawn on the card
 * @param tollSide side with the red line of the customs house, or {@code null}
 */
public record TerrainCard(int id, String design, Set<Direction> openings, TerrainFeature feature,
                          Direction tollSide) {

    public TerrainCard {
        openings = Set.copyOf(openings);
        if ((feature == TerrainFeature.CUSTOMS) != (tollSide != null)) {
            throw new IllegalArgumentException("Only customs cards have a red line");
        }
    }
}
