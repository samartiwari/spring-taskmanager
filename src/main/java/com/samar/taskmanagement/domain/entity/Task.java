package com.samar.taskmanagement.domain.entity;

import com.samar.taskmanagement.domain.enums.Priority;
import com.samar.taskmanagement.domain.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000) // Longer description
    private String description;

    @ManyToOne(fetch = FetchType.LAZY) // many tasks -> one project
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY) // many tasks -> one user
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    private LocalDateTime dueDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();   // set only on insert
        updatedAt = LocalDateTime.now();   // set on insert as well
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();   // update only on update
    }
}
