package com.gymprogress.app;

import com.gymprogress.domain.InviteCodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InviteCodeRepository extends JpaRepository<InviteCodeEntity, UUID> {
    Optional<InviteCodeEntity> findByCode(String code);

    /** All codes, newest first, with the redeeming user loaded (open-in-view is off, so no lazy loading later). */
    @Query("select i from InviteCodeEntity i left join fetch i.usedBy order by i.createdAt desc")
    List<InviteCodeEntity> findAllWithUsedBy();
}
