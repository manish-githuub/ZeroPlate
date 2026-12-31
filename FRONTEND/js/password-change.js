(function attachPasswordChangeUI(root) {
    const MIN_PASSWORD_LENGTH = 8;
    const MAX_PASSWORD_LENGTH = 72;

    function validate(values) {
        const {
            currentPassword,
            newPassword,
            confirmNewPassword
        } = values;

        if (![currentPassword, newPassword, confirmNewPassword]
            .every(value => typeof value === "string" && value.length > 0)) {
            return "Complete all password fields.";
        }

        if (newPassword.length < MIN_PASSWORD_LENGTH
            || newPassword.length > MAX_PASSWORD_LENGTH) {
            return "Use a new password between 8 and 72 characters.";
        }

        if (newPassword === currentPassword) {
            return "Your new password must differ from your current password.";
        }

        if (newPassword !== confirmNewPassword) {
            return "The new password confirmation does not match.";
        }

        return "";
    }

    async function submit(apiRequest, values) {
        const validationMessage = validate(values);
        if (validationMessage) {
            return { ok: false, message: validationMessage };
        }

        await apiRequest("/users/me/password", {
            method: "PUT",
            body: JSON.stringify(values)
        });
        return { ok: true };
    }

    root.PasswordChangeUI = { validate, submit };
})(window);
