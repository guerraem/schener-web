package it.schener.engine.card;

/**
 * The element drawn on a terrain card. Each element knows how it affects a traveller, so the path
 * finder does not need to know the individual elements. In basic mode they are all ignored.
 */
public enum TerrainFeature {

    /** A normal card: only the road counts. */
    NONE(false),

    /** Closed to whoever carries more than one cargo. */
    NARROW_PASS(true) {
        @Override
        public boolean canEnter(int load, boolean firstStep) {
            return load <= 1;
        }
    },

    /** Whoever tries to cross it must stop on it. */
    FORD(true) {
        @Override
        public boolean forcesStop() {
            return true;
        }
    },

    /** Can be entered only with the first step of a move. */
    LANDSLIDE(true) {
        @Override
        public boolean canEnter(int load, boolean firstStep) {
            return firstStep;
        }
    },

    /** Crossing the red line makes the card count as two. The line is on {@link TerrainCard#tollSide()}. */
    CUSTOMS(true),

    /** Crossing it is free. */
    PAVED_ROAD(false) {
        @Override
        public int cost() {
            return 0;
        }
    },

    /** Whoever ends the move here draws a special card. */
    MERCHANT(false) {
        @Override
        public boolean givesSpecialCard() {
            return true;
        }
    };

    private final boolean obstacle;

    TerrainFeature(boolean obstacle) {
        this.obstacle = obstacle;
    }

    /** True for the elements that make the journey harder. */
    public boolean isObstacle() {
        return obstacle;
    }

    public boolean canEnter(int load, boolean firstStep) {
        return true;
    }

    public boolean forcesStop() {
        return false;
    }

    /** Movement spent to enter the card. */
    public int cost() {
        return 1;
    }

    public boolean givesSpecialCard() {
        return false;
    }
}
