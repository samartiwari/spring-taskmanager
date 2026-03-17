package com.samar.taskmanagement.controller;

import com.samar.taskmanagement.domain.enums.Status;
import com.samar.taskmanagement.dto.request.TaskRequestDto;
import com.samar.taskmanagement.dto.response.TaskResponseDto;
import com.samar.taskmanagement.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // ✅ Create task
    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(@RequestBody TaskRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request));
    }

    // ✅ Update task
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> updateTask(
            @PathVariable Long taskId,
            @RequestBody TaskRequestDto request) {
        return ResponseEntity.ok(taskService.updateTask(taskId, request));
    }

    // ✅ Delete task
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    // ✅ Get task by ID
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> getTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.getTask(taskId));
    }

    // ✅ Get tasks by project (with pagination)
    @GetMapping("/project/{projectId}")
    public ResponseEntity<Page<TaskResponseDto>> getTasksByProject(
            @PathVariable Long projectId,
            Pageable pageable) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId, pageable));
    }

    @PatchMapping("/{taskId}/status")
    public ResponseEntity<TaskResponseDto> updateTaskStatus(
            @PathVariable Long taskId,
            @RequestParam Status status) {
        return ResponseEntity.ok(taskService.updateTaskStatus(taskId, status));
    }
}
