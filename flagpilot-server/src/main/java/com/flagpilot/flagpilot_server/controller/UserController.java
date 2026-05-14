package com.flagpilot.flagpilot_server.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import com.flagpilot.flagpilot_server.dto.user.LoginRequest;
import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.repository.UserRepository;
import com.flagpilot.flagpilot_server.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Slf4j
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
        log.info("Login attempt for email: {}", email);
        try{
            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setEmail(email);
            loginRequest.setPassword(password);

            UserEntity user = userService.validateUser(loginRequest);
            session.setAttribute("user_email", user.getEmail());

            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            log.error("Login failed", e);
            model.addAttribute("error", e.getMessage());
            return "login";
        }

    }
}
