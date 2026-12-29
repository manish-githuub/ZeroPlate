# ZeroPlate UI/UX Audit

## Scope and method

This is a static source audit of the complete current frontend:

- `FRONTEND/index.html`
- `FRONTEND/css/style.css`
- `FRONTEND/js/app.js`
- `FRONTEND/assets/` (no asset files are currently present)

The existing API contract was checked to distinguish current product capability
from future UX requirements. No browser session, assistive-technology test, or
user research session was performed; visual and accessibility findings below
are source-based and should be validated during implementation.

## Current experience at a glance

ZeroPlate is currently one vanilla HTML page with role-conditioned sections.
Authentication provides login and student registration. Students see a list of
meals and can submit or change YES/NO votes. Managers see overview counts,
create/edit/cancel controls, vote summaries, forecasts, and expandable
attendance and consumption forms. ADMIN accounts reach a generic “Dashboard
coming soon” message.

There are no distinct routes or working section navigation. The student bottom
navigation renders four links, but every link points to `#`; the profile button
also has no action. The manager view has no role-specific primary navigation.

## Screen-by-screen findings

### Authentication

**What exists**

- One centered card switches between login and student registration.
- Native required/type/length validation is used.
- Login/register actions show a changing button label and disable submission
  while the request is pending.
- Errors use a `role="alert"` message. Successful registration returns to
  login with a confirmation message.

**Usability gaps**

- Password visibility cannot be toggled; password entry is opaque on mobile.
- Registration requirements are mostly discovered through browser validation,
  not explained next to the fields.
- The same generic auth card lacks a clear brand promise or clear field-level
  recovery path when the server rejects an input.
- Theme control remains visible while unauthenticated, but there is no explicit
  accessible state such as `aria-pressed`.

### Student meals

**What exists**

- Meals are sorted oldest-first and rendered as cards.
- Each card shows type, title, optional description, status, date, voting
  deadline, saved vote, and YES/NO actions.
- Existing votes are fetched per meal; voting is blocked when the meal is not
  OPEN or the deadline has passed.
- Refresh and loading/error/empty text are present.

**Usability gaps**

- All meals are mixed in one list: today, future, closed, and cancelled meals
  are not grouped or filtered. “Available meals” is therefore not the initial
  visual hierarchy.
- Voting status, deadline, and meal status are visually similar in weight.
  Students must interpret backend status words and timestamps.
- Vote buttons are disabled when voting is unavailable, but the reason is
  summarized only in a general sentence rather than next to the action.
- If loading a saved vote fails, the UI falls back to no known vote and can
  render vote actions as available. This can make the displayed state
  ambiguous.
- Selected state depends heavily on styling; the text message helps, but there
  is no concise explicit state label attached to the control.
- Rendering interpolates meal title and description directly into
  `innerHTML`, unlike manager rendering which uses `escapeHtml()`.
- Temporary debug logging exposes meal/vote state in the browser console.

### Manager overview and meal list

**What exists**

- Three counts (Total Meals, Open Meals, Cancelled) and refresh.
- A create/edit form is permanently above the meal list.
- Meal cards show YES/NO/total vote counts and Edit, Cancel, and Forecast
  actions.
- Forecast is only enabled for OPEN meals.

**Usability gaps**

- The top counts have no time range and omit CLOSED meals, so they do not
  immediately answer “what needs action now?”
- The full create form competes with the meal list even when the manager only
  needs to review operations.
- Every meal card combines voting, meal maintenance, forecasting, attendance,
  and consumption. This makes the list long and turns secondary actions into
  repeated card clutter.
- Edit and cancel controls remain primary actions on every card; cancellation
  uses a browser-native confirmation dialog.
- Failed vote-summary requests are logged, but a card silently substitutes
  em-dashes without an inline explanation.
- Forecast errors use a browser alert. The result is inserted into a panel, but
  forecast and actual operational values are not presented as a clear paired
  comparison.

### Attendance

**What exists**

- Attendance loads students and existing records only when expanded.
- A student selector offers Not marked, PRESENT, and ABSENT; prior records are
  preselected.
- Saving updates the record and present/absent/marked counts.
- Empty, loading, read-only cancelled-meal, and error states are represented.

**Usability gaps**

- Attendance is nested inside an already dense meal card. Long rosters make the
  card significantly taller and harder to scan.
- Each student gets a separate Save/Update action, which can create repetitive
  work for managers marking a whole roster.
- PRESENT/ABSENT are dropdown values rather than direct, easily scanned
  choices; status is not communicated with a short, consistent visual label.
- Summary values are shown only after loading; the panel does not explain that
  unmarked students are excluded from “Total marked.”

### Food consumption

**What exists**

- Prepared and leftover integer inputs are loaded when expanded.
- Missing records return an editable blank form.
- Client validation checks non-negative integers and leftovers not exceeding
  prepared servings.
- The API-calculated consumed servings and save/load messages are displayed.
- Cancelled meals are read-only.

**Usability gaps**

- “Consumed servings” is shown separately from the form without a nearby
  formula or explanation of when it updates.
- The user has no visible saved-at time or simple indication of whether values
  are saved versus edited but unsaved.
- The form shares the meal-card accordion with attendance and adds to card
  density.
- Error, success, and read-only information rely partly on color.

### Forecast and analytics

**What exists**

- Forecast result shows recommended servings, YES votes, number of historical
  meals, historical demand factor, and a recommendation string.
- The historical demand factor uses a percentage-style display.

**Usability gaps and data constraints**

- Forecast output is not clearly labeled as an estimate distinct from actual
  servings prepared/consumed.
- A factor above 100% is possible; the UI needs explanatory copy so users do
  not interpret it as a probability or accuracy score.
- The current API does not expose a weekly aggregate report.
- Actual attendance and consumption can be fetched per meal, but a weekly
  dashboard would require many per-meal requests and robust missing-data
  handling.
- Forecast accuracy cannot be calculated truthfully from current data:
  historical predictions at the time of each meal are not stored. Re-running
  today's forecasting logic against old meals would not reproduce the original
  forecast.
- The forecast response does not identify simulated fixture data. The UI
  cannot safely label a forecast as simulated based on the response alone.

### Administrator

ADMIN users currently see a generic “Dashboard coming soon” panel. The only
documented administrator operation is a registered-user count. There are no
admin management or operational insight APIs, so a complete administrator
dashboard cannot yet be populated truthfully.

## Cross-cutting issues

### Navigation and hierarchy

- The app has no page hierarchy beyond conditionally shown dashboard sections.
- Student bottom-nav destinations are placeholders; there is no working
  history/profile screen.
- The logo points to `#`, profile is inert, and there is no consistent way to
  move between manager overview and reports.
- Authenticated role dashboards share the same welcome banner even though
  their tasks differ.

### Accessibility

- Inputs remove the browser outline. Some fields change border color on focus,
  but there is no consistent high-visibility `:focus-visible` treatment for
  links and buttons.
- Student vote and meal-loading updates do not consistently use live-region
  semantics.
- Success/error information is often color-coded; color must not be the only
  status cue.
- Several touch controls are around 40px or have no explicit minimum target
  size.
- Forms use labels in many places, but dynamic roster feedback and validation
  are not programmatically associated with the relevant control.
- Dark mode is implemented with CSS variables, but some colors are hard-coded
  (for example white profile text and primary-button text); contrast has not
  been measured.

### Responsive behavior and consistency

- Layout adapts mainly at 600px and 1100px. There is no explicit tablet
  composition.
- Manager actions become a vertical stack on mobile, lengthening already long
  cards.
- Cards, form controls, and buttons have different radii and padding.
- Some code paths use `escapeHtml`, while student meal content does not.
- Browser alerts and console messages interrupt the otherwise inline feedback
  pattern.
- Debug output should not ship in normal user flows.
- A light/dark preference exists, but there is no scheduled seasonal layer or
  defined date/time-zone behavior. Seasonal treatment should be additive and
  must not change the hierarchy or meaning of operational content.

## Keep, simplify, improve

| Decision | Current behavior | Redesign direction |
|---|---|---|
| Keep | Vanilla HTML/CSS/JS and existing REST/JWT contracts | Preserve architecture and working APIs |
| Keep | YES/NO voting, deadline enforcement, existing vote state | Make the saved selection and closure reason explicit |
| Keep | Manager meal CRUD, summaries, forecast, attendance, consumption | Present them in a progressive, meal-centered workflow |
| Keep | Lazy loading of attendance and consumption | Retain to avoid unnecessary requests |
| Keep | Persistent light/dark theme capability | Apply a complete token system to every component |
| Add later | No seasonal theme behavior exists | Add a date-aware decorative layer after core tokens/shared components; preserve the default theme outside scheduled dates |
| Simplify | Permanent manager form | Open it only when “Create meal” or “Edit” is chosen |
| Simplify | Dense repeated card actions | Keep one primary action and group secondary actions |
| Simplify | Placeholder navigation links | Remove until destinations exist or connect them to real views |
| Improve | Meal list ordering and grouping | Put today/next actionable meals first; keep closed/cancelled in a secondary filter |
| Improve | Forecast/actual presentation | Use separate labels, values, units, and provenance states |
| Improve | Attendance entry | Offer quick, explicit status controls and a clear unmarked state |
| Improve | Data messaging | Distinguish loading, empty, not recorded, error, and saved states |
| Improve | Accessibility | Keyboard-first focus, live feedback, contrast, labels, and larger targets |
| Defer | Forecast accuracy and admin analytics | Wait for trustworthy persisted/aggregated backend data |

## Priority order by user impact

1. **Trust and comprehension:** separate estimates from actuals; show clear meal
   status/deadline and explain why voting is unavailable; never render missing
   values as zero or infer data provenance.
2. **Core task speed:** make today’s student meals and the manager’s next
   operational actions the first content; shorten manager cards and move
   create/edit into a focused form state.
3. **Reliable operation:** retain inline loading/error/saved feedback, make
   retries clear, preserve current vote/attendance/consumption values, and
   remove dead links/alerts.
4. **Accessibility and mobile:** implement visible focus, live regions,
   accessible validation, 44px targets, clear text statuses, and tablet/mobile
   layouts.
5. **Seasonal presentation:** add Christmas (Dec 20–26) and New Year
    (Dec 31–Jan 2) decoration as a separate, reversible layer using
    `Asia/Kolkata`, after the core tokens and shared components exist.
6. **Reports and administration:** design only against supported data. Add
   report/admin affordances after backend contracts can provide accurate,
   permission-scoped data and provenance.

## Proposed product hierarchy

- **Public:** Sign in / Create student account.
- **Student:** Meals (Today and Upcoming as the primary view; Past as a
  secondary filter, not a dead navigation destination).
- **Manager:** Overview (today’s work and actionable meals), Meals (create and
  manage), and Reports only when supported report data is available.
- **Administrator:** a role-aware, honest access state until real admin
  operations exist; do not present a fabricated operations dashboard.

The full screen and interaction specification is in
[`USER_FLOWS.md`](./USER_FLOWS.md), with reusable visual rules in
[`DESIGN_SYSTEM.md`](./DESIGN_SYSTEM.md) and implementation sequencing in
[`IMPLEMENTATION_PLAN.md`](./IMPLEMENTATION_PLAN.md).
