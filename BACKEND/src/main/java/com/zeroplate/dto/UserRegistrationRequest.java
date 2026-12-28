
package com.zeroplate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRegistrationRequest {

    @NotBlank
    @Size(min = 2, max = 100)
    private String fullName;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 72)
    private String password;

    // Getters and Setters

    public String getFullName() {
    return fullName;
}

public String getEmail() {
    return email;
}

public String getPassword() {
    return password;
}

public void setFullName(String fullName) {
    this.fullName = fullName;
}

public void setEmail(String email) {
    this.email = email;
}

public void setPassword(String password) {
    this.password = password;
}
}
