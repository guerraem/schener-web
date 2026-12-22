package it.schener.web;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Limits of the matches.
 *
 * @param max      matches that can be in memory at the same time
 * @param lifetime how long a match is kept after its start
 */
@ConfigurationProperties("schener.sessions")
public record SessionProperties(@DefaultValue("1000") int max, @DefaultValue("24h") Duration lifetime) {
}
