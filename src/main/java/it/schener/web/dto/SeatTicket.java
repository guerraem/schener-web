package it.schener.web.dto;

/** What a browser must keep to play: the ID can be shared, the token is secret. */
public record SeatTicket(String gameId, String token) {
}
