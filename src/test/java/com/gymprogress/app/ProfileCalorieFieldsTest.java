package com.gymprogress.app;

import com.gymprogress.api.dto.ProfileDto;
import com.gymprogress.api.dto.ProfileUpdateDto;
import com.gymprogress.api.mapper.ProfileMapper;
import com.gymprogress.domain.UserEntity;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProfileCalorieFieldsTest {
    UserRepository users = mock(UserRepository.class);
    ProfileMapper mapper = Mappers.getMapper(ProfileMapper.class);
    ProfileService service = new ProfileService(users, mapper);
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    UUID id = UUID.randomUUID();
    UserEntity user = UserEntity.builder().id(id).username("anna").email("anna@example.com").build();

    @BeforeEach
    void setup() {
        when(users.findById(id)).thenReturn(Optional.of(user));
        when(users.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void caloriesAreOffAndEmptyByDefault() {
        ProfileDto dto = service.getProfile(id);
        assertFalse(dto.getCaloriesEnabled());
        assertNull(dto.getBodyWeightKg());
        assertNull(dto.getHeightCm());
        assertNull(dto.getAgeYears());
        assertNull(dto.getSex());
    }

    @Test
    void savesAndReturnsBodyData() {
        ProfileUpdateDto in = new ProfileUpdateDto();
        in.setCaloriesEnabled(true);
        in.setBodyWeightKg(new BigDecimal("72.5"));
        in.setHeightCm(170);
        in.setAgeYears(31);
        in.setSex("female");

        ProfileDto out = service.updateProfile(id, in);

        assertTrue(out.getCaloriesEnabled());
        assertEquals(new BigDecimal("72.5"), out.getBodyWeightKg());
        assertEquals(170, out.getHeightCm());
        assertEquals(31, out.getAgeYears());
        assertEquals("female", out.getSex());
    }

    @Test
    void turningTheSwitchOffKeepsTheEnteredData() {
        user.setCaloriesEnabled(true);
        user.setBodyWeightKg(new BigDecimal("72.5"));
        ProfileUpdateDto in = new ProfileUpdateDto();
        in.setCaloriesEnabled(false);

        ProfileDto out = service.updateProfile(id, in);

        assertFalse(out.getCaloriesEnabled());
        assertEquals(new BigDecimal("72.5"), out.getBodyWeightKg());
    }

    @Test
    void sexNoneClearsIt() {
        user.setSex("male");
        ProfileUpdateDto in = new ProfileUpdateDto();
        in.setSex("none");
        assertNull(service.updateProfile(id, in).getSex());
    }

    @Test
    void unrelatedUpdatesLeaveBodyDataAlone() {
        user.setHeightCm(180);
        ProfileUpdateDto in = new ProfileUpdateDto();
        in.setDarkMode(false);
        assertEquals(180, service.updateProfile(id, in).getHeightCm());
    }

    @Test
    void rejectsImplausibleValues() {
        ProfileUpdateDto in = new ProfileUpdateDto();
        in.setBodyWeightKg(new BigDecimal("5"));
        in.setHeightCm(20);
        in.setAgeYears(300);
        in.setSex("other");
        assertEquals(4, validator.validate(in).size());
    }

    @Test
    void acceptsPlausibleValues() {
        ProfileUpdateDto in = new ProfileUpdateDto();
        in.setBodyWeightKg(new BigDecimal("72.5"));
        in.setHeightCm(170);
        in.setAgeYears(31);
        in.setSex("male");
        assertTrue(validator.validate(in).isEmpty());
    }
}
