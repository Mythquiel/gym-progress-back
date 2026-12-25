package com.gymprogress.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordDto {
    @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}")
    private String token;

    @NotBlank @Size(min = 6, max = 72)
    private String newPassword;
}
