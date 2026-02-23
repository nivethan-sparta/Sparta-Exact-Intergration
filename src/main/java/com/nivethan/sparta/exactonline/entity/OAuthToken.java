package com.nivethan.sparta.exactonline.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entity representing the persistent storage of Exact Online refresh tokens.
 * Access tokens are NOT stored here, as per security best practices.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "exact_refresh_tokens")
public class OAuthToken {
  @Id
  private String userId;
  private String refreshToken;
}
