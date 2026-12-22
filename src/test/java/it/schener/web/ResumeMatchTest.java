package it.schener.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.GameMode;
import it.schener.web.dto.CreateGameRequest;
import it.schener.web.dto.GameView;
import it.schener.web.dto.PlayerRequest;
import it.schener.web.dto.SeatTicket;
import it.schener.web.store.MatchStore;
import it.schener.web.store.StoreException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/** Matches that go on after the application has stopped and started again. */
class ResumeMatchTest {

    private static final Duration ONE_DAY = Duration.ofHours(24);

    private final FakeStore store = new FakeStore();
    private Application application = new Application(store, ONE_DAY);

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    void restarted_application_rebuilds_the_match_exactly_as_it_was(int size) throws Exception {
        for (int seed = 0; seed < 10; seed++) {
            SeatTicket ticket = application.service.create(localMatch(size));
            RandomBrowser browser = new RandomBrowser(seed);
            for (int pause = 0; pause < 4; pause++) {
                play(ticket, browser, 60);
                GameView before = view(ticket);
                restart();
                assertSameMatch(before, view(ticket));
            }
        }
    }

    @Test
    void players_can_still_join_after_a_restart() throws Exception {
        SeatTicket anna = application.service.create(remoteMatch());
        restart();
        SeatTicket bruno = application.service.join(anna.gameId(), player("Bruno", PlayerColor.GREEN));
        restart();
        assertEquals(2, view(anna).players().size());
        assertTrue(view(anna).table().myTurn() != view(bruno).table().myTurn());
    }

    @Test
    void the_24_hours_count_from_the_start_and_not_from_the_last_action() throws Exception {
        SeatTicket anna = application.service.create(remoteMatch());
        Instant whileWaiting = view(anna).expiresAt();
        Thread.sleep(1100);
        application.service.join(anna.gameId(), player("Bruno", PlayerColor.GREEN));
        Instant afterStart = view(anna).expiresAt();
        assertTrue(afterStart.isAfter(whileWaiting));
        assertTrue(Duration.between(Instant.now(), afterStart).compareTo(ONE_DAY) <= 0);

        SeatTicket local = application.service.create(localMatch(2));
        Instant expiry = view(local).expiresAt();
        Thread.sleep(1100);
        play(local, new RandomBrowser(1), 5);
        restart();
        assertEquals(expiry, view(local).expiresAt());
    }

    @Test
    void expired_match_cannot_be_resumed() throws Exception {
        application = new Application(store, Duration.ZERO);
        SeatTicket ticket = application.service.create(localMatch(2));
        assertCode(ApiException.Code.GAME_NOT_FOUND, ticket);
        restart();
        assertCode(ApiException.Code.GAME_NOT_FOUND, ticket);
    }

    @Test
    void match_goes_on_while_the_store_is_down_and_is_saved_later() throws Exception {
        SeatTicket ticket = application.service.create(localMatch(2));
        store.down = true;
        play(ticket, new RandomBrowser(3), 10);
        GameView before = view(ticket);
        store.down = false;
        restart();
        assertSameMatch(before, view(ticket));
    }

    @Test
    void unreachable_store_is_not_mistaken_for_a_match_that_does_not_exist() throws Exception {
        SeatTicket ticket = application.service.create(localMatch(2));
        restart();
        store.down = true;
        assertCode(ApiException.Code.STORE_UNAVAILABLE, ticket);
        store.down = false;
        assertEquals(ticket.gameId(), view(ticket).id());
    }

    @Test
    void saved_match_that_can_no_longer_be_read_counts_as_not_found() {
        store.data.put("AAAAA", "something else");
        assertCode(ApiException.Code.GAME_NOT_FOUND, new SeatTicket("AAAAA", "token"));
    }

    @Test
    void whole_match_takes_only_a_few_kilobytes() throws Exception {
        SeatTicket ticket = application.service.create(localMatch(4));
        play(ticket, new RandomBrowser(5), 600);
        restart();
        int length = store.data.get(ticket.gameId()).length();
        assertTrue(length < 12_000, "It takes " + length + " characters");
    }

    // ------------------------------------------------------------------ helpers

    private void play(SeatTicket ticket, RandomBrowser browser, int actions) {
        for (int i = 0; i < actions; i++) {
            GameView view = view(ticket);
            if (view.table().ranking() != null) {
                return;
            }
            application.service.act(ticket.gameId(), ticket.token(), browser.choose(view));
        }
    }

    private GameView view(SeatTicket ticket) {
        return application.service.view(ticket.gameId(), ticket.token());
    }

    private void restart() throws InterruptedException {
        application.archive.close();
        application = new Application(store, ONE_DAY);
    }

    private void assertCode(ApiException.Code code, SeatTicket ticket) {
        assertEquals(code, assertThrows(ApiException.class, () -> view(ticket)).code());
    }

    private static void assertSameMatch(GameView before, GameView after) {
        assertEquals(before.version(), after.version());
        assertEquals(before.expiresAt(), after.expiresAt());
        assertEquals(before.players(), after.players());
        assertEquals(before.table(), after.table());
        assertFalse(after.generation() < before.generation());
    }

    private static CreateGameRequest localMatch(int size) {
        List<PlayerRequest> players = IntStream.range(0, size)
                .mapToObj(i -> player("Player " + i, PlayerColor.values()[i])).toList();
        return new CreateGameRequest(PlayMode.LOCAL, GameMode.ADVANCED, size, players);
    }

    private static CreateGameRequest remoteMatch() {
        return new CreateGameRequest(PlayMode.REMOTE, GameMode.BASIC, 2, List.of(player("Anna", PlayerColor.PURPLE)));
    }

    private static PlayerRequest player(String name, PlayerColor color) {
        return new PlayerRequest(name, color, Figure.FEMALE);
    }

    /** The parts of the application that take care of the matches, with an empty memory. */
    private static final class Application {
        final MatchArchive archive;
        final GameService service;

        Application(MatchStore store, Duration lifetime) {
            SessionProperties properties = new SessionProperties(100, lifetime);
            ActionExecutor executor = new ActionExecutor();
            archive = new MatchArchive(store, executor);
            service = new GameService(new SessionRepository(properties, archive), new ChangeNotifier(),
                    new GameViewMapper(), executor, archive, properties);
        }
    }

    private static final class FakeStore implements MatchStore {
        final Map<String, String> data = new ConcurrentHashMap<>();
        volatile boolean down;

        @Override
        public boolean isPersistent() {
            return true;
        }

        @Override
        public boolean create(String id, String text, Instant expiresAt) {
            check();
            return data.putIfAbsent(id, text) == null;
        }

        @Override
        public void save(String id, String text, Instant expiresAt) {
            check();
            data.put(id, text);
        }

        @Override
        public Optional<String> find(String id) {
            check();
            return Optional.ofNullable(data.get(id));
        }

        private void check() {
            if (down) {
                throw new StoreException("down", null);
            }
        }
    }
}
