package it.schener.engine.game;

import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;

/** The character chosen by a player. */
public record PlayerSetup(PlayerColor color, Figure figure) {
}
