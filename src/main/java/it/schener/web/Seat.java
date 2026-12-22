package it.schener.web;

import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;

/**
 * A place at the table.
 *
 * @param token secret of the browser that plays this seat; in a local match all the seats share it
 */
record Seat(String name, PlayerColor color, Figure figure, String token) {
}
