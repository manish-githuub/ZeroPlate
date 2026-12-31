
package com.zeroplate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    public User() {
}


    public User(String fullName, String email, String passwordHash, UserRole role) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "token_version", nullable = false)
    private Integer tokenVersion = 0;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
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

public String getPasswordHash() {
    return passwordHash;
}

public UserRole getRole() {
    return role;
}

public int getTokenVersion() {
    return tokenVersion == null ? 0 : tokenVersion;
}

public void changePasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
    tokenVersion = getTokenVersion() + 1;
}

public LocalDateTime getCreatedAt() {
    return createdAt;
}
}
