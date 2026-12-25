package com.gymprogress.app;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.net.URI;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordResetMailer {
    private final JavaMailSender mailSender;

    @Value("${app.password-reset.enabled:false}")
    private boolean enabled;
    @Value("${app.frontend-url}")
    private String frontendUrl;
    @Value("${app.mail.from}")
    private String from;

    @PostConstruct
    void validateConfiguration() {
        if (!enabled) return;
        URI uri = URI.create(frontendUrl);
        if (!("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null || from.isBlank()) {
            throw new IllegalStateException("Configure FRONTEND_URL and MAIL_FROM before enabling password recovery");
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(PasswordResetEmail event) {
        String link = frontendUrl.replaceAll("/+$", "") + "/reset-password#token=" + event.token();
        boolean english = "en".equals(event.language());
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(event.email());
        message.setSubject(english ? "Gymmetry — reset your password" : "Gymmetry — zresetuj hasło");
        message.setText(english
                ? "Set a new password for your Gymmetry account:\n\n" + link
                  + "\n\nThis link is valid for 15 minutes and can only be used once."
                  + "\nIf you did not request a password reset, you can ignore this email."
                : "Ustaw nowe hasło do swojego konta Gymmetry:\n\n" + link
                  + "\n\nLink jest ważny przez 15 minut i można go użyć tylko raz."
                  + "\nJeśli nie proszono o zmianę hasła, możesz zignorować tę wiadomość.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            // Do not log addresses, tokens, message bodies or SMTP credentials.
            log.error("Password reset email delivery failed ({})", e.getClass().getSimpleName());
        }
    }
}
