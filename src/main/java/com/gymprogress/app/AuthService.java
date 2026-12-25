package com.gymprogress.app;

import org.springframework.transaction.annotation.Transactional;

import com.gymprogress.api.dto.AuthLoginDto;
import com.gymprogress.api.dto.AuthRegisterDto;
import com.gymprogress.api.dto.AuthResponseDto;
import com.gymprogress.api.dto.ChangePasswordDto;
import com.gymprogress.api.dto.InviteCodeCreateDto;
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
    private final InviteMailer inviteMailer;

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
        return toUserDto(user);
    }

    private UserDto toUserDto(UserEntity user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .isAdmin(Boolean.TRUE.equals(user.getIsAdmin()))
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

    /**
     * Creates an invite code (admins only). If {@code request.email} is set the code is also e-mailed;
     * {@code emailSent} in the result tells the admin whether that worked. The code itself is always saved.
     */
    public InviteCodeDto generateInviteCode(UUID createdByUserId, InviteCodeCreateDto request) {
        UserEntity creator = requireAdmin(createdByUserId, "Only admins can generate invite codes");

        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        InviteCodeEntity invite = inviteCodeRepository.save(InviteCodeEntity.builder()
                .code(code)
                .createdBy(creator)
                .build());

        String email = request == null || request.getEmail() == null ? "" : request.getEmail().trim();
        Boolean emailSent = null;
        if (!email.isEmpty()) {
            emailSent = inviteMailer.send(email, invite.getCode(), request.getLanguage());
        }

        return InviteCodeDto.builder()
                .id(invite.getId())
                .code(invite.getCode())
                .used(false)
                .createdAt(invite.getCreatedAt())
                .emailSent(emailSent)
                .build();
    }

    /** All invite codes (also those inserted by hand in SQL), newest first. Admins only. */
    @Transactional(readOnly = true)
    public List<InviteCodeDto> listInviteCodes(UUID userId) {
        requireAdmin(userId, "Only admins can list invite codes");

        return inviteCodeRepository.findAllWithUsedBy()
                .stream()
                .map(inv -> InviteCodeDto.builder()
                        .id(inv.getId())
                        .code(inv.getCode())
                        .used(Boolean.TRUE.equals(inv.getUsed()))
                        .usedByUsername(inv.getUsedBy() != null ? inv.getUsedBy().getUsername() : null)
                        .usedByEmail(inv.getUsedBy() != null ? inv.getUsedBy().getEmail() : null)
                        .createdAt(inv.getCreatedAt())
                        .usedAt(inv.getUsedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private UserEntity requireAdmin(UUID userId, String message) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!Boolean.TRUE.equals(user.getIsAdmin())) {
            throw new IllegalArgumentException(message);
        }
        return user;
    }

    private AuthResponseDto buildAuthResponse(UserEntity user) {
        return AuthResponseDto.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(jwtService.generateRefreshToken(user))
                .user(toUserDto(user))
                .build();
    }
}
