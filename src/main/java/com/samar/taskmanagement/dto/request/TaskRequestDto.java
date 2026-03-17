package com.samar.taskmanagement.dto.request;

import com.samar.taskmanagement.domain.enums.Priority;
import com.samar.taskmanagement.domain.enums.Status;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskRequestDto {
    private String title;
    private String description;
    private Long projectId;
    private Long assignedToId; // user id
    private Status status;
    private Priority priority;
    private LocalDateTime dueDate;
}