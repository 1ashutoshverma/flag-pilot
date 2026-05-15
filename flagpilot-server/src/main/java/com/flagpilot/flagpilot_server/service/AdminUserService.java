package com.flagpilot.flagpilot_server.service;

import com.flagpilot.flagpilot_server.dto.user.CreateUserRequest;
import com.flagpilot.flagpilot_server.dto.user.UpdateUserRequest;
import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.repository.UserRepository;
import com.flagpilot.flagpilot_server.utils.PasswordGenerator;
import com.flagpilot.flagpilot_server.utils.PasswordValidator;
import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class AdminUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    public boolean isUsernameTaken(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    public Map<String, Object> createUser(CreateUserRequest request) {
        String username = request.getUsername();

        if (username == null || username.trim().length() <= 5) {
            throw new RuntimeException("Username must be more than 5 characters");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already taken");
        }

        String generatedPassword = PasswordGenerator.generate();

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(generatedPassword));
        user.setRole(request.getRole());
        user.setPermission(request.getPermission());
        user.setPasswordChangeRequired(true);
        user.setActive(true);

        UserEntity savedUser = userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("id", savedUser.getId());
        response.put("username", savedUser.getUsername());
        response.put("password", generatedPassword);
        response.put("message", "User created successfully");

        return response;
    }

    public UserEntity updateUser(String id, UpdateUserRequest request) {
        Optional<UserEntity> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        UserEntity user = userOpt.get();

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getPermission() != null) {
            user.setPermission(request.getPermission());
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
            PasswordValidator.validate(request.getNewPassword());
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        return userRepository.save(user);
    }

    public void deleteUser(String username) {
        Optional<UserEntity> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        UserEntity user = userOpt.get();
        if (user.getRole() == UserRoles.ADMIN) {
            throw new RuntimeException("Cannot delete admin users");
        }

        userRepository.deleteById(userOpt.get().getId());
    }
}
