package com.gymprogress.api.mapper;

import com.gymprogress.api.dto.ExerciseDto;
import com.gymprogress.domain.ExerciseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExerciseMapper {

    @Mapping(target = "category", expression = "java(entity.getCategory().name().toLowerCase())")
    ExerciseDto toDto(ExerciseEntity entity);
}
