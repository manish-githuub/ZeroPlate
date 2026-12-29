
package com.zeroplate.repository;

import java.util.List;
import java.util.Optional;
import com.zeroplate.entity.User;
import com.zeroplate.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    List<User> findAllByRole(UserRole role);
}
