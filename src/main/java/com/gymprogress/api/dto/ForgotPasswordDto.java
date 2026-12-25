package com.gymprogress.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ForgotPasswordDto {
    @NotBlank @Email @Size(max = 255)
    private String email;

    @NotBlank @Pattern(regexp = "pl|en")
    private String language = "pl";
}
