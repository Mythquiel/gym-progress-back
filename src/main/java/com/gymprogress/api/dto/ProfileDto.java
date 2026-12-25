package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileDto {
    private UUID id;
    private String username;
    private String email;
    private String displayName;
    private String weightUnit;
    private Boolean darkMode;
    private Integer defaultRestTime;
    private String[] hiddenBodyParts;
    private String[] hiddenEquipment;
    private Boolean caloriesEnabled;
    private BigDecimal bodyWeightKg;
    private Integer heightCm;
    private Integer ageYears;
    private String sex;
}
