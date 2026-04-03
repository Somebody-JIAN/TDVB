package cn.tdvb.security;

import cn.tdvb.entity.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;

@Service
public class JwtService {

    private final String jwtSecret;
    private final long expirationSeconds;
    private SecretKey key;

    public JwtService(
        @Value("${security.jwt.secret}") String jwtSecret,
        @Value("${security.jwt.expiration-seconds}") long expirationSeconds
    ) {
        this.jwtSecret = jwtSecret;
        this.expirationSeconds = expirationSeconds;
    }

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String username, UserRole role) {
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(expirationSeconds);
        return Jwts.builder()
            .subject(username)
            .claim("uid", userId)
            .claim("role", role.name())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiration))
            .signWith(key)
            .compact();
    }

    public AuthenticatedUser parse(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
        Number uid = claims.get("uid", Number.class);
        String roleValue = claims.get("role", String.class);
        String username = claims.getSubject();
        if (uid == null || username == null || username.isBlank() || roleValue == null || roleValue.isBlank()) {
            throw new IllegalArgumentException("Token payload is invalid");
        }
        UserRole role = UserRole.valueOf(roleValue);
        return new AuthenticatedUser(uid.longValue(), username, role);
    }
}
