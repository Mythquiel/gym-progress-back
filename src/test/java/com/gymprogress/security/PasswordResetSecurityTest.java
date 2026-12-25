package com.gymprogress.security;

import com.gymprogress.api.AuthController;
import com.gymprogress.app.AuthService;
import com.gymprogress.app.PasswordResetService;
import com.gymprogress.app.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, properties = "cors.allowed.origins=http://localhost:5173")
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class PasswordResetSecurityTest {
    @Autowired MockMvc mvc;
    @MockitoBean AuthService auth;
    @MockitoBean PasswordResetService recovery;
    @MockitoBean UserRepository users;
    @MockitoBean JwtService jwt;

    @Test
    void anonymousUserCanRequestRecovery() throws Exception {
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@example.com\"}"))
                .andExpect(status().isAccepted());
        verify(recovery).requestReset("user@example.com", "pl");
    }

    @Test
    void anonymousUserCanSubmitResetToken() throws Exception {
        String token = "a".repeat(43);
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"newPassword\":\"new-password\"}"))
                .andExpect(status().isNoContent());
        verify(recovery).resetPassword(token, "new-password");
    }

    @Test
    void invalidSessionReturns401ForProfileInsteadOfCallingServiceWithNullUser() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer invalid-session"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(auth);
    }

    @Test
    void changingPasswordInSettingsRequiresAuthentication() throws Exception {
        mvc.perform(put("/api/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"old-password\",\"newPassword\":\"new-password\"}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(auth);
    }
}
