# MSME Credit Decision Platform

Backend-first MSME credit platform built with Spring Boot 3 + PostgreSQL and a minimal React app.

## Implemented Modules

- auth: JWT login/register, role-based auth (ADMIN, LOAN_OFFICER, MSME)
- user: user entity and current-user lookup
- msme: MSME profile create/update/view/list
- transaction: manual transaction entry and paginated listing
- scoring: rule-based credit scoring and risk category mapping
- loan: loan application, decision evaluation, reason-code snapshot
- common: global exception handling, API response wrappers, security/CORS config

## Core Flow

1. Register/Login
2. Create MSME profile
3. Add transactions
4. Apply for loan
5. Evaluate loan (ADMIN or LOAN_OFFICER)
6. View score + risk + decision + reason code

## Decision Reason Codes

- LOW_REVENUE
- HIGH_RISK
- INSUFFICIENT_HISTORY
- APPROVED_PROFILE

## Backend Run (Local)

Prerequisites:
- Java 21+ installed
- PostgreSQL running on localhost:5432
- DB: `msme_credit`
- User/Pass: `postgres` / `postgres`

Run:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Swagger UI:
- http://localhost:8080/swagger-ui.html

## Frontend Run (Local)

```powershell
cd frontend
npm install
npm run dev
```

Frontend URL:
- http://localhost:5173

Backend API base URL defaults to:
- http://localhost:8080

## Optional Docker Run

```powershell
docker compose up --build
```

Services:
- Frontend: http://localhost:5173
- Backend: http://localhost:8080/swagger-ui.html
- Postgres: localhost:5432

## Minimal API Endpoints

- POST `/api/auth/register`
- POST `/api/auth/login`
- POST `/api/msme/profiles`
- PUT `/api/msme/profiles/{id}`
- GET `/api/msme/profiles/{id}`
- GET `/api/msme/profiles?page=0&size=10`
- POST `/api/transactions`
- GET `/api/transactions?msmeProfileId={id}&page=0&size=10`
- POST `/api/loans`
- GET `/api/loans?msmeProfileId={id}&page=0&size=10`
- POST `/api/loans/{loanApplicationId}/evaluate`
- GET `/api/loans/{loanApplicationId}/decision`
