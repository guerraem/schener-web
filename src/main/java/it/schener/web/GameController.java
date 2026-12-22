package it.schener.web;

import it.schener.web.dto.ActionRequest;
import it.schener.web.dto.CreateGameRequest;
import it.schener.web.dto.GameView;
import it.schener.web.dto.LobbyView;
import it.schener.web.dto.PlayerRequest;
import it.schener.web.dto.SeatTicket;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** The HTTP interface used by the front-end. */
@RestController
@RequestMapping("/api/games")
class GameController {

    private static final String TOKEN = "X-Player-Token";

    private final GameService service;

    GameController(GameService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SeatTicket create(@RequestBody CreateGameRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}/lobby")
    LobbyView lobby(@PathVariable("id") String id) {
        return service.lobby(id);
    }

    @PostMapping("/{id}/players")
    @ResponseStatus(HttpStatus.CREATED)
    SeatTicket join(@PathVariable("id") String id, @RequestBody PlayerRequest player) {
        return service.join(id, player);
    }

    @GetMapping("/{id}")
    GameView view(@PathVariable("id") String id, @RequestHeader(name = TOKEN, required = false) String token) {
        return service.view(id, token);
    }

    @PostMapping("/{id}/actions")
    GameView act(@PathVariable("id") String id, @RequestHeader(name = TOKEN, required = false) String token,
                 @RequestBody ActionRequest action) {
        return service.act(id, token, action);
    }

    /** Stream of version numbers: it carries no secrets, so it needs no token. */
    @GetMapping(path = "/{id}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    ResponseEntity<SseEmitter> events(@PathVariable("id") String id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("X-Accel-Buffering", "no")
                .body(service.subscribe(id));
    }
}
