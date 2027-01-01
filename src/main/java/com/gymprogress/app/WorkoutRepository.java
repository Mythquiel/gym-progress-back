package com.gymprogress.app;

import com.gymprogress.domain.WorkoutEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<WorkoutEntity, UUID> {
    Page<WorkoutEntity> findByUserIdOrderByDateDesc(UUID userId, Pageable pageable);
    Optional<WorkoutEntity> findByIdAndUserId(UUID id, UUID userId);

    // Row lock so two concurrent reorders of the same workout are applied one after the other.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from WorkoutEntity w where w.id = :id and w.user.id = :userId")
    Optional<WorkoutEntity> findByIdAndUserIdForUpdate(@Param("id") UUID id, @Param("userId") UUID userId);
}
