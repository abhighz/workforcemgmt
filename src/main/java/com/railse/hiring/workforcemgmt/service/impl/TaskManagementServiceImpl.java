package com.railse.hiring.workforcemgmt.service.impl;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.model.enums.Task;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;
import com.railse.hiring.workforcemgmt.service.TaskHistoryService; // NEW IMPORT for Feature 3
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;
    private final TaskHistoryService taskHistoryService; // NEW DEPENDENCY for Feature 3

    // UPDATED CONSTRUCTOR: Added TaskHistoryService dependency for Feature 3
    public TaskManagementServiceImpl(TaskRepository taskRepository, 
                                   ITaskManagementMapper taskMapper,
                                   TaskHistoryService taskHistoryService) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.taskHistoryService = taskHistoryService;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            newTask.setCreatedDate(currentTime); // Set created date for new tasks
            TaskManagement savedTask = taskRepository.save(newTask);
            createdTasks.add(savedTask);
            
            // NEW: Log task creation activity for Feature 3
            taskHistoryService.logTaskCreation(savedTask.getId(), item.getAssigneeId());
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));

            // ENHANCED: Track changes for Feature 3 activity logging
            TaskStatus oldStatus = task.getStatus();

            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
                // NEW: Log status change activity for Feature 3
                taskHistoryService.logStatusChange(task.getId(), task.getAssigneeId(), oldStatus, item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
                // NEW: Log task update activity for Feature 3
                taskHistoryService.logTaskUpdate(task.getId(), task.getAssigneeId(), "Description updated");
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(request.getReferenceId(), request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED && t.getStatus() != TaskStatus.CANCELLED)
                    .collect(Collectors.toList());

            if (!tasksOfType.isEmpty()) {
                // BUG FIX: Cancel ALL existing tasks and create a fresh one for new assignee
                // This ensures proper reassignment as per user expectation
                
                for (TaskManagement taskToCancel : tasksOfType) {
                    TaskStatus oldStatus = taskToCancel.getStatus();
                    taskToCancel.setStatus(TaskStatus.CANCELLED);
                    taskRepository.save(taskToCancel);
                    
                    // Log cancellation activity for each old task
                    taskHistoryService.logStatusChange(taskToCancel.getId(), request.getAssigneeId(), 
                                                     oldStatus, TaskStatus.CANCELLED);
                }
                
                // Create a fresh new task for the new assignee
                TaskManagement newTask = new TaskManagement();
                newTask.setReferenceId(request.getReferenceId());
                newTask.setReferenceType(request.getReferenceType());
                newTask.setTask(taskType);
                newTask.setAssigneeId(request.getAssigneeId());
                newTask.setStatus(TaskStatus.ASSIGNED);
                newTask.setCreatedDate(System.currentTimeMillis());
                newTask.setPriority(Priority.MEDIUM);
                newTask.setDescription("Task reassigned to new assignee.");
                TaskManagement savedTask = taskRepository.save(newTask);
                
                // Log task creation activity for the new task
                taskHistoryService.logTaskCreation(savedTask.getId(), request.getAssigneeId());
                
            } else {
                // Create a new task if none exist
                TaskManagement newTask = new TaskManagement();
                newTask.setReferenceId(request.getReferenceId());
                newTask.setReferenceType(request.getReferenceType());
                newTask.setTask(taskType);
                newTask.setAssigneeId(request.getAssigneeId());
                newTask.setStatus(TaskStatus.ASSIGNED);
                newTask.setCreatedDate(System.currentTimeMillis()); // Set created date for new tasks
                newTask.setPriority(Priority.MEDIUM); // Set default priority for new tasks
                TaskManagement savedTask = taskRepository.save(newTask);
                
                // NEW: Log task creation activity for Feature 3
                taskHistoryService.logTaskCreation(savedTask.getId(), request.getAssigneeId());
            }
        }
        return "Tasks assigned successfully for reference " + request.getReferenceId();
    }

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());

        List<TaskManagement> filteredTasks = tasks.stream()
                .filter(task -> task.getStatus() != TaskStatus.CANCELLED) // Exclude cancelled tasks
                .filter(task -> {
                    // Smart Daily Task View Logic:
                    // Include tasks that meet ANY of these criteria:
                    
                    // 1. Tasks created within the requested date range
                    boolean createdInRange = task.getCreatedDate() != null &&
                            task.getCreatedDate() >= request.getStartDate() &&
                            task.getCreatedDate() <= request.getEndDate();
                    
                    // 2. Tasks created before the range but still active (not completed)
                    boolean createdBeforeButStillActive = task.getCreatedDate() != null &&
                            task.getCreatedDate() < request.getStartDate() &&
                            (task.getStatus() == TaskStatus.ASSIGNED || task.getStatus() == TaskStatus.STARTED);
                    
                    return createdInRange || createdBeforeButStillActive;
                })
                .collect(Collectors.toList());

        return taskMapper.modelListToDtoList(filteredTasks);
    }

    @Override
    public TaskManagementDto updateTaskPriority(Long taskId, Priority priority) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        // ENHANCED: Track priority change for Feature 3 activity logging
        Priority oldPriority = task.getPriority();
        
        task.setPriority(priority);
        TaskManagement updatedTask = taskRepository.save(task);
        
        // NEW: Log priority change activity for Feature 3
        taskHistoryService.logPriorityChange(taskId, task.getAssigneeId(), oldPriority, priority);
        
        return taskMapper.modelToDto(updatedTask);
    }

    @Override
    public List<TaskManagementDto> findTasksByPriority(Priority priority) {
        List<TaskManagement> tasks = taskRepository.findByPriority(priority);
        return taskMapper.modelListToDtoList(tasks);
    }

    // NEW METHODS for Feature 3: Task Comments & Activity History

    @Override
    public TaskDetailsDto getTaskWithHistory(Long id) {
        return taskHistoryService.getTaskDetails(id);
    }

    @Override
    public TaskCommentDto addCommentToTask(AddCommentRequest request) {
        return taskHistoryService.addComment(request);
    }
}