package it.schener.web.store;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Keeps the matches in Upstash, a Redis database reached over HTTP. Redis deletes each match by itself
 * when it expires. See https://upstash.com/docs/redis/features/restapi
 */
final class UpstashStore implements MatchStore {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    /** The answer has a result (which can be null) or an error. */
    private record Reply(String result, String error) {
    }

    private final JsonMapper json = new JsonMapper();
    private final RestClient client;

    UpstashStore(String url, String token) {
        JdkClientHttpRequestFactory http = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
        http.setReadTimeout(TIMEOUT);
        this.client = RestClient.builder().requestFactory(http).baseUrl(url)
                .defaultHeaders(headers -> headers.setBearerAuth(token)).build();
    }

    @Override
    public boolean isPersistent() {
        return true;
    }

    @Override
    public boolean create(String id, String data, Instant expiresAt) {
        return run("SET", key(id), data, "EXAT", seconds(expiresAt), "NX").isPresent();
    }

    @Override
    public void save(String id, String data, Instant expiresAt) {
        run("SET", key(id), data, "EXAT", seconds(expiresAt));
    }

    @Override
    public Optional<String> find(String id) {
        return run("GET", key(id));
    }

    /** The command is sent as bytes, so that the request declares its length. */
    private Optional<String> run(String... command) {
        Reply reply;
        try {
            reply = client.post().contentType(MediaType.APPLICATION_JSON).body(json.writeValueAsBytes(command))
                    .retrieve().body(Reply.class);
        } catch (RestClientException e) {
            throw new StoreException(command[0] + " failed: " + e.getMessage(), e);
        }
        if (reply == null || reply.error() != null) {
            throw new StoreException(command[0] + " refused: " + (reply == null ? "empty answer" : reply.error()), null);
        }
        return Optional.ofNullable(reply.result());
    }

    private static String key(String id) {
        return "schener:match:" + id;
    }

    private static String seconds(Instant instant) {
        return String.valueOf(instant.getEpochSecond());
    }
}
