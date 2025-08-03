package com.railse.hiring.workforcemgmt.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.railse.hiring.workforcemgmt.model.enums.ActivityType;
import lombok.Data;

/**
 * NEW DTO: TaskActivityDto - DTO for task activity history
 * Added for Feature 3: Task Comments & Activity History
 */
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TaskActivityDto {
    private Long id;
    private Long taskId;
    private ActivityType activityType;
    private String description;
    private String details;
    private Long userId;
    private Long timestamp;
}
