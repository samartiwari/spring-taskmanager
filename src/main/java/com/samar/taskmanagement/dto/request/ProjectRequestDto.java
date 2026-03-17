package com.samar.taskmanagement.dto.request;

import com.samar.taskmanagement.domain.entity.User;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProjectRequestDto {
    private Long id;
    private String name;
    private String description;
}
