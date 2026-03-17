package com.samar.taskmanagement.controller;

import com.samar.taskmanagement.dto.response.AttachmentResponseDto;
import com.samar.taskmanagement.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/projects/{projectId}/attachments")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    // ---------------- Upload ----------------
    @PostMapping
    public ResponseEntity<AttachmentResponseDto> uploadAttachment(
            @PathVariable Long projectId,
            @RequestParam("file") MultipartFile file) throws IOException {
        AttachmentResponseDto attachment = attachmentService.uploadAttachment(projectId, file);
        return ResponseEntity.ok(attachment);
    }

    // ---------------- Get all ----------------
    @GetMapping
    public ResponseEntity<List<AttachmentResponseDto>> getAttachments(@PathVariable Long projectId) {
        List<AttachmentResponseDto> attachments = attachmentService.getProjectAttachments(projectId);

        return ResponseEntity.ok(attachments);
    }

    // ---------------- Delete ----------------
    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long projectId,
            @PathVariable Long attachmentId) {
        attachmentService.deleteAttachment(projectId, attachmentId);
        return ResponseEntity.noContent().build();
    }
}
