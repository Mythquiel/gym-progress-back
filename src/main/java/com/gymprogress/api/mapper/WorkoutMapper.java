package com.gymprogress.api.mapper;

import com.gymprogress.api.dto.WorkoutDto;
import com.gymprogress.domain.WorkoutEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {WorkoutExerciseMapper.class})
public interface WorkoutMapper {
    WorkoutDto toDto(WorkoutEntity entity);
}
