# ZeroPlate Screen Specification and User Flows

## Navigation and page hierarchy

Keep the frontend as a role-aware application with a focused primary screen per
role. Navigation must lead only to working destinations.

```text
Public
└── Sign in ⇄ Create student account

Student
└── Meals
    ├── Today
    ├── Upcoming
    └── Past (secondary filter in Meals, not a pretend separate tab)

Manager
├── Overview (today’s operational priorities)
├── Meals (list, create, edit, cancel, forecast)
└── Reports (show only after accurate report data is available)

Administrator
└── Honest limited-access state until admin operations are implemented
```

The product may use in-page sections instead of URL routes to preserve the
vanilla app, but active navigation, page heading, browser history behavior, and
focus restoration must remain understandable.

## Screen specifications

### 1. Sign in

**Purpose:** Let a returning user securely enter the correct role experience.

**Hierarchy**

1. ZeroPlate mark and short, plain-language product line.
2. Email and password fields.
3. Password visibility toggle.
4. Primary “Sign in” action.
5. Inline error/progress/success feedback.
6. Secondary “Create student account” link.

**Behavior**

- Use native email/password semantics and autofill.
- Keep the submit action disabled while the request is pending; announce
  “Signing in…” and restore the label on completion.
- On invalid credentials, retain email and show a useful inline error without
  exposing sensitive backend detail.
- On expired session, explain that a fresh sign-in is needed.
- Route to dashboard by role only after the current-user request succeeds.

### 2. Create student account

**Purpose:** Collect only the fields needed to create a student account.

**Fields:** Full name, email, password; persistent labels, concise constraints,
and password visibility toggle.

**Behavior**

- Clearly state that public registration creates a student account.
- Keep values after recoverable validation/server errors.
- On success, confirm account creation and offer the sign-in action.
- Do not offer manager or administrator self-registration.

### 3. Student Meals

**Purpose:** Help a student answer “Which meal can I still vote on?”

**Hierarchy**

1. Greeting and “Meals” page title.
2. Today’s meals first, with upcoming meals next.
3. Each meal shows title, meal type, date/time, voting deadline, and status.
4. Current vote and two direct actions: “Yes, I’ll eat” / “No, I won’t.”
5. A secondary Past filter for closed/cancelled meals.

**Meal states**

- **Voting open, no vote:** two enabled actions and “You haven’t voted yet.”
- **Voting open, vote saved:** show “Your current vote: Yes/No”; allow changing
  it until the deadline.
- **Deadline passed/closed:** show “Voting closed” and disable actions with a
  nearby reason.
- **Cancelled:** show “Meal cancelled” and hide/disable vote actions.
- **Loading vote failed:** do not pretend there is no vote; show the saved-vote
  state as unknown and offer retry before enabling a potentially duplicate
  action.
- **No meals:** say no meals are scheduled and offer refresh.
- **Load error:** preserve a retry action and explain the list could not load.

**Interaction**

- A vote is saved immediately; show inline progress and then confirm the saved
  choice in text.
- Prevent duplicate taps while saving.
- On API error, preserve the current selection and provide a retryable message.
- Keep the card compact; optional description is secondary detail.

### 4. Manager Overview

**Purpose:** Answer “What needs attention for today’s service?”

**Top-level content**

- A date-aware title such as “Today’s service” and a date selector only if it
  can be supported by existing date filtering.
- Prioritized meal list: next upcoming/open meals first.
- Per meal: voting summary, forecast action/value when available, and actual
  attendance/consumption state when recorded.
- Primary action “Create meal.”
- Clearly separate “Forecast” from “Actual recorded”; show “Not recorded”
  rather than zero where data is missing.

**Summary values**

- YES votes and recommended servings are forecast/input context.
- Present/absent attendance and prepared/consumed/leftover servings are actual
  operational records.
- Do not aggregate unrelated date ranges under unlabeled totals.
- “Total/Open/Cancelled” can remain in secondary overview detail if their time
  scope is made explicit; a prominent CLOSED count is not a substitute for
  operational needs.

**States**

- First load, refresh, empty schedule, partial summaries, and failed meal-list
  load each have distinct copy and safe retry behavior.
- If a summary request fails for one meal, identify that meal’s summary as
  unavailable instead of using an unexplained dash.

### 5. Meals management

**Purpose:** Create and maintain scheduled meals without putting a large form
above every list.

**List**

- Sort actionable upcoming meals first; place closed and cancelled meals in a
  secondary filter/section.
- Each row shows meal title/type, date/time, voting state/deadline, and a
  concise YES/NO/total summary.
- Primary per-meal action is context-dependent: “View forecast” for eligible
  open meals; “Record attendance” or “Record consumption” after the meal.
- Put Edit and Cancel in secondary actions; keep destructive cancellation
  explicit and confirmed.

**Create/edit form**

- Open a focused panel or sheet from a “Create meal” button.
- Fields: meal title, optional description/menu, date, meal type, voting
  deadline.
- Show field-level validation and do not clear values after an error.
- Change title/action to “Edit meal” / “Save changes” while editing.
- Offer a clear cancel/close action that warns only if unsaved changes exist.
- On save, confirm success and return focus to the originating action or
  updated meal.

**Cancellation**

- Confirm the meal title and explain that students will no longer be able to
  vote.
- After success, update status in place and keep historical records visible.
- Do not offer cancellation for an already cancelled meal.

### 6. Forecast detail

**Purpose:** Support preparation decisions while making uncertainty and
provenance legible.

**Forecast section**

- “Recommended servings” is the leading value with the label “Forecast.”
- Show YES votes, historical meals used, and Historical Demand Factor as
  supporting details.
- Explain that the demand factor combines observed attendance and consumption;
  it is not forecast confidence or accuracy.
- If no history was eligible, explicitly identify the result as a cold-start
  estimate.
- Keep recommendations in plain language and avoid overclaiming precision.

**Actual section**

- Separate region for attendance, food prepared, food consumed, and leftovers.
- Show “Not recorded” until the corresponding record exists.
- Never display the forecast as if it were the actual result.
- Mark simulated fixture data only if the backend response provides provenance;
  that provenance is not currently present in the forecast contract.

### 7. Attendance

**Purpose:** Let a manager mark the roster quickly and see what remains
unmarked.

**Hierarchy**

1. Meal title/date and status.
2. Summary: Present, Absent, Not marked.
3. Searchable roster only if roster size warrants it.
4. One clearly labeled Present/Absent choice per student.
5. Save feedback near the affected student or a deliberate batch-save action.

**Behavior**

- Students are loaded once for the manager session; saved meal attendance is
  loaded for the selected meal.
- Default state is “Not marked”; never silently default a student to absent.
- Make “Not marked” explicit and exclude it from present/absent counts.
- Show loading, empty roster, permission/network error, saved, and read-only
  cancelled-meal states.
- Allow entry for CLOSED meals; cancelled meals remain read-only in keeping
  with backend restrictions.
- Prevent duplicate saves and preserve the chosen status after errors.

### 8. Food consumption

**Purpose:** Record actual food quantities after service and show the result.

**Fields**

- Food prepared (non-negative whole servings).
- Food left over (non-negative whole servings, not greater than prepared).

**Behavior**

- Display the formula in plain language: “Consumed = Prepared − Left over.”
- Recompute/display consumed only from the saved API response or clearly mark
  an unsaved preview.
- On open, load saved values; a missing record is a normal “Not recorded yet”
  state, not an unexplained error.
- Show loading, validation, saving, saved, retryable error, and cancelled
  read-only states.
- Allow recording on CLOSED meals; reject edits on CANCELLED meals.

### 9. Reports (data/API prerequisite)

**Purpose:** Help a manager learn from trustworthy historical results.

**Planned content**

- Weekly prepared versus consumed servings.
- Waste quantity and waste percentage with its denominator stated.
- Forecast versus actual for the same meal, only where the pre-meal forecast
  was stored.
- Forecast error/accuracy with a documented calculation and sample count.

**Current limitation**

The current backend offers meal lists and per-meal voting, attendance,
consumption, and forecast endpoints, but no weekly analytics endpoint. It also
does not persist each meal’s forecast-at-decision-time. Therefore, a historical
forecast accuracy chart cannot currently be computed honestly. Do not show
invented values, reinterpret a recomputed forecast as a historical forecast, or
mix simulated fixture data into real reports without explicit source metadata.

Reports navigation should remain hidden until data requirements are met. Before
implementation, define a report response with date range, units, sample counts,
missing-data handling, and simulated/real provenance.

### 10. Administrator access

ADMIN currently has only the documented user-count operation and no dashboard
or management APIs. Keep a plain, role-aware access message or a minimal
supported view; do not display fabricated student/manager controls or
operational charts. Design a fuller admin experience only after its permissions
and data APIs are specified.

## Core user journeys

### Student: sign in and vote

1. Student enters email/password and submits.
2. App shows progress and resolves role.
3. Student lands on Meals with today’s available meals first.
4. Student opens a compact meal detail and checks title, date, deadline, and
   status.
5. Student chooses Yes or No.
6. App disables duplicate submissions, saves, and confirms the current vote in
   text.
7. Student may change the vote while voting remains open.

### Student: closed or unavailable voting

1. Student sees the meal with a text status such as “Voting closed” or “Meal
   cancelled.”
2. Vote actions are unavailable and the reason is adjacent to them.
3. The student can still view meal details; no disabled control is presented
   without explanation.

### Manager: create a meal

1. Manager opens Overview or Meals.
2. Manager selects “Create meal”; a focused form opens.
3. Manager enters title, optional description, date, meal type, and deadline.
4. Validation identifies the field that needs attention.
5. On successful save, the meal appears in the list and the manager sees
   confirmation.

### Manager: update or cancel a meal

1. Manager opens secondary actions on a meal.
2. Edit loads existing values into the focused form; save confirms changes.
3. Cancel names the meal and explains the effect before confirmation.
4. The resulting status updates in the list; cancelled history remains
   available read-only where backend rules allow it.

### Manager: review forecast and record actuals

1. Manager opens forecast on an eligible OPEN meal.
2. App labels the recommended servings as a forecast and shows the factor,
   YES votes, history count, and any cold-start note.
3. After service, manager opens Attendance and marks each student Present,
   Absent, or leaves them explicitly unmarked.
4. Manager opens Food consumption and enters prepared and leftover servings.
5. The app shows consumed servings from the saved response and distinguishes
   actual records from the earlier estimate.
6. CLOSED meals remain available for record entry; CANCELLED meals are
   read-only.

### Manager: reports

This journey is conditional on a supported analytics API. The manager selects
a week, sees actual recorded waste and prepared/consumed values with sample
counts, then views forecast accuracy only for meals whose original forecast is
stored. With missing data, the report labels its scope and does not fill gaps
with zeros.

### Administrator

Until admin capabilities exist, an ADMIN sign-in leads to a clear message that
administrative tools are not yet available, rather than a false dashboard.

## Shared interaction patterns

- Keep all mutations inline with the item they affect.
- Use one clear progress state per submission and prevent repeat submission.
- On recoverable errors, preserve entered values and provide a retry.
- Announce status changes to assistive technology; do not move focus after
  routine saves.
- Keep keyboard focus visible and restore it after closing forms, menus, or
  dialogs.
- Use plain-language status labels and units consistently.
- Never show a “successful” state when a request failed or when a value is
  merely calculated locally but not saved.

## Seasonal theme behavior

Seasonal presentation is shared-shell decoration and does not create a new
screen or alter any role flow.

- Resolve the active theme using the `Asia/Kolkata` date: Christmas
  December 20–26, New Year December 31–January 2, and the professional default
  on all other dates.
- A student, manager, or administrator sees the same small seasonal greeting
  and restrained background/accent treatment. Operational screens remain
  visually unchanged in hierarchy, values, controls, and status meaning.
- Seasonal presentation composes with the selected light/dark theme. It does
  not override the user’s theme preference or persist a separate festival
  preference.
- On the India-local date boundary, an open page updates automatically. Returning
  to the tab also refreshes the theme state.
- If reduced motion is enabled, seasonal visuals remain static. All other
  interactions work exactly as on a default-theme date.

There are no seasonal actions for users to learn or configure. A greeting is
informational, not an alert and not a prompt that competes with voting or
manager tasks.

For the source findings and current capability inventory, see
[`UI_UX_AUDIT.md`](./UI_UX_AUDIT.md). For visual tokens and component
requirements, see [`DESIGN_SYSTEM.md`](./DESIGN_SYSTEM.md). For sequencing and
acceptance checks, see [`IMPLEMENTATION_PLAN.md`](./IMPLEMENTATION_PLAN.md).
