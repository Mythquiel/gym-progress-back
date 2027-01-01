package com.gymprogress.api;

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
import com.gymprogress.app.WorkoutService;
import com.gymprogress.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @GetMapping
    public Page<WorkoutDto> list(@PageableDefault(size = 20) Pageable pageable) {
        return workoutService.listForUser(SecurityUtils.getCurrentUserId(), pageable);
    }

    @GetMapping("/{id}")
    public WorkoutDto get(@PathVariable UUID id) {
        return workoutService.get(id, SecurityUtils.getCurrentUserId());
    }

    @PostMapping
    public ResponseEntity<WorkoutDto> create(@Valid @RequestBody WorkoutCreateDto dto) {
        WorkoutDto created = workoutService.create(dto, SecurityUtils.getCurrentUserId());
        return ResponseEntity.created(URI.create("/api/workouts/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public WorkoutDto update(@PathVariable UUID id, @Valid @RequestBody WorkoutUpdateDto dto) {
        return workoutService.update(id, dto, SecurityUtils.getCurrentUserId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        workoutService.delete(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }

    // Workout exercises

    @PostMapping("/{workoutId}/exercises")
    public ResponseEntity<WorkoutExerciseDto> addExercise(
            @PathVariable UUID workoutId,
            @Valid @RequestBody WorkoutExerciseCreateDto dto) {
        WorkoutExerciseDto created = workoutService.addExerciseToWorkout(workoutId, dto, SecurityUtils.getCurrentUserId());
        return ResponseEntity.created(URI.create("/api/workouts/" + workoutId + "/exercises/" + created.getId())).body(created);
    }

    @PutMapping("/{workoutId}/exercises/order")
    public List<WorkoutExerciseOrderItemDto> reorderExercises(
            @PathVariable UUID workoutId,
            @Valid @RequestBody WorkoutExerciseOrderDto dto) {
        return workoutService.reorderExercises(workoutId, dto, SecurityUtils.getCurrentUserId());
    }

    @DeleteMapping("/{workoutId}/exercises/{id}")
    public ResponseEntity<Void> removeExercise(@PathVariable UUID workoutId, @PathVariable UUID id) {
        workoutService.removeExerciseFromWorkout(workoutId, id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }

    // Sets

    @PostMapping("/{workoutId}/exercises/{workoutExerciseId}/sets")
    public ResponseEntity<SetDto> addSet(
            @PathVariable UUID workoutId,
            @PathVariable UUID workoutExerciseId,
            @Valid @RequestBody SetCreateDto dto) {
        SetDto created = workoutService.addSet(workoutId, workoutExerciseId, dto, SecurityUtils.getCurrentUserId());
        return ResponseEntity.created(URI.create("/api/sets/" + created.getId())).body(created);
    }
}
