package com.nivethan.sparta.exactonline.exception;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Intercepts exceptions thrown anywhere in the application and formats them
 * into clean, standard JSON responses for the frontend.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Catches 4xx errors thrown by the Exact Online API (like 403 Forbidden or 400 Bad Request)
   */
  @ExceptionHandler(HttpClientErrorException.class)
  public ResponseEntity<@NonNull Map<String, Object>> handleExactOnlineClientError(HttpClientErrorException ex) {
    log.error("Exact Online API rejected the request: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());

    Map<String, Object> errorResponse = new HashMap<>();
    errorResponse.put("success", false);
    errorResponse.put("timestamp", LocalDateTime.now());
    errorResponse.put("status", ex.getStatusCode().value());

    // Extract Exact Online's specific error message to pass to the frontend
    errorResponse.put("message", "Exact Online API Error: " + ex.getStatusText());
    errorResponse.put("providerErrorDetails", ex.getResponseBodyAsString());

    return ResponseEntity.status(ex.getStatusCode()).body(errorResponse);
  }

  /**
   * Fallback for any other unexpected Java crashes.
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<@NonNull Map<String, Object>> handleGenericException(Exception ex) {
    log.error("An unexpected internal error occurred", ex);

    Map<String, Object> errorResponse = new HashMap<>();
    errorResponse.put("success", false);
    errorResponse.put("timestamp", LocalDateTime.now());
    errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
    errorResponse.put("message", "An unexpected internal error occurred.");

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }
}
