
package com.zeroplate.service;

import com.zeroplate.dto.AttendanceResponse;
import com.zeroplate.dto.CreateAttendanceRequest;
import com.zeroplate.dto.FoodConsumptionRequest;
import com.zeroplate.dto.FoodConsumptionResponse;
import com.zeroplate.entity.*;
import com.zeroplate.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authorization.AuthorizationDeniedException;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MealOperationsService {

    private final MealRepository mealRepository;
    private final UserRepository userRepository;
    private final MealAttendanceRepository attendanceRepository;
    private final FoodConsumptionRepository consumptionRepository;

    public MealOperationsService(
            MealRepository mealRepository,
            UserRepository userRepository,
            MealAttendanceRepository attendanceRepository,
            FoodConsumptionRepository consumptionRepository
    ) {
        this.mealRepository = mealRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
        this.consumptionRepository = consumptionRepository;
    }

    @Transactional
    public AttendanceResponse markAttendance(
            Long mealId,
            CreateAttendanceRequest request,
            String managerEmail
    ) {
        Meal meal = getMeal(mealId);
        User manager = getUser(managerEmail);

        verifyManager(manager);
        verifyMealOwner(meal, managerEmail);
        verifyMealNotCancelled(meal);

        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new NoSuchElementException("Student not found"));

        if (student.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException(
                    "Attendance can only be marked for students");
        }

        MealAttendance attendance = attendanceRepository
                .findByMealIdAndStudentId(mealId, student.getId())
                .orElseGet(MealAttendance::new);

        attendance.setMeal(meal);
        attendance.setStudent(student);
        attendance.setStatus(request.getStatus());
        attendance.setMarkedBy(manager);

        return new AttendanceResponse(
                attendanceRepository.save(attendance));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendance(
            Long mealId,
            String managerEmail
    ) {
        Meal meal = getMeal(mealId);

        verifyMealOwner(meal, managerEmail);

        return attendanceRepository.findByMealId(mealId)
                .stream()
                .map(AttendanceResponse::new)
                .toList();
    }

    @Transactional
    public FoodConsumptionResponse recordConsumption(
            Long mealId,
            FoodConsumptionRequest request,
            String managerEmail
    ) {
        Meal meal = getMeal(mealId);
        User manager = getUser(managerEmail);

        verifyManager(manager);
        verifyMealOwner(meal, managerEmail);
        verifyMealNotCancelled(meal);

        int prepared = request.getPreparedServings();
        int leftover = request.getLeftoverServings();

        if (leftover > prepared) {
            throw new IllegalArgumentException(
                    "Leftover servings cannot exceed prepared servings");
        }

        FoodConsumption consumption = consumptionRepository
                .findByMealId(mealId)
                .orElseGet(FoodConsumption::new);

        consumption.setMeal(meal);
        consumption.setPreparedServings(prepared);
        consumption.setLeftoverServings(leftover);
        consumption.setRecordedBy(manager);

        return new FoodConsumptionResponse(
                consumptionRepository.save(consumption));
    }

    @Transactional(readOnly = true)
    public FoodConsumptionResponse getConsumption(
            Long mealId,
            String managerEmail
    ) {
        Meal meal = getMeal(mealId);

        verifyMealOwner(meal, managerEmail);

        FoodConsumption consumption = consumptionRepository
                .findByMealId(mealId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Consumption record not found"));

        return new FoodConsumptionResponse(consumption);
    }

    private Meal getMeal(Long mealId) {
        return mealRepository.findById(mealId)
                .orElseThrow(() ->
                        new NoSuchElementException("Meal not found"));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new NoSuchElementException("User not found"));
    }

    private void verifyManager(User user) {
        if (user.getRole() != UserRole.MANAGER) {
            throw new AuthorizationDeniedException(
                    "Only managers can manage meal operations");
        }
    }

    private void verifyMealOwner(Meal meal, String email) {
        if (!meal.getCreatedBy().getEmail().equalsIgnoreCase(email)) {
            throw new AuthorizationDeniedException(
                    "You can only manage records for your own meals");
        }
    }

    private void verifyMealNotCancelled(Meal meal) {
        if (meal.getStatus() == MealStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Cannot manage records for a cancelled meal");
        }
    }
}
