package com.oreamo.core.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.crypto.SecretKey;

import jakarta.annotation.PostConstruct;

import com.oreamo.user.model.SessionUser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class AuthenticationFactory {

    @Value("${spring.security.secret.token}")
    private String tokenSecret;

    @Value("${spring.security.expiration.access-token}")
    private long accessTokenExpirationMillis;

    @Value("${spring.security.expiration.refresh-token}")
    private long refreshTokenExpirationMillis;

    public SecretKey secretKey;

    @PostConstruct
    public void initializeSecretKey() {
        secretKey = Keys.hmacShaKeyFor(tokenSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(SessionUser sessionUser) {
        return generateToken(sessionUser, accessTokenExpirationMillis);
    }

    public String generateRefreshToken(SessionUser sessionUser) {
        return generateToken(sessionUser, refreshTokenExpirationMillis);
    }

    public SessionUser validateAccessToken(String accessToken) {
        return validateToken(accessToken);
    }

    public SessionUser validateRefreshToken(String refreshToken) {
        return validateToken(refreshToken);
    }

    public int getAccessTokenExpirationSeconds() {
        return (int) (accessTokenExpirationMillis / 1000);
    }

    public int getRefreshTokenExpirationSeconds() {
        return (int) (refreshTokenExpirationMillis / 1000);
    }

    private String generateToken(SessionUser sessionUser, long expirationMillis) {
        Map<String, Object> claims = Map.of(
                "username", sessionUser.getUsername(),
                "roleCode", sessionUser.getRoleCode(),
                "actionCodes", sessionUser.getActionCodes());

        Instant now = Instant.now();
        Instant expiration = now.plusMillis(expirationMillis);

        Date generateDate = Date.from(now);
        Date expirationDate = Date.from(expiration);

        return Jwts.builder()
                .claims(claims)
                .subject(sessionUser.getUsername())
                .issuedAt(generateDate)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
    }

    private SessionUser validateToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String username = claims.getSubject();
        String roleCode = claims.get("roleCode", String.class);

        List<?> claimedActionCodes = claims.get("actionCodes", List.class);
        List<String> actionCodes =
                claimedActionCodes.stream().map(String::valueOf).toList();

        return SessionUser.builder()
                .username(username)
                .roleCode(roleCode)
                .actionCodes(actionCodes)
                .build();
    }
}
