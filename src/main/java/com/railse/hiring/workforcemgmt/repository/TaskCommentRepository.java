package com.railse.hiring.workforcemgmt.repository;

import com.railse.hiring.workforcemgmt.model.TaskComment;

import java.util.List;

/**
 * NEW REPOSITORY: TaskCommentRepository - Repository for task comments
 * Added for Feature 3: Task Comments & Activity History
 */
public interface TaskCommentRepository {
    TaskComment save(TaskComment comment);
    List<TaskComment> findByTaskIdOrderByTimestampAsc(Long taskId);
    List<TaskComment> findAll();
}
