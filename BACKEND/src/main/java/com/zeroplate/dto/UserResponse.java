package com.zeroplate.dto;

import com.zeroplate.entity.UserRole;

public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private UserRole role;

    public UserResponse(Long id, String fullName, String email, UserRole role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }
}