
# ZeroPlate — Software Requirements Document

## 1. Project Introduction

ZeroPlate is a college mess food-demand management system designed to collect student meal preferences, estimate meal demand and help reduce food wastage.

Students can vote YES or NO for upcoming meals before the voting deadline. Mess managers can monitor votes and use demand reports to plan food preparation.

## 2. Project Objectives

- Collect meal preferences from students.
- Help mess managers estimate meal demand.
- Reduce unnecessary food preparation.
- Maintain meal voting records.
- Improve communication between students and mess management.

## 3. User Roles

### 3.1 Student
- Register and log in.
- View upcoming meals and menus.
- Submit YES or NO votes.
- Update votes before the deadline.
- View previous voting history.

### 3.2 Mess Manager
- Log in securely.
- Create and manage meals.
- Add meal menus.
- Set voting deadlines.
- Monitor student votes.
- View demand reports.
- Record actual food consumption.

### 3.3 Administrator
- Manage user accounts.
- Monitor platform activity.
- Manage user roles and access.

## 4. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | The system shall allow students to register. |
| FR-02 | The system shall authenticate registered users. |
| FR-03 | The system shall support role-based access. |
| FR-04 | Students shall be able to view upcoming meals. |
| FR-05 | Students shall be able to submit YES or NO votes. |
| FR-06 | Students shall be able to update votes before the deadline. |
| FR-07 | The system shall reject votes after the deadline. |
| FR-08 | Managers shall be able to create and manage meals. |
| FR-09 | Managers shall be able to set voting deadlines. |
| FR-10 | Managers shall be able to monitor voting results. |
| FR-11 | The system shall calculate voting summaries. |
| FR-12 | Managers shall be able to view demand reports. |
| FR-13 | Managers shall be able to record actual consumption. |
| FR-14 | Administrators shall be able to manage user accounts. |

## 5. Non-Functional Requirements

### 5.1 Security
- Passwords must be stored securely using hashing.
- Users must access only authorized features.
- APIs must validate incoming requests.

### 5.2 Performance
- Common operations should respond quickly.
- Database queries should be efficient.
- The system should support multiple students voting concurrently.

### 5.3 Reliability
- Votes should not be lost during normal operations.
- Duplicate votes for the same student and meal must be prevented.
- Voting deadlines must be enforced consistently.

### 5.4 Usability
- The interface should be simple and easy to understand.
- The application should support desktop and mobile screens.
- Voting actions should be clear.

### 5.5 Maintainability
- Backend code should follow a layered architecture.
- APIs and database structures should be documented.
- The system should be easy to test and extend.

## 6. Business Rules

1. Only authenticated students can submit votes.
2. A student can have only one current vote per meal.
3. Students can change their votes before the voting deadline.
4. Votes cannot be changed after the deadline.
5. Only authorized managers can create and manage meals.
6. Each meal must have a valid voting deadline.
7. Demand estimates must be distinguished from actual consumption.

## 7. Technology Requirements

- Frontend: HTML, CSS, JavaScript.
- Backend: Java and Spring Boot.
- Database: PostgreSQL.
- ORM: Spring Data JPA / Hibernate.
- API Communication: REST APIs.
- Version Control: Git and GitHub.
- UI/UX Design: Figma.
- Diagrams: Draw.io.

## 8. Project Scope

### Included in Initial Version (MVP)
- User registration and login.
- Role-based access.
- Meal creation and management.
- Student voting.
- Voting deadline enforcement.
- Voting summaries.
- Basic demand reports.
- Actual consumption recording.

### Future Enhancements
- Historical data-based demand forecasting.
- Green Points and student rewards.
- Advanced analytics.
- WhatsApp notifications.
- Machine learning-based prediction if sufficient data becomes available.

## 9. Expected Outcomes

- Better visibility into student meal preferences.
- Improved meal preparation planning.
- Historical voting and consumption records.
- Potential reduction in food wastage.
- Better coordination between students and mess managers.

## 10. Conclusion

ZeroPlate aims to improve college mess management through student participation, structured voting, demand estimation and consumption tracking.
