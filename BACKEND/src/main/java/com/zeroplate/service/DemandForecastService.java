
package com.zeroplate.service;

import com.zeroplate.dto.ForecastResponse;
import com.zeroplate.entity.*;
import com.zeroplate.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authorization.AuthorizationDeniedException;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DemandForecastService {

    private static final double SAFETY_BUFFER = 1.05;
    private static final double COLD_START_BUFFER = 1.10;

    private final MealRepository mealRepository;
    private final MealVoteRepository voteRepository;
    private final FoodConsumptionRepository consumptionRepository;
    private final MealAttendanceRepository attendanceRepository;

    public DemandForecastService(
            MealRepository mealRepository,
            MealVoteRepository voteRepository,
            FoodConsumptionRepository consumptionRepository,
            MealAttendanceRepository attendanceRepository
    ) {
        this.mealRepository = mealRepository;
        this.voteRepository = voteRepository;
        this.consumptionRepository = consumptionRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @Transactional(readOnly = true)
    public ForecastResponse generateForecast(
            Long mealId,
            String managerEmail
    ) {

        Meal targetMeal = mealRepository.findById(mealId)
                .orElseThrow(() ->
                        new NoSuchElementException("Meal not found"));

        if (!targetMeal.getCreatedBy().getEmail()
                .equalsIgnoreCase(managerEmail)) {
            throw new AuthorizationDeniedException(
                    "You can only forecast your own meals");
        }

        if (targetMeal.getStatus() != MealStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Forecast is only available for open meals");
        }

        long yesVotes = voteRepository.countByMealIdAndVote(
                mealId, VoteType.YES);

        List<Meal> historicalMeals =
                mealRepository
                .findTop5ByMealTypeAndMealDateBeforeAndStatusOrderByMealDateDesc(
                        targetMeal.getMealType(),
                        targetMeal.getMealDate(),
                        MealStatus.CLOSED
                );

        long totalPresent = 0;
        long totalAttendance = 0;
        long totalConsumed = 0;
        int mealsUsed = 0;

        for (Meal historicalMeal : historicalMeals) {

            var consumption = consumptionRepository
                    .findByMealId(historicalMeal.getId());

            if (consumption.isEmpty()) {
                continue;
            }

            long present = attendanceRepository
                    .countByMealIdAndStatus(
                            historicalMeal.getId(),
                            AttendanceStatus.PRESENT);

            long absent = attendanceRepository
                    .countByMealIdAndStatus(
                            historicalMeal.getId(),
                            AttendanceStatus.ABSENT);

            long attendance = present + absent;

            if (attendance == 0 || present == 0) {
                continue;
            }

            totalPresent += present;
            totalAttendance += attendance;
            totalConsumed += consumption.get().getConsumedServings();

            mealsUsed++;
        }

        double ratio;
        int predictedServings;
        String recommendation;

        if (mealsUsed == 0 || totalAttendance == 0) {

            ratio = 0.0;

            predictedServings = (int) Math.ceil(
                    yesVotes * COLD_START_BUFFER);

            recommendation =
                    "Cold-start estimate: historical attendance data unavailable";

        } else {

            double attendanceRatio =
                    (double) totalPresent / totalAttendance;

            double consumptionPerPresent =
                    (double) totalConsumed / totalPresent;

            ratio = attendanceRatio * consumptionPerPresent;

            predictedServings = (int) Math.ceil(
                    yesVotes * ratio * SAFETY_BUFFER);

            recommendation =
                    "Attendance and actual consumption-based forecast";
        }

        return new ForecastResponse(
                mealId,
                targetMeal.getMealType().name(),
                yesVotes,
                mealsUsed,
                Math.round(ratio * 10000.0) / 10000.0,
                predictedServings,
                recommendation
        );
    }
}
