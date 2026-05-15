package com.flagpilot.flagpilot_server.dto.user;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
