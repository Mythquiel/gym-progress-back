package com.gymprogress.api.mapper;

import com.gymprogress.api.dto.WorkoutExerciseDto;
import com.gymprogress.domain.WorkoutExerciseEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ExerciseMapper.class, SetMapper.class})
public interface WorkoutExerciseMapper {
    WorkoutExerciseDto toDto(WorkoutExerciseEntity entity);
}
