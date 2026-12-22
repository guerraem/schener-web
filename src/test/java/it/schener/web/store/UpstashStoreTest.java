package it.schener.web.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;

/** The requests follow https://upstash.com/docs/redis/features/restapi and a local server plays Upstash. */
class UpstashStoreTest {

    private static final Instant EXPIRY = Instant.ofEpochSecond(1_800_000_000L);

    private HttpServer server;
    private UpstashStore store;
    private String received;
    private String authorization;
    private String length;
    private int status = 200;
    private String answer = "{\"result\":\"OK\"}";

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            received = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            authorization = exchange.getRequestHeaders().getFirst("Authorization");
            length = exchange.getRequestHeaders().getFirst("Content-Length");
            byte[] body = answer.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        store = new UpstashStore("http://127.0.0.1:" + server.getAddress().getPort(), "secret");
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void saves_with_an_expiry_so_that_redis_deletes_the_match() {
        store.save("ABCDE", "text", EXPIRY);
        assertEquals("[\"SET\",\"schener:match:ABCDE\",\"text\",\"EXAT\",\"1800000000\"]", received);
        assertEquals("Bearer secret", authorization);
        assertEquals(String.valueOf(received.length()), length);
    }

    @Test
    void new_match_never_replaces_another_one() {
        assertTrue(store.create("ABCDE", "text", EXPIRY));
        assertTrue(received.endsWith(",\"NX\"]"));
        answer = "{\"result\":null}";
        assertFalse(store.create("ABCDE", "text", EXPIRY));
    }

    @Test
    void finds_what_was_saved() {
        answer = "{\"result\":\"text\"}";
        assertEquals(Optional.of("text"), store.find("ABCDE"));
        answer = "{\"result\":null}";
        assertEquals(Optional.empty(), store.find("ABCDE"));
    }

    @Test
    void errors_are_reported_and_not_taken_for_a_missing_match() {
        status = 401;
        answer = "{\"error\":\"WRONGPASS invalid password\"}";
        assertThrows(StoreException.class, () -> store.find("ABCDE"));
        server.stop(0);
        assertThrows(StoreException.class, () -> store.find("ABCDE"));
    }
}
