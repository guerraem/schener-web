package it.schener.web;

import it.schener.engine.game.RuleViolation;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns exceptions into a code that the front-end translates. */
@RestControllerAdvice
class ApiExceptionHandler {

    record ApiError(String code) {
    }

    @ExceptionHandler
    ResponseEntity<ApiError> handle(RuleViolation violation) {
        return answer(HttpStatus.CONFLICT, violation.reason().name());
    }

    @ExceptionHandler
    ResponseEntity<ApiError> handle(ApiException exception) {
        return answer(exception.status(), exception.code().name());
    }

    @ExceptionHandler
    ResponseEntity<ApiError> handle(HttpMessageNotReadableException exception) {
        return answer(HttpStatus.BAD_REQUEST, ApiException.Code.BAD_REQUEST.name());
    }

    /** Always JSON, even if the browser was asking for a stream of events. */
    private static ResponseEntity<ApiError> answer(HttpStatus status, String code) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(new ApiError(code));
    }
}
