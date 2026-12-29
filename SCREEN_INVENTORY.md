# ZeroPlate Screen Inventory

This inventory reports what was actually inspected during the final audit.
Screens marked “Source only” were not visually opened; source behavior is not a
substitute for screenshot or interaction evidence.

## Screen and workflow inventory

| Screen / workflow | Review status | Screenshot evidence | Interaction coverage / limitation |
|---|---|---|---|
| Sign in — desktop, light | **Visually inspected** at 1280 × 800 CSS pixels | [verified-login-1280-light.png](./UI_UX_AUDIT_SCREENSHOTS/verified-login-1280-light.png), PNG 2560 × 1600 at DPR 2 | Checked visible hierarchy, labels, password-reveal control, sign-in action, theme control, and registration entry point. Did not submit credentials. |
| Sign in — mobile, light | **Not verified** | None | Previous small-panel/inline capture is not reliable evidence of a 375px viewport. |
| Student registration — desktop, light | **Visually inspected** at 1280 × 800 CSS pixels | [verified-registration-1280-light.png](./UI_UX_AUDIT_SCREENSHOTS/verified-registration-1280-light.png), PNG 2560 × 1600 at DPR 2 | Opened the form and checked visible fields, password-reveal control, Create account button, and Sign in link. No account was created and no submission was attempted. |
| Student dashboard / meal list | Source only | None | Today, Upcoming, and collapsed Past grouping were found in source. No Student session was opened in the visual pass. |
| Student meal cards and voting states | Source only | None | YES/NO, saved-vote, closed/cancelled, unknown-vote, and retry states were found in source. No vote was submitted or changed. |
| Manager dashboard / Overview | Source only | None | Today’s service summary and actionable meal list were found in source. No Manager session was opened. |
| Manager meal management | Source only | None | Create/edit form, date filters, and cancellation confirmation were found in source. No meal was created, edited, or cancelled. |
| Forecast | Source only | None | Forecast estimate and “Historical demand factor” presentation were found in source. No forecast response was fetched or visually inspected. |
| Attendance | Source only | None | Present, Absent, Not marked, and summary states were found in source. No attendance record was loaded or changed. |
| Food consumption | Source only | None | Prepared/leftover inputs, consumed formula, and missing-record state were found in source. No consumption record was loaded or changed. |
| Account menu and role navigation | Source only | None | Account identity, theme action, logout, and role-specific destinations were found in source. They were not clicked or visually inspected. |
| Dark theme | Not visually verified | None | Dark tokens and theme controls exist in source. No reliable dark-theme screenshot was captured. |
| Seasonal banner / decoration | Not visually verified | None | India-local date selection and decorative styling exist in source/specifications. No seasonal date was simulated for a final visual capture. |
| Administrator access | Source only | None | The source provides a limited-access message rather than fabricated admin tools. No Admin session was opened. |
| Reports / analytics | Not available as a live screen | None | The product specifications identify missing reporting APIs and persisted forecast-at-decision-time data; no report values were invented. |

## Viewport and theme coverage

| Viewport / mode | Sign-in | Registration | Student | Manager | Account / navigation | Seasonal |
|---|---|---|---|---|---|---|
| 1280 × 800 CSS px, light | Visually inspected; screenshot saved | Visually inspected; screenshot saved | Source only | Source only | Source only | Not active in mock date; authenticated shell not checked |
| 375px, light | Not verified | Not verified | Source only | Source only | Source only | Not verified |
| 320px | Not tested | Not tested | Not tested | Not tested | Not tested | Not tested |
| 768px | Not tested | Not tested | Not tested | Not tested | Not tested | Not tested |
| Dark theme | Not reliably captured | Not tested | Not tested | Not tested | Not tested | Not tested |

## Source-verified mock route inventory

This section is based on `ui-audit-server.js` source inspection. It is not
evidence that the routes or resulting screens were exercised in the browser.
All JSON API routes are served by the loopback mock; fixture records live in
memory. No route below was invoked during this source review.

| Route | Mock behavior / access | Mutation or limitation |
|---|---|---|
| `POST /api/auth/login` | Exact synthetic emails plus `AuditPass123!` return role tokens; otherwise 401. | No real account authentication. |
| `POST /api/users/register` | Requires non-empty `fullName`, `email`, and `password`; returns 201. | Does not create or persist an account. |
| `GET /api/users/me` | Resolves the Bearer token to a synthetic user; 401 if unknown. | Read-only. |
| `GET /api/users/students` | Manager-only; returns three synthetic students. | Read-only; 401/403 for unauthenticated/non-manager users. |
| `GET /api/meals` | Any authenticated role receives the full eight-meal fixture. | Includes a meal owned by another manager; frontend filters Manager cards by `createdById`. |
| `POST /api/meals` | Manager-only; creates an in-memory OPEN meal with the next ID and `createdById: 70`. | Mutates mock memory; manager ownership is not checked. |
| `GET /api/meals/{id}` | Any authenticated role receives a matching meal, or 404. | Read-only. |
| `PUT /api/meals/{id}` | Manager-only; updates a matching meal, or 404. | Mutates mock memory; does not check ownership. |
| `PATCH /api/meals/{id}/cancel` | Manager-only; sets a matching meal to CANCELLED, or 404. | Mutates mock memory; does not check ownership. |
| `GET /api/meals/{id}/votes/me` | Any authenticated role gets that user's saved vote, or 404 `Vote not found`. | Read-only. |
| `POST /api/meals/{id}/votes` | Student-only; accepts YES/NO and stores or replaces the vote. | Mutates mock memory; no meal, status, deadline, or existence validation. |
| `GET /api/meals/{id}/votes/summary` | Manager-only; always returns 24 YES, 8 NO, 32 total. | Fixed response, independent of meal. |
| `GET /api/meals/{id}/forecast` | Manager-only; returns a fixed 23-serving result, 24 YES votes, 5 historical meals, and 0.84 factor. | Fixed response, independent of meal. |
| `GET /api/meals/{id}/attendance` | Manager-only; returns stored rows or an empty array. | Read-only. |
| `POST /api/meals/{id}/attendance` | Manager-only; inserts/replaces a row by student ID. | Mutates mock memory; no meal/student validation or ownership check. |
| `GET /api/meals/{id}/consumption` | Manager-only; returns a stored record or 404. | Read-only. |
| `POST /api/meals/{id}/consumption` | Manager-only; stores prepared/leftover servings and calculates consumed servings. | Mutates mock memory; no input or ownership validation. |
| `POST /__audit/screenshot/{name}.png` | Accepts a PNG data string. | Writes a screenshot file to the workspace; not called. |
| Other `/api/*` routes | Return 404; handler exceptions return 500. | Error responses are generic. |
| Static frontend paths | Serves files from `FRONTEND`; rewrites the API base in `js/app.js` to `/api`. | No backend or database connection. |

### Source-confirmed credentials and auth flow

The synthetic Student is `student@audit.invalid`; the synthetic Manager is
`manager@audit.invalid`; both use `AuditPass123!`. The mock maps them to
`audit-student-token` and `audit-manager-token`. The Admin fixture is
`admin@audit.invalid` with the same password. The frontend posts credentials
to `/api/auth/login`, stores the returned token in `localStorage` under
`zeroplate-token`, and requests `/api/users/me` with
`Authorization: Bearer <token>`.

The prior Student login was blocked before input dispatch by the Computer Use
focus guard, which could not safely establish focus on the intended browser
field. No credentials were submitted, and there was no mock 401 or frontend
authentication error. The source contains no Student-specific login block.

### Seed-derived states (not visually verified)

The mock fixes “today” to 2026-12-29. It seeds eight meals (IDs 201–208), with
meal 208 owned by manager 80; the test Manager is ID 70 and owns 201–207.
Saved votes are YES for student 11 on meal 202, NO on meal 203, and YES on meal
206. Meal 203 has attendance for students 11 (PRESENT) and 12 (ABSENT); meal
202 has 120 prepared, 18 leftover, and 102 consumed servings. Other seeded
attendance lists are empty and other consumption records return 404.

At the supplied audit time, 2026-12-29 22:37 Asia/Kolkata, the source implies:

- Student Today: 201 is past its deadline and should show Voting closed; 202
  has a saved YES and remains within its deadline; 203 is closed with saved NO.
- Student Upcoming: 204 has no vote and a future deadline; 205 is cancelled.
- Student Past: 206 is closed with saved YES; 207 is cancelled. The full mock
  list also includes meal 208, whose deadline has passed and which is not owned
  by manager 70.
- Manager 70's current/upcoming filter includes 201–205; Past includes 206–207.
  Manager Overview counts 201 and 202 as OPEN and 203 as CLOSED from status.
  The fixture also leaves meal 201 and 208 OPEN after their deadlines; Student
  UI checks deadline, but Manager overview status/counts use the status field.
- Forecast is only enabled by the frontend for OPEN meals. Attendance and
  consumption remain available for CLOSED meals; the frontend makes CANCELLED
  records read-only. Meal 202's consumption and meal 203's attendance exercise
  seeded-record states; missing consumption routes produce 404.

These are deterministic expectations derived from source and the supplied
clock, not claims about rendered screens. The mock's fixed forecast and vote
summary are not realistic per-meal analytics, and its manager endpoints check
role but not ownership.

## Frontend state inventory — source only

| Area | States/behaviors present in source | Visual/interaction verification |
|---|---|---|
| Authentication | Login/registration modes, native validation messages, password visibility, pending/success/error feedback, session restoration, invalid-session reset. | Sign-in and registration only were visually inspected in light mode at 1280 × 800; forms were not submitted. |
| Shared shell | Role navigation, account identity/menu, theme toggle, logout, India-local seasonal greeting and date refresh. | Only unauthenticated shell screenshots exist; account, role navigation, dark/seasonal composition were not opened. |
| Student Meals | Loading/error/empty, Today/Upcoming/Past, saved vote/no vote/unknown with retry, open/closed/cancelled, pending/success/error with uncertain-save handling. | Source only; no authenticated Student session or vote interaction was verified. |
| Manager Overview and meals | Loading/error/empty, date filters, summary-unavailable, create/edit, cancel confirmation, discard-changes confirmation, pending/success/error. | Source only; no authenticated Manager session or CRUD interaction was verified. |
| Forecast | Loading, validated result, unavailable/error, retry; displays recommended servings, YES votes, history count, historical demand factor and explanation. | Source only; no forecast response was visually inspected. |
| Attendance | Lazy loading, summary counts, Present/Absent/Not marked, empty student list, retry/error, save feedback; CANCELLED is read-only. | Source only; no attendance record was loaded or changed. |
| Food consumption | Lazy loading, saved record or 404/not-recorded, validation, unsaved-change indicator, pending/success/error; CANCELLED is read-only. | Source only; no consumption record was loaded or changed. |
| Admin and reports | Admin receives a limited-access message; no live analytics/report view is implemented. | Source only; no Admin session opened. |

## Focused source quality inventory

Source-only verification was completed for the remaining unverified areas:
Student and Manager markup, dark theme tokens, seasonal implementation,
responsive breakpoints, keyboard-oriented event handlers, dynamic rendering,
and reduced-motion rules.

| Area | Source-verified result | Remaining manual verification |
|---|---|---|
| Student Meals | Today/Upcoming/Past structure, vote states, unknown-vote retry, duplicate-submit guard, and dynamic `escapeHtml()` paths are present. | Rendered card hierarchy and focus behavior at all requested widths. |
| Manager Overview | Today/upcoming/past filtering, loading/empty/error states, ownership filtering, and summary cards are implemented. | Actual list density, card wrapping, and account/role navigation. |
| Manager attendance | Lazy loading, Present/Absent/Not marked, unmarked counts, read-only cancelled state, and save feedback are source-present. | Select/button/row layout at 320px and 768px and screen-reader announcements. |
| Manager consumption | 404 is handled as Not recorded, values are validated, consumed is calculated, and cancelled meals are read-only. | Rendered formulas, validation feedback, and keyboard focus on small screens. |
| Forecast | Loading/error/retry/result structure is present and historical factor is explained in source. | Visual prominence and text wrapping in desktop/mobile cards. |
| Dark theme | Semantic light/dark tokens are separate; seasonal variables also have dark overrides. | Rendered contrast and composition in all authenticated screens. |
| Seasonal UI | India-local date resolution, date-change timer, focus/visibility refresh, and separate decoration/banner CSS are present. | Actual Christmas/New Year render and dark/light composition. |
| 320px | Body minimum is 320px; mobile CSS provides stacked attendance, consumption, manager actions, and full-width controls. | Confirm no overflow/clipping in account menu, dialogs, meal cards, and bottom navigation. |
| 375px / 768px / 1280px | Dedicated and shared responsive rules cover these widths. | Browser-rendered layout and focus visibility. |
| Keyboard / reduced motion | Global focus-visible, Escape/focus-out account handling, dialog cancel handling, live feedback roles, and reduced-motion media rules are present. | Skip-link need, real Tab order, focus return, announcements, and measured target/contrast behavior. |

Concrete source-level findings identified in this pass:

1. **Medium — shared header/account:** no explicit `aria-haspopup` on the
   account control and no standard disclosure/menu semantics on the account
   popup. Escape, focus-out, and `aria-expanded` behavior still exist.
2. **Medium — application shell:** no skip-to-main-content link.
3. **Medium — mobile cancellation dialog:** `column-reverse` visually places
   the destructive Cancel meal action above Keep meal.
4. **Low — seasonal banner:** supplemental banner text is not a live region;
   date-triggered banner activation may not be announced.

### Accessibility remediation status

The four source findings above were remediated in the frontend:

- The account control now exposes menu disclosure semantics and menu keyboard
  handling.
- The page now includes skip navigation and a focusable main landmark.
- The mobile cancellation dialog uses a safe-first, single-column hierarchy.
- The seasonal banner now uses polite, atomic status-live-region semantics with
  unchanged-season state deduplication.

No source-level defect was found in the Christmas/New Year date rules,
seasonal-date independence from the saved theme, seasonal isolation from
operational controls, reduced-motion CSS, or dynamic escape/text rendering.

## Screenshot handling

The verified workspace screenshots are
[sign-in, light, 1280 × 800](./UI_UX_AUDIT_SCREENSHOTS/verified-login-1280-light.png)
and
[registration, light, 1280 × 800](./UI_UX_AUDIT_SCREENSHOTS/verified-registration-1280-light.png).
Both PNGs are 2560 × 1600 at DPR 2. Existing exploratory images under
`UI_UX_AUDIT_SCREENSHOTS/` remain excluded because their capture/viewport
reliability was not established.

## Safety and mutation record

- The local synthetic app was opened through its ordinary UI.
- Source inspection confirmed the mock is an in-memory Node server bound to
  `127.0.0.1:8766`, with no database connection. A prior read-only root
  request returned HTTP 200; no API route was invoked during this continuation.
- Exact mock-only credentials: Student `student@audit.invalid`,
  Manager `manager@audit.invalid`, and Admin `admin@audit.invalid`; password
  `AuditPass123!` for each. The normal UI sends `POST /api/auth/login` with
  `{email, password}`; after a token response it stores `zeroplate-token` and
  requests `GET /api/users/me` using `Authorization: Bearer <token>`.
- The prior Student sign-in was blocked by the Computer Use focus guard before
  any field input or network request. It was not a failed credential check.
- No existing supported integrated-browser page ID was available in the
  session context. No new browser page was opened, and Computer Use was not
  retried.
- No live account, backend data, database record, meal, attendance record,
  consumption record, or vote was changed.
- No application code was changed.
- No screenshots of real user account data were captured.

**Inventory status: Partial.** Full role, theme, seasonal, and responsive
coverage remains outstanding.
