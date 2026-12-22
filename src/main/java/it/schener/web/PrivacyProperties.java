package it.schener.web;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * What the privacy notice must say about who publishes the site.
 *
 * @param controller person or organisation responsible for the data
 * @param contact    how to reach them
 * @param processors companies that host the site and keep the matches
 */
@ConfigurationProperties("schener.privacy")
public record PrivacyProperties(@DefaultValue("") String controller, @DefaultValue("") String contact,
                                @DefaultValue("") String processors) {
}
