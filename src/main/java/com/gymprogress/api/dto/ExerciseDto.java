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
public class ExerciseDto {
    private UUID id;
    private String name;
    private String category;
    private String[] muscleGroups;
    private String[] equipment;
    private String imageUrl;
    private Boolean isDefault;

    // RepDB fields
    private String nameEn;
    private String description;
    private String[] instructions;
    private String[] tips;
    private String[] secondaryMuscles;
    private String difficulty;
    private String bodyPart;
    private String imageUrlPeak;
    private String descriptionPl;
    private String[] instructionsPl;
    private String[] tipsPl;
}
