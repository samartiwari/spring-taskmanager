package com.samar.taskmanagement.service;

import com.samar.taskmanagement.domain.entity.Project;
import com.samar.taskmanagement.domain.entity.ProjectMember;
import com.samar.taskmanagement.domain.entity.Task;
import com.samar.taskmanagement.domain.entity.User;
import com.samar.taskmanagement.domain.enums.Priority;
import com.samar.taskmanagement.domain.enums.Role;
import com.samar.taskmanagement.domain.enums.Status;
import com.samar.taskmanagement.dto.request.TaskRequestDto;
import com.samar.taskmanagement.dto.response.TaskResponseDto;
import com.samar.taskmanagement.exception.ProjectNotFoundException;
import com.samar.taskmanagement.exception.TaskNotFoundException;
import com.samar.taskmanagement.exception.UnauthorizedActionException;
import com.samar.taskmanagement.exception.UserNotFoundException;
import com.samar.taskmanagement.repositories.ProjectMemberRepository;
import com.samar.taskmanagement.repositories.ProjectRepository;
import com.samar.taskmanagement.repositories.TaskRepository;
import com.samar.taskmanagement.repositories.UserRepository;
import com.samar.taskmanagement.security.impl.UserDetailsImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public TaskResponseDto createTask(TaskRequestDto request) {
        Long userId = getUserFromContext();
        ProjectMember currentMember = projectMemberRepository
                .findByProject_IdAndUser_Id(request.getProjectId(), userId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (currentMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can assign members");
        }
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));

        User assignee = null;
        if (request.getAssignedToId() != null) {
            boolean isMemberOfProject = project.getMembers().stream()
                    .anyMatch(u->u.getUser().getId().equals(request.getAssignedToId()));
            if(!isMemberOfProject){
                throw new UnauthorizedActionException("Assigned user not part of project");
            }
            assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new UserNotFoundException("User not found"));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .project(project)
                .assignedTo(assignee)
                .status(request.getStatus() != null ? request.getStatus() : Status.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .dueDate(request.getDueDate())
                .build();

        return mapToResponse(taskRepository.save(task));
    }

    public TaskResponseDto updateTask(Long taskId, TaskRequestDto request) {
        Long userId = getUserFromContext();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        Project project = task.getProject();

        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), userId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (projectMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can update task");
        }

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

        if (request.getAssignedToId() != null) {
            User assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new UserNotFoundException("User not found"));

            boolean isMember = project.getMembers().stream()
                    .anyMatch(pm -> pm.getUser().getId().equals(assignee.getId()));
            if (!isMember) {
                throw new UnauthorizedActionException("Assignee must be a member of the project");
            }

            task.setAssignedTo(assignee);
        }

        return mapToResponse(taskRepository.save(task));
    }


    public void deleteTask(Long taskId) {
        Long userId = getUserFromContext();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));
        Project project = task.getProject();
        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), userId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (projectMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can delete task");
        }
        taskRepository.delete(task);
    }

    public TaskResponseDto getTask(Long taskId) {
        Long userId = getUserFromContext();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        Project project = task.getProject();

        boolean isMember = project.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(userId));

        if (!isMember) {
            throw new UnauthorizedActionException("User not authorized to view this task");
        }

        return mapToResponse(task);
    }


    public Page<TaskResponseDto> getTasksByProject(Long projectId, Pageable pageable) {
        Long userId = getUserFromContext();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));

        boolean isMember = project.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(userId));

        if (!isMember) {
            throw new UnauthorizedActionException("User not authorized to view tasks of this project");
        }

        int pageNumber = Math.max(pageable.getPageNumber(), 0);
        int pageSize = Math.min(Math.max(pageable.getPageSize(), 1), 20); // cap at 20
        Pageable safePageable = PageRequest.of(pageNumber, pageSize, pageable.getSort());

        return taskRepository.findByProject_Id(projectId, safePageable)
                .map(this::mapToResponse);
    }


    public TaskResponseDto updateTaskStatus(Long taskId, Status newStatus) {
        Long userId = getUserFromContext();

        // Fetch the task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        // Check if the user is the assignee
        if (task.getAssignedTo() == null || !task.getAssignedTo().getId().equals(userId)) {
            throw new UnauthorizedActionException("Only the assigned user can update the status of this task");
        }

        // Update only status
        task.setStatus(newStatus);
        taskRepository.save(task);

        return mapToResponse(task);
    }



    //<------------------HELPER METHODS----------------------->

    private TaskResponseDto mapToResponse(Task task) {
        return TaskResponseDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .projectId(task.getProject().getId())
                .assignedToId(task.getAssignedTo() != null ? task.getAssignedTo().getId() : null)
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    private Long getUserFromContext(){
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        return userDetails.getId();
    }
}
