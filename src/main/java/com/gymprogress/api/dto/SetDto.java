package com.gymprogress.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SetDto {
    private UUID id;
    private Integer reps;
    private BigDecimal weight;
    private Integer duration;
    private BigDecimal distance;
    private Boolean completed;
    private String notes;
    private Integer orderIndex;
}
