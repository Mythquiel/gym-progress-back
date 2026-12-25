package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InviteCodeDto {
    private UUID id;
    private String code;
    private boolean used;
    private String usedByUsername;
    private String usedByEmail;
    private OffsetDateTime createdAt;
    private OffsetDateTime usedAt;
    /** Only set when an e-mail was requested: true if the SMTP server accepted it, false if sending failed. */
    private Boolean emailSent;
}
