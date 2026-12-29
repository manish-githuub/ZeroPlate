# ZeroPlate Frontend Implementation Plan

## Status and scope

This plan tracks completed and planned implementation batches. Implementation
preserves the existing vanilla HTML/CSS/JavaScript architecture, APIs, and
working behavior.

## Ordered implementation batches

### Batch 0 — Audit and product specification

**Status:** Complete.

- Audit current frontend behavior and API capability.
- Establish screen flows, accessibility expectations, and visual direction.
- Identify reports/admin data gaps rather than fabricating unsupported values.

### Batch 1 — Core design tokens and shared components

**Status:** Complete.

**Prerequisite for seasonal work.**

- Establish light/dark semantic tokens for page/surface/text/border, forest
  brand, and success/warning/error states.
- Normalize typography, spacing, radii, responsive layout, focus, and motion
  rules.
- Establish shared shell/header/navigation, buttons, form controls, status
  badges, feedback/empty states, and a small banner component.
- Verify contrast and keyboard behavior before applying tokens to workflows.
- Preserve the existing theme preference and ensure every shared component
  behaves consistently in both modes.

**Exit criteria:** Shared components can be used without one-off visual rules;
both themes have readable focus, status, and form states; responsive and
reduced-motion baselines are documented and testable.

### Batch 2 — Seasonal UI Theme System

**Separate, additive batch. Do not start before Batch 1 exit criteria pass.**

**Status:** Complete.

#### Implemented architecture

- Keep the professional ZeroPlate theme as the default on every date outside
  the configured ranges.
- Add an independent season marker on the shared application root; keep it
  separate from the light/dark preference. Seasonal styles use only decorative
  tokens and do not replace core brand or semantic operational tokens.
- Resolve month/day with `Intl.DateTimeFormat` configured explicitly for
  `Asia/Kolkata`; never rely on the browser’s local time zone or UTC date
  boundaries.
- Schedule:
  - Christmas: December 20 through December 26, inclusive.
  - New Year: December 31 through January 2, inclusive, including year rollover.
  - Default: all other India-local dates.
- Render one compact seasonal greeting/banner in the shared shell. Put optional
  CSS-only decorations in a separate non-interactive layer, away from forms,
  meal data, charts, and action targets.
- Use a small set of limited seasonal accents; do not recolor YES/NO actions,
  attendance/consumption controls, forecast values, or success/warning/error
  statuses.
- Use no heavy images, new libraries, or animation dependencies. Any optional
  motion must be subtle and disabled under `prefers-reduced-motion: reduce`.
- Re-evaluate the active season at initial load, on focus/visibility restore,
  and at the next India-local day boundary. Do not store seasonal state in
  localStorage. The light/dark preference remains independent.

#### Seasonal test and review cases

1. Date resolver returns Christmas for Dec 20 and Dec 26 India-local, but
   Default for Dec 19 and Dec 27.
2. Date resolver returns New Year for Dec 31, Jan 1, and Jan 2 India-local, but
   Default for Dec 30 and Jan 3.
3. Use a fixed instant near midnight where UTC and India-local dates differ;
   verify the result follows `Asia/Kolkata`.
4. Verify year rollover from December to January and exact inclusive/exclusive
   edges.
5. Verify an open page switches at the India-local date change; a suspended
   background tab updates when restored.
6. Verify seasonal selection does not modify light/dark preference in any
   season.
7. Verify reduced-motion mode disables seasonal animation and leaves static
   decoration and all functions intact.
8. Review desktop, tablet, and mobile: banner does not consume excessive
   vertical space, obscure content, cause layout shift, or compete with the
   primary task.
9. Accessibility review: banner is understandable without color; decorative
   elements are ignored by assistive technology; contrast/focus targets remain
   compliant.
10. Regression review: student vote, manager meal actions, forecast,
    attendance, consumption, and form validation are unchanged.
11. Verify Default theme is restored automatically on Dec 27, Dec 30, and Jan 3.

**Validation result:** Passed browser checks using fixed timestamps for all
listed date boundaries, including a UTC Dec 19 instant that is Dec 20 in
India. The next-date timer boundary and focus/visibility refreshes were
verified; light/dark composition and unchanged theme storage were confirmed.
The static CSS decoration remains non-animated under reduced motion. The
seasonal banner was checked at 320px, 375px, 768px, and 1280px in both themes;
it stayed within the viewport and its text contrast exceeded 4.5:1. Auth mode
switching and the saved light/dark toggle remained functional. Live API-backed
meal mutations were not exercised; their handlers and API contracts were not
changed in this batch.

**Exit criteria:** Correct India-time schedule, automatic reversion, theme
composition, reduced-motion behavior, accessibility review, and no operational
flow regressions.

### Batch 3 — Shared shell and authentication

**Status:** Complete.

- Replace inert navigation/profile controls with working, role-aware actions.
- Refine sign-in and student registration, password visibility, validation,
  loading, and recovery states.
- Preserve JWT behavior and role-based routing.

**Implemented:** Student and manager navigation points to their existing
dashboard sections; administrators get an Access link to the existing
not-yet-available message rather than a fabricated dashboard. The account
control displays available account details and role, exposes the saved theme
toggle, and logs out. Sign-in and student registration provide inline
validation, loading, success, and error feedback; password visibility is
toggleable. Expired sessions clear the JWT and return to sign-in. Account
details are cleared on logout/session expiry.

**Validation result:** Passed `node --check FRONTEND/js/app.js` and
`git diff --check`. Browser checks with mocked API responses covered login
success/failure, registration success and required-name validation, password
visibility, delayed loading feedback, valid session restoration, expired
session cleanup, logout, account menu/Escape focus restoration, and role
navigation/restrictions for Student, Manager, and Admin. Keyboard focus was
visible; no horizontal overflow was found at 320px, 375px, 768px, or 1280px.
Authenticated theme switching preserved a seasonal banner and its season
marker. API behavior was mocked; live backend authentication was not exercised.

**Exit criteria:** Shared-shell actions, authentication states, role-aware
navigation, keyboard/mobile checks, and seasonal/light-dark compatibility were
verified. Admin management tools remain unavailable because the existing
application has no admin operations UI.

### Batch 4 — Student Meals

**Status:** Implemented; live vote mutation was not exercised because no
designated test meal was approved.

- Prioritize today/upcoming meals and put past meals behind a secondary filter.
- Improve vote/deadline state clarity, saved-vote feedback, and failure recovery.
- Verify mobile, keyboard, and live-region behavior.

**Implemented:** Student meals are grouped by India-local date into Today,
Upcoming, and a collapsed Past filter. Cards show meal type, date, deadline,
meal status, voting availability, and the saved vote. Unknown vote state blocks
submission until a retry succeeds. Vote saving disables both actions, reports
success inline, and marks the vote unknown after an ambiguous error so the
student can reconcile with the API. Meal fields rendered into HTML are escaped.

**Validation result:** `node --check FRONTEND/js/app.js` passed. Mocked browser
checks covered empty/no-vote, saved YES/NO, CLOSED/CANCELLED, failed vote reads
(including non-vote 404s), retry, YES/NO submissions, duplicate-submit blocking,
ambiguous write failures, list/network errors, XSS payloads, keyboard focus,
reduced motion, light/dark and seasonal composition, and 320px, 375px, 768px,
and 1280px layouts with no horizontal overflow. Against the running local
Spring Boot backend, a real Student session loaded eight meals and their saved
vote states; reloading the page restored the session and meal list. No live vote
was written because the user requested read-only live checks and did not
designate a test meal.

**Exit criteria:** Student UI, read-only live authentication/session
restoration and meal fetching, accessibility, and responsive checks passed.
Live YES/NO vote mutation remains unverified; this is a limitation of the
student live test, not a blocker for subsequent UI batches.

### Batch 5 — Manager operations

**Status:** Implemented; real Manager login verification remains pending.

- Focus the overview on today’s operational priorities.
- Move create/edit into a focused form state; reduce repeated card actions.
- Separate forecast from actual attendance and consumption.
- Preserve lazy loading, CLOSED meal record entry, and CANCELLED restrictions.
- Verify all existing meal, vote summary, forecast, attendance, and consumption
  workflows.

**Implemented:** The manager overview prioritizes today’s services and keeps
forecasts distinct from recorded attendance and consumption. Meal management
uses a focused create/edit form and confirms cancellations. Forecasts are
explained as estimates, attendance distinguishes Present, Absent, and Not
marked (excluding unmarked students from counts), and food records distinguish
missing from recorded values and show consumed servings.

**Validation result:** `node --check FRONTEND/js/app.js` and `git diff --check`
passed. Mocked same-origin browser checks covered manager routing and ownership
filtering; forecast labels; CLOSED meal attendance and consumption; attendance
save/retry/empty states; consumption missing/error/retry, validation, and save;
meal create/edit/cancel confirmation; API list error/empty states; XSS escaping;
light/dark theme composition; keyboard focus; and 320px, 375px, 768px, and
1280px layouts without horizontal overflow. Three backend integration tests
(`ZeroPlateApiIntegrationTest`, `MealManagementEdgeCaseIntegrationTest`, and
`AttendanceConsumptionEdgeCaseIntegrationTest`) passed against the isolated
`zeroplate_test_db` profile. The real backend Manager login and live UI
workflows were not tested because no Manager credentials were available; no
live meal, attendance, or consumption records were changed.

**Exit criteria:** Partial—not satisfied. Mocked UI behavior and isolated
backend API integration tests passed, but the requested real Manager login was
not verified. No Batch 6 work has started.

### Batch 6 — Reports and administrator experience (API-dependent)

- Define permission-scoped report contracts and data provenance before adding
  charts.
- Persist forecast-at-decision-time before presenting historical forecast
  accuracy.
- Add admin screens only after admin operations and access rules exist.
- Do not ship placeholder metrics or simulated/real data mixed without labels.

## Cross-batch quality gates

- Keep changes in the existing framework and preserve working API contracts.
- Validate at 320px, 375px, 768px, and 1280px.
- Check keyboard-only operation, visible focus, semantic headings/landmarks,
  live status updates, and WCAG 2.2 AA contrast.
- Test light and dark modes, including interactive, disabled, error, and
  success states.
- Respect `prefers-reduced-motion`.
- Avoid logging user data or relying on browser alert dialogs for normal flows.

## Related specifications

- [`UI_UX_AUDIT.md`](./UI_UX_AUDIT.md)
- [`DESIGN_SYSTEM.md`](./DESIGN_SYSTEM.md)
- [`USER_FLOWS.md`](./USER_FLOWS.md)
