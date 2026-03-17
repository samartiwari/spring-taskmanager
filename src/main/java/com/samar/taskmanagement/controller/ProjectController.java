package com.samar.taskmanagement.controller;

import com.samar.taskmanagement.dto.request.AddUserToProjectRequestDto;
import com.samar.taskmanagement.dto.request.ProjectRequestDto;
import com.samar.taskmanagement.dto.response.ProjectResponseDto;
import com.samar.taskmanagement.service.ProjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/project")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(@RequestBody ProjectRequestDto request){
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @GetMapping
    public ResponseEntity<Page<ProjectResponseDto>> getAllProjectsOfCurrentUser(Pageable pageable){
        return ResponseEntity.ok(projectService.getProjectsForCurrentUser(pageable));
    }

    @PutMapping("/update")
    public ResponseEntity<ProjectResponseDto> updateProject (@RequestBody ProjectRequestDto request){
        return ResponseEntity.status(HttpStatus.OK).body(projectService.updateProject(request));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<String> deleteProject (@PathVariable Long projectId){
        projectService.deleteProject(projectId);
        return ResponseEntity.ok("Project Deleted Successfully");
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDto> getProjectById (@PathVariable Long projectId){
        return ResponseEntity.status(HttpStatus.OK).body(projectService.getProjectById(projectId));
    }

    @PostMapping("/user")
    public ResponseEntity<ProjectResponseDto> addUserToProject (@RequestBody AddUserToProjectRequestDto request){
        return ResponseEntity.status(HttpStatus.OK).body(projectService.assignUserToProject(request));
    }

    @GetMapping("/members/{projectId}")
    public ResponseEntity<List<Long>> getMembersOfProject (@PathVariable Long projectId){
        return ResponseEntity.status(HttpStatus.OK).body(projectService.getProjectMembers(projectId));
    }

    @PatchMapping("/{projectId}/members/{userId}/make-admin")
    public ResponseEntity<ProjectResponseDto> makeAdmin(
            @PathVariable Long projectId,
            @PathVariable Long userId) {
        ProjectResponseDto response = projectService.makeAdmin(projectId, userId);
        return ResponseEntity.ok(response);
    }


}
