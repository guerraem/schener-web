package it.schener.web.store;

import java.time.Instant;
import java.util.Optional;

/** Used when no store is configured: the matches are only in the memory of the application. */
final class NoStore implements MatchStore {

    @Override
    public boolean isPersistent() {
        return false;
    }

    @Override
    public boolean create(String id, String data, Instant expiresAt) {
        return true;
    }

    @Override
    public void save(String id, String data, Instant expiresAt) {
        // nothing to do
    }

    @Override
    public Optional<String> find(String id) {
        return Optional.empty();
    }
}
