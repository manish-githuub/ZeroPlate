
package com.zeroplate.service;

import com.zeroplate.entity.Meal;
import com.zeroplate.entity.MealStatus;
import com.zeroplate.repository.MealRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class MealDeadlineScheduler {

    private final MealRepository mealRepository;

    public MealDeadlineScheduler(MealRepository mealRepository) {
        this.mealRepository = mealRepository;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void closeExpiredMeals() {

        List<Meal> expiredMeals =
                mealRepository.findByStatusAndVotingDeadlineBefore(
                        MealStatus.OPEN,
                        LocalDateTime.now()
                );

        for (Meal meal : expiredMeals) {
            meal.setStatus(MealStatus.CLOSED);
        }

        if (!expiredMeals.isEmpty()) {
            mealRepository.saveAll(expiredMeals);
        }
    }
}
