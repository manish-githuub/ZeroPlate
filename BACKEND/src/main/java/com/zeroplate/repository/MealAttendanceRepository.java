
package com.zeroplate.repository;

import com.zeroplate.entity.MealAttendance;
import com.zeroplate.entity.AttendanceStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MealAttendanceRepository
        extends JpaRepository<MealAttendance, Long> {

    Optional<MealAttendance> findByMealIdAndStudentId(
            Long mealId, Long studentId);

    List<MealAttendance> findByMealId(Long mealId);

    long countByMealIdAndStatus(
            Long mealId, AttendanceStatus status);
}
