package com.gymprogress.app;

import com.gymprogress.domain.ExerciseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExerciseRepository extends JpaRepository<ExerciseEntity, UUID> {

    @Query("SELECT e FROM ExerciseEntity e WHERE e.isDefault = true OR e.user.id = :userId ORDER BY e.name")
    List<ExerciseEntity> findAllForUser(UUID userId);

    Optional<ExerciseEntity> findByNameAndIsDefaultTrue(String name);

    List<ExerciseEntity> findByIsDefaultTrue();
}
