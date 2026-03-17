package com.samar.taskmanagement.repositories;

import com.samar.taskmanagement.domain.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByProject_Id(Long projectId);
}
