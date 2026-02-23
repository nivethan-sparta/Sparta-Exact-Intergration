package com.nivethan.sparta.exactonline.security;

/**
 * Thread-local storage to hold the User ID for the duration of an HTTP request.
 * This prevents the need to pass the User ID through every service method signature.
 */
public class UserContext {
  private static final ThreadLocal<String> currentUser = new ThreadLocal<>();

  public static void setUserId(String userId) {
    currentUser.set(userId);
  }

  public static String getUserId() {
    return currentUser.get();
  }

  public static void clear() {
    currentUser.remove();
  }
}
