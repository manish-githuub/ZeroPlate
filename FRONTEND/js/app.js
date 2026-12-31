
const configuredApiBaseUrl =
    document.querySelector('meta[name="zeroplate-api-base-url"]')
        ?.content.trim();
const apiProtocol = window.location.protocol === "https:" ? "https:" : "http:";
const API_BASE_URL = configuredApiBaseUrl
    || `${apiProtocol}//${window.location.hostname || "localhost"}:8080/api`;
const TOKEN_KEY = "zeroplate-token";

// Elements
const themeToggle = document.getElementById("themeToggle");
const themeIcon = document.getElementById("themeIcon");
const accountThemeToggle = document.getElementById("accountThemeToggle");
const accountThemeIcon = document.getElementById("accountThemeIcon");
const accountThemeLabel = document.getElementById("accountThemeLabel");
const brandLink = document.getElementById("brandLink");
const appRoot = document.querySelector(".app");
const seasonalBanner = document.getElementById("seasonalBanner");
const seasonalGreeting = document.getElementById("seasonalGreeting");
const accountControl = document.getElementById("accountControl");
const accountMenu = document.getElementById("accountMenu");
const accountName = document.getElementById("accountName");
const accountEmail = document.getElementById("accountEmail");
const accountRole = document.getElementById("accountRole");
const changePasswordButton = document.getElementById("changePasswordButton");
const changePasswordDialog = document.getElementById("changePasswordDialog");
const changePasswordForm = document.getElementById("changePasswordForm");
const currentPasswordInput = document.getElementById("currentPassword");
const newPasswordInput = document.getElementById("newPassword");
const confirmNewPasswordInput = document.getElementById("confirmNewPassword");
const changePasswordMessage = document.getElementById("changePasswordMessage");
const submitPasswordChange = document.getElementById("submitPasswordChange");
const cancelPasswordChange = document.getElementById("cancelPasswordChange");

const authSection = document.getElementById("authSection");
const dashboardSection = document.getElementById("dashboardSection");
const authForm = document.getElementById("authForm");

const authTitle = document.getElementById("authTitle");
const authSubtitle = document.getElementById("authSubtitle");
const authSubmit = document.getElementById("authSubmit");
const authMessage = document.getElementById("authMessage");

const nameGroup = document.getElementById("nameGroup");
const fullNameInput = document.getElementById("fullName");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const passwordToggle = document.getElementById("passwordToggle");

const switchText = document.getElementById("switchText");
const switchAuth = document.getElementById("switchAuth");

const welcomeTitle = document.getElementById("welcomeTitle");
const profileButton = document.getElementById("profileButton");
const profileInitial = document.getElementById("profileInitial");
const logoutButton = document.getElementById("logoutButton");
const bottomNav = document.getElementById("bottomNav");

const studentDashboard = document.getElementById("studentDashboard");
const otherRoleDashboard = document.getElementById("otherRoleDashboard");
const roleTitle = document.getElementById("roleTitle");
const roleMessage = document.getElementById("roleMessage");


const managerDashboard = document.getElementById("managerDashboard");
const managerMealForm = document.getElementById("managerMealForm");
const managerMealTitle = document.getElementById("managerMealTitle");
const managerMealDescription = document.getElementById("managerMealDescription");
const managerMealDate = document.getElementById("managerMealDate");
const managerMealType = document.getElementById("managerMealType");
const managerVotingDeadline = document.getElementById("managerVotingDeadline");
const managerMealSubmit = document.getElementById("managerMealSubmit");
const managerFormTitle = document.getElementById("managerFormTitle");
const managerFormMessage = document.getElementById("managerFormMessage");
const cancelMealEdit = document.getElementById("cancelMealEdit");
const managerFormSection = document.getElementById("managerFormSection");
const managerCreateMeal = document.getElementById("managerCreateMeal");
const managerMealsStatus = document.getElementById("managerMealsStatus");
const managerMealsTitle = document.getElementById("managerMealsTitle");
const managerMealContainer = document.getElementById("managerMealContainer");
const refreshManagerMeals = document.getElementById("refreshManagerMeals");
const managerMealsEmpty = document.getElementById("managerMealsEmpty");
const managerTodayDate = document.getElementById("managerTodayDate");
const managerTodayStatus = document.getElementById("managerTodayStatus");
const managerTodayList = document.getElementById("managerTodayList");
const managerTodayEmpty = document.getElementById("managerTodayEmpty");
const todayMealCount = document.getElementById("todayMealCount");
const todayOpenCount = document.getElementById("todayOpenCount");
const todayClosedCount = document.getElementById("todayClosedCount");
const openCreateMealButtons = [
    document.getElementById("openCreateMeal"),
    document.getElementById("managerCreateMeal")
];
const managerConfirmDialog = document.getElementById("managerConfirmDialog");
const managerConfirmTitle = document.getElementById("managerConfirmTitle");
const managerConfirmMessage = document.getElementById("managerConfirmMessage");
const managerConfirmFeedback = document.getElementById("managerConfirmFeedback");
const managerConfirmCancel = document.getElementById("managerConfirmCancel");
const managerConfirmAction = document.getElementById("managerConfirmAction");

let editingMealId = null;
let managerFormBaseline = null;
let managerFormOpener = null;
let managerFilter = "current";
let pendingManagerConfirmation = null;

const mealContainer = document.getElementById("mealContainer");
const upcomingMealContainer = document.getElementById("upcomingMealContainer");
const pastMealContainer = document.getElementById("pastMealContainer");
const mealStatusMessage = document.getElementById("mealStatusMessage");
const refreshMealsButton = document.getElementById("refreshMeals");
const studentMealSection = document.getElementById("studentMealsSection");
const studentMealEmpty = document.getElementById("studentMealEmpty");
const studentMealGroups = document.getElementById("studentMealGroups");
const todayMealsEmpty = document.getElementById("todayMealsEmpty");
const upcomingMealsEmpty = document.getElementById("upcomingMealsEmpty");
const pastMealsToggle = document.getElementById("pastMealsToggle");
const pastMealsPanel = document.getElementById("pastMealsPanel");

let isRegisterMode = false;
let currentUser = null;
let studentMealsLoading = false;
let studentMealLoadGeneration = 0;
const studentMealsById = new Map();

// Theme
const indiaCalendarFormatter = new Intl.DateTimeFormat("en-US", {
    timeZone: "Asia/Kolkata",
    year: "numeric",
    month: "numeric",
    day: "numeric"
});

const seasonalGreetings = {
    christmas: "Season's greetings from ZeroPlate",
    "new-year": "Wishing you a happy New Year"
};
let activeSeason = null;

function getIndiaCalendarDateParts(instant) {
    const parts = indiaCalendarFormatter.formatToParts(instant);
    return {
        year: Number(parts.find(part => part.type === "year").value),
        month: Number(parts.find(part => part.type === "month").value),
        day: Number(parts.find(part => part.type === "day").value)
    };
}

function getIndiaCalendarDateKey(instant) {
    const { year, month, day } = getIndiaCalendarDateParts(instant);
    return `${year}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
}

function resolveSeasonalTheme(instant = new Date()) {
    const { month, day } = getIndiaCalendarDateParts(instant);

    if (month === 12 && day >= 20 && day <= 26) {
        return "christmas";
    }

    if ((month === 12 && day === 31) || (month === 1 && day <= 2)) {
        return "new-year";
    }

    return "default";
}

function millisecondsUntilNextIndiaDate(instant = new Date()) {
    const currentDate = getIndiaCalendarDateKey(instant);
    let lowerBound = instant.getTime();
    let upperBound = lowerBound + 36 * 60 * 60 * 1000;

    while (getIndiaCalendarDateKey(new Date(upperBound)) === currentDate) {
        upperBound += 24 * 60 * 60 * 1000;
    }

    while (upperBound - lowerBound > 1) {
        const midpoint = Math.floor((lowerBound + upperBound) / 2);
        if (getIndiaCalendarDateKey(new Date(midpoint)) === currentDate) {
            lowerBound = midpoint;
        } else {
            upperBound = midpoint;
        }
    }

    return upperBound - instant.getTime();
}

function applySeasonalTheme(instant = new Date()) {
    const season = resolveSeasonalTheme(instant);
    if (season === activeSeason) {
        return;
    }

    activeSeason = season;
    appRoot.dataset.season = season;

    if (season === "default") {
        seasonalBanner.classList.add("hidden");
        return;
    }

    seasonalGreeting.textContent = seasonalGreetings[season];
    seasonalBanner.classList.remove("hidden");
}

let seasonalUpdateTimer;

function refreshSeasonalTheme() {
    const now = new Date();
    applySeasonalTheme(now);

    window.clearTimeout(seasonalUpdateTimer);
    seasonalUpdateTimer = window.setTimeout(
        refreshSeasonalTheme,
        millisecondsUntilNextIndiaDate(now) + 25
    );
}

window.addEventListener("focus", refreshSeasonalTheme);
document.addEventListener("visibilitychange", () => {
    if (!document.hidden) {
        refreshSeasonalTheme();
    }
});

function loadTheme() {
    const savedTheme = localStorage.getItem("zeroplate-theme");
    setThemeMode(savedTheme === "dark");
}

function setThemeMode(isDark) {
    document.body.classList.toggle("dark", isDark);
    themeIcon.textContent = isDark ? "☀️" : "🌙";
    themeToggle.setAttribute("aria-label", isDark ? "Switch to light theme" : "Switch to dark theme");
    themeToggle.setAttribute("aria-pressed", String(isDark));
    accountThemeIcon.textContent = isDark ? "☀️" : "🌙";
    accountThemeLabel.textContent = isDark ? "Switch to light theme" : "Switch to dark theme";
    accountThemeToggle.setAttribute("aria-pressed", String(isDark));
}

function toggleTheme() {
    const isDark = !document.body.classList.contains("dark");
    setThemeMode(isDark);

    localStorage.setItem("zeroplate-theme", isDark ? "dark" : "light");
}

themeToggle.addEventListener("click", toggleTheme);
accountThemeToggle.addEventListener("click", toggleTheme);

function setAccountMenuOpen(isOpen, restoreFocus = false) {
    accountMenu.classList.toggle("hidden", !isOpen);
    profileButton.setAttribute("aria-expanded", String(isOpen));

    if (restoreFocus) {
        profileButton.focus();
    }
}

profileButton.addEventListener("click", () => {
    const shouldOpen = accountMenu.classList.contains("hidden");
    setAccountMenuOpen(shouldOpen);
    if (shouldOpen) {
        accountThemeToggle.focus();
    }
});

profileButton.addEventListener("keydown", event => {
    if (event.key === "ArrowDown" || event.key === "ArrowUp") {
        event.preventDefault();
        setAccountMenuOpen(true);
        const items = [...accountMenu.querySelectorAll('[role="menuitem"]')];
        const target = event.key === "ArrowUp"
            ? items[items.length - 1]
            : items[0];
        target?.focus();
    }
});

accountMenu.addEventListener("keydown", event => {
    const items = [...accountMenu.querySelectorAll('[role="menuitem"]:not(:disabled)')];
    const currentIndex = items.indexOf(document.activeElement);

    if (event.key === "ArrowDown" || event.key === "ArrowUp") {
        event.preventDefault();
        const direction = event.key === "ArrowDown" ? 1 : -1;
        const nextIndex = currentIndex < 0
            ? (direction === 1 ? 0 : items.length - 1)
            : (currentIndex + direction + items.length) % items.length;
        items[nextIndex]?.focus();
    } else if (event.key === "Home" && items.length) {
        event.preventDefault();
        items[0].focus();
    } else if (event.key === "End" && items.length) {
        event.preventDefault();
        items[items.length - 1].focus();
    }
});

document.addEventListener("click", event => {
    if (event.target instanceof Node && !accountControl.contains(event.target)) {
        setAccountMenuOpen(false);
    }
});

document.addEventListener("keydown", event => {
    if (event.key === "Escape" && !accountMenu.classList.contains("hidden")) {
        setAccountMenuOpen(false, true);
    }
});

accountControl.addEventListener("focusout", event => {
    const nextTarget = event.relatedTarget;
    if (!(nextTarget instanceof Node) || !accountControl.contains(nextTarget)) {
        setAccountMenuOpen(false);
    }
});

// API helper
async function apiRequest(endpoint, options = {}) {
    const token = localStorage.getItem(TOKEN_KEY);

    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (token && !headers.Authorization) {
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers
    });

    const responseText = await response.text();

    let data = null;

    if (responseText) {
        try {
            data = JSON.parse(responseText);
        } catch {
            data = responseText;
        }
    }

    if (!response.ok) {
        const message =
            typeof data === "object" && data !== null
                ? data.message || data.error || "Request failed."
                : data || "Request failed.";

        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    return data;
}

// Authentication screen
function setAuthFeedback(message, state = "idle") {
    const isError = state === "error";
    authMessage.textContent = message;
    authMessage.classList.toggle("success", state === "success");
    authMessage.classList.toggle("pending", state === "pending");
    authMessage.setAttribute("role", isError ? "alert" : "status");
    authMessage.setAttribute("aria-live", isError ? "assertive" : "polite");
}

function setPasswordVisibility(input, toggle, isVisible) {
    input.type = isVisible ? "text" : "password";
    toggle.textContent = isVisible ? "Hide" : "Show";
    const label = input.labels?.[0]?.textContent?.trim().toLowerCase() || "password";
    toggle.setAttribute(
        "aria-label",
        `${isVisible ? "Hide" : "Show"} ${label}`
    );
    toggle.setAttribute("aria-pressed", String(isVisible));
}

function getAuthValidationMessage(input) {
    if (input.validity.valueMissing) {
        if (input === fullNameInput) return "Enter your full name.";
        if (input === emailInput) return "Enter your email address.";
        return "Enter your password.";
    }

    if (input.validity.typeMismatch) {
        return "Enter a valid email address.";
    }

    if (input.validity.tooShort) {
        return `Use at least ${input.minLength} characters.`;
    }

    if (input.validity.tooLong) {
        return `Use no more than ${input.maxLength} characters.`;
    }

    return "Check this field and try again.";
}

function getAuthErrorMessage(error, registering) {
    const status = error && typeof error === "object" ? error.status : undefined;

    if (error instanceof TypeError) {
        return "We couldn't reach ZeroPlate. Check your connection and try again.";
    }

    if (!registering && (status === 401 || status === 403)) {
        return "Email or password is incorrect.";
    }

    if (registering && status === 409) {
        return "An account with this email already exists. Sign in instead.";
    }

    if (status >= 500) {
        return "Something went wrong. Please try again in a moment.";
    }

    return error instanceof Error && error.message
        ? error.message
        : "We couldn't complete your request. Please try again.";
}

function setAuthMode(registerMode) {
    isRegisterMode = registerMode;

    authTitle.textContent = registerMode
        ? "Create a student account"
        : "Sign in";

    authSubtitle.textContent = registerMode
        ? "Create your account to vote on meals."
        : "Sign in to continue to ZeroPlate.";

    authSubmit.textContent = registerMode
        ? "Create account"
        : "Sign in";

    nameGroup.classList.toggle("hidden", !registerMode);
    fullNameInput.required = registerMode;
    passwordInput.autocomplete = registerMode ? "new-password" : "current-password";
    setPasswordVisibility(passwordInput, passwordToggle, false);

    switchText.textContent = registerMode
        ? "Already have an account?"
        : "New to ZeroPlate?";

    switchAuth.textContent = registerMode ? "Sign in" : "Create student account";
    setAuthFeedback("");
}

function setRoleNavigation(role) {
    const destinations = {
        STUDENT: [
            { label: "Meals", target: "studentMealsSection" }
        ],
        MANAGER: [
            { label: "Overview", target: "managerOverview" },
            { label: "Meals", target: "managerMealsSection" }
        ],
        ADMIN: [
            { label: "Access", target: "otherRoleDashboard" }
        ]
    };
    const links = destinations[role] || [];

    bottomNav.innerHTML = links.map(({ label, target }) =>
        `<a href="#${target}" data-role-target="${target}">${label}</a>`
    ).join("");
    bottomNav.classList.toggle("hidden", links.length === 0);

    const primaryTarget = role === "STUDENT"
        ? "studentMealsSection"
        : role === "MANAGER"
            ? "managerOverview"
            : "otherRoleDashboard";
    brandLink.href = `#${primaryTarget}`;

    setActiveNavigation();
}

function setActiveNavigation(hash = window.location.hash) {
    const links = [...bottomNav.querySelectorAll("a")];
    const activeLink = links.find(link => link.hash === hash) || links[0];

    links.forEach(link => {
        const isActive = link === activeLink;
        link.classList.toggle("active", isActive);
        if (isActive) {
            link.setAttribute("aria-current", "page");
        } else {
            link.removeAttribute("aria-current");
        }
    });
}

bottomNav.addEventListener("click", event => {
    const link = event.target instanceof Element
        ? event.target.closest("a[data-role-target]")
        : null;
    if (!link || !bottomNav.contains(link)) return;

    setActiveNavigation(link.hash);
    setAccountMenuOpen(false);
});

window.addEventListener("hashchange", () => {
    setActiveNavigation();
});

function setAccountInformation(user, role) {
    const name = String(user.fullName || user.name || "ZeroPlate account").trim() ||
        "ZeroPlate account";
    const email = String(user.email || "Email unavailable");
    const initial = String(user.fullName || user.name || user.email || "Z").trim() || "Z";
    const roleLabel = {
        STUDENT: "Student",
        MANAGER: "Manager",
        ADMIN: "Administrator"
    }[role] || role;

    accountName.textContent = name || "User";
    accountEmail.textContent = email;
    accountRole.textContent = roleLabel;
    profileButton.setAttribute("aria-label", `Open account menu for ${email}`);
    profileInitial.textContent = initial.charAt(0).toUpperCase();
}

function clearStudentMeals() {
    studentMealLoadGeneration += 1;
    studentMealsLoading = false;
    studentMealSection.removeAttribute("aria-busy");
    refreshMealsButton.disabled = false;
    studentMealsById.clear();
    mealContainer.replaceChildren();
    upcomingMealContainer.replaceChildren();
    pastMealContainer.replaceChildren();
    studentMealGroups.classList.add("hidden");
    studentMealEmpty.classList.add("hidden");
    todayMealsEmpty.classList.add("hidden");
    upcomingMealsEmpty.classList.add("hidden");
    pastMealsPanel.classList.add("hidden");
    pastMealsToggle.classList.add("hidden");
    pastMealsToggle.setAttribute("aria-expanded", "false");
    mealStatusMessage.textContent = "";
    mealStatusMessage.classList.remove("is-error", "is-pending");
    mealStatusMessage.setAttribute("role", "status");
    mealStatusMessage.setAttribute("aria-live", "polite");
}

function showAuthScreen(message = "") {
    authSection.classList.remove("hidden");
    dashboardSection.classList.add("hidden");

    accountControl.classList.add("hidden");
    setAccountMenuOpen(false);
    themeToggle.classList.remove("hidden");
    bottomNav.classList.add("hidden");
    bottomNav.innerHTML = "";
    brandLink.href = "#authSection";
    currentUser = null;
    accountName.textContent = "";
    accountEmail.textContent = "";
    accountRole.textContent = "";
    profileInitial.textContent = "U";
    profileButton.setAttribute("aria-label", "Open account menu");

    clearStudentMeals();
    authForm.reset();
    setAuthMode(false);
    setAuthFeedback(message, message ? "error" : "idle");
}

switchAuth.addEventListener("click", () => {
    setAuthMode(!isRegisterMode);
});

passwordToggle.addEventListener("click", () => {
    setPasswordVisibility(
        passwordInput,
        passwordToggle,
        passwordInput.type === "password"
    );
});

for (const toggle of changePasswordForm.querySelectorAll("[data-password-toggle]")) {
    toggle.addEventListener("click", () => {
        const input = document.getElementById(toggle.getAttribute("aria-controls"));
        setPasswordVisibility(input, toggle, input.type === "password");
    });
}

function setChangePasswordFeedback(message, state = "idle") {
    changePasswordMessage.textContent = message;
    changePasswordMessage.classList.toggle("success", state === "success");
    changePasswordMessage.classList.toggle("pending", state === "pending");
    changePasswordMessage.classList.toggle("error", state === "error");
    changePasswordMessage.setAttribute(
        "aria-live",
        state === "error" ? "assertive" : "polite"
    );
    changePasswordMessage.setAttribute(
        "role",
        state === "error" ? "alert" : "status"
    );
}

function setPasswordChangeSaving(isSaving) {
    changePasswordForm.dataset.saving = String(isSaving);
    changePasswordForm.setAttribute("aria-busy", String(isSaving));
    changePasswordForm.querySelectorAll("input, button").forEach(control => {
        control.disabled = isSaving;
    });
    submitPasswordChange.textContent = isSaving
        ? "Updating password…"
        : "Update password";
}

changePasswordButton.addEventListener("click", () => {
    setAccountMenuOpen(false);
    changePasswordForm.reset();
    changePasswordForm.querySelectorAll("[data-password-toggle]").forEach(toggle => {
        const input = document.getElementById(toggle.getAttribute("aria-controls"));
        setPasswordVisibility(input, toggle, false);
    });
    setChangePasswordFeedback("");
    changePasswordDialog.showModal();
    currentPasswordInput.focus();
});

cancelPasswordChange.addEventListener("click", () => {
    changePasswordDialog.close();
});

changePasswordDialog.addEventListener("close", () => {
    if (!dashboardSection.classList.contains("hidden")) {
        profileButton.focus();
    }
});

changePasswordForm.addEventListener("input", () => {
    if (changePasswordMessage.textContent) {
        setChangePasswordFeedback("");
    }
});

changePasswordForm.addEventListener("submit", async event => {
    event.preventDefault();
    if (changePasswordForm.dataset.saving === "true") return;

    const values = {
        currentPassword: currentPasswordInput.value,
        newPassword: newPasswordInput.value,
        confirmNewPassword: confirmNewPasswordInput.value
    };
    const validationMessage = window.PasswordChangeUI.validate(values);
    if (validationMessage) {
        setChangePasswordFeedback(validationMessage, "error");
        (values.newPassword.length < 8 || values.newPassword.length > 72
            ? newPasswordInput
            : confirmNewPasswordInput).focus();
        return;
    }

    setPasswordChangeSaving(true);
    setChangePasswordFeedback("Updating your password…", "pending");
    try {
        const result = await window.PasswordChangeUI.submit(apiRequest, values);
        if (!result.ok) {
            setChangePasswordFeedback(result.message, "error");
            return;
        }

        const loginEmail = currentUser?.email || "";
        changePasswordForm.reset();
        setChangePasswordFeedback(
            "Password changed. Sign in again with your new password.",
            "success"
        );
        localStorage.removeItem(TOKEN_KEY);
        changePasswordDialog.close();
        showAuthScreen();
        emailInput.value = loginEmail;
        setAuthFeedback(
            "Password changed. Sign in again with your new password.",
            "success"
        );
        emailInput.focus();
    } catch (error) {
        const status = error && typeof error === "object"
            ? error.status
            : undefined;
        const message = status === 401
            ? "Current password is incorrect, or your session has expired. Sign in again if needed."
            : status >= 500 || error instanceof TypeError
                ? "We couldn't update your password. Check your connection and try again."
                : error.message || "We couldn't update your password. Try again.";
        setChangePasswordFeedback(message, "error");
    } finally {
        if (changePasswordDialog.open) {
            setPasswordChangeSaving(false);
        }
    }
});

authForm.addEventListener("invalid", event => {
    if (event.target instanceof HTMLInputElement
        && event.target === authForm.querySelector(":invalid")) {
        setAuthFeedback(getAuthValidationMessage(event.target), "error");
    }
}, true);

authForm.addEventListener("input", () => {
    if (authMessage.textContent) {
        setAuthFeedback("");
    }
});

// Registration and login
authForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const email = emailInput.value.trim();
    const password = passwordInput.value;
    const registering = isRegisterMode;

    authSubmit.disabled = true;
    switchAuth.disabled = true;
    authForm.setAttribute("aria-busy", "true");
    authSubmit.textContent = registering
        ? "Creating account..."
        : "Signing in...";
    setAuthFeedback(registering ? "Creating your account..." : "Signing you in.", "pending");

    try {
        if (registering) {
            await apiRequest("/users/register", {
                method: "POST",
                body: JSON.stringify({
                    fullName: fullNameInput.value.trim(),
                    email,
                    password
                })
            });

            setAuthMode(false);
            emailInput.value = email;
            passwordInput.value = "";
            setAuthFeedback("Account created. Sign in with your email and password.", "success");
            emailInput.focus();
        } else {
            const loginData = await apiRequest("/auth/login", {
                method: "POST",
                body: JSON.stringify({ email, password })
            });

            if (!loginData || !loginData.token) {
                throw new Error("Login response did not contain a token.");
            }

            localStorage.setItem(TOKEN_KEY, loginData.token);

            let user;
            try {
                user = await getCurrentUser();
                if (!user || typeof user !== "object" || Array.isArray(user)) {
                    throw new Error("We couldn't load your account details.");
                }
            } catch (error) {
                localStorage.removeItem(TOKEN_KEY);
                if (error.status === 401 || error.status === 403) {
                    throw new Error("We couldn't verify your session. Please sign in again.");
                }
                throw error;
            }
            showDashboard(user);
        }
    } catch (error) {
        setAuthFeedback(getAuthErrorMessage(error, registering), "error");
    } finally {
        authSubmit.disabled = false;
        switchAuth.disabled = false;
        authForm.removeAttribute("aria-busy");
        authSubmit.textContent = isRegisterMode
            ? "Create account"
            : "Sign in";
    }
});

// Current user
async function getCurrentUser() {
    return await apiRequest("/users/me", {
        method: "GET"
    });
}

// Role-based dashboard
function getUserRole(user) {
    const roleValue = user.role || user.roles?.[0] || "UNKNOWN";

    const role = typeof roleValue === "object"
        ? roleValue.authority || roleValue.name || roleValue.role || "UNKNOWN"
        : roleValue;

    return String(role)
        .replace("ROLE_", "")
        .toUpperCase();
}


function showDashboard(user) {
    currentUser = user;

    authSection.classList.add("hidden");
    dashboardSection.classList.remove("hidden");

    themeToggle.classList.add("hidden");
    accountControl.classList.remove("hidden");
    setAccountMenuOpen(false);

    const name = user.fullName || user.email || "User";
    const role = getUserRole(user);

    welcomeTitle.textContent = `Hello, ${name} 👋`;
    setAccountInformation(user, role);

    studentDashboard.classList.add("hidden");
    otherRoleDashboard.classList.add("hidden");
    managerDashboard.classList.add("hidden");

    if (role === "STUDENT") {
        studentDashboard.classList.remove("hidden");
        loadMeals();
    } else if (role === "MANAGER") {
        managerDashboard.classList.remove("hidden");
        loadManagerMeals();
    } else {
        otherRoleDashboard.classList.remove("hidden");
        roleTitle.textContent = role === "ADMIN"
            ? "Administrator access"
            : "Account access";
        roleMessage.textContent = role === "ADMIN"
            ? "Administrator tools are not available in ZeroPlate yet."
            : "This account does not have access to a supported dashboard.";
    }

    setRoleNavigation(role);
}


// Date and time formatting
function formatMealDate(dateValue) {
    if (!dateValue) return "Date unavailable";

    const date = new Date(`${dateValue}T00:00:00`);

    if (Number.isNaN(date.getTime())) return dateValue;

    return date.toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric"
    });
}

function formatMealTime(dateTimeValue) {
    if (!dateTimeValue) return "Not specified";

    const date = new Date(dateTimeValue);

    if (Number.isNaN(date.getTime())) return dateTimeValue;

    return date.toLocaleTimeString("en-IN", {
        hour: "numeric",
        minute: "2-digit"
    });
}

function formatMealDeadline(dateTimeValue) {
    const date = new Date(dateTimeValue);
    if (Number.isNaN(date.getTime())) {
        return String(dateTimeValue);
    }

    return date.toLocaleString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric",
        hour: "numeric",
        minute: "2-digit"
    });
}

function getStudentVotingState(meal) {
    const status = String(meal.status || "").toUpperCase();

    if (status === "CANCELLED") {
        return { key: "cancelled", label: "Meal cancelled" };
    }

    if (status === "CLOSED") {
        return { key: "closed", label: "Voting closed" };
    }

    if (status !== "OPEN" || !meal.votingDeadline) {
        return { key: "unavailable", label: "Voting unavailable" };
    }

    const deadline = new Date(meal.votingDeadline);
    if (Number.isNaN(deadline.getTime())) {
        return { key: "unavailable", label: "Voting unavailable" };
    }

    return deadline.getTime() > Date.now()
        ? { key: "open", label: "Voting open" }
        : { key: "closed", label: "Voting closed" };
}

function canVote(meal) {
    return getStudentVotingState(meal).key === "open";
}

function setStudentMealsFeedback(message, state = "status") {
    const isError = state === "error";
    mealStatusMessage.textContent = message;
    mealStatusMessage.classList.toggle("is-error", isError);
    mealStatusMessage.classList.toggle("is-pending", state === "pending");
    mealStatusMessage.setAttribute("role", isError ? "alert" : "status");
    mealStatusMessage.setAttribute(
        "aria-live",
        isError ? "assertive" : "polite"
    );
}

function getStudentMealDateKey(meal) {
    const mealDate = String(meal.mealDate || "");
    if (!/^\d{4}-\d{2}-\d{2}$/.test(mealDate)) {
        return null;
    }

    const parsedDate = new Date(`${mealDate}T00:00:00Z`);
    return !Number.isNaN(parsedDate.getTime()) &&
        parsedDate.toISOString().slice(0, 10) === mealDate
        ? mealDate
        : null;
}

function compareStudentMeals(first, second) {
    const firstDate = getStudentMealDateKey(first) || "9999-12-31";
    const secondDate = getStudentMealDateKey(second) || "9999-12-31";
    if (firstDate !== secondDate) {
        return firstDate.localeCompare(secondDate);
    }

    const mealOrder = ["BREAKFAST", "LUNCH", "DINNER"];
    const firstTypeIndex = mealOrder.indexOf(
        String(first.mealType || "").toUpperCase()
    );
    const secondTypeIndex = mealOrder.indexOf(
        String(second.mealType || "").toUpperCase()
    );
    const firstType = firstTypeIndex === -1 ? mealOrder.length : firstTypeIndex;
    const secondType = secondTypeIndex === -1
        ? mealOrder.length
        : secondTypeIndex;
    return firstType - secondType ||
        String(first.votingDeadline || "").localeCompare(
            String(second.votingDeadline || "")
        );
}

function renderStudentVotePanel(meal) {
    const votingState = getStudentVotingState(meal);
    return `
        <p class="student-voting-state state-${votingState.key}">
            ${escapeHtml(votingState.label)}
        </p>
        ${StudentVotingUI.renderPanel(meal, votingState)}
    `;
}

function renderStudentMeal(meal, container) {
    const status = String(meal.status || "UNKNOWN").toUpperCase();
    const knownStatus = ["OPEN", "CLOSED", "CANCELLED"].includes(status);
    const statusLabel = knownStatus
        ? status.charAt(0) + status.slice(1).toLowerCase()
        : "Status unavailable";
    const statusClass = knownStatus ? status.toLowerCase() : "unknown";
    const description = String(meal.description || "");
    const deadline = meal.votingDeadline
        ? formatMealDeadline(meal.votingDeadline)
        : "Not available";

    const card = document.createElement("article");
    card.className = "meal-card student-meal-card";
    card.dataset.mealId = String(meal.id);
    card.innerHTML = `
        <div class="meal-heading">
            <div class="student-meal-title">
                <span class="meal-label">${escapeHtml(meal.mealType || "Meal")}</span>
                <h3>${escapeHtml(meal.title || "Untitled meal")}</h3>
            </div>
            <span class="status ${statusClass}"
                  aria-label="Meal status: ${escapeHtml(statusLabel)}">
                ${escapeHtml(statusLabel)}
            </span>
        </div>
        ${description
            ? `<p class="meal-description">${escapeHtml(description)}</p>`
            : ""}
        <dl class="student-meal-details">
            <div>
                <dt>Date</dt>
                <dd>${escapeHtml(formatMealDate(meal.mealDate))}</dd>
            </div>
            <div>
                <dt>Voting deadline</dt>
                <dd>${escapeHtml(deadline)}</dd>
            </div>
        </dl>
        <div class="meal-vote-area">${renderStudentVotePanel(meal)}</div>
    `;
    container.appendChild(card);
}

function updateStudentVoteButtons(card, meal) {
    const votingAllowed = canVote(meal);
    const actions = card.querySelector(".vote-actions");
    actions?.setAttribute(
        "aria-busy",
        String(Boolean(meal.voteLoading || meal.voteSaving))
    );
    card.querySelectorAll("[data-vote]").forEach(button => {
        const selected = !meal.voteLoadFailed &&
            meal.myVote === button.dataset.vote;
        button.classList.toggle("selected", selected);
        button.setAttribute("aria-pressed", String(selected));
        const check = button.querySelector(".vote-btn__check");
        if (check) {
            check.hidden = !selected;
        }
        button.disabled = !votingAllowed || meal.voteLoadFailed ||
            Boolean(meal.voteSaving) || Boolean(meal.voteLoading);
    });
}

function updateStudentVotePanel(card, meal) {
    const panel = card.querySelector(".meal-vote-area");
    panel.innerHTML = renderStudentVotePanel(meal);
}

async function loadMeals() {
    if (studentMealsLoading) {
        return;
    }

    studentMealsLoading = true;
    const loadGeneration = studentMealLoadGeneration;
    const pastMealsWasExpanded =
        pastMealsToggle.getAttribute("aria-expanded") === "true";
    refreshMealsButton.disabled = true;
    studentMealSection.setAttribute("aria-busy", "true");
    setStudentMealsFeedback("Loading meals...", "pending");

    try {
        const meals = await apiRequest("/meals");
        if (loadGeneration !== studentMealLoadGeneration) {
            return;
        }

        if (!Array.isArray(meals)) {
            throw new Error("The meal list response was invalid.");
        }

        const mealsWithVotes = meals.map(meal => {
            if (!meal || meal.id === null || meal.id === undefined) {
                throw new Error("A meal in the response was missing its ID.");
            }

            return {
                ...meal,
                myVote: null,
                voteLoading: true,
                voteLoadFailed: false,
                voteError: "",
                voteSaving: false
            };
        });

        if (loadGeneration !== studentMealLoadGeneration) {
            return;
        }

        const mealsByDate = [...mealsWithVotes].sort(compareStudentMeals);
        const today = getIndiaCalendarDateKey(new Date());
        const todayMeals = [];
        const upcomingMeals = [];
        const pastMeals = [];

        mealsByDate.forEach(meal => {
            const mealDate = getStudentMealDateKey(meal);
            if (mealDate && mealDate < today) {
                pastMeals.push(meal);
            } else if (mealDate === today) {
                todayMeals.push(meal);
            } else {
                upcomingMeals.push(meal);
            }
        });

        studentMealsById.clear();
        mealsWithVotes.forEach(meal => {
            studentMealsById.set(String(meal.id), meal);
        });

        mealContainer.replaceChildren();
        upcomingMealContainer.replaceChildren();
        pastMealContainer.replaceChildren();

        todayMeals.forEach(meal => renderStudentMeal(meal, mealContainer));
        upcomingMeals.forEach(meal =>
            renderStudentMeal(meal, upcomingMealContainer)
        );
        pastMeals.forEach(meal => renderStudentMeal(meal, pastMealContainer));

        studentMealEmpty.classList.toggle("hidden", meals.length !== 0);
        studentMealGroups.classList.toggle("hidden", meals.length === 0);
        todayMealsEmpty.classList.toggle("hidden", todayMeals.length !== 0);
        upcomingMealsEmpty.classList.toggle(
            "hidden",
            upcomingMeals.length !== 0
        );
        pastMealsToggle.classList.toggle("hidden", pastMeals.length === 0);
        const keepPastMealsExpanded =
            pastMeals.length > 0 && pastMealsWasExpanded;
        pastMealsToggle.textContent = keepPastMealsExpanded
            ? "Hide past meals"
            : `Show past meals (${pastMeals.length})`;
        pastMealsToggle.setAttribute(
            "aria-expanded",
            String(keepPastMealsExpanded)
        );
        pastMealsPanel.classList.toggle("hidden", !keepPastMealsExpanded);

        if (meals.length === 0) {
            setStudentMealsFeedback("No meals are scheduled yet.");
            return;
        }

        const loadedMessage = `Loaded ${meals.length} ${
            meals.length === 1 ? "meal" : "meals"
        }.`;
        setStudentMealsFeedback(`${loadedMessage} Checking saved responses...`, "pending");

        await Promise.all(mealsWithVotes.map(async meal => {
            try {
                const savedVote = await StudentVotingUI.getSavedVote(
                    meal.id,
                    apiRequest
                );
                StudentVotingUI.setSavedVote(meal, savedVote);
            } catch {
                StudentVotingUI.setVoteLoadError(meal);
            }

            if (loadGeneration !== studentMealLoadGeneration) {
                return;
            }
            const card = [...studentMealSection.querySelectorAll(".student-meal-card")]
                .find(candidate =>
                    candidate.dataset.mealId === String(meal.id)
            );
            if (card) {
                updateStudentVotePanel(card, meal);
            }
        }));

        if (loadGeneration === studentMealLoadGeneration) {
            const unknownVotes = mealsWithVotes.filter(
                meal => meal.voteLoadFailed
            ).length;
            setStudentMealsFeedback(unknownVotes
                ? `${loadedMessage} Saved responses need checking on ${unknownVotes} ${
                    unknownVotes === 1 ? "meal" : "meals"
                }.`
                : loadedMessage
            );
        }
    } catch (error) {
        if (loadGeneration === studentMealLoadGeneration) {
            setStudentMealsFeedback(
                `Could not load meals. ${error.message || "Please try again."}`,
                "error"
            );
        }
    } finally {
        if (loadGeneration === studentMealLoadGeneration) {
            studentMealsLoading = false;
            refreshMealsButton.disabled = false;
            studentMealSection.removeAttribute("aria-busy");
        }
    }
}

async function retryStudentVote(card, button) {
    const mealId = card.dataset.mealId;
    const meal = studentMealsById.get(mealId);
    if (!meal || button.disabled) {
        return;
    }

    button.disabled = true;
    button.textContent = "Checking...";
    meal.voteLoading = true;
    const message = card.querySelector("[data-vote-message]");
    message.textContent = "Checking your saved response…";
    message.className = "vote-message loading";
    message.setAttribute("role", "status");
    message.setAttribute("aria-live", "polite");

    try {
        const savedVote = await StudentVotingUI.getSavedVote(
            mealId,
            apiRequest
        );
        StudentVotingUI.setSavedVote(meal, savedVote);
    } catch {
        StudentVotingUI.setVoteLoadError(meal);
    }

    updateStudentVotePanel(card, meal);
    const nextFocus = card.querySelector(
        meal.voteLoadFailed
            ? '[data-action="retry-vote"]'
            : "[data-vote-message]"
    );
    nextFocus?.focus({ preventScroll: true });
}

function setStudentVoteFeedback(voteMessage, text, state = "status") {
    voteMessage.classList.remove(
        "instruction",
        "loading",
        "saved",
        "error"
    );
    voteMessage.classList.add(
        state === "pending"
            ? "loading"
            : state === "success"
                ? "saved"
                : state
    );
    voteMessage.textContent = text;
    voteMessage.setAttribute("role", state === "error" ? "alert" : "status");
    voteMessage.setAttribute(
        "aria-live",
        state === "error" ? "assertive" : "polite"
    );
}

pastMealsToggle.addEventListener("click", () => {
    const isExpanded = pastMealsToggle.getAttribute("aria-expanded") === "true";
    pastMealsToggle.setAttribute("aria-expanded", String(!isExpanded));
    pastMealsPanel.classList.toggle("hidden", isExpanded);
    pastMealsToggle.textContent = isExpanded
        ? `Show past meals (${pastMealContainer.children.length})`
        : "Hide past meals";
});

studentMealSection.addEventListener("click", async event => {
    const button = event.target instanceof Element
        ? event.target.closest("button[data-action]")
        : null;
    if (!button || button.disabled) {
        return;
    }

    const card = button.closest(".student-meal-card");
    if (!card) {
        return;
    }

    if (button.dataset.action === "retry-vote") {
        await retryStudentVote(card, button);
        return;
    }

    if (button.dataset.action !== "vote") {
        return;
    }

    const meal = studentMealsById.get(card.dataset.mealId);
    if (!meal || !canVote(meal) || meal.voteLoadFailed || meal.voteSaving) {
        return;
    }

    const selectedVote = button.dataset.vote;
    meal.voteSaving = true;
    updateStudentVoteButtons(card, meal);
    setStudentVoteFeedback(
        card.querySelector("[data-vote-message]"),
        "Saving your response…",
        "pending"
    );

    try {
        const result = await apiRequest(
            `/meals/${encodeURIComponent(card.dataset.mealId)}/votes`,
            {
                method: "POST",
                body: JSON.stringify({ vote: selectedVote })
            }
        );

        if (!result || !["YES", "NO"].includes(result.vote)) {
            throw new Error("The saved vote response was invalid.");
        }

        StudentVotingUI.setSavedVote(meal, result.vote);
        meal.voteSaving = false;
        updateStudentVoteButtons(card, meal);
        const voteMessage = card.querySelector("[data-vote-message]");
        voteMessage.textContent = `Saved: ${
            result.vote === "YES" ? "Yes, I'll eat" : "No, I won't"
        }.`;
        voteMessage.className = "vote-message saved";
        voteMessage.setAttribute("role", "status");
        voteMessage.setAttribute("aria-live", "polite");
    } catch {
        meal.voteSaving = false;
        StudentVotingUI.setVoteLoadError(
            meal,
            "Couldn't confirm your response was saved. Check your saved response before trying again."
        );
        updateStudentVotePanel(card, meal);
        card.querySelector('[data-action="retry-vote"]')
            ?.focus({ preventScroll: true });
    }
});

refreshMealsButton.addEventListener("click", loadMeals);

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

let managerStudentsRequest = null;

function loadManagerStudents() {
    if (!managerStudentsRequest) {
        managerStudentsRequest = apiRequest("/users/students")
            .then(students => {
                if (!Array.isArray(students)) {
                    throw new Error("Unexpected students response.");
                }
                return students;
            })
            .catch(error => {
                managerStudentsRequest = null;
                throw error;
            });
    }

    return managerStudentsRequest;
}

// Manager dashboard data
async function loadManagerMeals() {
    managerMealsStatus.textContent = "Loading your meals...";
    managerMealsStatus.classList.remove("is-error");
    managerMealsStatus.classList.add("is-pending");
    managerMealsStatus.setAttribute("aria-busy", "true");
    managerTodayStatus.textContent = "Loading today’s service...";
    managerTodayStatus.classList.remove("is-error");
    todayMealCount.textContent = "—";
    todayOpenCount.textContent = "—";
    todayClosedCount.textContent = "—";
    managerMealContainer.replaceChildren();
    managerTodayList.replaceChildren();
    managerMealsEmpty.classList.add("hidden");
    managerTodayEmpty.classList.add("hidden");
    refreshManagerMeals.disabled = true;

    try {
        const allMeals = await apiRequest("/meals");

        if (!Array.isArray(allMeals)) {
            throw new Error("Unexpected meals response.");
        }

        const managerId = Number(currentUser?.id);
        if (!Number.isSafeInteger(managerId)) {
            throw new Error("Your manager account could not be verified.");
        }
        if (allMeals.some(meal =>
            !meal
            || meal.createdById === null
            || meal.createdById === undefined
            || !Number.isSafeInteger(Number(meal.createdById))
            || typeof meal.mealDate !== "string"
        )) {
            throw new Error("Meal ownership information is unavailable. Refresh to try again.");
        }

        const meals = allMeals.filter(
            meal => Number(meal.createdById) === managerId
        );
        const today = getIndiaCalendarDateKey(new Date());
        const currentMeals = meals
            .filter(meal => meal.mealDate >= today)
            .sort((a, b) => {
                const dateOrder = a.mealDate.localeCompare(b.mealDate);
                return dateOrder || managerMealStatusPriority(a.status)
                    - managerMealStatusPriority(b.status);
            });
        const pastMeals = meals
            .filter(meal => meal.mealDate < today)
            .sort((a, b) => b.mealDate.localeCompare(a.mealDate));
        const sortedMeals = [...currentMeals, ...pastMeals];
        const todayMeals = meals.filter(meal => meal.mealDate === today)
            .sort((a, b) =>
                managerMealStatusPriority(a.status)
                - managerMealStatusPriority(b.status)
            );

        managerTodayDate.textContent = new Intl.DateTimeFormat("en-IN", {
            timeZone: "Asia/Kolkata",
            weekday: "long",
            day: "numeric",
            month: "long",
            year: "numeric"
        }).format(new Date());
        todayMealCount.textContent = String(todayMeals.length);
        todayOpenCount.textContent = String(
            todayMeals.filter(meal => meal.status === "OPEN").length
        );
        todayClosedCount.textContent = String(
            todayMeals.filter(meal => meal.status === "CLOSED").length
        );
        renderManagerTodayMeals(todayMeals);

        if (meals.length === 0) {
            managerMealsStatus.textContent = "You haven’t created any meals yet.";
            managerMealsEmpty.textContent =
                "Your scheduled meals will appear here. Create a meal to get started.";
            managerMealsEmpty.classList.remove("hidden");
            applyManagerMealFilter();
            return true;
        }

        const summaries = await Promise.all(sortedMeals.map(async meal => {
            try {
                const summary = await apiRequest(`/meals/${meal.id}/votes/summary`);
                return { summary, error: false };
            } catch (error) {
                return { summary: null, error: true };
            }
        }));

        sortedMeals.forEach((meal, index) =>
            renderManagerMeal(meal, summaries[index])
        );
        managerMealsStatus.textContent =
            `${meals.length} meal${meals.length === 1 ? "" : "s"} you manage.`;
        applyManagerMealFilter();
        return true;
    } catch (error) {
        managerMealsStatus.textContent =
            `Could not load your meals: ${error.message}`;
        managerMealsStatus.classList.add("is-error");
        managerMealsEmpty.textContent =
            "Your meals are unavailable until the request succeeds.";
        managerMealsEmpty.classList.remove("hidden");
        managerTodayStatus.textContent =
            "Today’s service is unavailable. Refresh to try again.";
        managerTodayStatus.classList.add("is-error");
        return false;
    } finally {
        managerMealsStatus.classList.remove("is-pending");
        managerMealsStatus.removeAttribute("aria-busy");
        refreshManagerMeals.disabled = false;
    }
}

function managerMealStatusPriority(status) {
    return status === "OPEN" ? 0 : status === "CLOSED" ? 1 : 2;
}

function managerMealStatusLabel(status) {
    return status === "OPEN"
        ? "Voting open"
        : status === "CLOSED"
            ? "Closed"
            : status === "CANCELLED"
                ? "Cancelled"
                : "Status unavailable";
}

function renderManagerTodayMeals(meals) {
    managerTodayStatus.classList.remove("is-error");

    if (meals.length === 0) {
        managerTodayStatus.textContent = "No meals are scheduled for today.";
        managerTodayEmpty.classList.remove("hidden");
        return;
    }

    managerTodayStatus.textContent =
        `${meals.length} meal${meals.length === 1 ? "" : "s"} scheduled for today.`;

    managerTodayList.innerHTML = meals.map(meal => {
        const status = String(meal.status || "").toUpperCase();
        const detail = status === "OPEN"
            ? `Voting is open until ${formatMealTime(meal.votingDeadline)}. Review votes or open the forecast.`
            : status === "CLOSED"
                ? "Service is closed. Review attendance and recorded food, or enter missing records."
                : status === "CANCELLED"
                    ? "This meal is cancelled. Its historical records remain available to review."
                    : "Meal status is unavailable.";

        return `
            <article class="manager-today-item">
                <div class="manager-today-item__main">
                    <p class="manager-today-item__type">${escapeHtml(meal.mealType)}</p>
                    <h3>${escapeHtml(meal.title)}</h3>
                    <p class="manager-today-item__detail">${escapeHtml(detail)}</p>
                </div>
                <div class="manager-today-item__action">
                    <span class="status-badge ${
                        status === "OPEN" ? "success" : status === "CANCELLED" ? "danger" : "neutral"
                    }">${escapeHtml(managerMealStatusLabel(status))}</span>
                    <a class="secondary-btn manager-open-meal"
                       href="#manager-meal-${escapeHtml(meal.id)}">Open meal</a>
                </div>
            </article>
        `;
    }).join("");
}

function applyManagerMealFilter() {
    const showPast = managerFilter === "past";
    const cards = [...managerMealContainer.querySelectorAll(".manager-meal-card")];
    let visibleCount = 0;

    for (const card of cards) {
        const isPast = card.dataset.mealDate < getIndiaCalendarDateKey(new Date());
        const visible = showPast ? isPast : !isPast;
        card.classList.toggle("hidden", !visible);
        if (visible) visibleCount++;
    }

    document.querySelectorAll("[data-manager-filter]").forEach(button => {
        button.setAttribute(
            "aria-pressed",
            String(button.dataset.managerFilter === managerFilter)
        );
    });

    if (cards.length > 0 && visibleCount === 0) {
        managerMealsEmpty.textContent = showPast
            ? "There are no past meals yet."
            : "No meals are scheduled for today or later.";
        managerMealsEmpty.classList.remove("hidden");
    } else if (cards.length > 0) {
        managerMealsEmpty.classList.add("hidden");
    }
}

function setManagerFilter(filter) {
    managerFilter = filter;
    applyManagerMealFilter();
}

// Render manager meal card
function renderManagerMeal(meal, summaryResult) {
    const card = document.createElement("article");
    card.className = "meal-card manager-meal-card";
    card.dataset.mealId = meal.id;
    card.dataset.mealDate = meal.mealDate;
    card.id = `manager-meal-${meal.id}`;

    const status = String(meal.status || "UNKNOWN").toUpperCase();
    card.dataset.mealStatus = status;
    const hasSummary = !summaryResult.error
        && summaryResult.summary
        && ["yesVotes", "noVotes", "totalVotes"].every(key =>
            Number.isSafeInteger(summaryResult.summary[key])
            && summaryResult.summary[key] >= 0
        );

    card.innerHTML = `
        <div class="meal-heading">
            <div>
                <span class="meal-label">${escapeHtml(meal.mealType)}</span>
                <h3>${escapeHtml(meal.title)}</h3>
            </div>
            <span class="status-badge ${
                status === "OPEN" ? "success" : status === "CANCELLED" ? "danger" : "neutral"
            }">${escapeHtml(managerMealStatusLabel(status))}</span>
        </div>

        ${meal.description
            ? `<p class="meal-description">${escapeHtml(meal.description)}</p>`
            : ""}

        <dl class="manager-meal-meta">
            <div><dt>Meal date</dt><dd>${escapeHtml(formatMealDate(meal.mealDate))}</dd></div>
            <div><dt>Voting deadline</dt><dd>${escapeHtml(formatMealTime(meal.votingDeadline))}</dd></div>
            <div><dt>Meal status</dt><dd>${escapeHtml(managerMealStatusLabel(status))}</dd></div>
        </dl>

        ${hasSummary ? `
            <section class="vote-summary manager-vote-summary"
                     aria-label="Voting summary">
                <div><span>YES votes</span><strong>${summaryResult.summary.yesVotes}</strong></div>
                <div><span>NO votes</span><strong>${summaryResult.summary.noVotes}</strong></div>
                <div><span>Total votes</span><strong>${summaryResult.summary.totalVotes}</strong></div>
            </section>
        ` : `
            <p class="feedback manager-summary-unavailable" role="status">
                Voting summary is unavailable. Refresh to try again.
            </p>
        `}

        <div class="manager-actions">
            <button type="button" class="edit-meal-btn"
                    data-action="edit"
                    ${status !== "OPEN" ? "disabled" : ""}>Edit</button>
            <button type="button" class="cancel-meal-btn"
                    data-action="cancel"
                    ${status === "CANCELLED" ? "disabled" : ""}>Cancel meal</button>
            <button type="button" class="forecast-meal-btn"
                    data-action="forecast"
                    ${status !== "OPEN" ? "disabled" : ""}>View forecast</button>
        </div>
        ${status !== "OPEN" ? `
            <p class="manager-action-note">
                ${status === "CANCELLED"
                    ? "This cancelled meal is read-only. Its saved records remain available to review."
                    : "Forecasts and meal edits are available only while voting is open. Attendance and consumption can still be recorded for closed meals."}
            </p>
        ` : ""}

        <section class="manager-record-section">
            <button type="button" class="record-toggle"
                    data-action="attendance-toggle"
                    aria-expanded="false"
                    aria-controls="attendance-panel-${escapeHtml(meal.id)}">
                Attendance <span aria-hidden="true">⌄</span>
            </button>
            <div id="attendance-panel-${escapeHtml(meal.id)}"
                 class="record-panel" hidden>
                <p class="record-message" data-attendance-message
                   role="status" aria-live="polite">
                    Attendance has not been loaded.
                </p>
                <button class="secondary-btn record-retry hidden"
                        type="button" data-action="retry-attendance">
                    Retry attendance
                </button>
                <div class="attendance-summary" data-attendance-summary hidden>
                    <div><span>Present</span><strong data-present-count>—</strong></div>
                    <div><span>Absent</span><strong data-absent-count>—</strong></div>
                    <div><span>Not marked</span><strong data-unmarked-count>—</strong></div>
                    <div><span>Total marked</span><strong data-marked-count>—</strong></div>
                </div>
                <div class="attendance-list"></div>
            </div>
        </section>

        <section class="manager-record-section">
            <button type="button" class="record-toggle"
                    data-action="consumption-toggle"
                    aria-expanded="false"
                    aria-controls="consumption-panel-${escapeHtml(meal.id)}">
                Food consumption <span aria-hidden="true">⌄</span>
            </button>
            <div id="consumption-panel-${escapeHtml(meal.id)}"
                 class="record-panel" hidden>
                <p class="record-message" data-consumption-message
                   role="status" aria-live="polite">
                    Food consumption has not been loaded.
                </p>
                <button class="secondary-btn record-retry hidden"
                        type="button" data-action="retry-consumption">
                    Retry food record
                </button>
                <form class="consumption-form">
                    <div class="consumption-inputs">
                        <div class="form-group">
                            <label for="prepared-${escapeHtml(meal.id)}">Food prepared (servings)</label>
                            <input id="prepared-${escapeHtml(meal.id)}"
                                   name="preparedServings" type="number"
                                   min="0" max="2147483647" step="1" required>
                        </div>
                        <div class="form-group">
                            <label for="leftover-${escapeHtml(meal.id)}">Food left over (servings)</label>
                            <input id="leftover-${escapeHtml(meal.id)}"
                                   name="leftoverServings" type="number"
                                   min="0" max="2147483647" step="1" required>
                        </div>
                    </div>
                    <p class="consumption-formula">
                        Consumed = prepared − left over. The recorded value updates after a successful save.
                    </p>
                    <button class="save-record-btn" type="submit">
                        Save food record
                    </button>
                </form>
                <p class="consumed-result">
                    <span data-consumption-state>Not recorded</span>
                    <strong data-consumed-servings>—</strong>
                </p>
            </div>
        </section>
    `;

    managerMealContainer.appendChild(card);
}

function updateAttendanceSummary(panel) {
    panel.querySelector("[data-present-count]").textContent =
        panel.dataset.presentCount ?? "—";
    panel.querySelector("[data-absent-count]").textContent =
        panel.dataset.absentCount ?? "—";
    panel.querySelector("[data-unmarked-count]").textContent =
        panel.dataset.unmarkedCount ?? "—";
    panel.querySelector("[data-marked-count]").textContent =
        panel.dataset.markedCount ?? "—";
    panel.querySelector("[data-attendance-summary]").hidden = false;
}

async function loadAttendancePanel(card) {
    const panel = card.querySelector("[data-attendance-message]").parentElement;
    if (panel.dataset.loaded === "true" || panel.dataset.loading === "true") {
        return;
    }

    panel.dataset.loading = "true";
    const message = panel.querySelector("[data-attendance-message]");
    const retryButton = panel.querySelector('[data-action="retry-attendance"]');
    const list = panel.querySelector(".attendance-list");
    const summary = panel.querySelector("[data-attendance-summary]");
    retryButton.classList.add("hidden");
    summary.hidden = true;
    list.replaceChildren();
    setRecordFeedback(message, "Loading students and attendance...", "pending");

    try {
        const [students, records] = await Promise.all([
            loadManagerStudents(),
            apiRequest(`/meals/${card.dataset.mealId}/attendance`)
        ]);
        if (!Array.isArray(students) || !Array.isArray(records)) {
            throw new Error("The attendance response was not in the expected format.");
        }

        const savedAttendance = new Map(
            records
                .filter(record =>
                    record.status === "PRESENT" || record.status === "ABSENT"
                )
                .map(record => [String(record.studentId), record.status])
        );
        const presentCount = students.filter(student =>
            savedAttendance.get(String(student.id)) === "PRESENT"
        ).length;
        const absentCount = students.filter(student =>
            savedAttendance.get(String(student.id)) === "ABSENT"
        ).length;
        const markedCount = presentCount + absentCount;
        panel.dataset.presentCount = String(presentCount);
        panel.dataset.absentCount = String(absentCount);
        panel.dataset.markedCount = String(markedCount);
        panel.dataset.unmarkedCount = String(
            Math.max(0, students.length - markedCount)
        );
        panel.dataset.studentCount = String(students.length);
        updateAttendanceSummary(panel);

        if (students.length === 0) {
            list.innerHTML = '<p class="record-empty">No students are registered.</p>';
        } else {
            const readOnly = card.dataset.mealStatus === "CANCELLED";
            list.innerHTML = students.map(student => {
                const studentId = String(student.id);
                const savedStatus = savedAttendance.get(studentId) || "";
                const id = `attendance-${card.dataset.mealId}-${studentId}`;
                const stateLabel = savedStatus === "PRESENT"
                    ? "Present"
                    : savedStatus === "ABSENT"
                        ? "Absent"
                        : "Not marked";
                return `
                    <form class="attendance-row"
                          data-student-id="${escapeHtml(studentId)}"
                          data-saved-status="${escapeHtml(savedStatus)}">
                        <div class="attendance-row-heading">
                            <strong>${escapeHtml(student.fullName)}</strong>
                            <span class="attendance-state"
                                  data-attendance-state>${stateLabel}</span>
                        </div>
                        <select id="${escapeHtml(id)}" name="status"
                                aria-label="Attendance status for ${escapeHtml(student.fullName)}"
                                ${readOnly ? "disabled" : ""}>
                            <option value="" ${savedStatus === "" ? "selected" : ""}>Not marked</option>
                            <option value="PRESENT" ${savedStatus === "PRESENT" ? "selected" : ""}>Present</option>
                            <option value="ABSENT" ${savedStatus === "ABSENT" ? "selected" : ""}>Absent</option>
                        </select>
                        <button class="save-record-btn" type="submit"
                                ${readOnly ? "disabled" : ""}>
                            ${savedStatus ? "Update" : "Save"}
                        </button>
                        <p class="record-message attendance-row-message"
                           role="status" aria-live="polite"></p>
                    </form>
                `;
            }).join("");
        }

        panel.dataset.loaded = "true";
        setRecordFeedback(
            message,
            card.dataset.mealStatus === "CANCELLED"
                ? "Attendance is read-only because this meal is cancelled."
                : "Attendance loaded. Unmarked students are excluded from present and absent counts.",
            card.dataset.mealStatus === "CANCELLED" ? "idle" : "success"
        );
    } catch (error) {
        setRecordFeedback(
            message,
            `Could not load attendance: ${error.message}`,
            "error"
        );
        retryButton.classList.remove("hidden");
    } finally {
        panel.dataset.loading = "false";
    }
}

async function loadConsumptionPanel(card) {
    const panel = card.querySelector("[data-consumption-message]").parentElement;
    if (panel.dataset.loaded === "true" || panel.dataset.loading === "true") {
        return;
    }

    panel.dataset.loading = "true";
    const message = panel.querySelector("[data-consumption-message]");
    const retryButton = panel.querySelector('[data-action="retry-consumption"]');
    const form = panel.querySelector(".consumption-form");
    const preparedInput = form.elements.preparedServings;
    const leftoverInput = form.elements.leftoverServings;
    const saveButton = form.querySelector("button[type='submit']");
    const readOnly = card.dataset.mealStatus === "CANCELLED";
    retryButton.classList.add("hidden");
    form.dataset.ready = "false";
    saveButton.disabled = true;
    if (readOnly) {
        preparedInput.disabled = true;
        leftoverInput.disabled = true;
    }
    setRecordFeedback(message, "Loading food record...", "pending");

    try {
        const record = await apiRequest(
            `/meals/${card.dataset.mealId}/consumption`
        );
        if (!isValidConsumptionRecord(record)) {
            throw new Error("The food record was not in the expected format.");
        }
        preparedInput.value = String(record.preparedServings);
        leftoverInput.value = String(record.leftoverServings);
        form.dataset.hasRecord = "true";
        form.dataset.savedPrepared = String(record.preparedServings);
        form.dataset.savedLeftover = String(record.leftoverServings);
        panel.querySelector("[data-consumption-state]").textContent =
            "Recorded actual";
        panel.querySelector("[data-consumed-servings]").textContent =
            `${record.consumedServings} servings`;
        form.dataset.ready = "true";
        panel.dataset.loaded = "true";
        setRecordFeedback(message, "Saved food record loaded.", "success");
    } catch (error) {
        if (error.status === 404) {
            preparedInput.value = "";
            leftoverInput.value = "";
            form.dataset.hasRecord = "false";
            form.dataset.savedPrepared = "";
            form.dataset.savedLeftover = "";
            form.dataset.ready = "true";
            panel.querySelector("[data-consumption-state]").textContent =
                "Not recorded";
            panel.querySelector("[data-consumed-servings]").textContent = "—";
            panel.dataset.loaded = "true";
            setRecordFeedback(
                message,
                "No food record yet. Values are not recorded until you save them.",
                "idle"
            );
        } else {
            setRecordFeedback(
                message,
                `Could not load food record: ${error.message}`,
                "error"
            );
            retryButton.classList.remove("hidden");
        }
    } finally {
        panel.dataset.loading = "false";
        saveButton.disabled = readOnly || form.dataset.ready !== "true";
    }
}

function isValidConsumptionRecord(record) {
    return record
        && Number.isSafeInteger(record.preparedServings)
        && record.preparedServings >= 0
        && Number.isSafeInteger(record.leftoverServings)
        && record.leftoverServings >= 0
        && record.leftoverServings <= record.preparedServings
        && Number.isSafeInteger(record.consumedServings)
        && record.consumedServings ===
            record.preparedServings - record.leftoverServings;
}

function setRecordFeedback(element, message, state = "idle") {
    element.textContent = message;
    element.classList.toggle("success", state === "success");
    element.classList.toggle("error", state === "error");
    element.classList.toggle("pending", state === "pending");
    element.setAttribute("role", state === "error" ? "alert" : "status");
    element.setAttribute("aria-live", state === "error" ? "assertive" : "polite");
}

async function saveAttendance(form) {
    const card = form.closest(".manager-meal-card");
    const select = form.elements.status;
    const button = form.querySelector("button[type='submit']");
    const message = form.querySelector(".attendance-row-message");
    const status = select.value;

    if (!status) {
        setRecordFeedback(message, "Choose Present or Absent before saving.", "error");
        select.focus();
        return;
    }
    if (form.dataset.saving === "true") return;

    form.dataset.saving = "true";
    button.disabled = true;
    select.disabled = true;
    setRecordFeedback(message, "Saving attendance...", "pending");

    try {
        const result = await apiRequest(
            `/meals/${card.dataset.mealId}/attendance`,
            {
                method: "POST",
                body: JSON.stringify({
                    studentId: Number(form.dataset.studentId),
                    status
                })
            }
        );
        if (result.status !== "PRESENT" && result.status !== "ABSENT") {
            throw new Error("The saved attendance status was not recognized.");
        }

        const previousStatus = form.dataset.savedStatus || "";
        const panel = form.closest(".record-panel");
        const presentCount = Number(panel.dataset.presentCount || 0)
            - (previousStatus === "PRESENT" ? 1 : 0)
            + (result.status === "PRESENT" ? 1 : 0);
        const absentCount = Number(panel.dataset.absentCount || 0)
            - (previousStatus === "ABSENT" ? 1 : 0)
            + (result.status === "ABSENT" ? 1 : 0);
        const markedCount = Number(panel.dataset.markedCount || 0)
            + (previousStatus ? 0 : 1);
        const unmarkedCount = Math.max(
            0,
            Number(panel.dataset.studentCount || 0) - markedCount
        );

        panel.dataset.presentCount = String(presentCount);
        panel.dataset.absentCount = String(absentCount);
        panel.dataset.markedCount = String(markedCount);
        panel.dataset.unmarkedCount = String(unmarkedCount);
        form.dataset.savedStatus = result.status;
        select.value = result.status;
        form.querySelector("[data-attendance-state]").textContent =
            result.status === "PRESENT" ? "Present" : "Absent";
        button.textContent = "Update";
        updateAttendanceSummary(panel);
        setRecordFeedback(message, "Attendance saved.", "success");
    } catch (error) {
        setRecordFeedback(
            message,
            `Could not save attendance: ${error.message}`,
            "error"
        );
    } finally {
        form.dataset.saving = "false";
        button.disabled = card.dataset.mealStatus === "CANCELLED";
        select.disabled = card.dataset.mealStatus === "CANCELLED";
    }
}

async function saveConsumption(form) {
    const card = form.closest(".manager-meal-card");
    const panel = form.closest(".record-panel");
    const preparedInput = form.elements.preparedServings;
    const leftoverInput = form.elements.leftoverServings;
    const button = form.querySelector("button[type='submit']");
    const message = panel.querySelector("[data-consumption-message]");
    const prepared = Number(preparedInput.value);
    const leftover = Number(leftoverInput.value);

    if (form.dataset.ready !== "true") {
        setRecordFeedback(
            message,
            "The saved food record could not be verified. Retry loading it before saving.",
            "error"
        );
        return;
    }
    if (!preparedInput.value || !leftoverInput.value
            || !Number.isSafeInteger(prepared) || !Number.isSafeInteger(leftover)
            || prepared < 0 || leftover < 0
            || prepared > 2147483647 || leftover > 2147483647) {
        setRecordFeedback(
            message,
            "Enter non-negative whole numbers for both serving counts.",
            "error"
        );
        return;
    }
    if (leftover > prepared) {
        setRecordFeedback(
            message,
            "Food left over cannot exceed food prepared.",
            "error"
        );
        return;
    }
    if (form.dataset.saving === "true") return;

    form.dataset.saving = "true";
    button.disabled = true;
    preparedInput.disabled = true;
    leftoverInput.disabled = true;
    setRecordFeedback(message, "Saving food record...", "pending");

    try {
        const result = await apiRequest(
            `/meals/${card.dataset.mealId}/consumption`,
            {
                method: "POST",
                body: JSON.stringify({
                    preparedServings: prepared,
                    leftoverServings: leftover
                })
            }
        );
        if (!isValidConsumptionRecord(result)) {
            throw new Error("The saved food record was not in the expected format.");
        }

        preparedInput.value = String(result.preparedServings);
        leftoverInput.value = String(result.leftoverServings);
        form.dataset.hasRecord = "true";
        form.dataset.savedPrepared = String(result.preparedServings);
        form.dataset.savedLeftover = String(result.leftoverServings);
        panel.querySelector("[data-consumption-state]").textContent =
            "Recorded actual";
        panel.querySelector("[data-consumed-servings]").textContent =
            `${result.consumedServings} servings`;
        setRecordFeedback(message, "Food record saved.", "success");
    } catch (error) {
        setRecordFeedback(
            message,
            `Could not save food record: ${error.message}`,
            "error"
        );
    } finally {
        form.dataset.saving = "false";
        const readOnly = card.dataset.mealStatus === "CANCELLED";
        preparedInput.disabled = readOnly;
        leftoverInput.disabled = readOnly;
        button.disabled = readOnly;
    }
}

function managerFormValues() {
    return [
        managerMealTitle.value,
        managerMealDescription.value,
        managerMealDate.value,
        managerMealType.value,
        managerVotingDeadline.value
    ];
}

function managerFormIsDirty() {
    return managerFormBaseline !== null
        && JSON.stringify(managerFormValues()) !== managerFormBaseline;
}

function openManagerForm(meal = null, opener = null) {
    if (managerMealForm.dataset.saving === "true") return;

    managerMealForm.reset();
    editingMealId = meal ? meal.id : null;
    managerFormOpener = opener;
    managerFormTitle.textContent = meal ? "Edit meal" : "Create meal";
    managerMealSubmit.textContent = meal ? "Save changes" : "Create meal";
    cancelMealEdit.textContent = meal ? "Close editing" : "Close form";

    if (meal) {
        managerMealTitle.value = meal.title || "";
        managerMealDescription.value = meal.description || "";
        managerMealDate.value = meal.mealDate || "";
        managerMealType.value = meal.mealType || "LUNCH";
        managerVotingDeadline.value = meal.votingDeadline
            ? meal.votingDeadline.slice(0, 16)
            : "";
    }

    managerFormBaseline = JSON.stringify(managerFormValues());
    managerFormSection.classList.remove("hidden");
    setRecordFeedback(managerFormMessage, "", "idle");
    managerFormSection.scrollIntoView({ behavior: "smooth", block: "start" });
    managerMealTitle.focus({ preventScroll: true });
}

function resetManagerForm(hide = true) {
    editingMealId = null;
    managerMealForm.reset();
    managerFormTitle.textContent = "Create meal";
    managerMealSubmit.textContent = "Create meal";
    cancelMealEdit.textContent = "Close form";
    managerFormBaseline = JSON.stringify(managerFormValues());
    setRecordFeedback(managerFormMessage, "", "idle");
    if (hide) {
        managerFormSection.classList.add("hidden");
    }
}

function openManagerConfirmation(type, options = {}) {
    pendingManagerConfirmation = { type, ...options };
    managerConfirmFeedback.textContent = "";
    managerConfirmFeedback.classList.remove("error", "success", "pending");
    managerConfirmCancel.disabled = false;
    managerConfirmAction.disabled = false;
    managerConfirmAction.classList.toggle("danger-btn", type === "cancel-meal");
    managerConfirmAction.classList.toggle("primary-btn", type !== "cancel-meal");

    if (type === "cancel-meal") {
        managerConfirmTitle.textContent = "Cancel this meal?";
        managerConfirmMessage.textContent =
            `Students will no longer be able to vote for “${options.mealTitle}”. Existing records will remain available.`;
        managerConfirmCancel.textContent = "Keep meal";
        managerConfirmAction.textContent = "Cancel meal";
    } else {
        managerConfirmTitle.textContent = "Discard your changes?";
        managerConfirmMessage.textContent =
            "The information you entered will be cleared. This will not change a saved meal.";
        managerConfirmCancel.textContent = "Keep editing";
        managerConfirmAction.textContent = "Discard changes";
    }

    managerConfirmDialog.showModal();
    managerConfirmCancel.focus();
}

function closeManagerConfirmation(focusTarget = null) {
    const opener = pendingManagerConfirmation?.opener;
    pendingManagerConfirmation = null;
    if (managerConfirmDialog.open) managerConfirmDialog.close();
    const target = focusTarget
        || (opener?.isConnected ? opener : managerMealsTitle);
    target?.focus({ preventScroll: true });
}

async function confirmManagerAction() {
    const pending = pendingManagerConfirmation;
    if (!pending || managerConfirmAction.disabled) return;

    if (pending.type === "discard-form") {
        resetManagerForm();
        closeManagerConfirmation(managerCreateMeal);
        return;
    }

    managerConfirmAction.disabled = true;
    managerConfirmCancel.disabled = true;
    setRecordFeedback(managerConfirmFeedback, "Cancelling meal...", "pending");

    try {
        await apiRequest(`/meals/${pending.mealId}/cancel`, {
            method: "PATCH"
        });
        const listLoaded = await loadManagerMeals();
        setRecordFeedback(
            managerMealsStatus,
            listLoaded
                ? "Meal cancelled. Students can no longer vote for it."
                : "Meal cancelled, but the updated list could not be loaded. Refresh to see the change.",
            listLoaded ? "success" : "error"
        );
        closeManagerConfirmation(managerMealsTitle);
    } catch (error) {
        setRecordFeedback(
            managerConfirmFeedback,
            `Could not cancel this meal: ${error.message}`,
            "error"
        );
        managerConfirmAction.disabled = false;
        managerConfirmCancel.disabled = false;
    }
}

managerMealForm.addEventListener("submit", async event => {
    event.preventDefault();
    if (managerMealForm.dataset.saving === "true") return;

    const deadline = managerVotingDeadline.value;
    if (!managerMealDate.value || !deadline) return;

    const isEditing = editingMealId !== null;
    const requestData = {
        title: managerMealTitle.value.trim(),
        description: managerMealDescription.value.trim(),
        mealDate: managerMealDate.value,
        mealType: managerMealType.value,
        votingDeadline: `${deadline}:00`
    };
    let focusTitleAfterSave = false;

    managerMealForm.dataset.saving = "true";
    managerMealForm.setAttribute("aria-busy", "true");
    managerMealSubmit.disabled = true;
    cancelMealEdit.disabled = true;
    openCreateMealButtons.forEach(button => { button.disabled = true; });
    for (const field of managerMealForm.elements) {
        if (field !== managerMealSubmit) field.disabled = true;
    }
    setRecordFeedback(managerFormMessage, "Saving meal...", "pending");

    try {
        if (isEditing) {
            await apiRequest(`/meals/${editingMealId}`, {
                method: "PUT",
                body: JSON.stringify(requestData)
            });
        } else {
            await apiRequest("/meals", {
                method: "POST",
                body: JSON.stringify(requestData)
            });
        }

        const listLoaded = await loadManagerMeals();
        if (isEditing) {
            resetManagerForm();
            setRecordFeedback(
                managerMealsStatus,
                listLoaded
                    ? "Meal changes saved."
                    : "Meal changes saved, but the updated list could not be loaded. Refresh to see the change.",
                listLoaded ? "success" : "error"
            );
            managerFormSection.classList.add("hidden");
            managerMealsTitle.focus({ preventScroll: true });
        } else {
            resetManagerForm(false);
            setRecordFeedback(
                managerFormMessage,
                listLoaded
                    ? "Meal created. You can schedule another or close this form."
                    : "Meal created, but the updated list could not be loaded. Refresh to see the change.",
                listLoaded ? "success" : "error"
            );
            focusTitleAfterSave = true;
        }
    } catch (error) {
        setRecordFeedback(
            managerFormMessage,
            `Could not save this meal: ${error.message}`,
            "error"
        );
    } finally {
        managerMealForm.dataset.saving = "false";
        managerMealForm.removeAttribute("aria-busy");
        managerMealSubmit.disabled = false;
        cancelMealEdit.disabled = false;
        openCreateMealButtons.forEach(button => { button.disabled = false; });
        for (const field of managerMealForm.elements) {
            if (field !== managerMealSubmit) field.disabled = false;
        }
        if (focusTitleAfterSave) {
            managerMealTitle.focus({ preventScroll: true });
        }
    }
});

cancelMealEdit.addEventListener("click", () => {
    if (managerFormIsDirty()) {
        openManagerConfirmation("discard-form", {
            opener: cancelMealEdit
        });
        return;
    }

    resetManagerForm();
    (managerFormOpener?.isConnected
        ? managerFormOpener
        : managerMealsTitle).focus({ preventScroll: true });
});

openCreateMealButtons.forEach(button => {
    button.addEventListener("click", () =>
        openManagerForm(null, button)
    );
});

managerConfirmCancel.addEventListener("click", () =>
    closeManagerConfirmation(
        pendingManagerConfirmation?.opener?.isConnected
            ? pendingManagerConfirmation.opener
            : managerMealsTitle
    )
);
managerConfirmAction.addEventListener("click", confirmManagerAction);
managerConfirmDialog.addEventListener("cancel", event => {
    event.preventDefault();
    closeManagerConfirmation();
});

document.querySelector(".manager-meal-filters").addEventListener("click", event => {
    const button = event.target instanceof Element
        ? event.target.closest("[data-manager-filter]")
        : null;
    if (!button) return;
    setManagerFilter(button.dataset.managerFilter);
});

managerMealContainer.addEventListener("change", event => {
    const select = event.target;
    if (!(select instanceof HTMLSelectElement)
            || !select.matches(".attendance-row select")) return;

    const form = select.closest(".attendance-row");
    const status = select.value;
    const savedStatus = form.dataset.savedStatus || "";
    const state = form.querySelector("[data-attendance-state]");
    if (status === savedStatus) {
        state.textContent = status === "PRESENT"
            ? "Present"
            : status === "ABSENT"
                ? "Absent"
                : "Not marked";
    } else {
        state.textContent = "Unsaved change";
    }
});

managerMealContainer.addEventListener("input", event => {
    const input = event.target;
    if (!(input instanceof HTMLInputElement)
            || !input.matches(".consumption-form input")) return;

    const form = input.closest(".consumption-form");
    if (form.dataset.ready !== "true" || form.dataset.saving === "true") return;

    const hasRecord = form.dataset.hasRecord === "true";
    const changed = hasRecord
        ? form.elements.preparedServings.value !== form.dataset.savedPrepared
            || form.elements.leftoverServings.value !== form.dataset.savedLeftover
        : Boolean(
            form.elements.preparedServings.value
            || form.elements.leftoverServings.value
        );
    const message = form.closest(".record-panel")
        .querySelector("[data-consumption-message]");
    if (changed) {
        setRecordFeedback(
            message,
            hasRecord
                ? "Unsaved changes. The value below is the last saved record."
                : "Not recorded yet. Save these values to record actual servings.",
            "pending"
        );
    } else {
        setRecordFeedback(
            message,
            hasRecord ? "Saved food record loaded." : "No food record yet.",
            hasRecord ? "success" : "idle"
        );
    }
});

managerMealContainer.addEventListener("click", async event => {
    const button = event.target instanceof Element
        ? event.target.closest("button[data-action]")
        : null;
    if (!button || button.disabled) return;

    const card = button.closest(".manager-meal-card");
    if (!card) return;
    const mealId = card.dataset.mealId;
    const action = button.dataset.action;

    if (action === "attendance-toggle" || action === "consumption-toggle") {
        const panel = document.getElementById(button.getAttribute("aria-controls"));
        const expanded = button.getAttribute("aria-expanded") === "true";
        button.setAttribute("aria-expanded", String(!expanded));
        panel.hidden = expanded;

        if (!expanded) {
            if (action === "attendance-toggle") {
                await loadAttendancePanel(card);
            } else {
                await loadConsumptionPanel(card);
            }
        }
        return;
    }

    if (action === "retry-attendance") {
        await loadAttendancePanel(card);
        return;
    }
    if (action === "retry-consumption") {
        await loadConsumptionPanel(card);
        return;
    }

    if (action === "edit") {
        try {
            const meal = await apiRequest(`/meals/${mealId}`);
            if (Number(meal.createdById) !== Number(currentUser?.id)) {
                throw new Error("You can only edit meals you manage.");
            }
            openManagerForm(meal, button);
        } catch (error) {
            setRecordFeedback(
                managerMealsStatus,
                `Could not open this meal for editing: ${error.message}`,
                "error"
            );
        }
        return;
    }

    if (action === "cancel") {
        openManagerConfirmation("cancel-meal", {
            mealId,
            mealTitle: card.querySelector(".meal-heading h3").textContent,
            opener: button
        });
        return;
    }

    if (action === "forecast") {
        await loadMealForecast(card, button);
    }
});

managerMealContainer.addEventListener("submit", async event => {
    const form = event.target;
    if (!(form instanceof HTMLFormElement)) return;

    if (form.matches(".attendance-row")) {
        event.preventDefault();
        await saveAttendance(form);
    } else if (form.matches(".consumption-form")) {
        event.preventDefault();
        await saveConsumption(form);
    }
});

async function loadMealForecast(card, button) {
    if (card.dataset.forecastLoading === "true") return;
    card.dataset.forecastLoading = "true";
    button.disabled = true;
    button.textContent = "Loading forecast...";
    showForecastLoading(card);

    try {
        const forecast = await apiRequest(
            `/meals/${card.dataset.mealId}/forecast`
        );
        showForecast(card, forecast);
    } catch (error) {
        showForecastError(card, error);
    } finally {
        card.dataset.forecastLoading = "false";
        button.disabled = false;
        button.textContent = button.classList.contains("forecast-meal-btn")
            ? "View forecast"
            : "Retry forecast";
    }
}

function getForecastPanel(card) {
    let panel = card.querySelector(".forecast-panel");
    if (!panel) {
        panel = document.createElement("section");
        panel.className = "forecast-panel";
        panel.setAttribute("aria-live", "polite");
        panel.setAttribute("aria-atomic", "true");
        const firstRecordSection = card.querySelector(".manager-record-section");
        card.insertBefore(panel, firstRecordSection || null);
    }
    return panel;
}

function showForecastLoading(card) {
    const panel = getForecastPanel(card);
    panel.innerHTML = `
        <h3>Forecast estimate</h3>
        <p class="record-message" role="status">Loading forecast…</p>
    `;
}

function showForecastError(card, error) {
    const panel = getForecastPanel(card);
    panel.replaceChildren();
    const heading = document.createElement("h3");
    heading.textContent = "Forecast unavailable";
    const message = document.createElement("p");
    message.className = "record-message error";
    message.setAttribute("role", "alert");
    message.textContent = `Could not load the forecast: ${error.message}`;
    const retry = document.createElement("button");
    retry.type = "button";
    retry.className = "secondary-btn";
    retry.dataset.action = "forecast";
    retry.textContent = "Retry forecast";
    panel.append(heading, message, retry);
}

function showForecast(card, forecast) {
    const valid = forecast
        && Number.isSafeInteger(forecast.predictedServings)
        && forecast.predictedServings >= 0
        && Number.isSafeInteger(forecast.yesVotes)
        && forecast.yesVotes >= 0
        && Number.isSafeInteger(forecast.historicalMealsUsed)
        && forecast.historicalMealsUsed >= 0
        && Number.isFinite(forecast.historicalConsumptionRatio)
        && forecast.historicalConsumptionRatio >= 0;
    if (!valid) {
        showForecastError(card, new Error("The forecast response was incomplete."));
        return;
    }

    const panel = getForecastPanel(card);
    panel.innerHTML = `
        <h3>Forecast estimate</h3>
        <div class="forecast-result">
            <span>Recommended servings</span>
            <strong data-forecast-servings></strong>
        </div>
        <div class="forecast-details">
            <p>YES votes: <strong data-forecast-votes></strong></p>
            <p>Historical meals used: <strong data-forecast-history></strong></p>
            <p>Historical demand factor: <strong data-forecast-factor></strong></p>
        </div>
        <p class="forecast-explanation" data-forecast-explanation></p>
        <p class="forecast-recommendation" data-forecast-recommendation></p>
    `;
    panel.querySelector("[data-forecast-servings]").textContent =
        `${forecast.predictedServings} servings`;
    panel.querySelector("[data-forecast-votes]").textContent =
        String(forecast.yesVotes);
    panel.querySelector("[data-forecast-history]").textContent =
        String(forecast.historicalMealsUsed);
    panel.querySelector("[data-forecast-factor]").textContent =
        forecast.historicalMealsUsed === 0
            ? "Not available (cold start)"
            : `${(forecast.historicalConsumptionRatio * 100).toFixed(1)}%`;
    panel.querySelector("[data-forecast-explanation]").textContent =
        forecast.historicalMealsUsed === 0
                ? "No eligible history was available. This cold-start estimate uses YES votes and a safety buffer."
                : `This estimate combines YES votes with attendance and food consumed across ${forecast.historicalMealsUsed} past meal${forecast.historicalMealsUsed === 1 ? "" : "s"}, then adds a safety buffer. The historical demand factor is not accuracy or confidence.`;
    panel.querySelector("[data-forecast-recommendation]").textContent =
        typeof forecast.recommendation === "string"
            ? forecast.recommendation
            : "";
}

refreshManagerMeals.addEventListener("click", loadManagerMeals);

// Logout
logoutButton.addEventListener("click", () => {
    localStorage.removeItem(TOKEN_KEY);
    currentUser = null;
    showAuthScreen();
    emailInput.focus();
});

// Initialize
async function initializeApp() {
    loadTheme();
    refreshSeasonalTheme();

    const token = localStorage.getItem(TOKEN_KEY);

    if (!token) {
        showAuthScreen();
        return;
    }

    try {
        const user = await getCurrentUser();
        showDashboard(user);
    } catch (error) {
        localStorage.removeItem(TOKEN_KEY);
        showAuthScreen("Session expired. Please login again.");
    }
}

initializeApp();

console.log("ZeroPlate dashboard initialized.");
