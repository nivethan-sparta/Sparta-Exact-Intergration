package com.nivethan.sparta.exactonline.service;

import com.nivethan.sparta.exactonline.entity.OAuthToken;
import com.nivethan.sparta.exactonline.repository.OAuthTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for managing the split-storage token architecture.
 * Access Tokens -> In-Memory Cache
 * Refresh Tokens -> MongoDB
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenManager {

  private final OAuthTokenRepository repository;
  private final ConcurrentHashMap<String, String> accessTokenCache = new ConcurrentHashMap<>();

  /**
   * Saves both tokens to their respective storage layers.
   *
   * @param userId       The user identifier.
   * @param accessToken  The short-lived access token.
   * @param refreshToken The long-lived refresh token.
   */
  public void saveTokens(String userId, String accessToken, String refreshToken) {
    log.info("Saving new tokens to memory and database for user: {}", userId);
    accessTokenCache.put(userId, accessToken);
    repository.save(new OAuthToken(userId, refreshToken));
  }

  public String getAccessToken(String userId) {
    return accessTokenCache.get(userId);
  }

  public String getRefreshToken(String userId) {
    return repository.findById(userId)
      .map(OAuthToken::getRefreshToken)
      .orElse(null);
  }
}
