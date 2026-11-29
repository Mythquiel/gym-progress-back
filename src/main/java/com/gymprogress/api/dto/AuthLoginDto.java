package com.gymprogress.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthLoginDto {
    @NotBlank
    private String email;
    @NotBlank
    private String password;
}
