package it.schener.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import it.schener.web.store.MatchStore;
import it.schener.web.store.StoreException;
import jakarta.annotation.PreDestroy;
import tools.jackson.databind.json.JsonMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Saves the matches in the {@link MatchStore} and rebuilds them. Saving happens in the background, so
 * players never wait for it, and a match can go on even if the store does not answer.
 */
@Component
class MatchArchive {

    private static final Logger LOG = LoggerFactory.getLogger(MatchArchive.class);

    private final MatchStore store;
    private final ActionExecutor executor;
    private final JsonMapper json = JsonMapper.builder()
            .changeDefaultPropertyInclusion(value -> value.withValueInclusion(JsonInclude.Include.NON_NULL)).build();
    private final Map<String, GameSession> unsaved = new ConcurrentHashMap<>();
    private final ExecutorService writer = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().name("match-writer").factory());

    MatchArchive(MatchStore store, ActionExecutor executor) {
        this.store = store;
        this.executor = executor;
    }

    boolean isPersistent() {
        return store.isPersistent();
    }

    /** Saves a new match. Returns false if its ID belongs to another one. */
    boolean create(GameSession session) {
        try {
            return store.create(session.id(), encode(session.toRecord()), session.expiresAt());
        } catch (StoreException e) {
            LOG.warn("Match {} not saved yet: {}", session.id(), e.getMessage());
            unsaved.put(session.id(), session);
            return true;
        }
    }

    /** Saves the match soon. */
    void save(GameSession session) {
        if (store.isPersistent()) {
            unsaved.put(session.id(), session);
            writer.execute(this::flush);
        }
    }

    boolean isSaved(GameSession session) {
        return store.isPersistent() && !unsaved.containsKey(session.id());
    }

    Optional<GameSession> load(String id) {
        String data;
        try {
            data = store.find(id).orElse(null);
        } catch (StoreException e) {
            LOG.warn("Match {} cannot be loaded now: {}", id, e.getMessage());
            throw new ApiException(ApiException.Code.STORE_UNAVAILABLE);
        }
        if (data == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(rebuild(decode(data))).filter(session -> !session.isExpired(Instant.now()));
        } catch (RuntimeException e) {
            // for example, the rules have changed since it was saved
            LOG.warn("Match {} cannot be rebuilt: {}", id, e.toString());
            return Optional.empty();
        }
    }

    /** Tries again what could not be saved. */
    @Scheduled(fixedDelayString = "PT30S", initialDelayString = "PT30S")
    void retry() {
        if (!unsaved.isEmpty()) {
            writer.execute(this::flush);
        }
    }

    /** Only the writer thread calls it, so an older version never replaces a newer one. */
    private void flush() {
        for (String id : unsaved.keySet()) {
            GameSession session = unsaved.remove(id);
            if (session == null || session.isExpired(Instant.now())) {
                continue;
            }
            try {
                MatchRecord record;
                synchronized (session) {
                    record = session.toRecord();
                }
                store.save(id, encode(record), record.expiresAt());
            } catch (StoreException e) {
                LOG.warn("Match {} not saved yet: {}", id, e.getMessage());
                unsaved.putIfAbsent(id, session);
                return;
            }
        }
    }

    @PreDestroy
    void close() throws InterruptedException {
        writer.execute(this::flush);
        writer.shutdown();
        writer.awaitTermination(10, TimeUnit.SECONDS);
    }

    private GameSession rebuild(MatchRecord record) {
        GameSession session = new GameSession(record.id(), record.playMode(), record.gameMode(), record.size(),
                record.seed());
        record.seats().forEach(seat -> session.sit(seat, record.expiresAt()));
        record.moves().forEach(move -> {
            executor.execute(session.game().orElseThrow(), move.player(), move.action());
            session.played(move);
        });
        return session;
    }

    /** Compressed JSON: a whole match takes a few kilobytes. */
    private String encode(MatchRecord record) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream zip = new GZIPOutputStream(bytes)) {
            zip.write(json.writeValueAsBytes(record));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    private MatchRecord decode(String data) {
        try (GZIPInputStream zip = new GZIPInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(data)))) {
            return json.readValue(zip.readAllBytes(), MatchRecord.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
