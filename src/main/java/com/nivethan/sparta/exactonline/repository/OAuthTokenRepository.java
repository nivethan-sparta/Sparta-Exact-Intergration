package com.nivethan.sparta.exactonline.repository;

import com.nivethan.sparta.exactonline.entity.OAuthToken;
import lombok.NonNull;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OAuthTokenRepository extends MongoRepository<@NonNull OAuthToken,@NonNull String> {
}
