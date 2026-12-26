package com.gymprogress.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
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

// Partial PUT /api/profile (ProfileService.updateProfile): see SetEntity.
@Entity
@DynamicUpdate
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "password_reset_token_hash", length = 64, unique = true)
    private String passwordResetTokenHash;

    @Column(name = "password_reset_expires_at")
    private OffsetDateTime passwordResetExpiresAt;

    @Column(name = "password_reset_requested_at")
    private OffsetDateTime passwordResetRequestedAt;

    @Column(name = "session_version", nullable = false)
    @Builder.Default
    private Integer sessionVersion = 0;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(name = "weight_unit", length = 10)
    @Builder.Default
    private String weightUnit = "kg";

    @Column(name = "dark_mode")
    @Builder.Default
    private Boolean darkMode = true;

    @Column(name = "default_rest_time")
    @Builder.Default
    private Integer defaultRestTime = 90;

    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Builder.Default
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "is_admin")
    @Builder.Default
    private Boolean isAdmin = false;

    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.ARRAY)
    @Column(name = "hidden_body_parts", columnDefinition = "text[]")
    @Builder.Default
    private String[] hiddenBodyParts = {};

    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.ARRAY)
    @Column(name = "hidden_equipment", columnDefinition = "text[]")
    @Builder.Default
    private String[] hiddenEquipment = {};

    @Column(name = "calories_enabled", nullable = false)
    @Builder.Default
    private Boolean caloriesEnabled = false;

    @Column(name = "body_weight_kg", precision = 5, scale = 1)
    private BigDecimal bodyWeightKg;

    @Column(name = "height_cm")
    private Integer heightCm;

    @Column(name = "age_years")
    private Integer ageYears;

    /** "male", "female" or null when not given. */
    @Column(name = "sex", length = 10)
    private String sex;
}
