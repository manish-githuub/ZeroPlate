
# ZeroPlate — Test Cases

## 1. Introduction

This document defines the test cases planned for verifying the functionality and reliability of the ZeroPlate application.

These test cases will be executed after the application features are implemented.

## 2. Authentication Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| TC-01 | Register with valid details | Account should be created |
| TC-02 | Register with an existing email | Registration should be rejected |
| TC-03 | Login with valid credentials | User should log in successfully |
| TC-04 | Login with incorrect password | Login should be rejected |
| TC-05 | Access protected page without login | Access should be denied |

## 3. Meal Management Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| TC-06 | Manager creates a meal with valid details | Meal should be created |
| TC-07 | Manager creates a meal with missing details | Validation error should appear |
| TC-08 | Student attempts to create a meal | Access should be denied |
| TC-09 | Manager updates an existing meal | Meal details should be updated |

## 4. Voting Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| TC-10 | Student submits YES vote before deadline | Vote should be saved |
| TC-11 | Student submits NO vote before deadline | Vote should be saved |
| TC-12 | Student changes vote before deadline | Existing vote should be updated |
| TC-13 | Student votes after deadline | Vote should be rejected |
| TC-14 | Student submits duplicate vote | Only one current vote should exist |
| TC-15 | Unauthenticated user attempts to vote | Access should be denied |

## 5. Demand Report Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| TC-16 | Manager opens a demand report | Voting summary should appear |
| TC-17 | Voting summary is calculated | YES, NO and no-response counts should be correct |
| TC-18 | Manager records actual consumption | Consumption should be saved |
| TC-19 | Student attempts to access manager report | Access should be denied |

## 6. Database and Data Integrity Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| TC-20 | Create vote for an invalid meal ID | Operation should be rejected |
| TC-21 | Create vote for an invalid user ID | Operation should be rejected |
| TC-22 | Submit two votes for the same student and meal | Unique constraint should prevent duplicates |

## 7. Responsive UI Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| TC-23 | Open login page on desktop | Layout should display correctly |
| TC-24 | Open login page on mobile | Layout should adapt to mobile |
| TC-25 | Open student dashboard on mobile | Content should remain readable |
| TC-26 | Use voting buttons on mobile | Buttons should be usable |

## 8. Testing Status

All test cases are currently **Planned — Not Executed**.

They will be executed during development and testing. Actual results and pass/fail status will be recorded after implementation.

## 9. Conclusion

These test cases will help verify that ZeroPlate works correctly, protects user access, maintains voting data integrity and provides a responsive user experience.
