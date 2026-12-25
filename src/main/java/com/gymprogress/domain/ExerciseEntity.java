package com.gymprogress.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "exercises")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ExerciseEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Type(ExerciseCategoryEnumType.class)
    @Column(name = "category", columnDefinition = "exercise_category")
    private ExerciseCategory category;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "muscle_groups", columnDefinition = "text[]")
    private String[] muscleGroups;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "equipment", columnDefinition = "text[]")
    private String[] equipment;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();

    // RepDB fields
    @Column(name = "repdb_id", length = 100, unique = true)
    private String repdbId;

    @Column(name = "name_en", length = 500)
    private String nameEn;

    @Column(columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "instructions", columnDefinition = "text[]")
    private String[] instructions;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tips", columnDefinition = "text[]")
    private String[] tips;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "secondary_muscles", columnDefinition = "text[]")
    private String[] secondaryMuscles;

    @Column(length = 20)
    private String difficulty;

    @Column(name = "body_part", length = 50)
    private String bodyPart;

    @Column(name = "image_url_peak", length = 500)
    private String imageUrlPeak;

    @Column(name = "description_pl", columnDefinition = "TEXT")
    private String descriptionPl;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "instructions_pl", columnDefinition = "text[]")
    private String[] instructionsPl;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tips_pl", columnDefinition = "text[]")
    private String[] tipsPl;
}
