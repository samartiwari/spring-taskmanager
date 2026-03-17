package com.samar.taskmanagement.dto.request;

import com.samar.taskmanagement.domain.enums.Role;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AddUserToProjectRequestDto {
    private Long userId;
    private Long projectId;
    private Role role;
}
