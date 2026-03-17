package com.samar.taskmanagement.service;

import com.samar.taskmanagement.domain.entity.User;
import com.samar.taskmanagement.dto.request.UserRequestDto;
import com.samar.taskmanagement.dto.response.UserResponseDto;
import com.samar.taskmanagement.exception.EmailAlreadyExistsException;
import com.samar.taskmanagement.exception.EmailNotVerifiedException;
import com.samar.taskmanagement.exception.InvalidOtpException;
import com.samar.taskmanagement.exception.UserNotFoundException;
import com.samar.taskmanagement.repositories.UserRepository;
import com.samar.taskmanagement.security.JwtUtils;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final EmailService emailService;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, OtpService otpService, EmailService emailService, JwtUtils jwtUtils, RefreshTokenService refreshTokenService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
        this.emailService = emailService;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public void registerUser(UserRequestDto request){
        Optional<User> userFromEmail = userRepository.findByEmail(request.getEmail());
        if (userFromEmail.isPresent()) {
            User existingUser = userFromEmail.get();
            if (existingUser.isEmailVerified()) {
                throw new EmailAlreadyExistsException("Email is already taken");
            } else {
                userRepository.delete(existingUser); // pass the actual User, not Optional
            }
        }

        Optional<User> userFromUsername = userRepository.findByUsername(request.getUsername());
        if (userFromUsername.isPresent()) {
            User existingUser = userFromUsername.get();
            if (existingUser.isEmailVerified()) {
                throw new RuntimeException("Username is already taken");
            } else {
                userRepository.delete(existingUser); // pass the actual User, not Optional
            }
        }


        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .hashedPassword(hashedPassword)
                .isEmailVerified(false)
                .build();

        userRepository.save(user);

        String sentOtp = otpService.generateOtp(request.getEmail());
        emailService.sendOtpEmail(request.getEmail(), sentOtp);
    }

    public String verifyEmail(String email, String otp){
        boolean isVerified = otpService.validateOtp(email,otp);

        if(!isVerified){
            throw new InvalidOtpException("Invalid or Expired OTP");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setEmailVerified(true);
        userRepository.save(user);
        otpService.removeOtp(email);
        return ("User verified successfully");
    }

    public UserResponseDto login(UserRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException("Email is not verified");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getHashedPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String accessToken = jwtUtils.generateTokenFromUserId(user);
        String refreshToken = refreshTokenService.createRefreshToken(user.getId());


        return UserResponseDto.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public UserResponseDto refreshAccessToken(String refreshToken) {
        Long userId = refreshTokenService.verifyAndGetUserId(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String newAccessToken = jwtUtils.generateTokenFromUserId(user);

        return UserResponseDto.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public User getUserById (Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
