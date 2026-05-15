package com.flagpilot.flagpilot_server.dto.user;

import com.flagpilot.flagpilot_server.utils.enums.Permission;
import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import lombok.Data;

@Data
public class UpdateUserRequest {
    private String name;
    private UserRoles role;
    private Permission permission;
    private String newPassword;
}
