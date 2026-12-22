package it.schener.engine.game;

import it.schener.engine.board.Position;
import it.schener.engine.card.PlayerColor;

import java.util.List;

/**
 * Something that happened in the match, for logs and animations.
 *
 * @param number progressive number
 * @param type   what happened
 * @param player who did it
 * @param detail card, city or player involved; {@code null} when there is none
 * @param path   spaces involved, in order
 */
public record GameEvent(int number, Type type, PlayerColor player, String detail, List<Position> path) {

    public enum Type {
        GAME_STARTED, TURN_STARTED, CARD_ROTATED, CARDS_SWAPPED, MOVED, SWAPPED_PLACE, STOPPED_AT_INN,
        CARGO_PICKED_UP, CARGO_PLACED, CARGO_DELIVERED, SPECIAL_DRAWN, SPECIAL_PLAYED, SPECIAL_DISCARDED,
        LAST_ROUND, GAME_OVER
    }

    public GameEvent {
        path = List.copyOf(path);
    }
}
