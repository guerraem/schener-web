package it.schener.web.dto;

import it.schener.engine.game.GameMode;
import it.schener.web.PlayMode;

import java.util.List;

/**
 * A new match.
 *
 * @param size    number of players, from 2 to 4
 * @param players all the players in a local match; only the creator in a remote one
 */
public record CreateGameRequest(PlayMode playMode, GameMode gameMode, int size, List<PlayerRequest> players) {
}
