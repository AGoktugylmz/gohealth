package com.cosmosboard.gohealth.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.index.Indexed;
import java.util.concurrent.TimeUnit;

@Builder
@Getter
@Setter
@RedisHash("password_reset_tokens")
public class PasswordResetToken {
    @Id
    @Indexed
    private String token;

    @Indexed
    private String userId;

    @TimeToLive(unit = TimeUnit.MILLISECONDS)
    private Long timeToLive = TimeUnit.MINUTES.toMillis(30);
}