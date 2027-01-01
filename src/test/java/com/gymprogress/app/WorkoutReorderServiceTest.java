package com.gymprogress.app;

import com.gymprogress.api.dto.WorkoutExerciseOrderDto;
import com.gymprogress.api.dto.WorkoutExerciseOrderItemDto;
import com.gymprogress.api.mapper.SetMapper;
import com.gymprogress.api.mapper.WorkoutExerciseMapper;
import com.gymprogress.api.mapper.WorkoutMapper;
import com.gymprogress.domain.WorkoutEntity;
import com.gymprogress.domain.WorkoutExerciseEntity;
import jakarta.persistence.OrderBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkoutReorderServiceTest {
    WorkoutRepository workouts = mock(WorkoutRepository.class);
    WorkoutService service = new WorkoutService(workouts, mock(WorkoutExerciseRepository.class),
            mock(ExerciseRepository.class), mock(SetRepository.class), mock(UserRepository.class),
            mock(WorkoutMapper.class), mock(WorkoutExerciseMapper.class), mock(SetMapper.class));

    UUID userId = UUID.randomUUID();
    WorkoutEntity workout;
    WorkoutExerciseEntity a, b, c;

    @BeforeEach
    void setup() {
        workout = WorkoutEntity.builder().id(UUID.randomUUID()).name("Push").build();
        a = we(0);
        b = we(1);
        c = we(2);
        workout.getExercises().addAll(List.of(a, b, c));
        when(workouts.findByIdAndUserIdForUpdate(workout.getId(), userId)).thenReturn(Optional.of(workout));
    }

    WorkoutExerciseEntity we(int order) {
        return WorkoutExerciseEntity.builder().id(UUID.randomUUID()).workout(workout).orderIndex(order).build();
    }

    WorkoutExerciseOrderDto order(UUID... ids) {
        WorkoutExerciseOrderDto dto = new WorkoutExerciseOrderDto();
        dto.setWorkoutExerciseIds(new ArrayList<>(List.of(ids)));
        return dto;
    }

    @Test
    void rewritesOrderIndexesToTheRequestedSequence() {
        List<WorkoutExerciseOrderItemDto> result = service.reorderExercises(workout.getId(), order(c.getId(), a.getId(), b.getId()), userId);

        assertEquals(0, c.getOrderIndex());
        assertEquals(1, a.getOrderIndex());
        assertEquals(2, b.getOrderIndex());
        assertEquals(List.of(c.getId(), a.getId(), b.getId()), result.stream().map(WorkoutExerciseOrderItemDto::getId).toList());
        assertEquals(List.of(0, 1, 2), result.stream().map(WorkoutExerciseOrderItemDto::getOrderIndex).toList());
        verify(workouts).save(workout);
    }

    @Test
    void closesGapsAndTiesLeftByDeletesAndLegacyData() {
        a.setOrderIndex(0);
        b.setOrderIndex(0);
        c.setOrderIndex(7);

        service.reorderExercises(workout.getId(), order(b.getId(), c.getId(), a.getId()), userId);

        assertEquals(0, b.getOrderIndex());
        assertEquals(1, c.getOrderIndex());
        assertEquals(2, a.getOrderIndex());
    }

    @Test
    void sameOrderIsIdempotent() {
        service.reorderExercises(workout.getId(), order(a.getId(), b.getId(), c.getId()), userId);
        service.reorderExercises(workout.getId(), order(a.getId(), b.getId(), c.getId()), userId);

        assertEquals(List.of(0, 1, 2), List.of(a.getOrderIndex(), b.getOrderIndex(), c.getOrderIndex()));
    }

    @Test
    void otherUsersWorkoutIsNotFoundAndNothingIsTouched() {
        UUID intruder = UUID.randomUUID();
        when(workouts.findByIdAndUserIdForUpdate(workout.getId(), intruder)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.reorderExercises(workout.getId(), order(c.getId(), b.getId(), a.getId()), intruder));

        assertEquals(0, a.getOrderIndex());
        verify(workouts, never()).save(any());
    }

    @Test
    void rejectsPartialExtraForeignAndDuplicatedLists() {
        UUID foreign = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> service.reorderExercises(workout.getId(), order(a.getId(), b.getId()), userId));
        assertThrows(IllegalArgumentException.class, () -> service.reorderExercises(workout.getId(), order(a.getId(), b.getId(), c.getId(), foreign), userId));
        assertThrows(IllegalArgumentException.class, () -> service.reorderExercises(workout.getId(), order(a.getId(), b.getId(), foreign), userId));
        assertThrows(IllegalArgumentException.class, () -> service.reorderExercises(workout.getId(), order(a.getId(), a.getId(), b.getId()), userId));

        assertEquals(List.of(0, 1, 2), List.of(a.getOrderIndex(), b.getOrderIndex(), c.getOrderIndex()));
        verify(workouts, never()).save(any());
    }

    @Test
    void workoutExercisesAreReadSortedWithDeterministicTieBreak() throws Exception {
        OrderBy orderBy = WorkoutEntity.class.getDeclaredField("exercises").getAnnotation(OrderBy.class);
        assertTrue(orderBy.value().startsWith("orderIndex ASC"));
        assertTrue(orderBy.value().contains("id ASC"));
    }
}
