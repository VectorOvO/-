package com.smartstudy.common.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = expirationMinutes;
    }

    public String generate(CurrentUser user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.username()).claim("uid", user.id()).claim("role", user.role())
                .issuedAt(Date.from(now)).expiration(Date.from(now.plus(Duration.ofMinutes(expirationMinutes))))
                .signWith(key).compact();
    }

    public CurrentUser parse(String token) {
        Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new CurrentUser(c.get("uid", Long.class), c.getSubject(), c.get("role", String.class));
    }
}
