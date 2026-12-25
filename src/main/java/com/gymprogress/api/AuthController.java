package com.gymprogress.api;

import com.gymprogress.app.PasswordResetService;
import com.gymprogress.api.dto.ForgotPasswordDto;
import com.gymprogress.api.dto.ResetPasswordDto;

import com.gymprogress.api.dto.AuthLoginDto;
import com.gymprogress.api.dto.AuthRefreshDto;
import com.gymprogress.api.dto.AuthRegisterDto;
import com.gymprogress.api.dto.AuthResponseDto;
import com.gymprogress.api.dto.ChangePasswordDto;
import com.gymprogress.api.dto.InviteCodeCreateDto;
import com.gymprogress.api.dto.InviteCodeDto;
import com.gymprogress.api.dto.UserDto;
import com.gymprogress.app.AuthService;
import com.gymprogress.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordDto dto) {
        passwordResetService.requestReset(dto.getEmail(), dto.getLanguage());
        // Same status/body for unknown emails, known accounts and cooldown requests.
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
        passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody AuthRegisterDto dto) {
        return ResponseEntity.ok(authService.register(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthLoginDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(@Valid @RequestBody AuthRefreshDto dto) {
        return ResponseEntity.ok(authService.refresh(dto.getRefreshToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me() {
        return ResponseEntity.ok(authService.getCurrentUser(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordDto dto) {
        authService.changePassword(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/invite-codes")
    public ResponseEntity<InviteCodeDto> generateInviteCode(
            @Valid @RequestBody(required = false) InviteCodeCreateDto dto) {
        return ResponseEntity.ok(authService.generateInviteCode(SecurityUtils.getCurrentUserId(), dto));
    }

    @GetMapping("/invite-codes")
    public ResponseEntity<List<InviteCodeDto>> listInviteCodes() {
        return ResponseEntity.ok(authService.listInviteCodes(SecurityUtils.getCurrentUserId()));
    }
}
