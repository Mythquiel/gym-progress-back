package com.gymprogress.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class MigrateDataDto {

    private List<MigrateWorkoutDto> workouts;
    private List<MigrateExerciseDto> exercises;
    private MigrateSettingsDto settings;

    @Data
    public static class MigrateWorkoutDto {
        private String name;
        private String date;
        private Integer duration;
        private Boolean completed;
        private String notes;
        private List<MigrateWorkoutExerciseDto> exercises;
    }

    @Data
    public static class MigrateWorkoutExerciseDto {
        private String exerciseName;
        private Integer order;
        private String notes;
        private List<MigrateSetDto> sets;
    }

    @Data
    public static class MigrateSetDto {
        private Integer reps;
        private Double weight;
        private Integer duration;
        private Double distance;
        private Boolean completed;
        private String notes;
    }

    @Data
    public static class MigrateExerciseDto {
        private String name;
        private String category;
        private String[] muscleGroups;
        private String[] equipment;
        private String imageUrl;
    }

    @Data
    public static class MigrateSettingsDto {
        private String weightUnit;
        private Boolean darkMode;
        private Integer defaultRestTime;
    }
}
