package com.gymprogress.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProfileUpdateDto {
    private String displayName;
    private String weightUnit;
    private Boolean darkMode;
    private Integer defaultRestTime;
    private String[] hiddenBodyParts;
    private String[] hiddenEquipment;

    // Calorie estimate. A null field means "leave unchanged".
    private Boolean caloriesEnabled;

    @DecimalMin(value = "20.0", message = "must be at least 20 kg")
    @DecimalMax(value = "400.0", message = "must be at most 400 kg")
    private BigDecimal bodyWeightKg;

    @Min(value = 100, message = "must be at least 100 cm")
    @Max(value = 250, message = "must be at most 250 cm")
    private Integer heightCm;

    @Min(value = 10, message = "must be at least 10")
    @Max(value = 100, message = "must be at most 100")
    private Integer ageYears;

    /** "male", "female", or "none" to clear it. */
    @Pattern(regexp = "male|female|none", message = "must be male, female or none")
    private String sex;
}
