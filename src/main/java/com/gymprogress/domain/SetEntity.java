package com.gymprogress.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.DynamicUpdate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

// Partial PUT /api/sets/{id}: write only the changed columns, otherwise two concurrent updates of different fields overwrite each other with stale values.
@Entity
@DynamicUpdate
@Table(name = "sets")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SetEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_exercise_id", nullable = false)
    private WorkoutExerciseEntity workoutExercise;

    private Integer reps;

    @Column(precision = 10, scale = 2)
    private BigDecimal weight;

    private Integer duration;

    @Column(precision = 10, scale = 2)
    private BigDecimal distance;

    @Builder.Default
    private Boolean completed = false;

    private String notes;

    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
