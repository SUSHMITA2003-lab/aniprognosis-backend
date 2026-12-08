package com.aniprognosis.common;

import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> api(ApiException e) { return ResponseEntity.status(e.getStatus()).body(body(e.getStatus(), e.getMessage())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream().map(x -> x.getField() + ": " + x.getDefaultMessage()).findFirst().orElse("Invalid request");
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, message));
    }
    @ExceptionHandler({ConstraintViolationException.class, IllegalArgumentException.class})
    ResponseEntity<?> badRequest(RuntimeException e) { return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, e.getMessage())); }
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<?> forbidden(Exception e) { return ResponseEntity.status(403).body(body(HttpStatus.FORBIDDEN, "You are not allowed to perform this action.")); }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<?> unauthorized(Exception e) { return ResponseEntity.status(401).body(body(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.")); }
    private Map<String, Object> body(HttpStatus status, String message) { return Map.of("timestamp", Instant.now(), "status", status.value(), "error", status.getReasonPhrase(), "message", message == null ? "Request failed" : message); }
}
