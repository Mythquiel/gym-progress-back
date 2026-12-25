package com.gymprogress.app;

// Deliberately avoid a record-generated toString exposing the reset token.
public final class PasswordResetEmail {
    private final String email;
    private final String token;
    private final String language;

    public PasswordResetEmail(String email, String token, String language) {
        this.email = email;
        this.token = token;
        this.language = language;
    }

    public String email() { return email; }
    public String token() { return token; }
    public String language() { return language; }
}
