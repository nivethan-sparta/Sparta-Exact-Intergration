package com.nivethan.sparta.exactonline.config;

import com.mongodb.lang.Nullable;
import com.nivethan.sparta.exactonline.security.UserContext;
import com.nivethan.sparta.exactonline.service.TokenManager;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.io.IOException;
import java.util.Map;

/**
 * Automatically intercepts Exact Online API calls to inject Bearer tokens.
 * Implements a "Retry on 401" mechanism to seamlessly handle token expiration.
 */
@Slf4j
@Component
public class ExactOnlineInterceptor implements ClientHttpRequestInterceptor {

  private final TokenManager tokenManager;
  private final RestTemplate tokenRefreshClient = new RestTemplate();

  @Value("${exact.online.base-url}")
  private String baseUrl;
  @Value("${exact.online.client-id}")
  private String clientId;
  @Value("${exact.online.client-secret}")
  private String clientSecret;

  public ExactOnlineInterceptor(TokenManager tokenManager) {
    this.tokenManager = tokenManager;
  }

  @Override
  public @NonNull ClientHttpResponse intercept(@NonNull HttpRequest request, @Nullable byte[] body,@Nullable ClientHttpRequestExecution execution) throws IOException {
    String userId = UserContext.getUserId();

    if (userId == null) {
      log.error("Attempted Exact Online API call without X-User-Id header.");
      throw new IllegalStateException("User ID missing from Context.");
    }

    // 1. Try API first with current access token
    String accessToken = tokenManager.getAccessToken(userId);
    if (accessToken != null) {
      request.getHeaders().setBearerAuth(accessToken);
    }

    assert execution != null;
    assert body != null;
    ClientHttpResponse response = execution.execute(request, body);

    // 2. Catch 401 and attempt refresh
    if (response.getStatusCode() == HttpStatus.UNAUTHORIZED) {
      log.warn("401 Unauthorized detected for user: {}. Initiating token refresh flow...", userId);

      if (performTokenRefresh(userId)) {
        log.info("Token refresh successful for user: {}. Retrying original API call...", userId);
        String newAccessToken = tokenManager.getAccessToken(userId);
        request.getHeaders().setBearerAuth(newAccessToken);
        return execution.execute(request, body); // Retry
      } else {
        log.error("Token refresh failed for user: {}. Manual re-authentication required.", userId);
      }
    }

    return response;
  }

  /**
   * Executes the HTTP request to exchange the refresh token for new tokens.
   */
  private synchronized boolean performTokenRefresh(String userId) {
    String refreshToken = tokenManager.getRefreshToken(userId);
    if (refreshToken == null) {
      log.warn("No refresh token found in database for user: {}", userId);
      return false;
    }

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    MultiValueMap<@NonNull String, String> body = new LinkedMultiValueMap<>();
    body.add("grant_type", "refresh_token");
    body.add("refresh_token", refreshToken);
    body.add("client_id", clientId);
    body.add("client_secret", clientSecret);

    HttpEntity<@NonNull MultiValueMap<@NonNull String, String>> request = new HttpEntity<>(body, headers);

    try {
      ResponseEntity<@NonNull Map> response = tokenRefreshClient.postForEntity(
        baseUrl + "/api/oauth2/token", request, Map.class);

      if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
        String newAccess = (String) response.getBody().get("access_token");
        String newRefresh = (String) response.getBody().get("refresh_token");

        tokenManager.saveTokens(userId, newAccess, newRefresh);
        return true;
      }
    } catch (Exception e) {
      log.error("Exact Online API rejected refresh token for user {}: {}", userId, e.getMessage());
    }
    return false;
  }
}
