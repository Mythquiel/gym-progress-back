package com.gymprogress.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SetCreateDto {
    private Integer reps;
    private BigDecimal weight;
    private Integer duration;
    private BigDecimal distance;
    private Boolean completed;
    private String notes;
}
