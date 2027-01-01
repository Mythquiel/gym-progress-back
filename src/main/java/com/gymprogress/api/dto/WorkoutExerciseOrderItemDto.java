package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutExerciseOrderItemDto {
    private UUID id;
    private Integer orderIndex;
}
