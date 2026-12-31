package com.zeroplate.controller;

import com.zeroplate.dto.UserRegistrationRequest;
import com.zeroplate.dto.UserResponse;
import com.zeroplate.dto.ChangePasswordRequest;
import com.zeroplate.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {

        return userService.registerUser(request);
    }

    @GetMapping("/students")
    @PreAuthorize("hasRole('MANAGER')")
    public List<UserResponse> getStudents() {
        return userService.getStudents();
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(
            Authentication authentication) {
        return userService.getCurrentUser(authentication.getName());
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(authentication.getName(), request);
    }
}