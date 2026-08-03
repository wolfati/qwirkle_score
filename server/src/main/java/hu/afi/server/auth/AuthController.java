package hu.afi.server.auth;

import hu.afi.server.user.AppUser;
import hu.afi.server.user.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    public record Credentials(@Email @NotBlank String email, @Size(min=8,max=128) String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record Tokens(String accessToken, String refreshToken) {}
    private final AppUserRepository users; private final RefreshTokenRepository refreshTokens; private final PasswordEncoder passwords; private final JwtService jwt;
    public AuthController(AppUserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwords, JwtService jwt) { this.users=users; this.refreshTokens=refreshTokens; this.passwords=passwords; this.jwt=jwt; }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) @Transactional
    public Tokens register(@Valid @RequestBody Credentials credentials) {
        if (users.findByEmailIgnoreCase(credentials.email()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        AppUser user = new AppUser(); user.setEmail(credentials.email().trim().toLowerCase()); user.setPasswordHash(passwords.encode(credentials.password()));
        try { users.saveAndFlush(user); } catch (DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered"); }
        return issue(user);
    }
    @PostMapping("/login") @Transactional
    public Tokens login(@Valid @RequestBody Credentials credentials) {
        AppUser user = users.findByEmailIgnoreCase(credentials.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwords.matches(credentials.password(), user.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"); return issue(user);
    }
    @PostMapping("/refresh") @Transactional
    public Tokens refresh(@Valid @RequestBody RefreshRequest request) {
        RefreshToken stored = refreshTokens.findByTokenHash(hash(request.refreshToken())).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Expired refresh token");
        stored.setRevoked(true); refreshTokens.save(stored); return issue(stored.getUser());
    }
    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void logout(@RequestBody RefreshRequest request, Authentication ignored) { refreshTokens.findByTokenHash(hash(request.refreshToken())).ifPresent(t -> { t.setRevoked(true); refreshTokens.save(t); }); }
    private Tokens issue(AppUser user) {
        byte[] bytes = new byte[32]; new SecureRandom().nextBytes(bytes); String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken token = new RefreshToken(); token.setUser(user); token.setTokenHash(hash(raw)); token.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS)); token.setRevoked(false); refreshTokens.save(token);
        return new Tokens(jwt.createAccess(user), raw);
    }
    private static String hash(String value) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); } catch (Exception ex) { throw new IllegalStateException(ex); } }
}
