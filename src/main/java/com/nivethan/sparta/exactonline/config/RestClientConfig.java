package com.nivethan.sparta.exactonline.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

  @Bean
  public RestClient exactOnlineClient(ExactOnlineInterceptor interceptor) {
    // Buffering allows the interceptor to read the request body twice (crucial for the retry logic)
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    BufferingClientHttpRequestFactory bufferingFactory = new BufferingClientHttpRequestFactory(factory);

    return RestClient.builder()
      .requestFactory(bufferingFactory)
      .requestInterceptor(interceptor)
      .defaultHeader("Accept", "application/json")
      .build();
  }
}
