package com.flagpilot.flagpilot_server.dto.user;

import com.flagpilot.flagpilot_server.utils.enums.Permission;
import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import lombok.Data;

@Data
public class CreateUserRequest {
    private String username;
    private UserRoles role;
    private Permission permission;
}
