
package com.zeroplate.controller;

import com.zeroplate.dto.CreateMealRequest;
import com.zeroplate.dto.MealResponse;
import com.zeroplate.dto.UpdateMealRequest;
import com.zeroplate.service.MealService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    // Create meal - MANAGER only
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<MealResponse> createMeal(
            @Valid @RequestBody CreateMealRequest request,
            Authentication authentication) {

        MealResponse response = mealService.createMeal(
                request,
                authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all meals or meals of a particular date
    @GetMapping
    public ResponseEntity<List<MealResponse>> getAllMeals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<MealResponse> meals = date == null
                ? mealService.getAllMeals()
                : mealService.getMealsByDate(date);

        return ResponseEntity.ok(meals);
    }

    // Get meal by ID
    @GetMapping("/{id}")
    public ResponseEntity<MealResponse> getMealById(
            @PathVariable Long id) {

        return ResponseEntity.ok(mealService.getMealById(id));
    }

    // Update meal - MANAGER only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<MealResponse> updateMeal(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMealRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                mealService.updateMeal(id, request, authentication.getName()));
    }

    // Cancel meal - MANAGER only
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<MealResponse> cancelMeal(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                mealService.cancelMeal(id, authentication.getName()));

    }
}
