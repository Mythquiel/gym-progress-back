package com.gymprogress.api.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkoutUpdateDto {
    private String name;
    private LocalDate date;
    private Integer duration;
    private Boolean completed;
    private String notes;
}
