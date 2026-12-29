
package com.zeroplate.repository;

import com.zeroplate.entity.Meal;
import com.zeroplate.entity.MealStatus;
import com.zeroplate.entity.MealType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MealRepository extends JpaRepository<Meal, Long> {

    boolean existsByMealDateAndMealType(
            LocalDate mealDate,
            MealType mealType
    );

    List<Meal> findByMealDate(LocalDate mealDate);

    List<Meal> findByMealDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<Meal> findTop5ByMealTypeAndMealDateBeforeAndStatusOrderByMealDateDesc(
            MealType mealType,
            LocalDate mealDate,
            MealStatus status
    );

    List<Meal> findByStatusAndVotingDeadlineBefore(
            MealStatus status,
            LocalDateTime deadline
    );
}
