# Volunteer Management System (Java + React + MySQL)

Full-stack starter project for a Volunteer Management System with three roles:

- **Volunteer**: view available events, enroll, see enrollment history, manage profile (name/location/profile pic), reset password, view certificates.
- **Organizer**: post/delete events, mark volunteer attendance.
- **Admin**: can access organizer-level event control and attendance workflows.

## Tech stack
- Backend: Java 17, Spring Boot, Spring Security, JPA, JWT
- Frontend: React + Vite
- Database: MySQL

## Project structure
- `backend/` - REST API service
- `frontend/` - React web app

## Backend setup
1. Create MySQL DB:
   ```sql
   CREATE DATABASE vms_db;
   ```
2. Update credentials in `backend/src/main/resources/application.properties`.
3. Run:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

## Frontend setup
```bash
cd frontend
npm install
npm run dev
```

## Main API endpoints
- Auth:
  - `POST /api/auth/request-otp`
  - `POST /api/auth/signup`
  - `POST /api/auth/login`
- Events:
  - `GET /api/events/available`
  - `GET /api/events/my`
  - `POST /api/events`
  - `DELETE /api/events/{id}`
  - `POST /api/events/{id}/enroll`
  - `GET /api/events/enrollments`
  - `PATCH /api/events/attendance/{enrollmentId}`
- User:
  - `GET /api/users/me`
  - `PATCH /api/users/me`
  - `POST /api/users/me/reset-password`
  - `GET /api/users/me/certificates`

## Notes
- OTP endpoint currently returns OTP directly in response for demo.
- For production, integrate SMTP/SMS provider and object storage for file uploads.
- Organizer government ID is captured as a URL field (`govtIdUrl`) in signup request.
