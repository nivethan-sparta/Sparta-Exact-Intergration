package com.nivethan.sparta.exactonline.service;

/**
 * Service handling OAuth 2.0 authentication flows for Exact Online.
 */
public interface ExactOnlineAuthService {
  String generateAuthorizationUrl();
  String authenticateAndStoreToken(String code, String userId);
}
