package com.gymprogress.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExerciseCreateDto {
    @NotBlank
    private String name;
    @NotNull
    private String category;
    private String[] muscleGroups;
    private String[] equipment;
    private String imageUrl;
}
