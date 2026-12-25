package com.gymprogress.security;

import com.gymprogress.app.AuthService;
import com.gymprogress.app.InviteCodeRepository;
import com.gymprogress.app.InviteMailer;
import com.gymprogress.app.UserRepository;
import com.gymprogress.domain.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordResetSessionTest {
    JwtService jwt = new JwtService();
    UserRepository users = mock(UserRepository.class);
    UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("user@example.com").username("user").build();

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(jwt, "secret", "test-only-key-for-session-revocation-tests-1234567890");
        ReflectionTestUtils.setField(jwt, "expirationMs", 3600000L);
        ReflectionTestUtils.setField(jwt, "refreshExpirationMs", 604800000L);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void oldAccessAndRefreshTokensStopMatchingAfterReset() {
        Claims access = jwt.parseToken(jwt.generateAccessToken(user));
        Claims refresh = jwt.parseToken(jwt.generateRefreshToken(user));
        assertThat(jwt.hasCurrentSessionVersion(access, user)).isTrue();
        assertThat(jwt.hasCurrentSessionVersion(refresh, user)).isTrue();
        user.setSessionVersion(1);
        assertThat(jwt.hasCurrentSessionVersion(access, user)).isFalse();
        assertThat(jwt.hasCurrentSessionVersion(refresh, user)).isFalse();
        assertThat(jwt.hasCurrentSessionVersion(jwt.parseToken(jwt.generateAccessToken(user)), user)).isTrue();
    }

    @Test
    void existingTokensWithoutVersionRemainUsableUntilFirstReset() {
        Claims legacy = Jwts.claims().subject(user.getId().toString()).build();
        assertThat(jwt.hasCurrentSessionVersion(legacy, user)).isTrue();
        user.setSessionVersion(1);
        assertThat(jwt.hasCurrentSessionVersion(legacy, user)).isFalse();
    }

    @Test
    void refreshEndpointRejectsRevokedSession() {
        String refreshToken = jwt.generateRefreshToken(user);
        user.setSessionVersion(1);
        when(users.findById(user.getId())).thenReturn(Optional.of(user));
        AuthService auth = new AuthService(users, mock(InviteCodeRepository.class), mock(PasswordEncoder.class), jwt,
                mock(InviteMailer.class));
        assertThatThrownBy(() -> auth.refresh(refreshToken)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void authenticationFilterRejectsOldAccessTokenAndAcceptsNewOne() throws Exception {
        String oldToken = jwt.generateAccessToken(user);
        user.setSessionVersion(1);
        when(users.findById(user.getId())).thenReturn(Optional.of(user));
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwt, users);
        MockHttpServletRequest revoked = new MockHttpServletRequest();
        revoked.addHeader("Authorization", "Bearer " + oldToken);
        filter.doFilter(revoked, new MockHttpServletResponse(), (request, response) -> {});
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        MockHttpServletRequest current = new MockHttpServletRequest();
        current.addHeader("Authorization", "Bearer " + jwt.generateAccessToken(user));
        filter.doFilter(current, new MockHttpServletResponse(), (request, response) -> {});
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    }
}
