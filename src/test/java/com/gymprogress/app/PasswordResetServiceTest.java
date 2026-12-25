package com.gymprogress.app;

import com.gymprogress.domain.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {
    @Mock UserRepository users;
    @Mock ApplicationEventPublisher events;
    final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    PasswordResetService service;
    UserEntity user;

    @BeforeEach
    void setup() {
        service = new PasswordResetService(users, encoder, events);
        ReflectionTestUtils.setField(service, "enabled", true);
        user = UserEntity.builder().email("user@example.com").passwordHash(encoder.encode("old-password")).build();
    }

    @Test
    void sendsOnlyAnOpaqueTokenAndPersistsItsHash() throws Exception {
        when(users.findByEmailForUpdate("user@example.com")).thenReturn(Optional.of(user));
        OffsetDateTime before = OffsetDateTime.now();
        service.requestReset(" user@example.com ", "pl");
        ArgumentCaptor<PasswordResetEmail> event = ArgumentCaptor.forClass(PasswordResetEmail.class);
        verify(events).publishEvent(event.capture());
        String token = event.getValue().token();
        assertThat(token).matches("[A-Za-z0-9_-]{43}");
        assertThat(user.getPasswordResetTokenHash()).isEqualTo(HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))));
        assertThat(user.getPasswordResetTokenHash()).isNotEqualTo(token);
        assertThat(user.getPasswordResetExpiresAt()).isBetween(before.plusMinutes(15), OffsetDateTime.now().plusMinutes(15));
        assertThat(event.getValue().email()).isEqualTo(user.getEmail());
        assertThat(event.getValue().language()).isEqualTo("pl");
        verify(users).save(user);
    }

    @Test
    void unknownEmailDoesNotSendAnEmail() {
        when(users.findByEmailForUpdate(anyString())).thenReturn(Optional.empty());
        assertThatCode(() -> service.requestReset("missing@example.com", "pl")).doesNotThrowAnyException();
        verifyNoInteractions(events);
        verify(users, never()).save(any());
    }

    @Test
    void cooldownDoesNotReplaceExistingToken() {
        user.setPasswordResetRequestedAt(OffsetDateTime.now().minusSeconds(10));
        user.setPasswordResetTokenHash("existing-hash");
        when(users.findByEmailForUpdate(user.getEmail())).thenReturn(Optional.of(user));
        service.requestReset(user.getEmail(), "pl");
        assertThat(user.getPasswordResetTokenHash()).isEqualTo("existing-hash");
        verifyNoInteractions(events);
    }

    @Test
    void aNewRequestReplacesThePreviousLinkAfterCooldown() {
        user.setPasswordResetRequestedAt(OffsetDateTime.now().minusMinutes(2));
        user.setPasswordResetTokenHash("previous-hash");
        when(users.findByEmailForUpdate(user.getEmail())).thenReturn(Optional.of(user));
        service.requestReset(user.getEmail(), "en");
        assertThat(user.getPasswordResetTokenHash()).hasSize(64).isNotEqualTo("previous-hash");
        verify(events).publishEvent(any(PasswordResetEmail.class));
    }

    @Test
    void resetChangesPasswordConsumesTokenAndRevokesSessions() {
        user.setPasswordResetTokenHash("stored-hash");
        user.setPasswordResetExpiresAt(OffsetDateTime.now().plusMinutes(10));
        when(users.findByResetTokenForUpdate(anyString())).thenAnswer(invocation ->
                user.getPasswordResetTokenHash() == null ? Optional.empty() : Optional.of(user));
        String token = "a".repeat(43);
        service.resetPassword(token, "new-password");
        assertThat(encoder.matches("new-password", user.getPasswordHash())).isTrue();
        assertThat(encoder.matches("old-password", user.getPasswordHash())).isFalse();
        assertThat(user.getPasswordResetTokenHash()).isNull();
        assertThat(user.getPasswordResetExpiresAt()).isNull();
        assertThat(user.getSessionVersion()).isEqualTo(1);
        assertThatThrownBy(() -> service.resetPassword(token, "another-password"))
                .isInstanceOf(InvalidResetTokenException.class);
        verify(users, times(1)).save(user);
    }

    @Test
    void expiredTokenDoesNotChangePassword() {
        user.setPasswordResetExpiresAt(OffsetDateTime.now().minusSeconds(1));
        when(users.findByResetTokenForUpdate(anyString())).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> service.resetPassword("a".repeat(43), "new-password"))
                .isInstanceOf(InvalidResetTokenException.class);
        assertThat(encoder.matches("old-password", user.getPasswordHash())).isTrue();
        verify(users, never()).save(any());
    }

    @Test
    void missingOrMalformedTokenDoesNotChangePassword() {
        assertThatThrownBy(() -> service.resetPassword("invalid", "new-password"))
                .isInstanceOf(InvalidResetTokenException.class);
        when(users.findByResetTokenForUpdate(anyString())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.resetPassword("a".repeat(43), "new-password"))
                .isInstanceOf(InvalidResetTokenException.class);
        verify(users, never()).save(any());
    }

    @Test
    void rejectsShortBlankAndOversizedUtf8Passwords() {
        for (String password : new String[]{"short", "      ", "ą".repeat(37)}) {
            assertThatThrownBy(() -> service.resetPassword("a".repeat(43), password))
                    .isInstanceOf(IllegalArgumentException.class);
        }
        verifyNoInteractions(users);
    }

    @Test
    void disabledRecoveryFailsEquallyForAllEmails() {
        ReflectionTestUtils.setField(service, "enabled", false);
        assertThatThrownBy(() -> service.requestReset(user.getEmail(), "pl"))
                .isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(users, events);
    }
}
