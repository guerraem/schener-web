package it.schener.web;

import it.schener.web.dto.SiteInfo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Information about this installation. */
@RestController
class SiteController {

    private final SiteInfo info;

    SiteController(SessionProperties sessions, PrivacyProperties privacy, MatchArchive archive) {
        this.info = new SiteInfo(sessions.lifetime().toHours(), archive.isPersistent(),
                privacy.controller(), privacy.contact(), privacy.processors());
    }

    @GetMapping("/api/info")
    SiteInfo info() {
        return info;
    }
}
