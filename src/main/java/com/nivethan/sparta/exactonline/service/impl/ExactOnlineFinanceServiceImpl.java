package com.nivethan.sparta.exactonline.service.impl;

import com.nivethan.sparta.exactonline.service.ExactOnlineFinanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExactOnlineFinanceServiceImpl implements ExactOnlineFinanceService {

  // This RestClient has our custom ExactOnlineInterceptor attached
  private final RestClient exactOnlineClient;

  @Value("${exact.online.base-url}")
  private String baseUrl;

  @Override
  public String getGeneralLedgerAccounts(String division) {
    String endpoint = String.format("%s/api/v1/%s/financial/GLAccounts", baseUrl, division);

    // No token logic, no try/catch for 401s.
    // The Interceptor handles all the OAuth complexity automatically.
    return exactOnlineClient.get()
      .uri(endpoint)
      .retrieve()
      .body(String.class);
  }
  @Override
  public String getCurrentMeData() {
    String endpoint = String.format("%s/api/v1/current/Me", baseUrl);

    // The interceptor will automatically handle the token!
    return exactOnlineClient.get()
      .uri(endpoint)
      .retrieve()
      .body(String.class);
  }
}
