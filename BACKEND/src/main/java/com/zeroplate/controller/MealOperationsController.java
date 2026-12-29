
package com.zeroplate.controller;

import com.zeroplate.dto.AttendanceResponse;
import com.zeroplate.dto.CreateAttendanceRequest;
import com.zeroplate.dto.FoodConsumptionRequest;
import com.zeroplate.dto.FoodConsumptionResponse;
import com.zeroplate.service.MealOperationsService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meals/{mealId}")
public class MealOperationsController {

    private final MealOperationsService operationsService;

    public MealOperationsController(
            MealOperationsService operationsService
    ) {
        this.operationsService = operationsService;
    }

    @PostMapping("/attendance")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.OK)
    public AttendanceResponse markAttendance(
            @PathVariable Long mealId,
            @Valid @RequestBody CreateAttendanceRequest request,
            Authentication authentication
    ) {
        return operationsService.markAttendance(
                mealId, request, authentication.getName());
    }

    @GetMapping("/attendance")
    @PreAuthorize("hasRole('MANAGER')")
    public List<AttendanceResponse> getAttendance(
            @PathVariable Long mealId,
            Authentication authentication
    ) {
        return operationsService.getAttendance(
        mealId, authentication.getName());
    }

    @PostMapping("/consumption")
    @PreAuthorize("hasRole('MANAGER')")
    public FoodConsumptionResponse recordConsumption(
            @PathVariable Long mealId,
            @Valid @RequestBody FoodConsumptionRequest request,
            Authentication authentication
    ) {
        return operationsService.recordConsumption(
                mealId, request, authentication.getName());
    }

    @GetMapping("/consumption")
    @PreAuthorize("hasRole('MANAGER')")
    public FoodConsumptionResponse getConsumption(
            @PathVariable Long mealId,
            Authentication authentication
    ) {
        return operationsService.getConsumption(
        mealId, authentication.getName());
    }
}
