package it.schener.web.dto;

import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;

/** The data of somebody who sits at the table. */
public record PlayerRequest(String name, PlayerColor color, Figure figure) {
}
