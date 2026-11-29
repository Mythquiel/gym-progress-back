package com.gymprogress.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class WorkoutExerciseCreateDto {
    @NotNull
    private UUID exerciseId;
    private String notes;
}
