package com.sattaPatta.Services.Security;

import java.security.Key;
import java.util.Collections;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.*;

@Service
public class JwtService {
    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    public String generateToken(String subject, Map<String, Object> claims, long expiryMs) {
        return Jwts.builder()
                .setSubject(subject)
                .addClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiryMs))
                .signWith(key)
                .compact();
    }

    public String generateAccessToken(String email, String role) {
        return generateToken(email, Map.of("role", role), 1000 * 60 * 30);
    }

    public String generateRefreshToken(String email) {
        return generateToken(email, Collections.emptyMap(), 1000L * 60 * 60 * 24 * 7);
    }

    public String extractEmail(String token) {
        return parseToken(token).getSubject();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
