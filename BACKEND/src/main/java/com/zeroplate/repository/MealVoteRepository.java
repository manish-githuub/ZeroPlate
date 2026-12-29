package com.zeroplate.repository;

import com.zeroplate.entity.MealVote;
import com.zeroplate.entity.VoteType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MealVoteRepository extends JpaRepository<MealVote, Long> {

    Optional<MealVote> findByMealIdAndStudentId(Long mealId, Long studentId);

    long countByMealIdAndVote(Long mealId, VoteType vote);
}