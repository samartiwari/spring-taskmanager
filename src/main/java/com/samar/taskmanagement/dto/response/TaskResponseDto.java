package com.samar.taskmanagement.dto.response;

import com.samar.taskmanagement.domain.enums.Priority;
import com.samar.taskmanagement.domain.enums.Status;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TaskResponseDto {
    private Long id;
    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private Long projectId;
    private Long assignedToId;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}