package com.nivethan.sparta.exactonline.security;

import jakarta.annotation.Nullable;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
/**
 * Intercepts incoming HTTP requests to extract the X-User-Id header.
 * Stores it in the UserContext so the ExactOnlineInterceptor knows which tokens to use.
 */
@Slf4j
@Component
public class UserIdFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(HttpServletRequest request, @Nullable HttpServletResponse response, FilterChain filterChain)
    throws ServletException, IOException {

    String userId = request.getHeader("X-User-Id");

    if (userId != null && !userId.trim().isEmpty()) {
      log.debug("Extracted X-User-Id: {} from request headers", userId);
      UserContext.setUserId(userId);
    }

    try {
      filterChain.doFilter(request, response);
    } finally {
      // Prevent memory leaks by clearing the thread local after the request completes
      UserContext.clear();
    }
  }
}
