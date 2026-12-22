package it.schener.engine.card;

/** The nine special cards (advanced mode only). Their effects are in {@code engine.special}. */
public enum SpecialCard {
    /** Move one extra space. */
    HORSE,
    /** Ignore the cargo while moving. */
    MULE,
    /** Ignore the obstacles while moving. */
    WHEEL,
    /** Swap two adjacent cards once more. */
    MAP,
    /** Replace a cargo on the board with the next one from its deck. */
    CART,
    /** Move a cargo on the board to an adjacent space. */
    SIGNPOST,
    /** When another player tries to cross your space, they must stop. */
    INN,
    /** Normal cards count as if they had roads in all directions. */
    CARAVAN,
    /** Replace a card with an obstacle with the next one from the deck. */
    DECREES
}
