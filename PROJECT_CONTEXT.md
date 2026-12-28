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