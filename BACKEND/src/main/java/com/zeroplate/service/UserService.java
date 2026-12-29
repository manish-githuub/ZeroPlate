
package com.zeroplate.service;

import com.zeroplate.dto.UserRegistrationRequest;
import com.zeroplate.dto.UserResponse;
import com.zeroplate.entity.User;
import com.zeroplate.entity.UserRole;
import com.zeroplate.exception.DuplicateEmailException;
import com.zeroplate.repository.UserRepository;

import java.util.List;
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

    public UserResponse registerUser(UserRegistrationRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "Email already registered");
        }

        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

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

    public long getTotalUsers() {
        return userRepository.count();
    }

    public List<UserResponse> getStudents() {
        return userRepository.findAllByRole(UserRole.STUDENT)
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole()))
                .toList();
    }
}
