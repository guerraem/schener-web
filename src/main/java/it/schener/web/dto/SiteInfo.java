package it.schener.web.dto;

/**
 * What players must know before starting.
 *
 * @param hours      how long a match is kept after its start
 * @param persistent whether matches survive when the server stops
 */
public record SiteInfo(long hours, boolean persistent, String controller, String contact, String processors) {
}
