package com.gymprogress.app;

import com.gymprogress.domain.WorkoutEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<WorkoutEntity, UUID> {
    Page<WorkoutEntity> findByUserIdOrderByDateDesc(UUID userId, Pageable pageable);
    Optional<WorkoutEntity> findByIdAndUserId(UUID id, UUID userId);
}
