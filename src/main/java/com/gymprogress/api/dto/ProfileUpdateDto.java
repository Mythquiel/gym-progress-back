package com.gymprogress.api.dto;

import lombok.Data;

@Data
public class ProfileUpdateDto {
    private String displayName;
    private String weightUnit;
    private Boolean darkMode;
    private Integer defaultRestTime;
    private String[] hiddenBodyParts;
    private String[] hiddenEquipment;
}
