package com.samar.taskmanagement.controller;

import com.samar.taskmanagement.dto.request.UserRequestDto;
import com.samar.taskmanagement.dto.response.UserResponseDto;
import com.samar.taskmanagement.security.JwtUtils;
import com.samar.taskmanagement.service.RefreshTokenService;
import com.samar.taskmanagement.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(UserService userService, RefreshTokenService refreshTokenService, JwtUtils jwtUtils) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody UserRequestDto request){
        userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully! Now Verify OTP");
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestBody UserRequestDto request) {
        String response = userService.verifyEmail(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponseDto> login(@RequestBody UserRequestDto request) {
        UserResponseDto response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<UserResponseDto> refreshToken(@RequestBody String refreshToken) {
        UserResponseDto userResponseDto = userService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(userResponseDto);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestBody String refreshToken) {
        refreshTokenService.deleteRefreshToken(refreshToken);
        return ResponseEntity.ok("Logged out successfully!");
    }

}
