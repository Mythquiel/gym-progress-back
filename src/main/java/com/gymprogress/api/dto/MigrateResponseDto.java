package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class MigrateResponseDto {
    private int workouts;
    private int sets;
    private int customExercises;
}
