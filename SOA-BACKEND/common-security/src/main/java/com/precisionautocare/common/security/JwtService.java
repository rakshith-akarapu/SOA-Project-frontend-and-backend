package com.precisionautocare.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final long EXPIRATION_MS = 3_600_000L;

    private final SecretKey key;

    public JwtService(@Value("${security.jwt.secret}") String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("security.jwt.secret must be at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username, UserRole role) {
        return generateToken(null, username, role);
    }

    public String generateToken(Long userId, String username, UserRole role) {
        JwtBuilder builder = Jwts.builder()
                .subject(username)
                .claim("role", role.name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key);
        if (userId != null) {
            builder.claim("userId", userId);
        }
        return builder.compact();
    }

    public JwtPrincipal parsePrincipal(String token) {
        Claims payload = claims(token);
        String username = payload.getSubject();
        UserRole role = UserRole.from(payload.get("role", String.class));
        Number rawUserId = payload.get("userId", Number.class);
        Long userId = rawUserId != null ? rawUserId.longValue() : null;
        return new JwtPrincipal(userId, username, role);
    }

    public String extractUsername(String token) {
        return claims(token).getSubject();
    }

    public UserRole extractRole(String token) {
        return UserRole.from(claims(token).get("role", String.class));
    }

    public boolean isTokenValid(String token) {
        try {
            claims(token);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private Claims claims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
