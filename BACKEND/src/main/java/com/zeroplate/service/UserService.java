
package com.zeroplate.service;

import com.zeroplate.dto.UserRegistrationRequest;
import com.zeroplate.dto.UserResponse;
import com.zeroplate.dto.ChangePasswordRequest;
import com.zeroplate.entity.User;
import com.zeroplate.entity.UserRole;
import com.zeroplate.exception.DuplicateEmailException;
import com.zeroplate.repository.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Authenticated user not found"));

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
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

    @Transactional
    public void changePassword(
            String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(
                        "Authenticated user not found"));

        if (!passwordEncoder.matches(
                request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException(
                    "Current password is incorrect");
        }

        if (!request.getNewPassword()
                .equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException(
                    "New password confirmation does not match");
        }

        if (passwordEncoder.matches(
                request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "New password must differ from the current password");
        }

        user.changePasswordHash(
                passwordEncoder.encode(request.getNewPassword()));
    }
}
