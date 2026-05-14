package com.flagpilot.flagpilot_server.service;

import com.flagpilot.flagpilot_server.config.SecurityConfig;
import com.flagpilot.flagpilot_server.dto.user.LoginRequest;
import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserEntity validateUser(LoginRequest loginRequest) {
        Optional<UserEntity> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        UserEntity userEntity = userOptional.get();

        if (!passwordEncoder.matches(loginRequest.getPassword(), userEntity.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return userEntity;
    }
}
