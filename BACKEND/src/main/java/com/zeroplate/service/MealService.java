
package com.zeroplate.service;

import com.zeroplate.dto.CreateMealRequest;
import com.zeroplate.dto.MealResponse;
import com.zeroplate.dto.UpdateMealRequest;
import com.zeroplate.entity.Meal;
import com.zeroplate.entity.MealStatus;
import com.zeroplate.entity.User;
import com.zeroplate.entity.UserRole;
import com.zeroplate.exception.DuplicateMealException;
import com.zeroplate.repository.MealRepository;
import com.zeroplate.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authorization.AuthorizationDeniedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MealService {

    private final MealRepository mealRepository;
    private final UserRepository userRepository;

    public MealService(
            MealRepository mealRepository,
            UserRepository userRepository
    ) {
        this.mealRepository = mealRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public MealResponse createMeal(CreateMealRequest request, String email) {

        User manager = getUser(email);
        verifyManager(manager);

        validateMealDetails(
                request.getMealDate(),
                request.getVotingDeadline()
        );

        if (mealRepository.existsByMealDateAndMealType(
                request.getMealDate(), request.getMealType())) {
            throw new DuplicateMealException(
                    "A meal of this type already exists for this date");
        }

        Meal meal = new Meal();
        meal.setTitle(request.getTitle());
        meal.setDescription(request.getDescription());
        meal.setMealDate(request.getMealDate());
        meal.setMealType(request.getMealType());
        meal.setVotingDeadline(request.getVotingDeadline());
        meal.setCreatedBy(manager);

        return new MealResponse(mealRepository.save(meal));
    }

    @Transactional
    public MealResponse updateMeal(
            Long id,
            UpdateMealRequest request,
            String email
    ) {
        Meal meal = getMealEntity(id);

        verifyMealOwner(meal, email);

        if (meal.getStatus() == MealStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Cancelled meals cannot be updated");
        }

        if (meal.getStatus() == MealStatus.CLOSED) {
            throw new IllegalArgumentException(
                    "Closed meals cannot be updated");
        }

        validateMealDetails(
                request.getMealDate(),
                request.getVotingDeadline()
        );

        boolean duplicate = mealRepository.existsByMealDateAndMealType(
                request.getMealDate(), request.getMealType()
        );

        if (duplicate && (
                !meal.getMealDate().equals(request.getMealDate())
                || meal.getMealType() != request.getMealType()
        )) {
            throw new DuplicateMealException(
                    "A meal of this type already exists for this date");
        }

        meal.setTitle(request.getTitle());
        meal.setDescription(request.getDescription());
        meal.setMealDate(request.getMealDate());
        meal.setMealType(request.getMealType());
        meal.setVotingDeadline(request.getVotingDeadline());

        return new MealResponse(mealRepository.save(meal));
    }

    @Transactional
    public MealResponse cancelMeal(Long id, String email) {

        Meal meal = getMealEntity(id);

        verifyMealOwner(meal, email);

        if (meal.getStatus() == MealStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Meal is already cancelled");
        }

        meal.setStatus(MealStatus.CANCELLED);

        return new MealResponse(mealRepository.save(meal));
    }

    @Transactional(readOnly = true)
    public MealResponse getMealById(Long id) {
        return new MealResponse(getMealEntity(id));
    }

    @Transactional(readOnly = true)
    public List<MealResponse> getAllMeals() {
        return mealRepository.findAll()
                .stream()
                .map(MealResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MealResponse> getMealsByDate(LocalDate date) {
        return mealRepository.findByMealDate(date)
                .stream()
                .map(MealResponse::new)
                .toList();
    }

    private Meal getMealEntity(Long id) {
        return mealRepository.findById(id)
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
                    "Only managers can manage meals");
        }
    }

    private void verifyMealOwner(Meal meal, String email) {
        if (!meal.getCreatedBy().getEmail().equalsIgnoreCase(email)) {
            throw new AuthorizationDeniedException(
                    "You can only modify meals created by you");
        }
    }

    private void validateMealDetails(
            LocalDate mealDate,
            LocalDateTime votingDeadline
    ) {
        if (mealDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Past meal date is not allowed");
        }

        if (!votingDeadline.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Voting deadline must be in the future");
        }

        if (votingDeadline.toLocalDate().isAfter(mealDate)) {
            throw new IllegalArgumentException(
                    "Voting deadline cannot be after the meal date");
        }
    }
}
