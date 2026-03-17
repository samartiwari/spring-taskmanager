package com.samar.taskmanagement.security.impl;

import com.samar.taskmanagement.domain.entity.User;
import com.samar.taskmanagement.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        throw new UnsupportedOperationException("Username-based auth is not supported.");
    }

    public UserDetails loadUserByUserId(Long userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new UsernameNotFoundException("User is not found with this id: "+ userId));
        UserDetails userDetails = UserDetailsImpl.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getHashedPassword())
                .build();
        return userDetails;
    }
}
