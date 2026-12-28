package com.zeroplate.controller;
import com.zeroplate.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.HashMap;

@RestController
public class HealthController {

    private final UserService userService;

    public HealthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/health")
    public Map<String, String> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("application", "ZeroPlate");
        response.put("message", "Backend is running successfully");
        return response;
    }

    @PreAuthorize("hasRole('ADMIN')")
@GetMapping("/api/users/count")
public long getUserCount(
        org.springframework.security.core.Authentication authentication) {

    System.out.println("USER: " + authentication.getName());
    System.out.println("AUTHORITIES: " + authentication.getAuthorities());

    return userService.getTotalUsers();
}
}