
# ZeroPlate

**A Smart College Mess Food Demand Management System**

## About the Project

ZeroPlate is a web-based college mess management system designed to collect student meal preferences, estimate food demand and help reduce food wastage.

Students can vote YES or NO for upcoming meals before a specified deadline. Mess managers can monitor voting results and use demand reports to plan food preparation.

## Problem Statement

College messes often prepare food without having accurate information about how many students will actually eat a particular meal.

This can result in:
- Excess food preparation.
- Unnecessary food wastage.
- Poor demand estimation.
- Lack of coordination between students and mess management.

## Proposed Solution

ZeroPlate provides a centralized platform where students submit meal preferences and managers monitor voting results.

The system aims to improve demand estimation using student votes and, in future versions, historical consumption data.

## User Roles

- **Student:** View meals, submit votes and view voting history.
- **Mess Manager:** Create meals, manage menus, monitor votes and view demand reports.
- **Administrator:** Manage users and monitor the platform.

## Key Features

- User registration and login.
- Role-based access.
- Meal and menu management.
- YES/NO meal voting.
- Voting deadline enforcement.
- Voting summaries.
- Demand reports.
- Actual consumption recording.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| API | REST APIs |
| UI/UX | Figma |
| Diagrams | Draw.io |
| Version Control | Git and GitHub |

## Project Architecture

Frontend communicates with the Spring Boot backend through REST APIs. The backend handles business logic and database operations using Spring Data JPA/Hibernate, while PostgreSQL stores application data.

## Project Status

**Current Stage:** Planning and System Design

The project requirements, diagrams, UI wireframes and initial API designs are being prepared. Backend and frontend implementation are planned next.

## Future Enhancements

- Historical data-based demand forecasting.
- Green Points and rewards.
- Advanced analytics.
- WhatsApp notifications.
- Machine learning-based prediction when sufficient data is available.

## Setup Guide

The following setup instructions will be finalized after implementation.

### Prerequisites

- Java JDK
- Maven
- PostgreSQL
- Git
- Visual Studio Code or IntelliJ IDEA

### Planned Setup

1. Clone the project repository.
2. Configure PostgreSQL.
3. Configure database credentials using environment variables.
4. Build the Spring Boot application using Maven.
5. Start the backend server.
6. Open the frontend application.

## Learning Objectives

This project is being developed to practice:

- Software engineering principles.
- Database design.
- Java and Spring Boot development.
- REST API development.
- Authentication and authorization.
- Git and GitHub workflows.
- Testing and debugging.
- System design.

## Disclaimer

ZeroPlate is an academic and learning project. Its proposed demand-estimation and food-waste reduction benefits will need to be validated through real-world usage and data.
