package com.gymprogress.app;

import com.gymprogress.api.dto.SetCreateDto;
import com.gymprogress.api.dto.SetDto;
import com.gymprogress.api.dto.SetUpdateDto;
import com.gymprogress.api.dto.WorkoutCreateDto;
import com.gymprogress.api.dto.WorkoutDto;
import com.gymprogress.api.dto.WorkoutExerciseCreateDto;
import com.gymprogress.api.dto.WorkoutExerciseDto;
import com.gymprogress.api.dto.WorkoutExerciseOrderDto;
import com.gymprogress.api.dto.WorkoutExerciseOrderItemDto;
import com.gymprogress.api.dto.WorkoutUpdateDto;
import com.gymprogress.api.mapper.SetMapper;
import com.gymprogress.api.mapper.WorkoutExerciseMapper;
import com.gymprogress.api.mapper.WorkoutMapper;
import com.gymprogress.domain.ExerciseEntity;
import com.gymprogress.domain.SetEntity;
import com.gymprogress.domain.UserEntity;
import com.gymprogress.domain.WorkoutEntity;
import com.gymprogress.domain.WorkoutExerciseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.NoSuchElementException;
import java.util.UUID;

// open-in-view is disabled, so every public method must run in a transaction:
// the mappers and ownership checks walk lazy associations (set -> exercise -> workout -> user).
@Service
@Transactional
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final ExerciseRepository exerciseRepository;
    private final SetRepository setRepository;
    private final UserRepository userRepository;
    private final WorkoutMapper workoutMapper;
    private final WorkoutExerciseMapper workoutExerciseMapper;
    private final SetMapper setMapper;

    @Transactional(readOnly = true)
    public Page<WorkoutDto> listForUser(UUID userId, Pageable pageable) {
        return workoutRepository.findByUserIdOrderByDateDesc(userId, pageable)
                .map(workoutMapper::toDto);
    }

    @Transactional(readOnly = true)
    public WorkoutDto get(UUID workoutId, UUID userId) {
        WorkoutEntity workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));
        return workoutMapper.toDto(workout);
    }

    public WorkoutDto create(WorkoutCreateDto dto, UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        WorkoutEntity entity = WorkoutEntity.builder()
                .user(user)
                .name(dto.getName())
                .date(dto.getDate())
                .duration(dto.getDuration())
                .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                .notes(dto.getNotes())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        entity = workoutRepository.save(entity);
        return workoutMapper.toDto(entity);
    }

    public WorkoutDto update(UUID workoutId, WorkoutUpdateDto dto, UUID userId) {
        WorkoutEntity entity = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));

        if (dto.getName() != null) entity.setName(dto.getName());
        if (dto.getDate() != null) entity.setDate(dto.getDate());
        if (dto.getDuration() != null) entity.setDuration(dto.getDuration());
        if (dto.getCompleted() != null) entity.setCompleted(dto.getCompleted());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
        entity.setUpdatedAt(OffsetDateTime.now());

        entity = workoutRepository.save(entity);
        return workoutMapper.toDto(entity);
    }

    public void delete(UUID workoutId, UUID userId) {
        WorkoutEntity entity = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));
        workoutRepository.delete(entity);
    }

    // Workout Exercise operations

    @Transactional
    public WorkoutExerciseDto addExerciseToWorkout(UUID workoutId, WorkoutExerciseCreateDto dto, UUID userId) {
        WorkoutEntity workout = workoutRepository.findByIdAndUserIdForUpdate(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));

        ExerciseEntity exercise = exerciseRepository.findById(dto.getExerciseId())
                .orElseThrow(() -> new NoSuchElementException("Exercise not found"));

        int nextOrder = workout.getExercises().stream()
                .mapToInt(e -> e.getOrderIndex() == null ? 0 : e.getOrderIndex())
                .max().orElse(-1) + 1;

        WorkoutExerciseEntity we = WorkoutExerciseEntity.builder()
                .workout(workout)
                .exercise(exercise)
                .orderIndex(nextOrder)
                .notes(dto.getNotes())
                .createdAt(OffsetDateTime.now())
                .build();

        we = workoutExerciseRepository.save(we);
        workout.setUpdatedAt(OffsetDateTime.now());
        workoutRepository.save(workout);

        return workoutExerciseMapper.toDto(we);
    }

    @Transactional
    public void removeExerciseFromWorkout(UUID workoutId, UUID workoutExerciseId, UUID userId) {
        WorkoutEntity workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));

        WorkoutExerciseEntity we = workoutExerciseRepository.findById(workoutExerciseId)
                .orElseThrow(() -> new NoSuchElementException("Workout exercise not found"));

        if (!we.getWorkout().getId().equals(workout.getId())) {
            throw new IllegalArgumentException("Exercise does not belong to this workout");
        }

        workoutExerciseRepository.delete(we);
        workout.setUpdatedAt(OffsetDateTime.now());
        workoutRepository.save(workout);
    }

    /**
     * Rewrites order_index of every exercise of the workout to match {@code dto.workoutExerciseIds}
     * (0..n-1) in one transaction. The list must be exactly the workout's exercises, otherwise nothing changes.
     * Idempotent: repeating the same request yields the same state.
     */
    public List<WorkoutExerciseOrderItemDto> reorderExercises(UUID workoutId, WorkoutExerciseOrderDto dto, UUID userId) {
        // Not found / someone else's workout look the same (404), like every other workout endpoint.
        WorkoutEntity workout = workoutRepository.findByIdAndUserIdForUpdate(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));

        List<UUID> requested = dto.getWorkoutExerciseIds();
        Map<UUID, WorkoutExerciseEntity> byId = workout.getExercises().stream()
                .collect(Collectors.toMap(WorkoutExerciseEntity::getId, Function.identity()));

        Set<UUID> distinct = new HashSet<>(requested);
        if (distinct.size() != requested.size()) {
            throw new IllegalArgumentException("workoutExerciseIds must not contain duplicates");
        }
        if (!distinct.equals(byId.keySet())) {
            throw new IllegalArgumentException("workoutExerciseIds must list exactly the exercises of this workout");
        }

        for (int i = 0; i < requested.size(); i++) {
            WorkoutExerciseEntity we = byId.get(requested.get(i));
            if (we.getOrderIndex() == null || we.getOrderIndex() != i) {
                we.setOrderIndex(i);
            }
        }
        workout.setUpdatedAt(OffsetDateTime.now());
        workoutRepository.save(workout);

        return requested.stream()
                .map(id -> new WorkoutExerciseOrderItemDto(id, byId.get(id).getOrderIndex()))
                .toList();
    }

    // Set operations

    @Transactional
    public SetDto addSet(UUID workoutId, UUID workoutExerciseId, SetCreateDto dto, UUID userId) {
        WorkoutEntity workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new NoSuchElementException("Workout not found"));

        WorkoutExerciseEntity we = workoutExerciseRepository.findById(workoutExerciseId)
                .orElseThrow(() -> new NoSuchElementException("Workout exercise not found"));

        if (!we.getWorkout().getId().equals(workout.getId())) {
            throw new IllegalArgumentException("Exercise does not belong to this workout");
        }

        int nextOrder = we.getSets().stream()
                .mapToInt(s -> s.getOrderIndex() == null ? 0 : s.getOrderIndex())
                .max().orElse(-1) + 1;

        SetEntity set = SetEntity.builder()
                .workoutExercise(we)
                .reps(dto.getReps())
                .weight(dto.getWeight())
                .duration(dto.getDuration())
                .distance(dto.getDistance())
                .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                .notes(dto.getNotes())
                .orderIndex(nextOrder)
                .createdAt(OffsetDateTime.now())
                .build();

        set = setRepository.save(set);
        workout.setUpdatedAt(OffsetDateTime.now());
        workoutRepository.save(workout);

        return setMapper.toDto(set);
    }

    public SetDto updateSet(UUID setId, SetUpdateDto dto, UUID userId) {
        SetEntity set = setRepository.findById(setId)
                .orElseThrow(() -> new NoSuchElementException("Set not found"));

        UUID workoutUserId = set.getWorkoutExercise().getWorkout().getUser().getId();
        if (!workoutUserId.equals(userId)) {
            throw new IllegalArgumentException("Not authorized");
        }

        if (dto.getReps() != null) set.setReps(dto.getReps());
        if (dto.getWeight() != null) set.setWeight(dto.getWeight());
        if (dto.getDuration() != null) set.setDuration(dto.getDuration());
        if (dto.getDistance() != null) set.setDistance(dto.getDistance());
        if (dto.getCompleted() != null) set.setCompleted(dto.getCompleted());
        if (dto.getNotes() != null) set.setNotes(dto.getNotes());

        set = setRepository.save(set);
        return setMapper.toDto(set);
    }

    public void deleteSet(UUID setId, UUID userId) {
        SetEntity set = setRepository.findById(setId)
                .orElseThrow(() -> new NoSuchElementException("Set not found"));

        UUID workoutUserId = set.getWorkoutExercise().getWorkout().getUser().getId();
        if (!workoutUserId.equals(userId)) {
            throw new IllegalArgumentException("Not authorized");
        }

        setRepository.delete(set);
    }
}
