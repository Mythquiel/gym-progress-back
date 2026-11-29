package com.gymprogress.api.mapper;

import com.gymprogress.api.dto.SetDto;
import com.gymprogress.domain.SetEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SetMapper {
    SetDto toDto(SetEntity entity);
}
