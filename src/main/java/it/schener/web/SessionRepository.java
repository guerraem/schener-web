package it.schener.web;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Repository;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;

/** All the matches. Those in use are in memory; the others wait in the {@link MatchArchive}, if there is one. */
@Repository
class SessionRepository {

    /** No letters or digits that are easily confused when an ID is read aloud. */
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int ID_LENGTH = 5;
    /** Open pages ask for news every 45 seconds, so after this time nobody is there. */
    private static final Duration UNUSED = Duration.ofMinutes(30);

    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final ReentrantLock loading = new ReentrantLock();
    private final SecureRandom random = new SecureRandom();
    private final SessionProperties properties;
    private final MatchArchive archive;

    SessionRepository(SessionProperties properties, MatchArchive archive) {
        this.properties = properties;
        this.archive = archive;
    }

    /** Creates a session with a new ID. */
    GameSession create(Function<String, GameSession> factory) {
        if (sessions.size() >= properties.max()) {
            clean();
            if (sessions.size() >= properties.max()) {
                throw new ApiException(ApiException.Code.TOO_MANY_GAMES);
            }
        }
        while (true) {
            GameSession session = factory.apply(newId());
            if (!sessions.containsKey(session.id()) && archive.create(session)
                    && sessions.putIfAbsent(session.id(), session) == null) {
                return session;
            }
        }
    }

    GameSession find(String givenId) {
        String id = givenId.trim().toUpperCase(Locale.ROOT);
        if (!id.matches("[" + ALPHABET + "]{" + ID_LENGTH + "}")) {
            throw new ApiException(ApiException.Code.GAME_NOT_FOUND);
        }
        GameSession session = sessions.get(id);
        if (session == null) {
            session = load(id);
        }
        if (session.isExpired(Instant.now())) {
            sessions.remove(id);
            throw new ApiException(ApiException.Code.GAME_NOT_FOUND);
        }
        return session;
    }

    /** One at a time: two players who come back together must find the same session. */
    private GameSession load(String id) {
        loading.lock();
        try {
            GameSession session = sessions.get(id);
            if (session == null) {
                session = archive.load(id).orElseThrow(() -> new ApiException(ApiException.Code.GAME_NOT_FOUND));
                sessions.put(id, session);
            }
            return session;
        } finally {
            loading.unlock();
        }
    }

    /** Forgets the expired matches, and takes out of the memory those that are saved and not in use. */
    @Scheduled(fixedDelayString = "PT10M", initialDelayString = "PT10M")
    void clean() {
        Instant now = Instant.now();
        sessions.values().removeIf(session -> session.isExpired(now)
                || session.lastActivity().isBefore(now.minus(UNUSED)) && archive.isSaved(session));
    }

    private String newId() {
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < ID_LENGTH; i++) {
            id.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return id.toString();
    }
}
