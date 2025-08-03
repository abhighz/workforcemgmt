package com.railse.hiring.workforcemgmt.service;

import com.railse.hiring.workforcemgmt.dto.AddCommentRequest;
import com.railse.hiring.workforcemgmt.dto.TaskCommentDto;
import com.railse.hiring.workforcemgmt.dto.TaskDetailsDto;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;

/**
 * NEW SERVICE: TaskHistoryService - Service for managing task activities and comments
 * Added for Feature 3: Task Comments & Activity History
 */
public interface TaskHistoryService {
    
    // Activity tracking methods
    void logTaskCreation(Long taskId, Long userId);
    void logStatusChange(Long taskId, Long userId, TaskStatus oldStatus, TaskStatus newStatus);
    void logPriorityChange(Long taskId, Long userId, Priority oldPriority, Priority newPriority);
    void logAssigneeChange(Long taskId, Long userId, Long oldAssigneeId, Long newAssigneeId);
    void logTaskUpdate(Long taskId, Long userId, String details);
    
    // Comment management
    TaskCommentDto addComment(AddCommentRequest request);
    
    // Get complete task details with history and comments
    TaskDetailsDto getTaskDetails(Long taskId);
}
