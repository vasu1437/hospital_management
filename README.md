# Hospital Appointment and Patient Administration System

A full-stack academic project for clinic administration. The application manages departments, doctors, patient registration details, doctor availability slots and appointments.

> **Scope and safety:** This application is an administrative demonstration only. It does not implement diagnoses, medical records, prescriptions, treatment advice, billing or clinical decision support. Use fictitious patient data for demos. There is no authentication or authorization, so do not expose it to the public internet or use it with real patient information.

## Technology stack

| Layer | Technology |
|---|---|
| Frontend | Angular 21 standalone components, Angular Router, FormsModule, HttpClient |
| Backend | Java 25, Spring Boot 4.2, Spring MVC REST API, Spring Data JPA, Bean Validation |
| Database | MySQL 8.4 / InnoDB |
| API testing | Postman collection included |

Angular 21 is an LTS-supported Angular line and supports Node.js 22.12+; Spring Boot 4.2 requires Java 17+ (Java 25 is used here). See the official version references at the end of this README.

## Folder structure

```text
hospital-admin-system/
├── backend/                  # Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/com/lnt/hospital/
│       ├── config/            # CORS and optional demo data seeder
│       ├── controller/        # REST endpoints
│       ├── dto/               # Validated request / response records
│       ├── entity/            # Five JPA entities and enums
│       ├── exception/         # Central API error handling
│       ├── repository/        # Spring Data repositories and row locks
│       └── service/           # CRUD and booking business rules
├── frontend/                 # Angular SPA
│   ├── package.json
│   └── src/app/
│       ├── core/              # API service
│       ├── pages/             # Dashboard and five feature pages
│       └── shared/            # Reserved for shared UI components
├── database/                 # Database creation helper SQL
├── docs/                     # ER diagram, test plan and edge-case matrix
├── postman/                  # Postman collection and local environment
├── docker-compose.yml        # Optional local MySQL container
└── .env.example              # Example local-only database variable file
```

## 1. Prerequisites

Install:
- JDK 25 (check with `java -version`).
- Apache Maven 3.6.3 or later (check with `mvn -version`).
- Node.js 22.12 or later in the 22.x line, plus npm (check with `node -v` and `npm -v`).
- MySQL 8.4, or Docker Desktop with Docker Compose.
- VS Code / IntelliJ IDEA and Postman are recommended.

## 2. Start MySQL

### Option A — local MySQL installation

Open MySQL Workbench and run:

```sql
CREATE DATABASE IF NOT EXISTS hospital_admin
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
```

The backend creates/updates the five tables on first start using Hibernate `ddl-auto=update` (student-demo convenience). To inspect them later, run `USE hospital_admin; SHOW TABLES;`.

### Option B — Docker Compose

From the project root, copy `.env.example` to `.env`, set a local `MYSQL_ROOT_PASSWORD`, then run:

```powershell
docker compose up -d
```

The MySQL container listens on `localhost:3306` and creates the `hospital_admin` database. Do not commit `.env`.

## 3. Configure backend credentials

No database password is stored in source code. The backend reads these environment variables:

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/hospital_admin?...` | JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | empty | MySQL password — set your own |
| `SERVER_PORT` | `8080` | API port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Angular origin(s), comma-separated |
| `SEED_DEMO_DATA` | `false` | Optional fictitious demo data on an empty database |

### Windows PowerShell example

Open PowerShell in `hospital-admin-system` and set your own values for the current terminal session:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/hospital_admin?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:4200"
# Optional: seed fictitious records only when all five tables are empty.
$env:SEED_DEMO_DATA = "true"
```

Replace `YOUR_MYSQL_PASSWORD`. Never paste a real password into source files, screenshots, GitHub or Postman collection exports. When you no longer want the demo seed option, set `SEED_DEMO_DATA` to `false` or open a new terminal.

## 4. Run the Spring Boot backend

Open a terminal in the `backend` folder:

```powershell
mvn clean spring-boot:run
```

Expected API base URL: `http://localhost:8080/api`

Quick check: open `http://localhost:8080/api/dashboard` after startup. If the database is empty and seeding is disabled, the counts should be zero.

If `mvn` is not recognised, install Apache Maven and add its `bin` folder to PATH, or open/import the `backend` folder in IntelliJ and run `HospitalAdminApplication` after setting the same environment variables in the Run Configuration.

## 5. Run the Angular frontend

Open a second terminal in the `frontend` folder:

```powershell
npm install
npm start
```

Open `http://localhost:4200`. The Angular API service calls `http://localhost:8080/api`. Keep the backend and MySQL running while using the UI.

## 6. Application pages

1. **Dashboard** — active department/doctor/patient counts, available slots and today's schedule.
2. **Departments** — create, list, search, edit and deactivate departments.
3. **Doctors** — create, list, search, edit and deactivate doctors, linked to departments.
4. **Patients** — register, list, search, edit and deactivate administrative patient profiles.
5. **Availability** — create, list, edit and remove/block doctor slots.
6. **Appointments** — book, view, reschedule and cancel appointments.

## 7. REST API summary

All endpoints are prefixed with `/api`.

| Resource | Endpoints |
|---|---|
| Departments | `GET/POST /departments`, `GET/PUT/DELETE /departments/{id}` |
| Doctors | `GET/POST /doctors`, `GET/PUT/DELETE /doctors/{id}` |
| Patients | `GET/POST /patients`, `GET/PUT/DELETE /patients/{id}` |
| Availability slots | `GET/POST /availability-slots`, `GET/PUT/DELETE /availability-slots/{id}` |
| Appointments | `GET/POST /appointments`, `GET/PUT/DELETE /appointments/{id}`, `POST /appointments/{id}/reschedule`, `PATCH /appointments/{id}/status?value=COMPLETED` |
| Dashboard | `GET /dashboard` |

`DELETE` means soft deactivation for departments, doctors and patients; appointment deletion means cancellation. A slot with appointment history is blocked rather than erased. `POST /appointments/{id}/reschedule` retains the prior appointment row as `RESCHEDULED` and creates a new booking row.

### API error format

Expected error responses include `timestamp`, `status`, `error` and a safe `message`. Validation errors include `fieldErrors`. Common statuses:
- `400 Bad Request` — required or invalid input.
- `404 Not Found` — record ID does not exist.
- `409 Conflict` — duplicate code, inactive record, unavailable slot or violated business rule.
- `500 Internal Server Error` — unexpected server error; sensitive exception details are not sent to the browser.

## 8. Postman testing

Import both files from `postman/`:
- `Hospital-Admin-API.postman_collection.json`
- `Hospital-Admin-Local.postman_environment.json`

Select the **Hospital Admin Local** environment. The collection uses `http://localhost:8080` and editable ID variables. Create master data first, then slots, then appointments. Change the example future date in slot requests if it is no longer in the future. Test duplicate booking by sending the same booking request twice; the second attempt should receive HTTP 409.

## 9. Edge cases and evidence

- See `docs/EDGE-CASE-MATRIX.md` for business rules and expected conflicts.
- See `docs/TEST-PLAN.md` for required test scenarios and the eight screenshots requested in the assignment.
- See `docs/ER-DIAGRAM.md` for the five-entity relationship diagram.

## 10. Important implementation notes

- Booking and rescheduling are transactional. The target slot row is pessimistically locked before it is marked BOOKED, which prevents concurrent API requests from claiming the same slot.
- Slot creation/update serializes changes using a doctor-row lock, then checks for time overlap.
- Rescheduling validates the destination slot before releasing the old one. The previous appointment row is retained as `RESCHEDULED`.
- Cancellation marks the appointment `CANCELLED` and returns its slot to `AVAILABLE`.
- Appointment history prevents editing the old slot time/date, avoiding accidental changes to the historical appointment display.
- The application intentionally does not implement login/authentication or production security controls. It is suitable as a local academic demonstration only.

## Official version references

- [Angular release and support schedule](https://angular.dev/reference/releases)
- [Angular Node.js / TypeScript compatibility](https://angular.dev/reference/versions)
- [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html)
- [Spring Boot starter dependencies](https://docs.spring.io/spring-boot/reference/using/build-systems.html)
