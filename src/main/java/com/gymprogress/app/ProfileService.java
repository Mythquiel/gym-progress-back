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
        if (dto.getHiddenBodyParts() != null) user.setHiddenBodyParts(dto.getHiddenBodyParts());
        if (dto.getHiddenEquipment() != null) user.setHiddenEquipment(dto.getHiddenEquipment());
        if (dto.getCaloriesEnabled() != null) user.setCaloriesEnabled(dto.getCaloriesEnabled());
        if (dto.getBodyWeightKg() != null) user.setBodyWeightKg(dto.getBodyWeightKg());
        if (dto.getHeightCm() != null) user.setHeightCm(dto.getHeightCm());
        if (dto.getAgeYears() != null) user.setAgeYears(dto.getAgeYears());
        if (dto.getSex() != null) user.setSex("none".equals(dto.getSex()) ? null : dto.getSex());
        user.setUpdatedAt(OffsetDateTime.now());

        user = userRepository.save(user);
        return profileMapper.toDto(user);
    }
}
