package it.schener.web;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tells the browsers that a match has changed, with server-sent events. Only the version number is
 * sent: each browser then asks for its own view, so hidden cards never travel to the wrong player.
 */
@Component
class ChangeNotifier {

    private static final long NO_TIMEOUT = 0L;

    private final Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    SseEmitter subscribe(String gameId, int version) {
        SseEmitter emitter = new SseEmitter(NO_TIMEOUT);
        emitters.computeIfAbsent(gameId, id -> new CopyOnWriteArrayList<>()).add(emitter);
        emitter.onCompletion(() -> remove(gameId, emitter));
        emitter.onTimeout(emitter::complete);
        emitter.onError(error -> remove(gameId, emitter));
        send(gameId, emitter, changeEvent(version));
        return emitter;
    }

    /** Sent in the background: a slow browser must not delay the player who has just acted. */
    void gameChanged(String gameId, int version) {
        Thread.startVirtualThread(() -> emitters.getOrDefault(gameId, List.of())
                .forEach(emitter -> send(gameId, emitter, changeEvent(version))));
    }

    /** Keeps proxies from closing quiet connections and finds out which ones are gone. */
    @Scheduled(fixedRateString = "PT25S")
    void heartbeat() {
        emitters.forEach((gameId, list) ->
                list.forEach(emitter -> send(gameId, emitter, SseEmitter.event().comment("ping"))));
    }

    private static SseEmitter.SseEventBuilder changeEvent(int version) {
        return SseEmitter.event().name("change").data(String.valueOf(version));
    }

    private void send(String gameId, SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException e) {
            remove(gameId, emitter);
        }
    }

    private void remove(String gameId, SseEmitter emitter) {
        emitters.computeIfPresent(gameId, (id, list) -> {
            list.remove(emitter);
            return list.isEmpty() ? null : list;
        });
    }
}
