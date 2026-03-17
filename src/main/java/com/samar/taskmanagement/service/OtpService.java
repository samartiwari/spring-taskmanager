package com.samar.taskmanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.util.Random;

@Service
public class OtpService {

    private final RedisTemplate<String, Object> redisTemplate;

    public OtpService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String generateOtp(String email) {
        String otp = String.valueOf(100000 + new Random().nextInt(900000)); // 6-digit OTP
        redisTemplate.opsForValue().set(email, otp, Duration.ofMinutes(5)); // expires in 5 mins
        return otp;
    }

    public boolean validateOtp(String email, String otp) {
        String storedOtp = (String) redisTemplate.opsForValue().get(email);
        if (storedOtp != null && storedOtp.equals(otp)) {
            redisTemplate.delete(email); // cleanup immediately
            return true;
        }
        return false;
    }

    public void removeOtp(String email) {
        redisTemplate.delete(email);
    }
}
