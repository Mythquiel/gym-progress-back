package com.gymprogress.app;

import com.gymprogress.domain.InviteCodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InviteCodeRepository extends JpaRepository<InviteCodeEntity, UUID> {
    Optional<InviteCodeEntity> findByCode(String code);
    List<InviteCodeEntity> findByCreatedByIdOrderByCreatedAtDesc(UUID createdById);
}
