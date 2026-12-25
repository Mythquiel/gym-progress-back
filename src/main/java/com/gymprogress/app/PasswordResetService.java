package com.gymprogress.app;

import com.gymprogress.domain.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class PasswordResetService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;

    @Value("${app.password-reset.enabled:false}")
    private boolean enabled;

    @Transactional
    public void requestReset(String email, String language) {
        if (!enabled) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Password recovery is unavailable");
        }
        UserEntity user = userRepository.findByEmailForUpdate(email.trim()).orElse(null);
        if (user == null) return;

        OffsetDateTime now = OffsetDateTime.now();
        // Persisted cooldown also applies across API instances and server restarts.
        if (user.getPasswordResetRequestedAt() != null
                && user.getPasswordResetRequestedAt().isAfter(now.minusMinutes(1))) return;

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        user.setPasswordResetTokenHash(hashToken(token));
        user.setPasswordResetExpiresAt(now.plusMinutes(15));
        user.setPasswordResetRequestedAt(now);
        userRepository.save(user);
        // Delivery runs asynchronously only after the transaction commits.
        events.publishEvent(new PasswordResetEmail(user.getEmail(), token, language));
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) throw new InvalidResetTokenException();
        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 6
                || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must contain at least 6 characters and at most 72 UTF-8 bytes");
        }
        UserEntity user = userRepository.findByResetTokenForUpdate(hashToken(token))
                .orElseThrow(InvalidResetTokenException::new);
        OffsetDateTime now = OffsetDateTime.now();
        if (user.getPasswordResetExpiresAt() == null || !user.getPasswordResetExpiresAt().isAfter(now)) {
            throw new InvalidResetTokenException();
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetExpiresAt(null);
        user.setSessionVersion(user.getSessionVersion() + 1);
        user.setUpdatedAt(now);
        userRepository.save(user);
    }

    private static String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }
}
