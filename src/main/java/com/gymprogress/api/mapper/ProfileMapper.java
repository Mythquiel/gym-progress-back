package com.gymprogress.api.mapper;

import com.gymprogress.api.dto.ProfileDto;
import com.gymprogress.domain.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    ProfileDto toDto(UserEntity entity);
}
