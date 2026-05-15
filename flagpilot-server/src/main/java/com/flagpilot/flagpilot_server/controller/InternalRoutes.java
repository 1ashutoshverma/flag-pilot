package com.flagpilot.flagpilot_server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal")
public class InternalRoutes {

    @GetMapping("/test")
    public ResponseEntity<String> internal() {
        return ResponseEntity.ok("Internal is working");
    }
}
