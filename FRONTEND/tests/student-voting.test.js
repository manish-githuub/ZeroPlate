const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");
const test = require("node:test");

const frontendRoot = path.resolve(__dirname, "..");
const votingSource = fs.readFileSync(
    path.join(frontendRoot, "js/student-voting.js"),
    "utf8"
);
const appSource = fs.readFileSync(
    path.join(frontendRoot, "js/app.js"),
    "utf8"
);
const cssSource = fs.readFileSync(
    path.join(frontendRoot, "css/style.css"),
    "utf8"
);

const context = { window: {} };
vm.runInNewContext(votingSource, context);
const votingUI = context.window.StudentVotingUI;

function openMeal(overrides = {}) {
    return {
        myVote: null,
        voteLoading: false,
        voteLoadFailed: false,
        voteSaving: false,
        voteError: "",
        ...overrides
    };
}

const openVoting = { key: "open", label: "Voting open" };

test("initial no-vote state leaves both options neutral and unselected", () => {
    const meal = openMeal();
    const markup = votingUI.renderPanel(meal, openVoting);

    assert.equal((markup.match(/aria-pressed="false"/g) || []).length, 2);
    assert.equal((markup.match(/class="vote-btn [^"]* selected/g) || []).length, 0);
    assert.match(markup, /Choose your response\./);
    assert.match(cssSource, /\.student-meal-card \.vote-btn\.yes,[\s\S]*?background: var\(--surface-muted\);/);
    assert.match(cssSource, /\.student-meal-card \.vote-btn\.selected \{[\s\S]*?background: var\(--brand\);[\s\S]*?color: var\(--on-brand\);/);
});

test("saved YES and NO states select exactly their matching options", () => {
    for (const [vote, other] of [["YES", "NO"], ["NO", "YES"]]) {
        const meal = openMeal();
        votingUI.setSavedVote(meal, vote);
        const markup = votingUI.renderPanel(meal, openVoting);

        assert.match(markup, new RegExp(`vote-btn ${vote.toLowerCase()} selected`));
        assert.match(markup, new RegExp(`data-vote="${vote}"[\\s\\S]*?aria-pressed="true"`));
        assert.match(markup, new RegExp(`data-vote="${other}"[\\s\\S]*?aria-pressed="false"`));
        assert.match(markup, /class="vote-btn__check" aria-hidden="true">✓/);
        assert.match(markup, /Saved: /);
        assert.doesNotMatch(markup, /<button[^>]*data-vote="(?:YES|NO)"[^>]*disabled/);
    }
});

test("saved response can be changed and restored by a fresh saved-vote request", async () => {
    const savedVotes = new Map();
    const apiRequest = async endpoint => {
        const mealId = endpoint.match(/\/meals\/([^/]+)\/votes\/me$/)?.[1];
        if (!savedVotes.has(mealId)) {
            const error = new Error("Vote not found");
            error.status = 404;
            throw error;
        }
        return { vote: savedVotes.get(mealId) };
    };

    const meal = openMeal();
    votingUI.setSavedVote(
        meal,
        await votingUI.getSavedVote(42, apiRequest)
    );
    assert.match(votingUI.renderPanel(meal, openVoting), /Choose your response\./);

    savedVotes.set("42", "YES");
    votingUI.setSavedVote(
        meal,
        await votingUI.getSavedVote(42, apiRequest)
    );
    assert.match(votingUI.renderPanel(meal, openVoting), /data-vote="YES"[\s\S]*?aria-pressed="true"/);

    savedVotes.set("42", "NO");
    const refreshedMeal = openMeal();
    votingUI.setSavedVote(
        refreshedMeal,
        await votingUI.getSavedVote(42, apiRequest)
    );
    const refreshedMarkup = votingUI.renderPanel(refreshedMeal, openVoting);
    assert.match(refreshedMarkup, /data-vote="NO"[\s\S]*?aria-pressed="true"/);
    assert.match(appSource, /StudentVotingUI\.getSavedVote\(\s*meal\.id/);
});

test("saved-vote API failures stay unknown, disable voting, and offer retry", async () => {
    const meal = openMeal();
    const failure = new Error("Network unavailable");
    failure.status = 503;

    await assert.rejects(
        votingUI.getSavedVote(42, async () => { throw failure; }),
        /Network unavailable/
    );
    votingUI.setVoteLoadError(meal);

    const markup = votingUI.renderPanel(meal, openVoting);
    assert.doesNotMatch(markup, /class="vote-btn (?:yes|no) selected/);
    assert.match(markup, /aria-pressed="false"/);
    assert.match(markup, /disabled/);
    assert.match(markup, /Couldn't check your saved response/);
    assert.match(markup, /data-action="retry-vote"/);
    assert.match(appSource, /if \(!meal \|\| !canVote\(meal\) \|\| meal\.voteLoadFailed \|\| meal\.voteSaving\)/);
    assert.match(appSource, /method: "POST",\s*body: JSON\.stringify\(\{ vote: selectedVote \}\)/);
});

test("vote save failure does not claim success and asks the student to recheck", () => {
    const meal = openMeal({ myVote: "YES" });
    votingUI.setVoteLoadError(
        meal,
        "Couldn't confirm your response was saved. Check your saved response before trying again."
    );
    const markup = votingUI.renderPanel(meal, openVoting);

    assert.doesNotMatch(markup, /class="vote-btn yes selected/);
    assert.match(markup, /Couldn't confirm your response was saved/);
    assert.match(markup, /data-action="retry-vote"/);
});

test("initial saved-vote loading shows neutral disabled choices without assuming a vote", () => {
    const meal = openMeal({ voteLoading: true });
    const markup = votingUI.renderPanel(meal, openVoting);

    assert.match(markup, /Checking your saved response…/);
    assert.equal((markup.match(/aria-pressed="false"/g) || []).length, 2);
    assert.equal((markup.match(/class="vote-btn [^"]* selected/g) || []).length, 0);
    assert.equal((markup.match(/disabled/g) || []).length, 2);
});

test("voting controls retain visible keyboard focus and touch-friendly sizing", () => {
    assert.match(cssSource, /\.student-meal-card \.vote-btn:focus-visible \{\s*outline: 3px solid var\(--text-primary\);/);
    assert.match(cssSource, /\.student-meal-card \.vote-btn \{[\s\S]*?min-height: 48px;/);
});
