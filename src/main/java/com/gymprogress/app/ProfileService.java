package com.gymprogress.app;

import com.gymprogress.api.dto.ProfileDto;
import com.gymprogress.api.dto.ProfileUpdateDto;
import com.gymprogress.api.mapper.ProfileMapper;
import com.gymprogress.domain.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    public ProfileDto getProfile(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return profileMapper.toDto(user);
    }

    public ProfileDto updateProfile(UUID userId, ProfileUpdateDto dto) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (dto.getDisplayName() != null) user.setDisplayName(dto.getDisplayName());
        if (dto.getWeightUnit() != null) user.setWeightUnit(dto.getWeightUnit());
        if (dto.getDarkMode() != null) user.setDarkMode(dto.getDarkMode());
        if (dto.getDefaultRestTime() != null) user.setDefaultRestTime(dto.getDefaultRestTime());
        user.setUpdatedAt(OffsetDateTime.now());

        user = userRepository.save(user);
        return profileMapper.toDto(user);
    }
}
