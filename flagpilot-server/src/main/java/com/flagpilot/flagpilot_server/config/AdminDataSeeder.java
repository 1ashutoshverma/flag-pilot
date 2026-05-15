package com.flagpilot.flagpilot_server.config;

import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.repository.UserRepository;
import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AdminDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public  AdminDataSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args){
        log.info("Admin data seeder started");
        if(userRepository.findByUsername("admin").isPresent()){
            return;
        }
        UserEntity user = new UserEntity();
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("admin"));
        user.setRole(UserRoles.ADMIN);
        userRepository.save(user);
        log.info("Admin data seeded");
    }

}
