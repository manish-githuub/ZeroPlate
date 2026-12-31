# ZeroPlate — API Documentation

## 1. Introduction

ZeroPlate is a college mess demand forecasting and food-waste reduction system.

This document describes the currently implemented and tested REST APIs.

**Base URL:** `http://localhost:8080/api`

**Authentication:** JWT Bearer Token

For protected endpoints, include:

```http
Authorization: Bearer <JWT_TOKEN>
```

## 2. User Authentication APIs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/users/register` | Public | Register a new student |
| POST | `/auth/login` | Public | Authenticate and receive JWT |
| GET | `/users/me` | Authenticated | Get current user details |
| GET | `/users/students` | MANAGER | List students for attendance management |
| PUT | `/users/me/password` | Authenticated | Change the current user's password |

New registrations receive the `STUDENT` role by default.
The students endpoint returns `UserResponse` fields only (`id`, `fullName`,
`email`, and `role`) and never includes password data.

### Change Password

`PUT /users/me/password` changes only the authenticated user's password.

```json
{
  "currentPassword": "Current password",
  "newPassword": "New password",
  "confirmNewPassword": "New password"
}
```

New passwords must contain 8–72 characters, match the confirmation, and
differ from the current password. A successful change returns `204 No Content`
and invalidates all previously issued JWTs for that user; sign in again to
continue using ZeroPlate. Incorrect current passwords return `401`, while
invalid new-password values return `400`.

## 3. Meal Management APIs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/meals` | MANAGER | Create a meal |
| GET | `/meals` | Authenticated | Get all meals |
| GET | `/meals?date=YYYY-MM-DD` | Authenticated | Get meals for a date |
| GET | `/meals/{id}` | Authenticated | Get meal details |
| PUT | `/meals/{id}` | Meal Owner (MANAGER) | Update meal |
| PATCH | `/meals/{id}/cancel` | Meal Owner (MANAGER) | Cancel meal |

### Meal Types

- BREAKFAST
- LUNCH
- DINNER

### Meal Status

- OPEN
- CLOSED
- CANCELLED

## 4. Voting APIs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/meals/{id}/votes` | STUDENT | Submit or update vote |
| GET | `/meals/{id}/votes/me` | STUDENT | Get current student's vote |
| GET | `/meals/{id}/votes/summary` | MANAGER | Get voting summary |

### Vote Types

- YES
- NO

A student can have only one current vote per meal. Submitting another vote before the deadline updates the existing vote.

## 5. Attendance Management APIs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/meals/{id}/attendance` | Meal Owner (MANAGER) | Record or update student attendance |
| GET | `/meals/{id}/attendance` | Meal Owner (MANAGER) | Get meal attendance records |

### Attendance Status

- PRESENT
- ABSENT

Each student has one attendance record per meal.
The manager dashboard loads the student list and saved attendance when the
Attendance section is expanded, then allows each record to be saved or updated.
Its summary shows present, absent, and total marked counts.

## 6. Food Consumption APIs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/meals/{id}/consumption` | Meal Owner (MANAGER) | Record or update food consumption |
| GET | `/meals/{id}/consumption` | Meal Owner (MANAGER) | Get actual consumption details |

### Consumption Fields

- `preparedServings`
- `leftoverServings`
- `consumedServings` (calculated)

Calculation:

`consumedServings = preparedServings - leftoverServings`

Leftover servings cannot exceed prepared servings.
The manager dashboard loads saved consumption when the Food Consumption section
is expanded. If no record exists yet, the manager can enter prepared and leftover
servings; consumed servings are shown from the API response.

## 7. Demand Forecasting API

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/meals/{id}/forecast` | Meal Owner (MANAGER) | Generate meal demand forecast |

The forecast uses historical consumption and voting information.

Current forecasting logic:
- Uses up to five previous CLOSED meals of the same meal type.
- Calculates the historical demand factor from attendance rate multiplied by
  consumed servings per present student. The API returns this factor as
  `historicalConsumptionRatio`; the manager UI labels it “Historical Demand
  Factor.”
- Applies a 5% safety buffer.
- Uses a 10% cold-start buffer when historical data is unavailable.

## 8. System APIs

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/health` | Public | Check backend health |
| GET | `/users/count` | ADMIN | Get registered user count |

## 9. HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request / Validation Error |
| 401 | Unauthorized / Invalid Authentication |
| 403 | Forbidden / Insufficient Permissions |
| 404 | Resource Not Found |
| 409 | Conflict / Duplicate Resource |

## 10. Important Business Rules

1. Authentication is required for protected APIs.
2. Only MANAGER users can create meals.
3. Managers can modify or cancel only their own meals.
4. Only STUDENT users can submit votes.
5. Students can change their votes before the voting deadline.
6. Voting is allowed only while a meal is OPEN and before its deadline.
7. CLOSED meals cannot be voted on or updated.
8. CANCELLED meals cannot accept votes, attendance or consumption records.
9. Attendance and consumption can be recorded for CLOSED meals.
10. Each student can have only one vote and one attendance record per meal.
11. Prepared and leftover servings are stored separately.
12. Demand forecasts are available only to the meal's owning manager.

## 11. Implementation Status

This documentation reflects the current backend implementation and the API integration scenarios tested so far.

**Implemented modules:**
- Authentication and JWT Security
- User Management
- Meal Management
- Student Voting
- Attendance Management
- Food Consumption
- Manager dashboard attendance and consumption workflows
- Demand Forecasting
- Automatic Voting Deadline Scheduler

**Testing:**
- Unit tests
- API integration tests
- Role-based authorization tests
- Ownership and lifecycle validation tests

Note: Not every possible edge case has been tested yet. Further testing and API refinements are part of ongoing development.

---

**Project:** ZeroPlate
**Backend:** Java + Spring Boot
**Database:** PostgreSQL
**API Style:** REST