package com.zeroplate.dto;

public class VoteSummaryResponse {

    private Long mealId;
    private long yesVotes;
    private long noVotes;
    private long totalVotes;

    public VoteSummaryResponse(
            Long mealId,
            long yesVotes,
            long noVotes
    ) {
        this.mealId = mealId;
        this.yesVotes = yesVotes;
        this.noVotes = noVotes;
        this.totalVotes = yesVotes + noVotes;
    }

    public Long getMealId() {
        return mealId;
    }

    public long getYesVotes() {
        return yesVotes;
    }

    public long getNoVotes() {
        return noVotes;
    }

    public long getTotalVotes() {
        return totalVotes;
    }
}