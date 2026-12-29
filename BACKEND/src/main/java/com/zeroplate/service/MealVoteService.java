
package com.zeroplate.service;

import com.zeroplate.dto.CastVoteRequest;
import com.zeroplate.dto.VoteResponse;
import com.zeroplate.dto.VoteSummaryResponse;
import com.zeroplate.entity.*;
import com.zeroplate.repository.MealRepository;
import com.zeroplate.repository.MealVoteRepository;
import com.zeroplate.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
public class MealVoteService {

    private final MealVoteRepository voteRepository;
    private final MealRepository mealRepository;
    private final UserRepository userRepository;

    public MealVoteService(
            MealVoteRepository voteRepository,
            MealRepository mealRepository,
            UserRepository userRepository
    ) {
        this.voteRepository = voteRepository;
        this.mealRepository = mealRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public VoteResponse castVote(
            Long mealId,
            CastVoteRequest request,
            String email
    ) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() ->
                        new NoSuchElementException("Meal not found"));

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new NoSuchElementException("User not found"));

        if (student.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException(
                    "Only students can cast votes");
        }

        if (meal.getStatus() != MealStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Voting is not open for this meal");
        }

        if (!meal.getVotingDeadline().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Voting deadline has passed");
        }

        var existingVote = voteRepository.findByMealIdAndStudentId(
                mealId, student.getId());

        MealVote vote;

        if (existingVote.isPresent()) {
            vote = existingVote.get();
        } else {
            vote = new MealVote();
            vote.setMeal(meal);
            vote.setStudent(student);
        }

        vote.setVote(request.getVote());

        return new VoteResponse(voteRepository.save(vote));
    }

    @Transactional(readOnly = true)
    public VoteResponse getMyVote(Long mealId, String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new NoSuchElementException("User not found"));

        if (student.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException(
                    "Only students can view their votes");
        }

        mealRepository.findById(mealId)
                .orElseThrow(() ->
                        new NoSuchElementException("Meal not found"));

        MealVote vote = voteRepository
                .findByMealIdAndStudentId(mealId, student.getId())
                .orElseThrow(() ->
                        new NoSuchElementException("Vote not found"));

        return new VoteResponse(vote);
    }

    @Transactional(readOnly = true)
    public VoteSummaryResponse getVoteSummary(Long mealId) {

        if (!mealRepository.existsById(mealId)) {
            throw new NoSuchElementException("Meal not found");
        }

        long yesVotes = voteRepository.countByMealIdAndVote(
                mealId, VoteType.YES);

        long noVotes = voteRepository.countByMealIdAndVote(
                mealId, VoteType.NO);

        return new VoteSummaryResponse(mealId, yesVotes, noVotes);
    }
}
