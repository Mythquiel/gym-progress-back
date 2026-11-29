package com.gymprogress.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkoutCreateDto {
    @NotBlank
    private String name;
    @NotNull
    private LocalDate date;
    private Integer duration;
    private Boolean completed;
    private String notes;
}
