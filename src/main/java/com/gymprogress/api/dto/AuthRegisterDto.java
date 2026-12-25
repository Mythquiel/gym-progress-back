package com.gymprogress.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthRegisterDto {
    @NotBlank @Email
    private String email;
    @NotBlank @Size(min = 3, max = 100)
    private String username;
    @NotBlank @Size(min = 6)
    private String password;
    private String displayName;
    @NotBlank
    private String inviteCode;
}
