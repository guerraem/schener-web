package it.schener.web;

import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.Game;
import it.schener.engine.game.GameMode;
import it.schener.engine.game.PlayerSetup;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * A table where people sit until it is full and then play. Whoever uses a session must hold its lock
 * ({@code synchronized (session)}), because the engine is not thread safe.
 */
final class GameSession {

    private final String id;
    private final PlayMode playMode;
    private final GameMode gameMode;
    private final int size;
    private final List<Seat> seats = new ArrayList<>();
    private final List<Seat> arrivals = new ArrayList<>();
    private final List<MatchRecord.Move> moves = new ArrayList<>();
    private final long seed;
    /** The only source of chance of the match: the same seed and moves give the same match. */
    private final Random random;
    /** Distinguishes this session from an earlier one of the same match, before it was rebuilt. */
    private final long generation = System.currentTimeMillis();
    private Game game;
    private int version;
    private volatile Instant expiresAt = Instant.MAX;
    private volatile Instant lastActivity = Instant.now();

    GameSession(String id, PlayMode playMode, GameMode gameMode, int size, long seed) {
        this.id = id;
        this.playMode = playMode;
        this.gameMode = gameMode;
        this.size = size;
        this.seed = seed;
        this.random = new Random(seed);
    }

    String id() {
        return id;
    }

    PlayMode playMode() {
        return playMode;
    }

    GameMode gameMode() {
        return gameMode;
    }

    int size() {
        return size;
    }

    List<Seat> seats() {
        return Collections.unmodifiableList(seats);
    }

    Optional<Game> game() {
        return Optional.ofNullable(game);
    }

    int version() {
        return version;
    }

    Instant lastActivity() {
        return lastActivity;
    }

    void touch() {
        lastActivity = Instant.now();
    }

    long generation() {
        return generation;
    }

    Instant expiresAt() {
        return expiresAt;
    }

    boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    /** Takes note of an action that the game has accepted. */
    void played(MatchRecord.Move move) {
        moves.add(move);
        changed();
    }

    MatchRecord toRecord() {
        return new MatchRecord(id, playMode, gameMode, size, seed, expiresAt, List.copyOf(arrivals),
                List.copyOf(moves));
    }

    private void changed() {
        version++;
        touch();
    }

    /**
     * Takes a seat. The match starts when the last one is taken; who goes first is random.
     *
     * @param expiry when the match will be deleted; each arrival moves it, so what counts is the start
     */
    void sit(Seat seat, Instant expiry) {
        if (seats.size() == size) {
            throw new ApiException(ApiException.Code.GAME_FULL);
        }
        if (seats.stream().anyMatch(taken -> taken.color() == seat.color())) {
            throw new ApiException(ApiException.Code.COLOR_TAKEN);
        }
        seats.add(seat);
        arrivals.add(seat);
        expiresAt = expiry;
        if (seats.size() == size) {
            Collections.rotate(seats, random.nextInt(size));
            game = new Game(gameMode,
                    seats.stream().map(s -> new PlayerSetup(s.color(), s.figure())).toList(), random);
        }
        changed();
    }

    boolean controls(String token, PlayerColor color) {
        return seats.stream().anyMatch(seat -> seat.color() == color && seat.token().equals(token));
    }

    boolean isSeated(String token) {
        return seats.stream().anyMatch(seat -> seat.token().equals(token));
    }
}
