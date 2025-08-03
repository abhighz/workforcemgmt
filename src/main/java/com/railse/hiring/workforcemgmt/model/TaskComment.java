package com.railse.hiring.workforcemgmt.model;

import lombok.Data;

/**
 * NEW MODEL: TaskComment - Represents a user comment on a task
 * Added for Feature 3: Task Comments & Activity History
 */
@Data
public class TaskComment {
    private Long id;
    private Long taskId;
    private String comment; // The actual comment text
    private Long userId; // Who added this comment
    private Long timestamp; // When this comment was added
}
