package com.flagpilot.flagpilot_server.service;

import com.flagpilot.flagpilot_server.dto.user.LoginRequest;
import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.repository.UserRepository;
import com.flagpilot.flagpilot_server.utils.PasswordValidator;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCK_DURATION_MINUTES = 15;

    public UserEntity validateUser(LoginRequest loginRequest) {
        Optional<UserEntity> userOptional = userRepository.findByUsername(loginRequest.getUsername());
        if (userOptional.isEmpty()) {
            throw new RuntimeException("Invalid credentials");
        }

        UserEntity userEntity = userOptional.get();

        if (userEntity.getLockedUntil() != null && userEntity.getLockedUntil().isAfter(LocalDateTime.now())) {
            long minutesLeft = java.time.Duration.between(LocalDateTime.now(), userEntity.getLockedUntil()).toMinutes() + 1;
            throw new RuntimeException("Account locked. Try again in " + minutesLeft + " minute(s)");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), userEntity.getPassword())) {
            int attempts = userEntity.getFailedLoginAttempts() + 1;
            userEntity.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                userEntity.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
                userRepository.save(userEntity);
                throw new RuntimeException("Too many failed attempts. Account locked for " + LOCK_DURATION_MINUTES + " minutes");
            }
            userRepository.save(userEntity);
            throw new RuntimeException("Invalid credentials. " + (MAX_FAILED_ATTEMPTS - attempts) + " attempt(s) remaining");
        }

        userEntity.setFailedLoginAttempts(0);
        userEntity.setLockedUntil(null);
        userRepository.save(userEntity);

        return userEntity;
    }

    public void changePassword(
            String username,
            String oldPassword,
            String newPassword
    ) {
        Optional<UserEntity> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        UserEntity user = userOptional.get();

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        PasswordValidator.validate(newPassword);

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangeRequired(false);
        userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserEntity> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new UsernameNotFoundException("User not found");
        }

        UserEntity userEntity = userOptional.get();

        return new User(
                userEntity.getUsername(),
                userEntity.getPassword(),
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + userEntity.getRole().name()
                        )
                )
        );
    }
}
