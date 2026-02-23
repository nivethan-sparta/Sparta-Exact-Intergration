package com.nivethan.sparta.exactonline.controller;

import com.nivethan.sparta.exactonline.service.ExactOnlineAuthService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class ExactOnlineAuthController {

  private final ExactOnlineAuthService authService;

  /**
   * Generates the Exact Online login URL to be used in the browser/Postman.
   *
   * @return Map containing the login URL.
   */
  @GetMapping("/login-url")
  public ResponseEntity<@NonNull Map<String, Object>> getLoginUrl() {
    log.info("Received request to generate Exact Online login URL");

    String url = authService.generateAuthorizationUrl();

    Map<String, Object> response = new HashMap<>();
    response.put("success", true);
    response.put("loginUrl", url);
    response.put("timestamp", LocalDateTime.now());

    return ResponseEntity.ok(response);
  }

  /**
   * Initial OAuth authentication endpoint.
   * Exchanges authorization code (from Postman callback) for access token and stores it.
   *
   * @param code   Authorization code copied from Postman URL
   * @param userId User identifier to associate token with
   * @return Success message with token info
   */
  @PostMapping("/authenticate")
  public ResponseEntity<@NonNull Map<String, Object>> authenticate(
    @RequestParam("code") String code,
    @RequestParam("userId") String userId) {

    log.info("Received authentication code exchange request for user: {}", userId);

    try {
      String accessToken = authService.authenticateAndStoreToken(code, userId);

      Map<String, Object> response = new HashMap<>();
      response.put("success", true);
      response.put("message", "Authentication successful. Tokens securely stored.");
      response.put("userId", userId);
      response.put("timestamp", LocalDateTime.now());

      log.info("Authentication exchange successful for user: {}", userId);
      return ResponseEntity.status(HttpStatus.OK).body(response);

    } catch (Exception e) {
      log.error("Authentication exchange failed for user: {}", userId, e);

      Map<String, Object> errorResponse = new HashMap<>();
      errorResponse.put("success", false);
      errorResponse.put("message", "Failed to exchange token: " + e.getMessage());
      errorResponse.put("timestamp", LocalDateTime.now());

      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
  }
}
