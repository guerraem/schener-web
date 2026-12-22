package it.schener.web;

import org.springframework.http.HttpStatus;

/** A request that cannot be satisfied for reasons that have nothing to do with the rules. */
class ApiException extends RuntimeException {

    enum Code {
        GAME_NOT_FOUND(HttpStatus.NOT_FOUND),
        NOT_IN_THIS_GAME(HttpStatus.FORBIDDEN),
        GAME_FULL(HttpStatus.CONFLICT),
        COLOR_TAKEN(HttpStatus.CONFLICT),
        GAME_NOT_STARTED(HttpStatus.CONFLICT),
        TOO_MANY_GAMES(HttpStatus.SERVICE_UNAVAILABLE),
        /** The match may exist, but it cannot be read now. */
        STORE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
        BAD_REQUEST(HttpStatus.BAD_REQUEST);

        private final HttpStatus status;

        Code(HttpStatus status) {
            this.status = status;
        }
    }

    private static final long serialVersionUID = 1L;

    private final Code code;

    ApiException(Code code) {
        super(code.name());
        this.code = code;
    }

    Code code() {
        return code;
    }

    HttpStatus status() {
        return code.status;
    }
}
