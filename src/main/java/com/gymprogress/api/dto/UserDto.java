package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private UUID id;
    private String username;
    private String email;
    private String displayName;
    // Boxed on purpose: a primitive boolean would be serialized as "admin" instead of "isAdmin".
    private Boolean isAdmin;
}
