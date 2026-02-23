package com.nivethan.sparta.exactonline.service.impl;

import com.nivethan.sparta.exactonline.service.ExactOnlineAuthService;
import com.nivethan.sparta.exactonline.service.TokenManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExactOnlineAuthServiceImpl implements ExactOnlineAuthService {

  private final TokenManager tokenManager;
  private final RestTemplate restTemplate = new RestTemplate();

  @Value("${exact.online.base-url}")
  private String baseUrl;
  @Value("${exact.online.client-id}")
  private String clientId;
  @Value("${exact.online.client-secret}")
  private String clientSecret;
  @Value("${exact.online.redirect-uri}")
  private String redirectUri;
  @Value("${exact.online.token-url}")
  private String tokenUrl;
  @Value("${exact.online.auth.url.format}")
  private String authUrlFormat;

  @Override
  public String generateAuthorizationUrl() {
    log.info("Generating Exact Online OAuth authorization URL.");
    return String.format(authUrlFormat,
      baseUrl, clientId, redirectUri);
  }

  @Override
  public String authenticateAndStoreToken(String code, String userId) {
    log.info("Exchanging authorization code for tokens for user: {}", userId);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    MultiValueMap<@NonNull String, String> body = new LinkedMultiValueMap<>();
    body.add("grant_type", "authorization_code");
    body.add("code", code);
    body.add("redirect_uri", redirectUri);
    body.add("client_id", clientId);
    body.add("client_secret", clientSecret);

    HttpEntity<@NonNull MultiValueMap<@NonNull String, String>> request = new HttpEntity<>(body, headers);

    try {
      ResponseEntity<@NonNull Map> response = restTemplate.postForEntity(
        tokenUrl, request, Map.class);

      if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
        String accessToken = (String) response.getBody().get("access_token");
        String refreshToken = (String) response.getBody().get("refresh_token");

        tokenManager.saveTokens(userId, accessToken, refreshToken);
        log.info("Successfully retrieved and stored initial tokens for user: {}", userId);
        return accessToken;
      }
    } catch (Exception e) {
      log.error("Failed to exchange code for user {}: {}", userId, e.getMessage());
      throw new RuntimeException("OAuth Code Exchange Failed", e);
    }
    return null;
  }
}
