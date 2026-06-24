package com.rikkei.minipj.security;

import com.rikkei.minipj.entity.*;
import com.rikkei.minipj.repository.*;
import com.rikkei.minipj.service.*;

import com.rikkei.minipj.entity.TokenType;
import com.rikkei.minipj.entity.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final Duration accessTokenDuration;
    private final Duration refreshTokenDuration;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-minutes}") long accessTokenMinutes,
            @Value("${app.jwt.refresh-token-days}") long refreshTokenDays
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenDuration = Duration.ofMinutes(accessTokenMinutes);
        this.refreshTokenDuration = Duration.ofDays(refreshTokenDays);
    }

    public GeneratedToken generateAccessToken(UserAccount user) {
        return generateToken(user, TokenType.ACCESS, accessTokenDuration);
    }

    public GeneratedToken generateRefreshToken(UserAccount user) {
        return generateToken(user, TokenType.REFRESH, refreshTokenDuration);
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Claims parseClaimsAllowExpired(String token) {
        try {
            return parseClaims(token);
        } catch (ExpiredJwtException ex) {
            return ex.getClaims();
        }
    }

    private GeneratedToken generateToken(UserAccount user, TokenType tokenType, Duration duration) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(duration);
        String tokenId = UUID.randomUUID().toString();
        String token = Jwts.builder()
                .id(tokenId)
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .claim("type", tokenType.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
        return new GeneratedToken(token, tokenId, tokenType, expiresAt);
    }

    public record GeneratedToken(
            String value,
            String tokenId,
            TokenType tokenType,
            Instant expiresAt
    ) {
    }
}
