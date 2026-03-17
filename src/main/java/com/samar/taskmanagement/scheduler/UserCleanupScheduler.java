package com.samar.taskmanagement.scheduler;

import com.samar.taskmanagement.domain.entity.User;
import com.samar.taskmanagement.repositories.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class UserCleanupScheduler {

    private final UserRepository userRepository;

    public UserCleanupScheduler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Run every hour
    @Scheduled(cron = "0 */5 * * * *")
    public void removeUnverifiedUsers() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(5);
        List<User> unverifiedUsers = userRepository.findAllByIsEmailVerifiedFalseAndCreatedAtBefore(cutoff);
        if (!unverifiedUsers.isEmpty()) {
            userRepository.deleteAll(unverifiedUsers);
            System.out.println("Deleted " + unverifiedUsers.size() + " unverified users");
        }
    }
}
