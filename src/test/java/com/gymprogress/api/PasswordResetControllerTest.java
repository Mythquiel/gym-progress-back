package com.gymprogress.api;

import com.gymprogress.app.AuthService;
import com.gymprogress.app.InvalidResetTokenException;
import com.gymprogress.app.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PasswordResetControllerTest {
    PasswordResetService recovery = mock(PasswordResetService.class);
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(new AuthController(mock(AuthService.class), recovery))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void acceptsEmailWithoutReturningAccountDetails() throws Exception {
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@example.com\"}"))
                .andExpect(status().isAccepted()).andExpect(content().string(""));
        verify(recovery).requestReset("user@example.com", "pl");
    }

    @Test
    void validatesEmailAndLanguageBeforeCallingService() throws Exception {
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"language\":\"de\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recovery);
    }

    @Test
    void returnsStableErrorCodeForExpiredOrUsedLink() throws Exception {
        String token = "a".repeat(43);
        doThrow(new InvalidResetTokenException()).when(recovery).resetPassword(token, "new-password");
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"newPassword\":\"new-password\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_RESET_TOKEN"));
    }

    @Test
    void resetsWithoutIssuingSessionTokens() throws Exception {
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + "a".repeat(43) + "\",\"newPassword\":\"new-password\"}"))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(recovery).resetPassword("a".repeat(43), "new-password");
    }

    @Test
    void rejectsMalformedTokenAndShortPassword() throws Exception {
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"bad\",\"newPassword\":\"123\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recovery);
    }
}
