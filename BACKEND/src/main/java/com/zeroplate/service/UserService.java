
package com.zeroplate.service;

import com.zeroplate.dto.UserResponse;
import com.zeroplate.dto.UserRegistrationRequest;
import com.zeroplate.dto.UserResponse;
import com.zeroplate.entity.User;
import com.zeroplate.entity.UserRole;
import com.zeroplate.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public long getTotalUsers() {
        return userRepository.count();
    }

    public UserResponse registerUser(UserRegistrationRequest request) {

    String email = request.getEmail().trim().toLowerCase();

    if (userRepository.existsByEmail(email)) {
        throw new IllegalArgumentException("Email already registered");
    }

    String hashedPassword = passwordEncoder.encode(request.getPassword());

    User user = new User(
        request.getFullName().trim(),
        email,
        hashedPassword,
        UserRole.STUDENT
    );

    User savedUser = userRepository.save(user);

    return new UserResponse(
        savedUser.getId(),
        savedUser.getFullName(),
        savedUser.getEmail(),
        savedUser.getRole()
    );
}
}
