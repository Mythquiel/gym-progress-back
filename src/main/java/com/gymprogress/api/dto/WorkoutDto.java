package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutDto {
    private UUID id;
    private String name;
    private LocalDate date;
    private Integer duration;
    private Boolean completed;
    private String notes;
    private List<WorkoutExerciseDto> exercises;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
