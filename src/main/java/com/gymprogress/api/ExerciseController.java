package com.gymprogress.api;

import com.gymprogress.api.dto.ExerciseCreateDto;
import com.gymprogress.api.dto.ExerciseDto;
import com.gymprogress.app.ExerciseService;
import com.gymprogress.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    @GetMapping
    public List<ExerciseDto> list() {
        return exerciseService.listForUser(SecurityUtils.getCurrentUserId());
    }

    @PostMapping
    public ResponseEntity<ExerciseDto> create(@Valid @RequestBody ExerciseCreateDto dto) {
        ExerciseDto created = exerciseService.create(dto, SecurityUtils.getCurrentUserId());
        return ResponseEntity.created(URI.create("/api/exercises/" + created.getId())).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        exerciseService.delete(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
