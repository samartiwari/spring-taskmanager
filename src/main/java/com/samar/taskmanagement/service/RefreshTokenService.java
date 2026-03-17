package com.samar.taskmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RedisTemplate<String, Object> redisTemplate;
    @Value("${app.jwt.refreshExpirationMs}")
    private long refreshTokenDurationMs; // 30 days

    public RefreshTokenService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Generate a refresh token and save in Redis with TTL
    public String createRefreshToken(Long userId) {
        String token = "REFRESH:" + UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(token, userId.toString(), Duration.ofMillis(refreshTokenDurationMs));
        return token;
    }

    // Validate refresh token & return userId
    public Long verifyAndGetUserId(String token) {
        String userId = (String) redisTemplate.opsForValue().get(token);
        if (userId == null) {
            throw new RuntimeException("Refresh token invalid or expired");
        }
        return Long.parseLong(userId);
    }

    // Delete a refresh token (e.g., logout)
    public void deleteRefreshToken(String token) {
        redisTemplate.delete(token);
    }
}