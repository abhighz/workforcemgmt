package com.railse.hiring.workforcemgmt.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.List;

/**
 * NEW DTO: TaskDetailsDto - Extended task DTO that includes activity history and comments
 * Added for Feature 3: Task Comments & Activity History
 */
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TaskDetailsDto {
    private TaskManagementDto task; // The basic task information
    private List<TaskActivityDto> activityHistory; // Complete activity history
    private List<TaskCommentDto> comments; // All user comments
}
