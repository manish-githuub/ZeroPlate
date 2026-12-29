package com.zeroplate.dto;

import com.zeroplate.entity.VoteType;
import jakarta.validation.constraints.NotNull;

public class CastVoteRequest {

    @NotNull(message = "Vote is required")
    private VoteType vote;

    public VoteType getVote() {
        return vote;
    }

    public void setVote(VoteType vote) {
        this.vote = vote;
    }
}
