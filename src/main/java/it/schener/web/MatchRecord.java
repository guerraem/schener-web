package it.schener.web;

import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.GameMode;
import it.schener.web.dto.ActionRequest;

import java.time.Instant;
import java.util.List;

/**
 * All that is needed to rebuild a match: since the seed decides every shuffle, playing the same moves
 * again leads to the same position.
 *
 * @param seats in order of arrival
 */
record MatchRecord(String id, PlayMode playMode, GameMode gameMode, int size, long seed, Instant expiresAt,
                   List<Seat> seats, List<Move> moves) {

    record Move(PlayerColor player, ActionRequest action) {
    }
}
