package com.flagpilot.flagpilot_server.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import com.flagpilot.flagpilot_server.dto.user.LoginRequest;
import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.repository.UserRepository;
import com.flagpilot.flagpilot_server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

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
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpServletRequest request, HttpServletResponse response,
                        HttpSession session, Model model) {
        log.info("Login attempt for: {}", username);
        try {
            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setUsername(username);
            loginRequest.setPassword(password);

            UserEntity user = userService.validateUser(loginRequest);
            session.setAttribute("username", user.getUsername());

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    user.getUsername(),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
            );

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);

            // Persist SecurityContext to session so subsequent requests stay authenticated
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    securityContext
            );

            if (user.isPasswordChangeRequired()) {
                return "redirect:/change-password";
            }

            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            log.error("Login failed", e);
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/change-password")
    public String changePasswordPage() {
        return "change-password";
    }

    @GetMapping("/error/403")
    public String forbidden() {
        return "error/403";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            Model model) {
        try {
            String sessionUsername = (String) session.getAttribute("username");
            if (sessionUsername == null) {
                return "redirect:/login";
            }

            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "Passwords do not match");
                return "change-password";
            }

            userService.changePassword(sessionUsername, oldPassword, newPassword);
            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            log.error("Password change failed", e);
            model.addAttribute("error", e.getMessage());
            return "change-password";
        }
    }
}
