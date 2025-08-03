package com.railse.hiring.workforcemgmt.mapper;

import com.railse.hiring.workforcemgmt.dto.TaskActivityDto;
import com.railse.hiring.workforcemgmt.dto.TaskCommentDto;
import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.model.TaskComment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * NEW MAPPER: ITaskHistoryMapper - Mapper for task activities and comments
 * Added for Feature 3: Task Comments & Activity History
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ITaskHistoryMapper {
    ITaskHistoryMapper INSTANCE = Mappers.getMapper(ITaskHistoryMapper.class);

    // Activity mappings
    TaskActivityDto activityToDto(TaskActivity activity);
    TaskActivity dtoToActivity(TaskActivityDto dto);
    List<TaskActivityDto> activityListToDtoList(List<TaskActivity> activities);

    // Comment mappings
    TaskCommentDto commentToDto(TaskComment comment);
    TaskComment dtoToComment(TaskCommentDto dto);
    List<TaskCommentDto> commentListToDtoList(List<TaskComment> comments);
}
