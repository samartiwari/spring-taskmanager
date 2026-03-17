package com.samar.taskmanagement.service;

import com.samar.taskmanagement.domain.entity.*;
import com.samar.taskmanagement.domain.enums.Role;
import com.samar.taskmanagement.dto.response.AttachmentResponseDto;
import com.samar.taskmanagement.exception.ProjectNotFoundException;
import com.samar.taskmanagement.exception.UnauthorizedActionException;
import com.samar.taskmanagement.repositories.AttachmentRepository;
import com.samar.taskmanagement.repositories.ProjectMemberRepository;
import com.samar.taskmanagement.repositories.ProjectRepository;
import com.samar.taskmanagement.security.impl.UserDetailsImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttachmentService {
    private final AttachmentRepository attachmentRepository;
    private final S3Service s3Service;

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public AttachmentService(
            AttachmentRepository attachmentRepository,
            S3Service s3Service,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository
    ) {
        this.attachmentRepository = attachmentRepository;
        this.s3Service = s3Service;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    // -------------------- Upload --------------------
    public AttachmentResponseDto uploadAttachment(Long projectId, MultipartFile file) throws IOException {
        Long userId = getUserFromContext();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));

        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(projectId, userId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (projectMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can upload attachments");
        }

        String s3Key = s3Service.uploadFile(file);
        String fileUrl = String.valueOf(s3Service.generatePresignedUrl(s3Key));

        Attachment attachment = Attachment.builder()
                .fileName(file.getOriginalFilename())
                .s3Key(s3Key)
                .fileUrl(fileUrl)
                .project(project)
                .build();

        Attachment saved = attachmentRepository.save(attachment);

        return mapToAttachmentResponseDto(saved);
    }

    // -------------------- Get attachments for a project --------------------
    public List<AttachmentResponseDto> getProjectAttachments(Long projectId) {
        Long userId = getUserFromContext();

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));

        // Verify user is part of project
        projectMemberRepository.findByProject_IdAndUser_Id(projectId, userId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        return attachmentRepository.findByProject_Id(projectId)
                .stream()
                .map(att -> {
                    AttachmentResponseDto dto = mapToAttachmentResponseDto(att);
                    // Update URL with a fresh presigned URL
                    dto.setFileUrl(s3Service.generatePresignedUrl(att.getS3Key()).toString());
                    return dto;
                })
                .collect(Collectors.toList());
    }


    // -------------------- Delete --------------------
    public void deleteAttachment(Long projectId, Long attachmentId) {
        Long userId = getUserFromContext();

        projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));

        ProjectMember projectMember = projectMemberRepository.findByProject_IdAndUser_Id(projectId, userId)
                .orElseThrow(() -> new UnauthorizedActionException("User not part of project"));

        if (projectMember.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only ADMIN can delete attachments");
        }

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        // Delete from S3 first
        s3Service.deleteFile(attachment.getS3Key());

        // Delete from DB
        attachmentRepository.delete(attachment);
    }

    // -------------------- Helper --------------------
    private Long getUserFromContext() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        return userDetails.getId();
    }

    private AttachmentResponseDto mapToAttachmentResponseDto(Attachment attachment) {
        return AttachmentResponseDto.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .fileUrl(attachment.getFileUrl())
                .build();
    }
}
