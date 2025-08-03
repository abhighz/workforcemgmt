package com.railse.hiring.workforcemgmt.model.enums;

/**
 * NEW ENUM: ActivityType - Types of activities that can occur on a task
 * Added for Feature 3: Task Comments & Activity History
 */
public enum ActivityType {
    TASK_CREATED("Task Created"),
    STATUS_CHANGED("Status Changed"),
    PRIORITY_CHANGED("Priority Changed"),
    ASSIGNEE_CHANGED("Assignee Changed"),
    COMMENT_ADDED("Comment Added"),
    TASK_UPDATED("Task Updated");

    private final String displayName;

    ActivityType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
