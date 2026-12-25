package com.gymprogress.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Optional body of POST /api/auth/invite-codes. When {@code email} is set, the code is also e-mailed to that address.
 */
@Data
public class InviteCodeCreateDto {
    @Email @Size(max = 255)
    private String email;

    @Pattern(regexp = "pl|en")
    private String language = "pl";
}
