package com.studyapps.classbook.utils.jwt;

import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

@Slf4j
@Getter @Setter
@Component
public class JwtTokenProvider {
    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.algorithm}")
    private String algorithm;

    @Value("${jwt.token.expiration-minutes}")
    private Long expirationInMinutes;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), algorithm);
    }

    public String createToken(String username, String role) {
        Date now = new Date();
        Date expirationDate = Date.from(now.toInstant().plus(Duration.ofMinutes(expirationInMinutes)));

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(key)
                .compact();
    }

    public boolean verifyToken(String token) {
        JwtParser jwtParser = Jwts.parser().verifyWith(key).build();
        try {
            jwtParser.parse(token);
            return true;
        } catch (Exception e) {
            log.warn("JWT verification failed: {}", e.getMessage(), e);
            return false;
        }
    }

    public String getUsername(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    public String getRole(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().get("role", String.class);
    }
}
