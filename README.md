# FinShield – Smart Expense & Fraud Detection System

A full-stack expense management and fraud detection project built with Java, MySQL, HTML, CSS, JavaScript, and Python.

## Features
- Add and view income/expense transactions
- Monthly budget tracking
- Dashboard with income, expenses, balance, and budget utilization
- Suspicious transaction detection using amount, frequency, location, and spending-pattern signals
- MySQL persistence through Spring Data JPA
- Python fraud-scoring microservice
- Responsive frontend
- REST API suitable for GitHub portfolio/demo use

## Tech Stack
- Backend: Java 17, Spring Boot, Spring Data JPA
- Database: MySQL 8+
- Frontend: HTML5, CSS3, Vanilla JavaScript, Chart.js
- Fraud service: Python 3, Flask
- Build: Maven

## Project Structure
```text
FinShield/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/finshield/
│       ├── FinShieldApplication.java
│       ├── controller/
│       ├── model/
│       ├── repository/
│       └── service/
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── app.js
├── fraud-service/
│   ├── app.py
│   └── requirements.txt
├── database/
│   └── schema.sql
├── .gitignore
└── README.md
```

## 1. Create MySQL database
Run:
```sql
CREATE DATABASE finshield;
```

Then update `backend/src/main/resources/application.properties` with your MySQL username/password.

## 2. Start the Python fraud service
```bash
cd fraud-service
python -m venv venv
```

Windows:
```bash
venv\Scripts\activate
pip install -r requirements.txt
python app.py
```

The fraud service runs on `http://localhost:5000`.

## 3. Start the Java backend
Requirements: Java 17+ and Maven.

```bash
cd backend
mvn spring-boot:run
```

The backend runs on `http://localhost:8080`.

## 4. Open the frontend
Open:
```text
frontend/index.html
```

For the easiest local setup, use VS Code Live Server or any static HTTP server.

## API Endpoints
- `GET /api/transactions`
- `POST /api/transactions`
- `GET /api/dashboard`
- `GET /api/budget`
- `POST /api/budget`

## Example transaction
```json
{
  "type": "EXPENSE",
  "amount": 2499.00,
  "category": "Shopping",
  "location": "Hyderabad",
  "description": "Online shopping"
}
```

## Fraud Detection
The Python service calculates a risk score from:
- Transaction amount
- Spending frequency
- Location changes
- Spending pattern deviation

This is a portfolio/demo fraud detector, not a production banking fraud system.

## GitHub
```bash
git init
git add .
git commit -m "Initial FinShield project"
git branch -M main
git remote add origin YOUR_GITHUB_REPOSITORY_URL
git push -u origin main
```

## Future Enhancements
- User authentication with JWT
- Email/SMS fraud alerts
- Advanced ML model using historical transactions
- PostgreSQL support
- Admin dashboard
- Export reports as PDF/CSV
