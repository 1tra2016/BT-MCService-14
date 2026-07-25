package com.example.demo.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    @Value("${app.jwt.secret}")
    private String secret;
    private final StringRedisTemplate redisTemplate;

    public void blacklistToken(String token, long ttlSeconds) {
        if (ttlSeconds <= 0) {
            return;
        }
        String jti = extractJti(token);
        String key = "blacklist:" + jti;

        redisTemplate.opsForValue().set(key, "revoked", Duration.ofSeconds(ttlSeconds));
    }

    public boolean isBlacklisted(String token) {
        String jti = extractJti(token);
        String key = "blacklist:" + jti;
        Boolean hasKey = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(hasKey);
    }

    private String extractJti(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getId(); // jti
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

}