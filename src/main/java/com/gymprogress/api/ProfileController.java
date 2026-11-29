package com.gymprogress.api;

import com.gymprogress.api.dto.ProfileDto;
import com.gymprogress.api.dto.ProfileUpdateDto;
import com.gymprogress.app.ProfileService;
import com.gymprogress.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileDto get() {
        return profileService.getProfile(SecurityUtils.getCurrentUserId());
    }

    @PutMapping
    public ProfileDto update(@Valid @RequestBody ProfileUpdateDto dto) {
        return profileService.updateProfile(SecurityUtils.getCurrentUserId(), dto);
    }
}
