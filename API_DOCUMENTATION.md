
# ZeroPlate — API Documentation

## 1. Introduction

This document describes the REST APIs planned for the ZeroPlate application.

Base URL (local development):

`http://localhost:8080/api`

## 2. Authentication APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /auth/register | Register a student |
| POST | /auth/login | Authenticate a user |

## 3. Meal APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /meals | Get all available meals |
| GET | /meals/{id} | Get details of a meal |
| POST | /meals | Create a new meal |
| PUT | /meals/{id} | Update meal details |
| DELETE | /meals/{id} | Delete a meal |

## 4. Voting APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /meals/{id}/votes | Submit a vote |
| PUT | /meals/{id}/votes | Update an existing vote |
| GET | /meals/{id}/votes/my-vote | Get current user's vote |
| GET | /meals/{id}/votes/summary | Get voting summary |

## 5. Demand Report APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /meals/{id}/report | Get demand report |
| POST | /meals/{id}/consumption | Record actual consumption |

## 6. User Management APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /users | Get user list (Admin) |
| GET | /users/{id} | Get user details |
| PUT | /users/{id}/role | Update user role (Admin) |

## 7. HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |

## 8. Important API Rules

1. Authentication is required for protected endpoints.
2. Only authorized managers can create or modify meals.
3. Only students can submit their votes.
4. Votes cannot be submitted or modified after the voting deadline.
5. A student can have only one current vote per meal.
6. Voting summaries must be calculated from stored votes.
7. Actual consumption must be stored separately from estimated demand.

## 9. Important Note

These endpoints are proposed API designs for the initial ZeroPlate MVP. They are not implemented or tested yet. Request and response formats, validation rules and security requirements will be finalized during backend development.
