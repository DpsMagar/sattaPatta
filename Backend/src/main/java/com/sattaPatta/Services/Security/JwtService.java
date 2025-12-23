package com.sattaPatta.Services.Security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access.expiration}")
    private long accessTokenExpiry;

    @Value("${jwt.refresh.expiration}")
    private long refreshTokenExpiry;

    /* ================== KEY ================== */

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /* ================== TOKEN GENERATION ================== */

    private String generateToken(String phone, Map<String, Object> claims, long expiryMs) {
        return Jwts.builder()
                .setSubject(phone)              // ✅ PHONE AS SUBJECT
                .addClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiryMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateAccessToken(String phone, String role) {
        return generateToken(phone, Map.of("role", role), accessTokenExpiry);
    }

    public String generateRefreshToken(String phone) {
        return generateToken(phone, Collections.emptyMap(), refreshTokenExpiry);
    }

    /* ================== TOKEN PARSING ================== */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }


    public String extractPhone(String token) {
        return parseToken(token).getSubject();   // ✅ PHONE
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    /* ================== REFRESH TOKEN HELPERS ================== */

    public String extractRefreshToken(HttpServletRequest request) {
        if (request.getCookies() == null) return null;

        for (Cookie cookie : request.getCookies()) {
            if ("refresh_token".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    public String createNewAccessTokenFromRefreshToken(String refreshToken, String role) {
        if (!isTokenValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String phone = extractPhone(refreshToken);
        return generateAccessToken(phone, role);
    }
}
