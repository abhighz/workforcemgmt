package com.railse.hiring.workforcemgmt.repository;

import com.railse.hiring.workforcemgmt.model.TaskActivity;

import java.util.List;

/**
 * NEW REPOSITORY: TaskActivityRepository - Repository for task activities
 * Added for Feature 3: Task Comments & Activity History
 */
public interface TaskActivityRepository {
    TaskActivity save(TaskActivity activity);
    List<TaskActivity> findByTaskIdOrderByTimestampAsc(Long taskId);
    List<TaskActivity> findAll();
}
