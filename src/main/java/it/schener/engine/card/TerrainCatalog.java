package it.schener.engine.card;

import static it.schener.engine.card.Direction.EAST;
import static it.schener.engine.card.Direction.NORTH;
import static it.schener.engine.card.Direction.SOUTH;
import static it.schener.engine.card.Direction.WEST;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** The 37 terrain cards of the printed game. */
public final class TerrainCatalog {

    private final List<TerrainCard> cards = new ArrayList<>();

    private TerrainCatalog() {
        // normal roads
        add(1, "cross", TerrainFeature.NONE, null, NORTH, EAST, SOUTH, WEST);
        add(2, "junction-nes", TerrainFeature.NONE, null, NORTH, EAST, SOUTH);
        add(2, "junction-esw", TerrainFeature.NONE, null, EAST, SOUTH, WEST);
        add(4, "bend-sw", TerrainFeature.NONE, null, SOUTH, WEST);
        add(4, "bend-es", TerrainFeature.NONE, null, EAST, SOUTH);
        add(4, "straight-ns", TerrainFeature.NONE, null, NORTH, SOUTH);
        add(4, "straight-ew", TerrainFeature.NONE, null, EAST, WEST);
        // cards with an element
        add(1, "paved-esw", TerrainFeature.PAVED_ROAD, null, EAST, SOUTH, WEST);
        add(1, "paved-nes", TerrainFeature.PAVED_ROAD, null, NORTH, EAST, SOUTH);
        add(2, "ford", TerrainFeature.FORD, null, NORTH, EAST, SOUTH, WEST);
        add(1, "narrow-ew", TerrainFeature.NARROW_PASS, null, EAST, WEST);
        add(1, "narrow-ns", TerrainFeature.NARROW_PASS, null, NORTH, SOUTH);
        add(1, "narrow-es", TerrainFeature.NARROW_PASS, null, EAST, SOUTH);
        add(1, "narrow-sw", TerrainFeature.NARROW_PASS, null, SOUTH, WEST);
        add(2, "landslide", TerrainFeature.LANDSLIDE, null, NORTH, EAST, SOUTH, WEST);
        add(1, "merchant-right", TerrainFeature.MERCHANT, null, NORTH, EAST, SOUTH, WEST);
        add(1, "merchant-left", TerrainFeature.MERCHANT, null, NORTH, EAST, SOUTH, WEST);
        add(1, "customs-esw-w", TerrainFeature.CUSTOMS, WEST, EAST, SOUTH, WEST);
        add(1, "customs-esw-e", TerrainFeature.CUSTOMS, EAST, EAST, SOUTH, WEST);
        add(1, "customs-nes-n", TerrainFeature.CUSTOMS, NORTH, NORTH, EAST, SOUTH);
        add(1, "customs-nsw-n", TerrainFeature.CUSTOMS, NORTH, NORTH, SOUTH, WEST);
    }

    public static List<TerrainCard> allCards() {
        return List.copyOf(new TerrainCatalog().cards);
    }

    private void add(int copies, String design, TerrainFeature feature, Direction tollSide, Direction... openings) {
        for (int i = 0; i < copies; i++) {
            cards.add(new TerrainCard(cards.size() + 1, design, Set.of(openings), feature, tollSide));
        }
    }
}
