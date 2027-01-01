package com.gymprogress.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.UUID;

/** Desired order of ALL workout exercises of one workout, first element = first on screen. */
@Data
public class WorkoutExerciseOrderDto {
    @NotNull
    @Size(max = 200)
    private List<@NotNull UUID> workoutExerciseIds;
}
