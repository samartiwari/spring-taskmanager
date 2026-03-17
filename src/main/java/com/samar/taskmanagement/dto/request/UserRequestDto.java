package com.samar.taskmanagement.dto.request;

import lombok.Builder;
import lombok.Data;
@Builder
@Data
public class UserRequestDto {
    private Long userId;

    private String username;

    private String email;

    private String password;

    private String otp;
}
