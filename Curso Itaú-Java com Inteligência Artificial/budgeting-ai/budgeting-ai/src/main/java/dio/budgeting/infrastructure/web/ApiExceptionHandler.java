package dio.budgeting.infrastructure.web;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import dio.budgeting.application.InvalidTransactionException;

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(InvalidTransactionException.class)
    ResponseEntity<Map<String, String>> handleInvalid(InvalidTransactionException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }
}
