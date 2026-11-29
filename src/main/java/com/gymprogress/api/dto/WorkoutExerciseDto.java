package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutExerciseDto {
    private UUID id;
    private ExerciseDto exercise;
    private Integer orderIndex;
    private String notes;
    private List<SetDto> sets;
}
