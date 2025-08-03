package com.railse.hiring.workforcemgmt.service.impl;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.mapper.ITaskHistoryMapper;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.model.TaskComment;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.ActivityType;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
import com.railse.hiring.workforcemgmt.repository.TaskActivityRepository;
import com.railse.hiring.workforcemgmt.repository.TaskCommentRepository;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.service.TaskHistoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * NEW SERVICE IMPLEMENTATION: TaskHistoryServiceImpl - Implementation for task history and comments
 * Added for Feature 3: Task Comments & Activity History
 */
@Service
public class TaskHistoryServiceImpl implements TaskHistoryService {

    private final TaskActivityRepository activityRepository;
    private final TaskCommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final ITaskHistoryMapper historyMapper;
    private final ITaskManagementMapper taskMapper;

    public TaskHistoryServiceImpl(TaskActivityRepository activityRepository, 
                                TaskCommentRepository commentRepository,
                                TaskRepository taskRepository,
                                ITaskHistoryMapper historyMapper,
                                ITaskManagementMapper taskMapper) {
        this.activityRepository = activityRepository;
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.historyMapper = historyMapper;
        this.taskMapper = taskMapper;
    }

    @Override
    public void logTaskCreation(Long taskId, Long userId) {
        createActivity(taskId, ActivityType.TASK_CREATED, "Task was created", null, userId);
    }

    @Override
    public void logStatusChange(Long taskId, Long userId, TaskStatus oldStatus, TaskStatus newStatus) {
        String details = String.format("%s -> %s", oldStatus, newStatus);
        createActivity(taskId, ActivityType.STATUS_CHANGED, "Task status changed", details, userId);
    }

    @Override
    public void logPriorityChange(Long taskId, Long userId, Priority oldPriority, Priority newPriority) {
        String details = String.format("%s -> %s", oldPriority, newPriority);
        createActivity(taskId, ActivityType.PRIORITY_CHANGED, "Task priority changed", details, userId);
    }

    @Override
    public void logAssigneeChange(Long taskId, Long userId, Long oldAssigneeId, Long newAssigneeId) {
        String details = String.format("User %d -> User %d", oldAssigneeId, newAssigneeId);
        createActivity(taskId, ActivityType.ASSIGNEE_CHANGED, "Task assignee changed", details, userId);
    }

    @Override
    public void logTaskUpdate(Long taskId, Long userId, String details) {
        createActivity(taskId, ActivityType.TASK_UPDATED, "Task was updated", details, userId);
    }

    @Override
    public TaskCommentDto addComment(AddCommentRequest request) {
        // Create the comment
        TaskComment comment = new TaskComment();
        comment.setTaskId(request.getTaskId());
        comment.setComment(request.getComment());
        comment.setUserId(request.getUserId());
        comment.setTimestamp(System.currentTimeMillis());
        
        TaskComment savedComment = commentRepository.save(comment);
        
        // Log the comment activity
        createActivity(request.getTaskId(), ActivityType.COMMENT_ADDED, 
                      "Comment added", request.getComment(), request.getUserId());
        
        return historyMapper.commentToDto(savedComment);
    }

    @Override
    public TaskDetailsDto getTaskDetails(Long taskId) {
        // Get the basic task
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        // Get activity history
        List<TaskActivity> activities = activityRepository.findByTaskIdOrderByTimestampAsc(taskId);
        
        // Get comments
        List<TaskComment> comments = commentRepository.findByTaskIdOrderByTimestampAsc(taskId);
        
        // Build the comprehensive response
        TaskDetailsDto details = new TaskDetailsDto();
        details.setTask(taskMapper.modelToDto(task));
        details.setActivityHistory(historyMapper.activityListToDtoList(activities));
        details.setComments(historyMapper.commentListToDtoList(comments));
        
        return details;
    }

    /**
     * HELPER METHOD: Creates and saves a task activity
     */
    private void createActivity(Long taskId, ActivityType activityType, String description, String details, Long userId) {
        TaskActivity activity = new TaskActivity();
        activity.setTaskId(taskId);
        activity.setActivityType(activityType);
        activity.setDescription(description);
        activity.setDetails(details);
        activity.setUserId(userId);
        activity.setTimestamp(System.currentTimeMillis());
        
        activityRepository.save(activity);
    }
}
