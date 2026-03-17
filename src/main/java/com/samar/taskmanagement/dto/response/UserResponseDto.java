package com.samar.taskmanagement.dto.response;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UserResponseDto {

    private String username;

    private String email;

    private String accessToken;

    private String refreshToken;

}
