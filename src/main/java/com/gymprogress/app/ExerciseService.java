package com.gymprogress.app;

import com.gymprogress.api.dto.ExerciseCreateDto;
import com.gymprogress.api.dto.ExerciseDto;
import com.gymprogress.api.mapper.ExerciseMapper;
import com.gymprogress.domain.ExerciseCategory;
import com.gymprogress.domain.ExerciseEntity;
import com.gymprogress.domain.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final ExerciseMapper exerciseMapper;

    public List<ExerciseDto> listForUser(UUID userId) {
        return exerciseRepository.findAllForUser(userId).stream()
                .map(exerciseMapper::toDto)
                .toList();
    }

    public ExerciseDto create(ExerciseCreateDto dto, UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        ExerciseEntity entity = ExerciseEntity.builder()
                .name(dto.getName())
                .category(ExerciseCategory.valueOf(dto.getCategory().toUpperCase()))
                .muscleGroups(dto.getMuscleGroups() != null ? dto.getMuscleGroups() : new String[0])
                .equipment(dto.getEquipment() != null ? dto.getEquipment() : new String[0])
                .imageUrl(dto.getImageUrl())
                .isDefault(false)
                .user(user)
                .createdAt(OffsetDateTime.now())
                .build();

        entity = exerciseRepository.save(entity);
        return exerciseMapper.toDto(entity);
    }

    public void delete(UUID exerciseId, UUID userId) {
        ExerciseEntity entity = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new NoSuchElementException("Exercise not found"));

        if (entity.getIsDefault()) {
            throw new IllegalArgumentException("Cannot delete default exercises");
        }
        if (entity.getUser() == null || !entity.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized to delete this exercise");
        }

        exerciseRepository.delete(entity);
    }
}
