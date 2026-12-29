
package com.zeroplate.controller;

import com.zeroplate.dto.ForecastResponse;
import com.zeroplate.service.DemandForecastService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meals")
public class DemandForecastController {

    private final DemandForecastService forecastService;

    public DemandForecastController(
            DemandForecastService forecastService
    ) {
        this.forecastService = forecastService;
    }

    @GetMapping("/{mealId}/forecast")
    @PreAuthorize("hasRole('MANAGER')")
    public ForecastResponse getForecast(
            @PathVariable Long mealId,
            Authentication authentication
    ) {
        return forecastService.generateForecast(
                mealId,
                authentication.getName()
        );
    }
}
