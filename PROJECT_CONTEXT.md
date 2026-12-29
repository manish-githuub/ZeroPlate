# ZeroPlate
## Smart Meal Demand Forecasting & Food Waste Reduction System

### 1. Project Introduction

ZeroPlate is a web-based application designed to help college messes, hostels, and canteens reduce food wastage through better meal demand planning.

The system allows students to indicate whether they intend to eat a particular meal by submitting a YES or NO vote before a specified deadline.

Based on student responses and historical consumption data, ZeroPlate helps mess managers estimate the expected meal demand and make more informed food preparation decisions.

### 2. Problem Statement

Food wastage is a common problem in college messes, hostels, and canteens.

Every day, mess managers prepare food based on estimated student attendance. However, the actual number of students eating a meal may be different from the expected number.

This can lead to:

- Excess food preparation and unnecessary food wastage.
- Insufficient food when more students arrive than expected.
- Difficulty estimating the required quantity of food.
- Lack of reliable information about students' meal preferences.

Currently, meal preparation decisions may depend heavily on assumptions and rough estimates rather than actual student responses and consumption patterns.

### 3. Proposed Solution

ZeroPlate aims to provide a digital platform where students can submit their meal preferences before a predefined voting deadline.

The system collects these responses and provides useful demand information to mess managers.

The basic working process is:

1. The mess manager creates a meal schedule and adds the menu.
2. Students log in and view upcoming meals.
3. Students submit YES or NO votes according to their meal preferences.
4. Students can update their votes until the voting deadline.
5. After the deadline, voting is closed.
6. The system collects and analyses the voting data.
7. The system estimates expected meal demand using available voting and historical data.
8. The mess manager views the estimated demand and plans food preparation accordingly.
9. Actual consumption can be recorded to improve future demand estimates.

### 4. Target Users

**Students**
- Register and log in to the application.
- View upcoming meal schedules and menus.
- Submit YES or NO votes for meals.
- Update their votes before the deadline.
- View their previous voting activity.

**Mess Managers**
- Create and manage meal schedules.
- Add meal menus and voting deadlines.
- Monitor student voting responses.
- View estimated meal demand.
- Record actual food consumption.
- Review demand and consumption reports.

**Administrators**
- Manage student and manager accounts.
- Monitor application activities.
- Maintain the overall platform.

### 5. Key Features

- Student registration and login.
- Role-based access for students, managers, and administrators.
- Meal and menu management.
- YES/NO meal voting system.
- Voting deadline enforcement.
- Student vote management and updates.
- Meal demand estimation.
- Manager dashboard and reports.
- Actual consumption tracking.
- Historical data analysis for improving future estimates.

### 6. Expected Outcomes

ZeroPlate aims to:

- Reduce unnecessary food preparation.
- Minimize avoidable food wastage.
- Help mess managers make better food preparation decisions.
- Improve meal demand estimation.
- Provide a more organized communication system between students and mess managers.
- Encourage more responsible food consumption.

These outcomes will need to be evaluated through actual usage and consumption data.

### 7. Project Scope

The initial version of ZeroPlate will focus on student registration, meal management, meal voting, voting deadline enforcement, and basic demand reporting.

Future enhancements may include advanced forecasting, analytics, reward points for students, automated notifications, and integration with messaging platforms.

### 8. Technology Stack

The planned technologies for developing ZeroPlate are:

- **Frontend:** HTML, CSS, JavaScript
- **Backend:** Java, Spring Boot
- **Database:** PostgreSQL
- **Development Environment:** Visual Studio Code
- **Build Tool:** Maven
- **Version Control:** Git and GitHub
- **API Testing:** Postman

### 9. Project Objective

The primary objective of ZeroPlate is to develop a practical and user-friendly system that connects student meal preferences with mess food preparation planning.

By collecting useful data before meals and analysing actual consumption patterns over time, the project aims to support better resource utilization and reduce avoidable food wastage.
---

## 10. Current Development Status

### Implemented Backend Modules

- Authentication with JWT and BCrypt password hashing.
- Role-based authorization: STUDENT, MANAGER, ADMIN.
- User registration, login, and current-user API.
- Meal creation, listing, updating, and cancellation.
- Student YES/NO voting and vote updates.
- Voting deadline enforcement through scheduled meal closure.
- Vote summaries for managers.
- Attendance recording and retrieval.
- Food consumption recording and retrieval.
- Demand forecasting using historical meal data.

### Demand Forecasting — Current Version

The forecasting algorithm uses:
- YES votes for the target meal.
- Up to five previous CLOSED meals of the same meal type.
- Historical attendance (PRESENT and ABSENT).
- Actual consumption (prepared servings minus leftovers).

It calculates an attendance-adjusted demand factor and applies a safety buffer.

If eligible historical data is unavailable, it uses a cold-start estimate based on YES votes.

**Important:** CANCELLED meals are not eligible historical meals. Real historical data must come from CLOSED meals with attendance and consumption records.

### Implemented Frontend

- Vanilla HTML, CSS, and JavaScript.
- Login and registration.
- Role-based dashboard display.
- Student meal listing and voting.
- Manager meal creation, editing, and cancellation.
- Manager vote summaries.
- Manager attendance management with student selection, saved status updates,
  and present/absent/marked summaries.
- Manager food consumption entry and editing, including consumed-servings
  calculation and input validation.
- Demand forecast display.
- JWT stored in localStorage.
- API helper handles authenticated requests.

Frontend files:
- FRONTEND/index.html
- FRONTEND/css/style.css
- FRONTEND/js/app.js

### Technology and Environment

- Java and Spring Boot
- PostgreSQL
- Maven
- HTML, CSS, JavaScript
- Git and GitHub
- API base URL: http://localhost:8080/api
- Backend directory: BACKEND
- Frontend directory: FRONTEND

### Testing Status

- Backend tests: `./mvnw clean test` — BUILD SUCCESS on the latest run.
- Frontend JavaScript syntax: `node --check FRONTEND/js/app.js` — successful.
- Authentication, meal management, voting, forecasting, and attendance/
  consumption APIs have been tested.
- `DemandForecastServiceTest` now has 13 Mockito/JUnit tests covering zero,
  one, three, and five YES votes; historical factor and ceiling calculations;
  cold start; missing consumption/attendance; zero PRESENT attendees; closed
  status and meal-type query filters; the five-meal limit; and existing access
  restrictions.

### Known Limitations

- No production-like historical forecast data has been validated against the
  live database. The automated forecast unit tests use controlled repository
  results; the simulated fixture scripts remain preview-only until explicitly
  applied.
- Student vote selection display issue is on hold.
- Historical forecasting needs validation using real completed meal records.
- The frontend has not been browser-tested in this milestone; use the manual
  verification steps to confirm dashboard behavior against a running backend.

### Simulated Forecast Fixture

`BACKEND/scripts/sample-forecast-data.sql` provides a simulated history fixture;
`BACKEND/scripts/cleanup-sample-forecast-data.sql` removes only its marked data.
The fixture requires at least five existing STUDENT accounts and samples at most
20. The same students can safely have vote and attendance rows in all five
historical meals because each entity is unique per `(meal_id, student_id)`.
Each historical meal has both YES and NO votes, PRESENT and ABSENT attendance,
and one food consumption record. Prepared servings and leftovers vary by meal.

Both scripts preview by default. Applying either requires an explicit
`psql -v apply=YES` flag. For the preview's sampled count `N`, application adds
5 meals, `5 × N` votes, `5 × N` attendance records, and 5 consumption records.
For five sampled students, that is 5 meals, 25 votes, 25 attendance records,
and 5 consumption records. The scripts choose the manager from the eligible
target dinner and abort rather than overwrite any existing meal date/type.

### 11. Completed Manager Attendance and Consumption Milestone

The manager dashboard now supports student attendance and meal consumption
management on each meal card.

Attendance and consumption sections load their records only when expanded.
Students are loaded from the manager-only `/api/users/students` endpoint, which
returns safe `UserResponse` fields. Existing records are preselected/populate
the forms and can be updated. Attendance and consumption can be recorded for
CLOSED meals. CANCELLED meals remain read-only in the dashboard, consistent
with backend write restrictions. The UI handles empty student lists, missing
consumption records, loading/errors, and duplicate submissions.

Existing meal operations APIs reused:
- POST /api/meals/{mealId}/attendance
- GET /api/meals/{mealId}/attendance
- POST /api/meals/{mealId}/consumption
- GET /api/meals/{mealId}/consumption

New endpoint:
- GET /api/users/students (MANAGER only)

Manual verification:
1. Sign in as a MANAGER and open Attendance on a meal; verify student names,
   saved statuses, and counts, then save an attendance status.
2. Expand Food Consumption; save servings, reload the manager meals, reopen it,
   and verify saved values and consumed servings.
3. Verify invalid numbers and leftovers above prepared servings are rejected.
4. Repeat on a CLOSED meal and confirm records can still be changed.
5. Expand both sections on a CANCELLED meal and confirm existing data is
   viewable but not editable.

### 12. Development Rules

- Preserve existing working functionality.
- Prefer implementing coherent feature batches.
- Inspect only relevant files or code sections; avoid dumping the entire project.
- Explain important engineering decisions briefly.
- Do not generate fake historical data to make forecasting appear successful.
- Run relevant tests after backend changes.
- Update this file whenever a milestone is completed.
- Keep learning software engineering concepts alongside implementation.
