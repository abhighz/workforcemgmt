package com.railse.hiring.workforcemgmt.model;

import com.railse.hiring.workforcemgmt.model.enums.ActivityType;
import lombok.Data;

/**
 * NEW MODEL: TaskActivity - Represents an activity/event in a task's history
 * Added for Feature 3: Task Comments & Activity History
 */
@Data
public class TaskActivity {
    private Long id;
    private Long taskId;
    private ActivityType activityType; // CREATED, PRIORITY_CHANGED, STATUS_CHANGED, COMMENT_ADDED, etc.
    private String description; // Human-readable description of the activity
    private String details; // Additional details (e.g., old value -> new value)
    private Long userId; // Who performed this activity
    private Long timestamp; // When this activity occurred
}
