package com.server.tonguediagnosisjavabackend.security;

import com.server.tonguediagnosisjavabackend.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import jakarta.annotation.PostConstruct;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret:change-me-change-me-change-me-change-me-0123456789}")
    private String jwtSecret;

    @Value("${jwt.expire-minutes:120}")
    private long expireMinutes;

    private SecretKey signingKey;

    @PostConstruct
    public void init() {
        this.signingKey = buildKey(jwtSecret);
    }

    public SecretKey getSigningKey() {
        return this.signingKey;
    }

    private SecretKey buildKey(String secret) {
        byte[] keyBytes;
        // Support explicit prefixes; default to raw UTF-8 string to avoid accidental mis-decoding
        if (secret.startsWith("base64url:")) {
            keyBytes = Decoders.BASE64URL.decode(secret.substring(10));
        } else if (secret.startsWith("base64:")) {
            keyBytes = Decoders.BASE64.decode(secret.substring(7));
        } else {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        if (keyBytes.length < 32) { // 256 bits for HS256
            throw new IllegalStateException("JWT secret too short: need at least 32 bytes for HS256. Provide a longer secret or use base64/base64url prefixes.");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        claims.put("username", user.getUsername());

        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expireMinutes * 60);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(user.getId()))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateAnonymousToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ANONYMOUS");
        claims.put("username", "anonymous");

        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expireMinutes * 60);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject("0")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public long getExpirationTime() {
        return expireMinutes * 60; // seconds
    }
}
