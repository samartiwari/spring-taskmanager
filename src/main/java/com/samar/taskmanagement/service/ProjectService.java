package com.samar.taskmanagement.service;

import com.samar.taskmanagement.domain.entity.Project;
import com.samar.taskmanagement.domain.entity.ProjectMember;
import com.samar.taskmanagement.domain.entity.User;
import com.samar.taskmanagement.domain.enums.Role;
import com.samar.taskmanagement.dto.request.AddUserToProjectRequestDto;
import com.samar.taskmanagement.dto.request.ProjectRequestDto;
import com.samar.taskmanagement.dto.response.ProjectResponseDto;
import com.samar.taskmanagement.exception.ConflictException;
import com.samar.taskmanagement.exception.ProjectNotFoundException;
import com.samar.taskmanagement.exception.UnauthorizedActionException;
import com.samar.taskmanagement.exception.UserNotFoundException;
import com.samar.taskmanagement.repositories.ProjectMemberRepository;
import com.samar.taskmanagement.repositories.ProjectRepository;
import com.samar.taskmanagement.repositories.UserRepository;
import com.samar.taskmanagement.security.impl.UserDetailsImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectResponseDto createProject(ProjectRequestDto request) {
        Long userId = getUserFromContext();
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();

        ProjectMember projectMember = ProjectMember.builder()
                .project(project)
                .user(owner)
                .role(Role.ADMIN)
                .build();
        List<ProjectMember> members = new ArrayList<>();
        members.add(projectMember);
        project.setMembers(members);
        Project savedProject = projectRepository.save(project);
        return mapToResponse(savedProject);
    }

    public Page<ProjectResponseDto> getProjectsForCurrentUser(Pageable pageable) {
        Long userId = getUserFromContext();
        int pageNumber = Math.max(pageable.getPageNumber(), 0);
        int pageSize = Math.min(Math.max(pageable.getPageSize(), 1), 10);
        Pageable safePageable = PageRequest.of(
                pageNumber,
                pageSize,
                pageable.getSort()
        );

        return projectRepository.findByMembers_User_Id(userId, safePageable)
                .map(this::mapToResponse);
    }

    public ProjectResponseDto updateProject(ProjectRequestDto request) {
        Long userId = getUserFromContext();
        Project project = getProjectOrThrow(request.getId());
        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(request.getId(),userId)
                .orElseThrow(()->new UnauthorizedActionException("User not part of project"));
        if(projectMember.getRole()!=Role.ADMIN){
            throw new UnauthorizedActionException("Only ADMIN can update project");
        }

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        Project updated = projectRepository.save(project);

        return mapToResponse(updated);
    }

    public void deleteProject(Long projectId) {
        Long userId = getUserFromContext();
        Project project = getProjectOrThrow(projectId);

        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(projectId,userId)
                .orElseThrow(()->new UnauthorizedActionException("User not part of project"));
        if(projectMember.getRole()!=Role.ADMIN){
            throw new UnauthorizedActionException("Only ADMIN can delete project");
        }

        projectRepository.delete(project);
    }

    public ProjectResponseDto getProjectById(Long projectId) {
        Long userId = getUserFromContext();
        Project project = getProjectOrThrow(projectId);

        boolean isMember = project.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(userId));

        if (!isMember) {
            throw new UnauthorizedActionException("User not a member of this project"); // custom exception -> maps to 403
        }

        return mapToResponse(project);
    }
    public ProjectResponseDto assignUserToProject(AddUserToProjectRequestDto request) {
        Long currentUserId = getUserFromContext();
        Project project = getProjectOrThrow(request.getProjectId());

        // ensure current user is admin in this project
        ProjectMember currentMember = projectMemberRepository
                .findByProject_IdAndUser_Id(project.getId(), currentUserId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (currentMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can assign members");
        }

        // fetch target user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // check if already a member
        boolean alreadyMember = project.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(user.getId()));
        if (alreadyMember) {
            throw new ConflictException("User already assigned to project");
        }

        // add new member
        ProjectMember projectMember = ProjectMember.builder()
                .project(project)
                .user(user)
                .role(request.getRole() != null ? request.getRole() : Role.MEMBER) // default to MEMBER
                .build();

        project.getMembers().add(projectMember);
        Project updated = projectRepository.save(project);

        return mapToResponse(updated);
    }

    public ProjectResponseDto makeAdmin(Long projectId, Long userToBeMadeAdmin) {
        Long currentUserId = getUserFromContext();
        Project project = getProjectOrThrow(projectId);

        // ensure current user is admin in this project
        ProjectMember currentMember = projectMemberRepository
                .findByProject_IdAndUser_Id(project.getId(), currentUserId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (currentMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can assign roles");
        }
        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(projectId, userToBeMadeAdmin)
                .orElseThrow(()->new UnauthorizedActionException("User not part of project"));
        if(projectMember.getRole()==Role.ADMIN){
            throw new RuntimeException("User already admin");
        }
        projectMember.setRole(Role.ADMIN);
        projectMemberRepository.save(projectMember);
        return mapToResponse(project);

    }


    public List<Long> getProjectMembers(Long projectId) {
        Long userId = getUserFromContext();
        Project project = getProjectOrThrow(projectId);

        boolean isMember = project.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(userId));

        if (!isMember) {
            throw new UnauthorizedActionException("User not authorized to view members");
        }

        return project.getMembers().stream()
                .map(m -> m.getUser().getId())
                .toList();
    }


    // ----------------- Helper Methods -----------------

    private Project getProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
    }

    private ProjectResponseDto mapToResponse(Project project) {
        return ProjectResponseDto.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .createdBy(project.getOwner().getId())
                .memberIds(
                        project.getMembers().stream()
                                .map(pm -> pm.getUser().getId())
                                .toList()
                )
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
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

