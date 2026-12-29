
package com.zeroplate.controller;

import com.zeroplate.dto.CastVoteRequest;
import com.zeroplate.dto.VoteResponse;
import com.zeroplate.dto.VoteSummaryResponse;
import com.zeroplate.service.MealVoteService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meals/{mealId}/votes")
public class MealVoteController {

    private final MealVoteService voteService;

    public MealVoteController(MealVoteService voteService) {
        this.voteService = voteService;
    }

    // Cast or change vote - STUDENT only
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<VoteResponse> castVote(
            @PathVariable Long mealId,
            @Valid @RequestBody CastVoteRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                voteService.castVote(
                        mealId,
                        request,
                        authentication.getName()
                )
        );
    }

    // Get own vote - STUDENT only
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<VoteResponse> getMyVote(
            @PathVariable Long mealId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                voteService.getMyVote(
                        mealId,
                        authentication.getName()
                )
        );
    }

    // Get voting summary - MANAGER only
    @GetMapping("/summary")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<VoteSummaryResponse> getVoteSummary(
            @PathVariable Long mealId
    ) {
        return ResponseEntity.ok(
                voteService.getVoteSummary(mealId)
        );
    }
}
