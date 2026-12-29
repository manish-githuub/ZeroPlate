package com.zeroplate.dto;

import com.zeroplate.entity.MealVote;
import com.zeroplate.entity.VoteType;

import java.time.LocalDateTime;

public class VoteResponse {

    private Long id;
    private Long mealId;
    private Long studentId;
    private VoteType vote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VoteResponse(MealVote mealVote) {
        this.id = mealVote.getId();
        this.mealId = mealVote.getMeal().getId();
        this.studentId = mealVote.getStudent().getId();
        this.vote = mealVote.getVote();
        this.createdAt = mealVote.getCreatedAt();
        this.updatedAt = mealVote.getUpdatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getMealId() {
        return mealId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public VoteType getVote() {
        return vote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}