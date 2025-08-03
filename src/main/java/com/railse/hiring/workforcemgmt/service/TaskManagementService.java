package com.railse.hiring.workforcemgmt.service;

import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.model.enums.Priority;

import java.util.List;

public interface TaskManagementService {
    List<TaskManagementDto> createTasks(TaskCreateRequest request);
    List<TaskManagementDto> updateTasks(UpdateTaskRequest request);
    String assignByReference(AssignByReferenceRequest request);
    List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);
    TaskManagementDto findTaskById(Long id);
    
    // Priority feature methods
    TaskManagementDto updateTaskPriority(Long taskId, Priority priority);
    List<TaskManagementDto> findTasksByPriority(Priority priority);
    
    // NEW METHODS for Feature 3: Task Comments & Activity History
    TaskDetailsDto getTaskWithHistory(Long id); // Enhanced version of findTaskById with full history
    TaskCommentDto addCommentToTask(AddCommentRequest request);
}
