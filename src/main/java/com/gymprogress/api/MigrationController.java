package com.gymprogress.api;

import com.gymprogress.api.dto.MigrateDataDto;
import com.gymprogress.api.dto.MigrateResponseDto;
import com.gymprogress.app.MigrationService;
import com.gymprogress.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/migrate")
@RequiredArgsConstructor
public class MigrationController {

    private final MigrationService migrationService;

    @PostMapping
    public ResponseEntity<MigrateResponseDto> migrate(@RequestBody MigrateDataDto data) {
        return ResponseEntity.ok(migrationService.migrate(data, SecurityUtils.getCurrentUserId()));
    }
}
