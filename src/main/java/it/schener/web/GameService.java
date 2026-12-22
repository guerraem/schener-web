package it.schener.web;

import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.Game;
import it.schener.web.ApiException.Code;
import it.schener.web.dto.ActionRequest;
import it.schener.web.dto.CreateGameRequest;
import it.schener.web.dto.GameView;
import it.schener.web.dto.LobbyView;
import it.schener.web.dto.PlayerRequest;
import it.schener.web.dto.SeatTicket;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** Creates matches, lets people join them and forwards their actions to the engine. */
@Service
class GameService {

    private static final int MAX_NAME_LENGTH = 20;

    private final SessionRepository sessions;
    private final ChangeNotifier notifier;
    private final GameViewMapper views;
    private final ActionExecutor executor;
    private final MatchArchive archive;
    private final SessionProperties properties;
    private final SecureRandom random = new SecureRandom();

    GameService(SessionRepository sessions, ChangeNotifier notifier, GameViewMapper views, ActionExecutor executor,
                MatchArchive archive, SessionProperties properties) {
        this.sessions = sessions;
        this.notifier = notifier;
        this.views = views;
        this.executor = executor;
        this.archive = archive;
        this.properties = properties;
    }

    SeatTicket create(CreateGameRequest request) {
        if (request.playMode() == null || request.gameMode() == null || request.players() == null
                || request.size() < 2 || request.size() > 4) {
            throw new ApiException(Code.BAD_REQUEST);
        }
        int expected = request.playMode() == PlayMode.LOCAL ? request.size() : 1;
        if (request.players().size() != expected) {
            throw new ApiException(Code.BAD_REQUEST);
        }
        String token = newToken();
        // seats are filled before the session is published, so an invalid player leaves nothing behind
        GameSession session = sessions.create(id -> {
            GameSession created = new GameSession(id, request.playMode(), request.gameMode(), request.size(),
                    random.nextLong());
            request.players().forEach(player -> created.sit(seat(player, token), newExpiry()));
            return created;
        });
        return new SeatTicket(session.id(), token);
    }

    SeatTicket join(String id, PlayerRequest player) {
        GameSession session = sessions.find(id);
        String token = newToken();
        synchronized (session) {
            session.sit(seat(player, token), newExpiry());
            archive.save(session);
            notifier.gameChanged(session.id(), session.version());
        }
        return new SeatTicket(session.id(), token);
    }

    LobbyView lobby(String id) {
        GameSession session = sessions.find(id);
        synchronized (session) {
            return views.toLobby(session);
        }
    }

    GameView view(String id, String token) {
        GameSession session = sessions.find(id);
        synchronized (session) {
            requireSeat(session, token);
            session.touch();
            return views.toView(session, token);
        }
    }

    GameView act(String id, String token, ActionRequest action) {
        GameSession session = sessions.find(id);
        synchronized (session) {
            requireSeat(session, token);
            Game game = session.game().orElseThrow(() -> new ApiException(Code.GAME_NOT_STARTED));
            PlayerColor player = actingPlayer(session, game, token);
            executor.execute(game, player, action);
            session.played(new MatchRecord.Move(player, action));
            archive.save(session);
            notifier.gameChanged(session.id(), session.version());
            return views.toView(session, token);
        }
    }

    SseEmitter subscribe(String id) {
        GameSession session = sessions.find(id);
        int version;
        synchronized (session) {
            version = session.version();
        }
        return notifier.subscribe(session.id(), version);
    }

    /** Whoever must act, if this browser plays for them; otherwise its own player, whom the engine refuses. */
    private static PlayerColor actingPlayer(GameSession session, Game game, String token) {
        return game.awaitedPlayer().filter(color -> session.controls(token, color))
                .orElseGet(() -> session.seats().stream().filter(seat -> seat.token().equals(token))
                        .findFirst().orElseThrow().color());
    }

    private static void requireSeat(GameSession session, String token) {
        if (token == null || !session.isSeated(token)) {
            throw new ApiException(Code.NOT_IN_THIS_GAME);
        }
    }

    private static Seat seat(PlayerRequest player, String token) {
        if (player == null || player.color() == null || player.figure() == null
                || player.name() == null || player.name().isBlank()) {
            throw new ApiException(Code.BAD_REQUEST);
        }
        String name = player.name().strip();
        return new Seat(name.substring(0, Math.min(name.length(), MAX_NAME_LENGTH)), player.color(),
                player.figure(), token);
    }

    private Instant newExpiry() {
        return Instant.now().plus(properties.lifetime()).truncatedTo(ChronoUnit.SECONDS);
    }

    private static String newToken() {
        return UUID.randomUUID().toString();
    }
}
