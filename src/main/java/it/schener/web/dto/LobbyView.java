package it.schener.web.dto;

import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.GameMode;

import java.time.Instant;
import java.util.List;

/** What somebody needs to know before joining a match. */
public record LobbyView(String id, GameMode gameMode, int size, boolean started, Instant expiresAt, List<Guest> players) {

    public record Guest(String name, PlayerColor color) {
    }
}
