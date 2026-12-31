window.StudentVotingUI = (() => {
    async function getSavedVote(mealId, apiRequest) {
        try {
            const response = await apiRequest(
                `/meals/${encodeURIComponent(String(mealId))}/votes/me`
            );

            if (!response || !["YES", "NO"].includes(response.vote)) {
                throw new Error("The saved vote response was invalid.");
            }

            return response.vote;
        } catch (error) {
            if (error.status === 404 && error.message === "Vote not found") {
                return null;
            }

            throw error;
        }
    }

    function setSavedVote(meal, vote) {
        if (vote !== null && !["YES", "NO"].includes(vote)) {
            throw new Error("The saved vote response was invalid.");
        }

        meal.myVote = vote;
        meal.voteLoading = false;
        meal.voteLoadFailed = false;
        meal.voteError = "";
    }

    function setVoteLoadError(
        meal,
        message = "Couldn't check your saved response. Retry before voting."
    ) {
        meal.myVote = null;
        meal.voteLoading = false;
        meal.voteLoadFailed = true;
        meal.voteError = message;
    }

    function getFeedback(meal, votingState) {
        if (meal.voteLoading) {
            return "Checking your saved response…";
        }

        if (meal.voteLoadFailed) {
            return meal.voteError
                || "Couldn't check your saved response. Retry before voting.";
        }

        if (meal.myVote) {
            return `Saved: ${meal.myVote === "YES" ? "Yes, I'll eat" : "No, I won't"}.`;
        }

        if (votingState.key === "open") {
            return "Choose your response.";
        }

        if (votingState.key === "cancelled") {
            return "Voting is unavailable for this cancelled meal.";
        }

        if (votingState.key === "closed") {
            return "Voting is closed.";
        }

        return "Voting is unavailable because its status or deadline could not be verified.";
    }

    function renderPanel(meal, votingState) {
        const canVote = votingState.key === "open";
        const selectedVote = meal.voteLoading || meal.voteLoadFailed
            ? null
            : meal.myVote;
        const isDisabled = !canVote || meal.voteLoading
            || meal.voteLoadFailed || Boolean(meal.voteSaving);
        const feedbackState = meal.voteLoadFailed
            ? "error"
            : meal.myVote
                ? "saved"
                : meal.voteLoading
                    ? "loading"
                    : "instruction";

        const button = (vote, label) => {
            const selected = selectedVote === vote;
            return `
                <button class="vote-btn ${vote.toLowerCase()}${selected ? " selected" : ""}"
                        type="button" data-action="vote" data-vote="${vote}"
                        aria-pressed="${selected}"
                        ${isDisabled ? "disabled" : ""}>
                    <span class="vote-btn__label">${label}</span>
                    <span class="vote-btn__check" aria-hidden="true"${selected ? "" : " hidden"}>✓</span>
                </button>
            `;
        };

        return `
            <p class="vote-message ${feedbackState}"
               data-vote-message role="${meal.voteLoadFailed ? "alert" : "status"}"
               aria-live="${meal.voteLoadFailed ? "assertive" : "polite"}"
               aria-atomic="true" tabindex="-1">
                ${getFeedback(meal, votingState)}
            </p>
            ${canVote ? `
                <div class="vote-actions" aria-busy="${Boolean(meal.voteLoading || meal.voteSaving)}">
                    ${button("YES", "Yes, I'll eat")}
                    ${button("NO", "No, I won't")}
                </div>
            ` : ""}
            <button class="secondary-btn vote-retry ${meal.voteLoadFailed ? "" : "hidden"}"
                    type="button" data-action="retry-vote"
                    ${meal.voteLoadFailed ? "" : "hidden"}>
                Retry saved response check
            </button>
        `;
    }

    return Object.freeze({
        getSavedVote,
        setSavedVote,
        setVoteLoadError,
        renderPanel
    });
})();
