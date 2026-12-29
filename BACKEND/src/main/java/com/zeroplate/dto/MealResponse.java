
package com.zeroplate.dto;

import com.zeroplate.entity.Meal;
import com.zeroplate.entity.MealStatus;
import com.zeroplate.entity.MealType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MealResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDate mealDate;
    private MealType mealType;
    private LocalDateTime votingDeadline;
    private MealStatus status;
    private Long createdById;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MealResponse(Meal meal) {
        this.id = meal.getId();
        this.title = meal.getTitle();
        this.description = meal.getDescription();
        this.mealDate = meal.getMealDate();
        this.mealType = meal.getMealType();
        this.votingDeadline = meal.getVotingDeadline();
        this.status = meal.getStatus();
        this.createdById = meal.getCreatedBy().getId();
        this.createdAt = meal.getCreatedAt();
        this.updatedAt = meal.getUpdatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getMealDate() {
        return mealDate;
    }

    public MealType getMealType() {
        return mealType;
    }

    public LocalDateTime getVotingDeadline() {
        return votingDeadline;
    }

    public MealStatus getStatus() {
        return status;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
