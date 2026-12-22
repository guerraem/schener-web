package it.schener.web.dto;

import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;
import it.schener.engine.card.SpecialCard;

/** An action of a player. Which fields are needed depends on the type. */
public record ActionRequest(Type type, Position position, Position other, CargoSpot spot, CargoSpot toSpot,
                            SpecialCard card, Boolean answer) {

    public enum Type {
        /** position */
        MOVE,
        /** position */
        SWAP_PLACE,
        /** position */
        ROTATE_CARD,
        /** position, other */
        SWAP_CARDS,
        /** spot */
        PICK_UP,
        DELIVER,
        /** card, and the fields of the chosen {@link GameView.TargetView} */
        PLAY_SPECIAL,
        END_TURN,
        /** answer: true to rotate the new card */
        ORIENT_TERRAIN,
        /** spot */
        PLACE_CARGO,
        /** card */
        DISCARD_SPECIAL,
        /** answer: true to stop the traveller */
        ANSWER_INN
    }
}
