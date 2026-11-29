package com.gymprogress.app;

import com.gymprogress.api.dto.MigrateDataDto;
import com.gymprogress.api.dto.MigrateResponseDto;
import com.gymprogress.domain.ExerciseCategory;
import com.gymprogress.domain.ExerciseEntity;
import com.gymprogress.domain.SetEntity;
import com.gymprogress.domain.UserEntity;
import com.gymprogress.domain.WorkoutEntity;
import com.gymprogress.domain.WorkoutExerciseEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MigrationService {

    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final SetRepository setRepository;

    @Transactional
    public MigrateResponseDto migrate(MigrateDataDto data, UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        int workoutCount = 0;
        int setCount = 0;
        int customExerciseCount = 0;

        // Build exercise name → entity map from default exercises
        Map<String, ExerciseEntity> exerciseByName = new HashMap<>();
        for (ExerciseEntity e : exerciseRepository.findByIsDefaultTrue()) {
            exerciseByName.put(e.getName(), e);
        }

        // Import custom exercises first
        if (data.getExercises() != null) {
            for (MigrateDataDto.MigrateExerciseDto exDto : data.getExercises()) {
                if (!exerciseByName.containsKey(exDto.getName())) {
                    ExerciseEntity custom = ExerciseEntity.builder()
                            .name(exDto.getName())
                            .category(parseCategory(exDto.getCategory()))
                            .muscleGroups(exDto.getMuscleGroups() != null ? exDto.getMuscleGroups() : new String[0])
                            .equipment(exDto.getEquipment() != null ? exDto.getEquipment() : new String[0])
                            .imageUrl(exDto.getImageUrl())
                            .isDefault(false)
                            .user(user)
                            .createdAt(OffsetDateTime.now())
                            .build();
                    custom = exerciseRepository.save(custom);
                    exerciseByName.put(custom.getName(), custom);
                    customExerciseCount++;
                }
            }
        }

        // Import workouts
        if (data.getWorkouts() != null) {
            for (MigrateDataDto.MigrateWorkoutDto wDto : data.getWorkouts()) {
                WorkoutEntity workout = WorkoutEntity.builder()
                        .user(user)
                        .name(wDto.getName())
                        .date(LocalDate.parse(wDto.getDate().substring(0, 10)))
                        .duration(wDto.getDuration())
                        .completed(wDto.getCompleted() != null ? wDto.getCompleted() : false)
                        .notes(wDto.getNotes())
                        .createdAt(OffsetDateTime.now())
                        .updatedAt(OffsetDateTime.now())
                        .build();
                workout = workoutRepository.save(workout);
                workoutCount++;

                if (wDto.getExercises() != null) {
                    for (MigrateDataDto.MigrateWorkoutExerciseDto weDto : wDto.getExercises()) {
                        ExerciseEntity exercise = exerciseByName.get(weDto.getExerciseName());
                        if (exercise == null) {
                            log.warn("Exercise not found during migration: {}", weDto.getExerciseName());
                            continue;
                        }

                        WorkoutExerciseEntity we = WorkoutExerciseEntity.builder()
                                .workout(workout)
                                .exercise(exercise)
                                .orderIndex(weDto.getOrder() != null ? weDto.getOrder() : 0)
                                .notes(weDto.getNotes())
                                .createdAt(OffsetDateTime.now())
                                .build();
                        we = workoutExerciseRepository.save(we);

                        if (weDto.getSets() != null) {
                            int orderIdx = 0;
                            for (MigrateDataDto.MigrateSetDto sDto : weDto.getSets()) {
                                SetEntity set = SetEntity.builder()
                                        .workoutExercise(we)
                                        .reps(sDto.getReps())
                                        .weight(sDto.getWeight() != null ? BigDecimal.valueOf(sDto.getWeight()) : null)
                                        .duration(sDto.getDuration())
                                        .distance(sDto.getDistance() != null ? BigDecimal.valueOf(sDto.getDistance()) : null)
                                        .completed(sDto.getCompleted() != null ? sDto.getCompleted() : false)
                                        .notes(sDto.getNotes())
                                        .orderIndex(orderIdx++)
                                        .createdAt(OffsetDateTime.now())
                                        .build();
                                setRepository.save(set);
                                setCount++;
                            }
                        }
                    }
                }
            }
        }

        // Update user settings
        if (data.getSettings() != null) {
            MigrateDataDto.MigrateSettingsDto s = data.getSettings();
            if (s.getWeightUnit() != null) user.setWeightUnit(s.getWeightUnit());
            if (s.getDarkMode() != null) user.setDarkMode(s.getDarkMode());
            if (s.getDefaultRestTime() != null) user.setDefaultRestTime(s.getDefaultRestTime());
            userRepository.save(user);
        }

        log.info("Migration completed for user {}: {} workouts, {} sets, {} custom exercises",
                userId, workoutCount, setCount, customExerciseCount);

        return MigrateResponseDto.builder()
                .workouts(workoutCount)
                .sets(setCount)
                .customExercises(customExerciseCount)
                .build();
    }

    private ExerciseCategory parseCategory(String category) {
        if (category == null) return ExerciseCategory.CUSTOM;
        try {
            return ExerciseCategory.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ExerciseCategory.CUSTOM;
        }
    }
}
