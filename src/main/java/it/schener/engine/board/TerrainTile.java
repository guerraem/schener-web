package it.schener.engine.board;

import it.schener.engine.card.Direction;
import it.schener.engine.card.TerrainCard;
import it.schener.engine.card.TerrainFeature;

/** A terrain card lying on the board. Cards are not square, so they can only be turned by 180 degrees. */
public record TerrainTile(TerrainCard card, boolean rotated) {

    public boolean isOpen(Direction side) {
        return card.openings().contains(asPrinted(side));
    }

    public boolean hasTollOn(Direction side) {
        return card.tollSide() == asPrinted(side);
    }

    public TerrainFeature feature() {
        return card.feature();
    }

    public TerrainTile turned() {
        return new TerrainTile(card, !rotated);
    }

    /** False when turning the card changes nothing in the game (for example a straight road). */
    public boolean orientationMatters() {
        TerrainTile other = turned();
        for (Direction side : Direction.values()) {
            if (isOpen(side) != other.isOpen(side) || hasTollOn(side) != other.hasTollOn(side)) {
                return true;
            }
        }
        return false;
    }

    private Direction asPrinted(Direction side) {
        return rotated ? side.opposite() : side;
    }
}
