# Hospital Management System — Project Report

**Author:** Project workspace

**Date:** 2025-11-29

---

## Table of Contents

- **Introduction**
- **Project Overview**
- **Functional Requirements**
- **Non-functional Requirements**
- **Architecture**
  - High-level architecture
  - Component diagram (textual)
  - Data flow
- **Technology Stack**
- **Project Structure & Key Files**
- **Data Model**
  - Entities and relationships
  - Sample schema (DDL hints)
- **APIs & Endpoints**
  - Public endpoints
  - Authenticated endpoints
  - Example request/response
- **Frontend**
  - Static resources and pages
  - Client-side interactions
- **Security**
  - Authentication/Authorization
  - Common security considerations
- **Build, Run & Local Development**
- **Testing**
  - Unit and integration tests
  - Manual testing checklist
- **Deployment & Operations**
  - Running as a JAR
  - Production considerations
- **Limitations & Known Issues**
- **Future Work & Recommendations**
- **Appendix**
  - Useful commands
  - File references

---

**Length note:** This report is written to provide a thorough overview of the codebase and operational details. It is structured so each major section maps to a page when printed (depending on formatting). The content is comprehensive to cover design, implementation details, and next steps.


**Introduction**

This document describes the Hospital Management System contained in the project workspace. The system is a Spring Boot based monolithic web application providing basic hospital management features: doctor management, patient management, appointment scheduling, basic authentication and role-based access control. The intent of this report is to summarize architecture, technologies used, important files, API contract, runtime behavior, deployment and future improvements.


**Project Overview**

The Hospital Management System provides the following core capabilities:

- CRUD operations for doctors and patients
- Appointment booking, viewing and reassignment
- Authentication and role-based authorization (ADMIN, DOCTOR, PATIENT)
- Static client UI for user interaction (HTML/CSS/JS served from classpath)
- JPA-based persistence to a MySQL-compatible database

Primary users of the system are administrators, doctors, and patients. Administrators can perform management tasks; doctors can view appointments and dashboards; patients can book appointments and view their profile.


**Functional Requirements**

- Register and authenticate users (signup/login)
- Onboard doctors (admin)
- Book appointments for patients with doctors
- Doctors and Admins can view appointments and statistics
- Patient profiles with appointment history


**Non-functional Requirements**

- Reasonable response times for web requests
- Persisted data using relational database
- Simple, maintainable code structure
- Secure endpoints with JWT-based authentication
- Static single-server deployment for local development


**Architecture**

High-level architecture

- Monolithic Spring Boot application packaged as an executable JAR.
- Embedded Tomcat serves both REST APIs (under `/api/v1`) and static frontend resources (`classpath:/static`).
- JPA (Hibernate) maps entities to relational tables; HikariCP is used for connection pooling.
- ModelMapper maps entity objects to DTOs in service layer responses.
- Client-side is plain HTML/CSS/vanilla JavaScript with small API wrapper classes.

Component diagram (textual)

- Browser (User) -> Static HTML/JS (served by Spring) -> REST API (`/api/v1/...`) -> Spring Controllers -> Services -> Repositories -> Database
- Additional cross-cutting: Security filter chain intercepts API calls to validate JWT tokens.

Data flow for booking an appointment (simplified)

1. Patient (browser) loads `pages/patient/appointments.html`.
2. Browser requests list of doctors (public) and populates a dropdown.
3. Patient submits booking form; client sends POST to `/api/v1/patients/appointments` with appointment payload.
4. Server-side `PatientController` gets authenticated user (patient), sets `patientId` on DTO, and calls `AppointmentService.createNewAppointment`.
5. Service loads `Patient` and `Doctor` from repositories, creates `Appointment` entity and saves via `AppointmentRepository`.
6. Server responds with created appointment DTO and HTTP 201.


**Technology Stack**

- Java 21
- Spring Boot 3.5.x (embedded Tomcat)
- Spring Data JPA + Hibernate ORM 6.x
- HikariCP connection pool
- MySQL / MariaDB (JDBC driver)
- ModelMapper for DTO mapping
- Lombok for boilerplate reduction
- Maven for build (`mvnw` wrapper included)
- Frontend: static HTML/CSS and vanilla JavaScript

Rationale

- Spring Boot simplifies wiring and embedded server for local development.
- JPA/Hibernate eases object-relational mapping and uses repository pattern.
- Vanilla JS keeps the frontend lightweight and easy to modify in static resources.


**Project Structure & Key Files**

Relevant locations (root of workspace):

- `pom.xml` — Maven build file with Spring Boot & dependencies.
- `src/main/java/...` — Java sources (controllers, services, entities, repositories, security, config)
- `src/main/resources/static/` — Frontend static assets (HTML, CSS, JS)
  - `index.html` — Welcome/home page
  - `pages/` — Auth, patient, doctor, admin pages
  - `js/api/*` — Client-side API wrapper classes (e.g., `patient-api.js`)
  - `js/services/auth-service.js` — Handles authentication state on client
- `src/main/resources/application.properties` / `application.yml` — Config
- `target/` — Build output; where the executable JAR and processed static assets live

Key classes (examples):

- `controller.PatientController` — Endpoints for patient operations, including appointment booking.
- `service.AppointmentService` — Business logic for creating and reassigning appointments.
- `entity.Appointment`, `entity.Patient`, `entity.Doctor` — JPA entities.
- `repository.*Repository` — Spring Data JPA repositories for CRUD.
- `config.DataInitializer` — Boot-time data seeding (creates sample doctors/patients/appointments).


**Data Model**

Entities (high-level):

- `User` — base user account containing authentication details (username, password hash), used by roles.
- `Patient` — extends/associates with `User`; holds patient-specific data and list of `appointments`.
- `Doctor` — extends/associates with `User`; holds doctor profile and list of `appointments`.
- `Appointment` — maps appointmentTime, reason, `patient` (ManyToOne), `doctor` (ManyToOne), with `id` primary key.

Entity relationships

- Patient 1..* Appointment (one-to-many)
- Doctor 1..* Appointment (one-to-many)

Important constraints

- `Appointment.patient` and `Appointment.doctor` are non-nullable (join column not nullable) — ensures appointments always link to both sides.

Sample DDL hints (generated by Hibernate in the project):

- `appointments` table with columns: `id` (PK, auto-increment), `appointment_time` (datetime, not null), `reason` (varchar), `patient_id` (FK), `doctor_id` (FK)


**APIs & Endpoints**

Base API path: `/api/v1`

Public:
- `GET /api/v1/public/doctors` — list public doctor information (used to populate client dropdown)

Authentication:
- `POST /api/v1/auth/login` — login returns JWT token
- `POST /api/v1/auth/signup` — signup (creates a user and patient profile)

Patient endpoints:
- `GET /api/v1/patients/profile` — get patient profile
- `POST /api/v1/patients/appointments` — create new appointment (expected body: CreateAppointmentRequestDto)

Doctor endpoints:
- `GET /api/v1/doctors/appointments` — get appointments for authenticated doctor

Admin endpoints:
- `GET /api/v1/admin/patients` — list patients
- `POST /api/v1/admin/onBoardNewDoctor` — onboard a doctor

Request/Response example (create appointment)

Request (JSON body):
```
{
  "doctorId": 3,
  "appointmentTime": "2025-11-30T14:00:00",
  "reason": "Routine checkup"
}
```

Response (201 Created) — AppointmentResponseDto (example fields):
```
{
  "id": 123,
  "appointmentTime": "2025-11-30T14:00:00",
  "reason": "Routine checkup",
  "doctor": { "id": 3, "name": "Dr. Alice" },
  "patient": { "id": 7, "name": "Bob" }
}
```

Notes

- Server injects authenticated `patientId` from SecurityContext (controller sets it before service call) — client should not supply it.
- Validation: controller/service throw `EntityNotFoundException` if doctor/patient IDs are missing or invalid.


**Frontend**

Overview

- Static assets under `src/main/resources/static` are served directly by Spring Boot.
- Pages are plain HTML (no SPA framework). JavaScript modules wrap API calls and manage DOM interactions.

Key client files

- `js/config.js` — centralizes API paths and headers
- `js/api/patient-api.js` — wrapper for patient-side API calls (createAppointment, getProfile)
- `pages/patient/appointments.html` — booking form, loads doctors via `publicAPI.getAllDoctors()` and submits via `patientAPI.createAppointment()`

Behavior

- Booking page fetches doctors and constructs a select dropdown.
- On form submit, client does validation, constructs payload with `doctorId`, `appointmentTime`, and `reason`, then POSTs to the backend.
- After success, shows success toast and redirects to dashboard.

Client-side pitfalls observed

- `appointmentTime` vs `appointmentDate` naming mismatch can cause missing values; ensure frontend payload matches DTO.
- Browser caching of static `index.html` can make UI changes appear not applied — advise hard refresh.


**Security**

Authentication

- JWT-based authentication used (server issues tokens on login).
- Client stores token (in memory or localStorage via `auth-service.js`) and attaches Authorization header for secured endpoints.

Authorization

- Role-based protection: endpoints annotated with `@Secured` or `@PreAuthorize` for specific capabilities.
- `AppointmentService.createNewAppointment` is protected with `@Secured("ROLE_PATIENT")` to ensure only patients can book.

Security considerations & recommendations

- Don't store sensitive tokens in localStorage in production — prefer HttpOnly cookie or secure storage.
- Ensure password hashing and password policy enforced — use a strong password encoder.
- Validate and sanitize all client inputs to avoid injection attacks.
- Add rate limiting for public auth endpoints and brute-force protection.


**Build, Run & Local Development**

Prerequisites:
- Java 21 installed and available in PATH
- Maven wrapper is included (`mvnw` / `mvnw.cmd`) so Maven installation is optional
- A MySQL-compatible database accessible locally or via configuration in `application.properties` (defaults may be configured for development)

Build and run (Windows PowerShell commands):

```
# Build (skip tests for speed)
.\mvnw.cmd -DskipTests package

# Run the repackaged jar
java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar

# Or run with log file configured
java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar --logging.file.name=logs\\app.log
```

Notes

- If `target/hospitalManagement-0.0.1-SNAPSHOT.jar` is in use (process running), stop that process before re-packaging to avoid repackage rename errors.
- Static files are copied to `target/classes/static` during build and will be served from the classpath when the jar runs.


**Testing**

Automated

- The project contains unit test classes under `src/test/java`. Tests are executed by Maven Surefire plugin.
- Use `mvnw test` to run tests.

Manual testing checklist

- Verify home page loads: `http://localhost:8080/`
- Verify public doctors listing: `GET /api/v1/public/doctors` (or via UI doctors page)
- Sign up as a patient; verify login and access to `pages/patient/appointments.html`
- Book an appointment: ensure server returns 201 and the appointment appears in patient dashboard
- Test role-based endpoints for admins and doctors


**Deployment & Operations**

Running as an executable JAR

- The app is packaged as a Spring Boot executable jar; this model suits simple deployments to a VM/container.

Docker (optional)

- The project can be containerized by writing a Dockerfile that uses a JDK base image and copies the jar into the container. Example minimal Dockerfile snippet:

```
FROM eclipse-temurin:21-jdk-jammy
COPY target/hospitalManagement-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

Production concerns

- Use externalized configuration for DB credentials, logging, and security secrets (avoid committing secrets to repo).
- Use a connection pool with appropriate sizing, and monitor DB performance.
- Configure health checks and monitoring (Actuator endpoints) for readiness and liveness probes.


**Limitations & Known Issues**

- Static frontend is not a SPA; navigation causes full page loads (acceptable for MVP but less dynamic than modern UX).
- Some DTO/field naming mismatches occurred on the frontend (e.g., `appointmentDate` vs `appointmentTime`) — fixed in the codebase.
- `Appointment` entity requires non-null patient/doctor; client must select valid doctor and be authenticated as a patient.
- The app uses in-process logging and a single-process deployment model; for scale or high-availability, migrate to containers and orchestration.


**Future Work & Recommendations**

- Migrate frontend to a modern SPA (React/Vue) to enhance UX and reactivity.
- Add comprehensive API validation (use `@Valid` and constraint annotations) and consistent error response format (Problem Details / RFC 7807).
- Implement centralized logging and metrics (ELK/EFK stack, Prometheus + Grafana).
- Add automated CI pipeline to run tests, build artifacts, and optionally produce Docker images.
- Harden security: use refresh tokens with shorter-lived access tokens, rotate signing keys, and integrate with an identity provider for SSO.
- Improve test coverage — add integration tests hitting in-memory DB (Testcontainers) for end-to-end verification.


**Appendix**

Useful commands

- Build: `.\mvnw.cmd -DskipTests package`
- Run jar: `java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar`
- Tail logs (PowerShell): `Get-Content .\logs\app.log -Wait -Tail 200`
- Find jar process: `Get-CimInstance Win32_Process -Filter "CommandLine LIKE '%hospitalManagement-0.0.1-SNAPSHOT.jar%'" | Select-Object ProcessId,CommandLine`

File references

- `src/main/resources/static/pages/patient/appointments.html` — booking form and client-side JS
- `src/main/java/.../controller/PatientController.java` — server endpoint to create appointments
- `src/main/java/.../service/AppointmentService.java` — logic that creates appointment entity
- `src/main/java/.../entity/Appointment.java` — JPA entity mapping and constraints

Closing notes

This report is intended to give maintainers and stakeholders a consolidated view of the Hospital Management System in the current workspace: implementation details, how to run locally, and recommended next steps to harden and evolve the project.

If you want, I can:
- Convert this Markdown into a PDF for printing,
- Generate a shorter executive summary (1–2 pages), or
- Create a visual architecture diagram file (SVG/PNG) based on the textual diagrams used here.

---

*End of report*
