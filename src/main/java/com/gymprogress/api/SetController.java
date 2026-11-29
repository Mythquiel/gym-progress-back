package com.gymprogress.api;

import com.gymprogress.api.dto.SetDto;
import com.gymprogress.api.dto.SetUpdateDto;
import com.gymprogress.app.WorkoutService;
import com.gymprogress.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/sets")
@RequiredArgsConstructor
public class SetController {

    private final WorkoutService workoutService;

    @PutMapping("/{id}")
    public SetDto update(@PathVariable UUID id, @Valid @RequestBody SetUpdateDto dto) {
        return workoutService.updateSet(id, dto, SecurityUtils.getCurrentUserId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        workoutService.deleteSet(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
