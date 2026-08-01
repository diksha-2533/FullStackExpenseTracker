# Full Stack Expense Tracker

A complete beginner-friendly full-stack Expense Tracker based on the provided requirements.

## Features

- User Sign Up
- JWT Login
- Add Expense
- View Expenses
- Latest expenses first
- Edit Expense
- Delete Expense
- Category-wise expense distribution
- Pie chart visualization
- User-specific expense data
- H2 database
- Spring Boot REST API
- Simple HTML/CSS/JavaScript frontend

## Technology

Backend:
- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT
- H2 Database
- Maven

Frontend:
- HTML
- CSS
- Vanilla JavaScript
- Canvas API for pie chart

## Folder Structure

FullStackExpenseTracker/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/expensetracker/
│       │   ├── ExpenseTrackerApplication.java
│       │   ├── config/SecurityConfig.java
│       │   ├── controller/
│       │   ├── entity/
│       │   ├── repository/
│       │   └── service/
│       └── resources/application.properties
├── frontend/
│   ├── index.html
│   ├── style.css
│   ├── app.js
│   └── package.json
└── README.md

## Run Backend

Open terminal inside `backend`:

mvn clean spring-boot:run

Backend runs at:
http://localhost:8080

## Run Frontend

Open another terminal inside `frontend`:

python -m http.server 5500

Open:
http://localhost:5500

## API Endpoints

POST /api/auth/signup
POST /api/auth/login

GET /api/expenses
POST /api/expenses
PUT /api/expenses/{id}
DELETE /api/expenses/{id}
GET /api/expenses/distribution

## Login Flow

1. Create an account from Sign Up.
2. Login.
3. Backend returns a JWT.
4. Frontend stores the JWT in localStorage.
5. JWT is sent in Authorization: Bearer <token>.
6. Each user sees only their own expenses.

Note:
The JWT secret in application.properties is for local development/demo use. Change it before any real production deployment.
