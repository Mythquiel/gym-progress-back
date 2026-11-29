package com.gymprogress.app;

import com.gymprogress.domain.SetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SetRepository extends JpaRepository<SetEntity, UUID> {
}
