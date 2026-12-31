const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");
const test = require("node:test");

const frontendRoot = path.resolve(__dirname, "..");
const read = relativePath => fs.readFileSync(
    path.join(frontendRoot, relativePath),
    "utf8"
);

function sectionEndForId(html, id) {
    const openingTag = new RegExp(
        `<section\\b(?=[^>]*\\bid="${id}")[^>]*>`,
        "i"
    ).exec(html);
    assert.ok(openingTag, `Missing section ${id}`);

    const sectionTags = /<\/?section\b[^>]*>/gi;
    sectionTags.lastIndex = openingTag.index;
    let depth = 0;
    let match;
    while ((match = sectionTags.exec(html))) {
        depth += match[0].startsWith("</") ? -1 : 1;
        if (depth === 0) {
            return sectionTags.lastIndex;
        }
    }
    throw new Error(`Section ${id} is not closed`);
}

const context = { window: {} };
vm.runInNewContext(read("js/password-change.js"), context);
const passwordChange = context.window.PasswordChangeUI;

const validValues = {
    currentPassword: "CurrentPass@123",
    newPassword: "NewPassword@456",
    confirmNewPassword: "NewPassword@456"
};

test("validates missing, weak, same and mismatched password values", () => {
    assert.match(passwordChange.validate({
        ...validValues,
        confirmNewPassword: ""
    }), /Complete all password fields/);
    assert.match(passwordChange.validate({
        ...validValues,
        newPassword: "short",
        confirmNewPassword: "short"
    }), /between 8 and 72/);
    assert.match(passwordChange.validate({
        ...validValues,
        newPassword: validValues.currentPassword,
        confirmNewPassword: validValues.currentPassword
    }), /differ from your current password/);
    assert.match(passwordChange.validate({
        ...validValues,
        confirmNewPassword: "DifferentPass@456"
    }), /confirmation does not match/);
    assert.equal(passwordChange.validate(validValues), "");
});

test("submits valid fields to the authenticated password endpoint", async () => {
    let request;
    const result = await passwordChange.submit(
        async (...args) => { request = args; },
        validValues
    );

    assert.equal(result.ok, true);
    assert.equal(request[0], "/users/me/password");
    assert.equal(request[1].method, "PUT");
    assert.deepEqual(JSON.parse(request[1].body), validValues);
});

test("invalid values never call the API and API failures propagate", async () => {
    let calls = 0;
    const invalid = await passwordChange.submit(
        async () => { calls += 1; },
        { ...validValues, confirmNewPassword: "no-match" }
    );
    assert.equal(invalid.ok, false);
    assert.match(invalid.message, /confirmation does not match/);
    assert.equal(calls, 0);

    await assert.rejects(
        passwordChange.submit(async () => {
            throw new Error("Request failed");
        }, validValues),
        /Request failed/
    );
});

test("change password form provides accessible feedback and saving/success/failure states", () => {
    const html = read("index.html");
    const app = read("js/app.js");
    const css = read("css/style.css");

    assert.match(html, /id="changePasswordDialog"[\s\S]*?aria-labelledby="changePasswordTitle"/);
    assert.match(html, /id="currentPassword"[\s\S]*?autocomplete="current-password"/);
    assert.match(html, /id="newPassword"[\s\S]*?minlength="8"[\s\S]*?maxlength="72"/);
    assert.match(html, /id="confirmNewPassword"[\s\S]*?autocomplete="new-password"/);
    assert.match(html, /id="changePasswordMessage"[\s\S]*?role="status"[\s\S]*?aria-live="polite"/);
    assert.match(app, /function setPasswordChangeSaving\(isSaving\)/);
    assert.match(app, /setAttribute\("aria-busy", String\(isSaving\)\)/);
    assert.match(app, /setChangePasswordFeedback\("Updating your password…", "pending"\)/);
    assert.match(app, /Password changed\. Sign in again with your new password\./);
    assert.match(app, /Current password is incorrect, or your session has expired/);
    assert.match(app, /catch \(error\) \{[\s\S]*?We couldn't update your password/);
    assert.match(css, /\.change-password-dialog \.form-group input:focus-visible/);
});

test("change password trigger is wired and dialog is outside hidden role sections", () => {
    const html = read("index.html");
    const app = read("js/app.js");
    const helperScript = html.indexOf('<script src="js/password-change.js">');
    const appScript = html.indexOf('<script src="js/app.js">');
    const dialogIndex = html.indexOf('<dialog id="changePasswordDialog"');

    assert.equal((html.match(/id="changePasswordButton"/g) || []).length, 1);
    assert.equal((html.match(/id="changePasswordDialog"/g) || []).length, 1);
    assert.ok(
        dialogIndex > sectionEndForId(html, "dashboardSection"),
        "Dialog must not inherit the hidden dashboard state"
    );
    assert.ok(
        dialogIndex > sectionEndForId(html, "managerDashboard"),
        "Dialog must not be hidden for Student accounts"
    );
    assert.ok(helperScript >= 0 && helperScript < appScript);
    assert.match(app, /changePasswordButton\.addEventListener\("click",[\s\S]*?changePasswordDialog\.showModal\(\)/);
    assert.match(app, /changePasswordDialog\.addEventListener\("close",[\s\S]*?profileButton\.focus\(\)/);
});
