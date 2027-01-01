package com.gymprogress.api;

import com.gymprogress.api.dto.WorkoutExerciseOrderDto;
import com.gymprogress.api.dto.WorkoutExerciseOrderItemDto;
import com.gymprogress.app.WorkoutService;
import com.gymprogress.security.SecurityUtils;
import com.gymprogress.security.UserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WorkoutReorderControllerTest {
    WorkoutService service = mock(WorkoutService.class);
    MockMvc mvc;
    UUID userId = UUID.randomUUID();
    UUID workoutId = UUID.randomUUID();

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(new WorkoutController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        UserPrincipal principal = mock(UserPrincipal.class);
        when(principal.getUserId()).thenReturn(userId);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, List.of()));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void passesOrderedIdsAndCurrentUserToServiceAndReturnsNewIndexes() throws Exception {
        UUID x = UUID.randomUUID(), y = UUID.randomUUID();
        when(service.reorderExercises(eq(workoutId), any(), eq(userId)))
                .thenReturn(List.of(new WorkoutExerciseOrderItemDto(y, 0), new WorkoutExerciseOrderItemDto(x, 1)));

        mvc.perform(put("/api/workouts/" + workoutId + "/exercises/order").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"workoutExerciseIds\":[\"" + y + "\",\"" + x + "\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(y.toString()))
                .andExpect(jsonPath("$[0].orderIndex").value(0))
                .andExpect(jsonPath("$[1].orderIndex").value(1));

        ArgumentCaptor<WorkoutExerciseOrderDto> dto = ArgumentCaptor.forClass(WorkoutExerciseOrderDto.class);
        verify(service).reorderExercises(eq(workoutId), dto.capture(), eq(userId));
        assertEquals(List.of(y, x), dto.getValue().getWorkoutExerciseIds());
    }

    @Test
    void rejectsMissingNullElementAndMalformedIdsBeforeCallingService() throws Exception {
        String url = "/api/workouts/" + workoutId + "/exercises/order";
        for (String body : List.of("{}", "{\"workoutExerciseIds\":null}", "{\"workoutExerciseIds\":[null]}", "{\"workoutExerciseIds\":[\"nope\"]}")) {
            mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void mapsForeignWorkoutTo404AndMismatchedListTo400() throws Exception {
        String url = "/api/workouts/" + workoutId + "/exercises/order";
        String body = "{\"workoutExerciseIds\":[\"" + UUID.randomUUID() + "\"]}";
        when(service.reorderExercises(any(), any(), any())).thenThrow(new NoSuchElementException("Workout not found"));
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isNotFound());

        doThrow(new IllegalArgumentException("mismatch")).when(service).reorderExercises(any(), any(), any());
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }
}
