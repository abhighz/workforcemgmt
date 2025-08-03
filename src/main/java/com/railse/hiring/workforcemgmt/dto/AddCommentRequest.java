package com.railse.hiring.workforcemgmt.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

/**
 * NEW DTO: AddCommentRequest - Request DTO for adding comments to tasks
 * Added for Feature 3: Task Comments & Activity History
 */
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AddCommentRequest {
    private Long taskId;
    private String comment;
    private Long userId; // Who is adding the comment
}
