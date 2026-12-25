package com.gymprogress.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordResetMailerTest {
    JavaMailSender sender = mock(JavaMailSender.class);
    PasswordResetMailer mailer = new PasswordResetMailer(sender);

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(mailer, "frontendUrl", "https://gymmetry.example/");
        ReflectionTestUtils.setField(mailer, "from", "noreply@gymmetry.example");
        ReflectionTestUtils.setField(mailer, "enabled", true);
    }

    @Test
    void sendsPolishEmailToAccountAddressWithConfiguredOrigin() {
        mailer.validateConfiguration();
        mailer.send(new PasswordResetEmail("user@example.com", "a".repeat(43), "pl"));
        ArgumentCaptor<SimpleMailMessage> capture = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(capture.capture());
        SimpleMailMessage message = capture.getValue();
        assertThat(message.getTo()).containsExactly("user@example.com");
        assertThat(message.getFrom()).isEqualTo("noreply@gymmetry.example");
        assertThat(message.getSubject()).contains("zresetuj hasło");
        assertThat(message.getText()).contains("https://gymmetry.example/reset-password#token=" + "a".repeat(43))
                .contains("15 minut").doesNotContain("//reset-password");
    }

    @Test
    void supportsEnglishAndDoesNotPropagateSmtpFailures() {
        doThrow(new MailSendException("SMTP unavailable")).when(sender).send(any(SimpleMailMessage.class));
        assertThatCode(() -> mailer.send(new PasswordResetEmail("user@example.com", "token", "en")))
                .doesNotThrowAnyException();
        ArgumentCaptor<SimpleMailMessage> capture = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(capture.capture());
        assertThat(capture.getValue().getText()).contains("15 minutes");
    }

    @Test
    void rejectsOriginsContainingQueryStringsOrFragments() {
        ReflectionTestUtils.setField(mailer, "frontendUrl", "https://gymmetry.example/?next=evil");
        assertThatThrownBy(mailer::validateConfiguration).isInstanceOf(IllegalStateException.class);
        ReflectionTestUtils.setField(mailer, "frontendUrl", "https://gymmetry.example/#evil");
        assertThatThrownBy(mailer::validateConfiguration).isInstanceOf(IllegalStateException.class);
    }
}
