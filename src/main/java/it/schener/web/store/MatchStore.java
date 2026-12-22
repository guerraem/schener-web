package it.schener.web.store;

import java.time.Instant;
import java.util.Optional;

/** Keeps the text of each match until its expiry. The methods throw {@link StoreException} if it does not answer. */
public interface MatchStore {

    /** Whether the matches survive when the application stops. */
    boolean isPersistent();

    /** Saves a new match, unless the ID is already in use: in that case it returns false. */
    boolean create(String id, String data, Instant expiresAt);

    void save(String id, String data, Instant expiresAt);

    Optional<String> find(String id);
}
