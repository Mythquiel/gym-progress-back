package com.gymprogress.app;

import org.springframework.transaction.annotation.Transactional;

import com.gymprogress.api.dto.AuthLoginDto;
import com.gymprogress.api.dto.AuthRegisterDto;
import com.gymprogress.api.dto.AuthResponseDto;
import com.gymprogress.api.dto.ChangePasswordDto;
import com.gymprogress.api.dto.InviteCodeDto;
import com.gymprogress.api.dto.UserDto;
import com.gymprogress.domain.InviteCodeEntity;
import com.gymprogress.domain.UserEntity;
import com.gymprogress.security.JwtService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final InviteCodeRepository inviteCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponseDto register(AuthRegisterDto dto) {
        InviteCodeEntity invite = inviteCodeRepository.findByCode(dto.getInviteCode())
                .orElseThrow(() -> new IllegalArgumentException("Invalid invite code"));
        if (Boolean.TRUE.equals(invite.getUsed())) {
            throw new IllegalArgumentException("Invite code already used");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }

        UserEntity user = UserEntity.builder()
                .email(dto.getEmail())
                .username(dto.getUsername())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .displayName(dto.getDisplayName() != null ? dto.getDisplayName() : dto.getUsername())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        user = userRepository.save(user);

        invite.setUsed(true);
        invite.setUsedBy(user);
        invite.setUsedAt(OffsetDateTime.now());
        inviteCodeRepository.save(invite);

        return buildAuthResponse(user);
    }

    public AuthResponseDto login(AuthLoginDto dto) {
        String login = dto.getLogin();
        UserEntity user = login.contains("@")
                ? userRepository.findByEmail(login).orElse(null)
                : userRepository.findByUsername(login).orElse(null);

        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return buildAuthResponse(user);
    }

    public AuthResponseDto refresh(String refreshToken) {
        Claims claims = jwtService.parseToken(refreshToken);
        if (claims == null || jwtService.isTokenExpired(claims)) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        UUID userId = jwtService.getUserId(claims);
        if (userId == null) throw new IllegalArgumentException("Invalid refresh token");
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!jwtService.hasCurrentSessionVersion(claims, user)) {
            throw new IllegalArgumentException("Session expired. Please sign in again");
        }
        return buildAuthResponse(user);
    }

    public UserDto getCurrentUser(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .build();
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordDto dto) {
        UserEntity user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetExpiresAt(null);
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);
    }

    public InviteCodeDto generateInviteCode(UUID createdByUserId) {
        UserEntity creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!Boolean.TRUE.equals(creator.getIsAdmin())) {
            throw new IllegalArgumentException("Only admins can generate invite codes");
        }

        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        InviteCodeEntity invite = InviteCodeEntity.builder()
                .code(code)
                .createdBy(creator)
                .build();
        invite = inviteCodeRepository.save(invite);

        return InviteCodeDto.builder()
                .id(invite.getId())
                .code(invite.getCode())
                .used(false)
                .createdAt(invite.getCreatedAt())
                .build();
    }

    public List<InviteCodeDto> listInviteCodes(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!Boolean.TRUE.equals(user.getIsAdmin())) {
            throw new IllegalArgumentException("Only admins can list invite codes");
        }

        return inviteCodeRepository.findByCreatedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(inv -> InviteCodeDto.builder()
                        .id(inv.getId())
                        .code(inv.getCode())
                        .used(Boolean.TRUE.equals(inv.getUsed()))
                        .usedByUsername(inv.getUsedBy() != null ? inv.getUsedBy().getUsername() : null)
                        .createdAt(inv.getCreatedAt())
                        .usedAt(inv.getUsedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private AuthResponseDto buildAuthResponse(UserEntity user) {
        return AuthResponseDto.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(jwtService.generateRefreshToken(user))
                .user(UserDto.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .displayName(user.getDisplayName())
                        .build())
                .build();
    }
}
