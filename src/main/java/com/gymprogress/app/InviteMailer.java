package com.gymprogress.app;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Sends registration invitations. Sending is synchronous (SMTP timeouts are 5 s) so the admin gets immediate
 * feedback in the UI, and a failure never loses the code: it is already saved and can be copied by hand.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InviteMailer {
    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;
    @Value("${app.mail.from}")
    private String from;

    /** @return true if the message was accepted by the SMTP server */
    public boolean send(String to, String code, String language) {
        String link = frontendUrl.replaceAll("/+$", "") + "/register?invite="
                + URLEncoder.encode(code, StandardCharsets.UTF_8);
        boolean english = "en".equals(language);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(english ? "Gymmetry — you're invited" : "Gymmetry — zaproszenie");
        message.setText(english
                ? "You've been invited to Gymmetry, a personal workout log.\n\n"
                  + "Your invite code: " + code + "\n\n"
                  + "Sign up here (the code is filled in for you):\n" + link
                  + "\n\nThe code can be used once."
                : "Zapraszamy do Gymmetry, osobistego dziennika treningów.\n\n"
                  + "Twój kod zaproszenia: " + code + "\n\n"
                  + "Zarejestruj się tutaj (kod wpisze się sam):\n" + link
                  + "\n\nKod można wykorzystać tylko raz.");
        try {
            mailSender.send(message);
            return true;
        } catch (MailException e) {
            // Do not log addresses, codes, message bodies or SMTP credentials.
            log.error("Invite email delivery failed ({})", e.getClass().getSimpleName());
            return false;
        }
    }
}
