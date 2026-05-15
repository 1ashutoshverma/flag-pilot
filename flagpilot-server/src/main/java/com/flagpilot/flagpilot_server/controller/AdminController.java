package com.flagpilot.flagpilot_server.controller;

import com.flagpilot.flagpilot_server.dto.user.CreateUserRequest;
import com.flagpilot.flagpilot_server.dto.user.UpdateUserRequest;
import com.flagpilot.flagpilot_server.entity.UserEntity;
import com.flagpilot.flagpilot_server.service.AdminUserService;
import com.flagpilot.flagpilot_server.utils.enums.Permission;
import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    private final AdminUserService adminUserService;

    public AdminController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }

    @GetMapping("/users/page")
    public String usersManagementPage(Authentication authentication, Model model) {
        if (!isAdmin(authentication)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("users", adminUserService.getAllUsers());
        return "admin/user-management";
    }

    @PostMapping("/users/create")
    public String createUser(
            @RequestParam String username,
            @RequestParam String role,
            @RequestParam String permission,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(authentication)) {
            return "redirect:/dashboard";
        }
        try {
            CreateUserRequest request = new CreateUserRequest();
            request.setUsername(username);
            request.setRole(UserRoles.valueOf(role));
            request.setPermission(Permission.valueOf(permission));

            Map<String, Object> result = adminUserService.createUser(request);
            redirectAttributes.addFlashAttribute("createdUsername", result.get("username"));
            redirectAttributes.addFlashAttribute("createdPassword", result.get("password"));
        } catch (Exception e) {
            log.error("Error creating user", e);
            redirectAttributes.addFlashAttribute("createError", e.getMessage());
        }
        return "redirect:/admin/users/page";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(
            @PathVariable String id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(authentication)) {
            return "redirect:/dashboard";
        }
        try {
            adminUserService.deleteUser(id);
        } catch (Exception e) {
            log.error("Error deleting user", e);
            redirectAttributes.addFlashAttribute("deleteError", e.getMessage());
        }
        return "redirect:/admin/users/page";
    }

    // REST endpoint kept for username availability check (debounce)
    @GetMapping("/api/users/check-username")
    @ResponseBody
    public ResponseEntity<?> checkUsername(@RequestParam String username, Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        boolean taken = adminUserService.isUsernameTaken(username);
        return ResponseEntity.ok(Map.of("taken", taken));
    }

    @PutMapping("/api/users/{id}")
    @ResponseBody
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody UpdateUserRequest request, Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        try {
            UserEntity updatedUser = adminUserService.updateUser(id, request);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            log.error("Error updating user", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
