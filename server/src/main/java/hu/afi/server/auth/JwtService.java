package hu.afi.server.auth;

import hu.afi.server.user.AppUser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey key; private final long accessMinutes;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.access-minutes:15}") long minutes) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); accessMinutes = minutes;
    }
    public String createAccess(AppUser user) { Instant now = Instant.now(); return Jwts.builder().subject(user.getId().toString()).claim("email", user.getEmail())
            .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(accessMinutes * 60))).signWith(key).compact(); }
    public UUID parseUserId(String token) { return UUID.fromString(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject()); }
}
