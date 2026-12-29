# ZeroPlate Design System

## Purpose

Define a calm, accessible visual and interaction language for students, mess
managers, and administrators. Keep screens focused on the next task. Avoid
decorative dashboards, unnecessary cards, and charts that imply unsupported
precision.

This is a design specification only; it does not change application code.

## Product principles

1. Put the next useful action before secondary details.
2. Use everyday language: “Food prepared,” “Food left over,” “Your vote,” and
   “Recommended servings.”
3. Separate **forecast**, **actual**, and **not recorded** states in both text
   and layout.
4. Show one clear primary action per screen or meal.
5. Reveal secondary detail on demand and preserve context when returning.
6. Never represent missing information as zero, a successful save, or a
   calculated report.
7. Prefer responsive layouts and native controls over new dependencies.

## Seasonal UI theme system

Seasonal presentation is a lightweight, date-selected decorative layer over
the normal ZeroPlate design system. It must not be a festival-specific
application redesign.

### Schedule

Resolve the calendar date in the `Asia/Kolkata` time zone, independent of the
device’s configured time zone:

| Theme | Inclusive India-local dates |
|---|---|
| Christmas | December 20–26 |
| New Year | December 31–January 2, including the year boundary |
| Default | Every other date |

The application returns to the default theme automatically on December 27,
December 30, and January 3 respectively. Date ranges use month/day semantics
and apply every year.

### Allowed seasonal changes

- One small, dismiss-free seasonal greeting/banner in the shared shell.
- A restrained decorative treatment in an otherwise unused background area.
- A limited seasonal decorative accent, such as a small border or icon accent.
- Optional short, subtle CSS-only motion when the user has not requested reduced
  motion.

### Protected UI

- Preserve ZeroPlate’s forest-green identity, type, spacing, controls, and
  component hierarchy.
- Do not recolor primary voting, attendance, consumption, save, cancel, or
  forecast actions to festival colors.
- Do not change success, warning, error, disabled, or meal-status semantics.
- Do not place decoration behind text, forms, charts, meal data, or action
  targets.
- Do not alter API calls, deadlines, displayed operational values, or any
  business logic.
- Do not add large images, external assets, libraries, or animation packages.

### Theme composition and behavior

- Treat light/dark preference and season as independent dimensions. Preserve
  the current user theme preference while selecting seasonal decoration.
- Use a small set of season-specific decorative tokens and one root season
  marker; keep core brand and semantic tokens authoritative.
- Put the greeting in the shared shell once, not on every meal or dashboard
  card. Keep it short, readable, and non-blocking.
- Keep decoration in a separate, non-interactive layer. Mark purely decorative
  elements `aria-hidden="true"`; the greeting itself remains readable text.
- Resolve the active season on page initialization using the current instant
  formatted for `Asia/Kolkata`. Re-evaluate on focus/visibility restoration and
  at the next India-local date boundary so an open page returns to default
  without a reload.
- Do not persist a seasonal theme choice in local storage: it is scheduled, not
  a user preference. The existing light/dark preference remains user-controlled.
- Under `prefers-reduced-motion: reduce`, remove seasonal animation and
  nonessential transitions; keep any seasonal decoration static.

### Seasonal acceptance and test cases

- December 19 and December 27 in India resolve to Default.
- December 20 and December 26 resolve to Christmas; December 27 does not.
- December 30 resolves to Default; December 31, January 1, and January 2
  resolve to New Year; January 3 resolves to Default.
- Instants near India midnight are classified by `Asia/Kolkata`, not the
  browser/host time zone (for example, an instant whose UTC date is still Dec 19
  but India-local date is Dec 20).
- The theme updates at a date boundary while a tab remains open and when a
  background tab is resumed.
- Light and dark preference remain intact under all three seasonal states.
- Reduced-motion mode suppresses seasonal animation; normal motion remains
  subtle and nonessential.
- Seasonal styles do not obscure controls, alter operational values/statuses,
  or add layout shift that changes form/list usability.

## Foundations

### Color

Use paired tokens so the light/dark theme is complete. These are proposed
starting values; verify actual rendered combinations against WCAG 2.2 AA before
implementation.

| Token | Light | Dark | Use |
|---|---|---|---|
| `page` | `#F5F7F5` | `#101814` | Main canvas |
| `surface` | `#FFFFFF` | `#18231D` | Forms, panels, meal rows |
| `surface-muted` | `#EDF2EE` | `#202E26` | Secondary grouping |
| `text-primary` | `#15231B` | `#F2F6F2` | Titles and body |
| `text-secondary` | `#526158` | `#B0BDB4` | Supporting labels |
| `border` | `#D8E1DA` | `#35443B` | Dividers and control edges |
| `brand` | `#176B45` | `#69C397` | Main action and identity |
| `brand-hover` | `#105638` | `#83D2AA` | Hover/focus emphasis |
| `on-brand` | `#FFFFFF` | `#102118` | Text on brand fills |
| `danger` | `#B42318` | `#FF8A80` | Error/cancellation |
| `warning` | `#8A4B08` | `#F1C27B` | Deadline/attention |
| `success` | `#176B45` | `#69C397` | Saved/complete |

Rules:

- Do not communicate status with color alone. Pair color with a word, icon, or
  shape.
- Verify normal text contrast at least 4.5:1 and large text/UI boundaries at
  least 3:1. Recheck tokens with actual font weights and states.
- Do not use pale text on white or low-contrast borders as the only focus cue.
- Theme toggle must expose its current state and apply tokens to every control,
  status, chart, and overlay.

### Typography

- Use the platform system font stack; do not fetch external fonts.
- Body: 16px / 1.5 line-height.
- Secondary/help text: 14px minimum; avoid tiny uppercase labels as the only
  way to convey meaning.
- Page title: 28–32px desktop, 24–28px mobile.
- Section title: 20–24px.
- Card/meal title: 18–22px.
- Numeric operational value: 28–36px, with its label and unit visible nearby.
- Use sentence case. Reserve bold for headings, values, and action emphasis.

### Spacing, shape, and layout

- Base spacing unit: 4px; preferred sequence 4, 8, 12, 16, 24, 32, 48.
- Main content max width: approximately 1200px; use a fluid width with
  16–24px mobile gutters.
- Use a 12-column desktop grid only when content benefits from it; use a
  single-column mobile flow.
- Prefer separators and grouping over nested bordered cards.
- Control/card radius: 8px; panel radius: 12px; avoid rounding every element.
- Use subtle borders first. Reserve shadows for overlays and elevation changes.
- Keep page-level vertical rhythm generous but do not waste space above the
  first actionable content.

### Responsive breakpoints

Treat these as layout transitions, not device categories:

- **Small/mobile:** up to 600px; one column, full-width primary action, compact
  header, no fixed navigation that covers content.
- **Tablet:** 601–900px; two-column summaries where readable; keep forms and
  lists in one column when their fields would become cramped.
- **Desktop:** above 900px; wider meal list and optional secondary detail pane.
- Test at 320px, 375px, 768px, and 1280px widths. Avoid horizontal scrolling.

## Reusable components

### App header and navigation

- Brand link returns to the current role’s primary screen.
- Show one account control with identity and a menu for account/theme/logout;
  no inert avatar button.
- Use role-specific navigation: Student—Meals; Manager—Overview and Meals,
  with Reports only when the report capability is live; Admin—only real,
  permission-supported destinations.
- Use top navigation at larger widths and a compact, labeled mobile navigation
  only for active destinations. Do not render placeholder `#` links.

### Buttons

- Primary: one per main form/screen; brand fill with readable on-brand text.
- Secondary: neutral surface with visible border.
- Destructive: explicit text label and danger styling; require a clear
  confirmation for irreversible cancellation.
- Tertiary: text action for low-priority in-context tasks.
- Minimum target size 44×44 CSS px; provide spacing between adjacent controls.
- Include hover, active, focus-visible, disabled, and loading states. Disabled
  controls must retain readable labels and explain why the action is unavailable.
- Avoid emoji-only or icon-only actions unless an accessible name is provided.

### Inputs and forms

- Every input has a persistent visible label; placeholders are examples, not
  labels.
- Place help/error text next to the relevant field and connect with
  `aria-describedby`.
- Mark required fields visibly and in markup.
- Preserve entered values on recoverable errors.
- Use correct input types, ranges, and `autocomplete` attributes.
- Password reveal is a keyboard-accessible toggle with an announced state.
- For serving counts, show the unit “servings” and explain the derived value:
  `Consumed = Prepared − Left over`.
- On submit, prevent duplicates, announce progress, then announce success or a
  useful error. Do not rely on browser alerts.

### Meal list item

Keep the collapsed meal row scannable:

1. Meal title/type and clear status.
2. Date/time and voting deadline if relevant.
3. Student: current vote and YES/NO actions.
4. Manager: vote summary and the single next operational action.
5. Secondary actions in a labeled menu or focused meal detail.

Do not duplicate a complete dashboard inside every card.

### Status and data badges

Use a compact text label in addition to styling:

- Open / Voting open
- Voting closed
- Cancelled
- Forecast
- Actual / Recorded
- Not recorded
- Simulated data (only when the API confirms provenance)

Never style a missing record as `0`. Use “Not recorded” or “No data yet.”

### Feedback and empty states

- Loading: short inline message or skeleton with the affected section named.
- Empty: say what is absent and provide the next available action.
- Error: explain what failed and offer retry where safe.
- Success: confirm the action and updated value.
- Use `role="status"` for routine updates and an alert/live region for urgent
  form errors; avoid announcing the entire page on each small update.

### Forecast presentation

Group the forecast separately from actual records:

- Label the group “Estimate” or “Forecast.”
- Show recommended servings as a number with its unit.
- Show YES votes, historical meals used, and Historical Demand Factor as
  supporting context.
- Explain the factor in plain language; it is not confidence or accuracy.
- Do not imply the estimate was validated if historical data is absent.
- Show the actual prepared/consumed/leftover group only when those values have
  been recorded. Keep the two groups visually and textually distinct.

### Analytics visualizations

Use only a few charts with a clear question and a visible time range:

1. Weekly prepared vs consumed: paired bars or a simple horizontal comparison.
2. Weekly waste: a compact trend with the total and unit, only for weeks with
   complete recorded consumption data.
3. Forecast vs actual: paired values only if predictions were persisted for
   the corresponding meal before it occurred.

Waste percentage must state its denominator (for example, leftovers divided by
prepared servings). Forecast accuracy needs a documented error definition and
stored forecast values. Indicate sample size and missing records. Mark
simulated data prominently and never combine it invisibly with production
records.

## Accessibility interaction rules

- All actions work with keyboard alone; logical tab order follows visual order.
- Use `:focus-visible` with a clear outline that is not clipped or color-only.
- Controls, menus, and dialogs have accessible names, roles, and expanded or
  selected states.
- Keep visible labels and focus indicators in both themes.
- Use semantic headings in order and landmarks for header, navigation, main,
  and complementary content.
- Announce async state changes without moving focus unexpectedly.
- When a dialog/sheet is used, move focus into it, trap focus appropriately,
  support Escape where safe, and restore focus to the opener.
- Respect reduced-motion preferences; use short transitions only to clarify
  state changes.
- Seasonal decoration follows the same reduced-motion requirement and must not
  override operational semantic colors or control states.

## Existing patterns to retain and unify

- Retain the current forest-green visual identity and light/dark preference.
- Add the scheduled seasonal layer only after the core tokens and shared
  components are established; keep it decorative, date-aware, and reversible.
- Consolidate repeated button, field, status, spacing, and card styles into
  these tokens rather than adding one-off CSS.
- Reuse existing API behavior and vanilla JavaScript; no frontend framework or
  visual dependency is proposed.

Related screen details and journeys:
[`UI_UX_AUDIT.md`](./UI_UX_AUDIT.md) ·
[`USER_FLOWS.md`](./USER_FLOWS.md) ·
[`IMPLEMENTATION_PLAN.md`](./IMPLEMENTATION_PLAN.md)
