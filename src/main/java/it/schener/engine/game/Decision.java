package it.schener.engine.game;

import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.PlayerColor;

import java.util.List;

/**
 * A choice that must be made before the match goes on. It may belong to a player other than the one
 * whose turn it is.
 */
public sealed interface Decision {

    /** The player who must decide. */
    PlayerColor player();

    /** Choose the orientation of the terrain card just placed. */
    record OrientTerrain(PlayerColor player, Position position) implements Decision {
    }

    /** Choose where the next cargo of another player goes, on the opposite side of the board. */
    record PlaceCargo(PlayerColor player, CargoCard cargo, List<CargoSpot> spots) implements Decision {
    }

    /** Give up one of three special cards. */
    record DiscardSpecial(PlayerColor player) implements Decision {
    }

    /** Use the inn to stop a traveller who is crossing the player's space, or let them pass. */
    record StopAtInn(PlayerColor player, PlayerColor traveller, Position position) implements Decision {
    }
}
