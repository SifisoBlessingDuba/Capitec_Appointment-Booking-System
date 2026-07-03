# ABS Backend

The REST API server for the Capitec Appointment Booking System. Built with Spring Boot 3.2 (Java 17), secured with stateless JWT authentication via Spring Security, persisted in PostgreSQL via Spring Data JPA, and capable of sending transactional emails through Spring Mail.

---

## Table of Contents

1. [Technology Stack](#technology-stack)
2. [Project Structure](#project-structure)
3. [Architecture](#architecture)
4. [Domain Model](#domain-model)
5. [REST API Reference](#rest-api-reference)
6. [Security](#security)
7. [Service Layer](#service-layer)
8. [Utility Classes](#utility-classes)
9. [Configuration](#configuration)
10. [Email Service](#email-service)
11. [Time Slot Generation](#time-slot-generation)
12. [Data Initialisation](#data-initialisation)
13. [Testing](#testing)
14. [Database](#database)
15. [Docker](#docker)
16. [Environment Variables](#environment-variables)

---

## Technology Stack

| Component | Technology | Version |
|---|---|---|
| Framework | Spring Boot | 3.2.2 |
| Language | Java | 17 |
| Security | Spring Security + JJWT | 0.11.5 |
| Persistence | Spring Data JPA / Hibernate | managed |
| Database | PostgreSQL | 15 |
| Email | Spring Mail (JavaMailSender) | managed |
| Validation | Jakarta Validation + Apache Commons Validator | 3.0.2 / 1.9.0 |
| Boilerplate | Lombok | 1.18.26 |
| Testing | JUnit 5 + Mockito | 5.10.1 / 5.2.0 |
| Build | Maven (mvnw wrapper) | 3.9 |

---

## Project Structure

```
ABS-backend/
├── pom.xml
├── mvnw / mvnw.cmd
├── Dockerfile
│
└── src/
    ├── main/
    │   ├── java/abs/co/za/
    │   │   ├── AbsBackendApplication.java     # Entry point
    │   │   │
    │   │   ├── config/
    │   │   │   ├── CorsConfig.java            # CORS allowlist
    │   │   │   ├── DataInitializerConfig.java # Seed data on first run
    │   │   │   └── TimeSlotScheduler.java     # Nightly slot generation
    │   │   │
    │   │   ├── controller/
    │   │   │   ├── AppointmentController.java
    │   │   │   ├── BranchController.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── ServiceController.java
    │   │   │   ├── TimeSlotController.java
    │   │   │   └── UserController.java
    │   │   │
    │   │   ├── domain/                        # JPA entities
    │   │   │   ├── Appointment.java
    │   │   │   ├── Branch.java
    │   │   │   ├── Service.java
    │   │   │   ├── TimeSlot.java
    │   │   │   ├── User.java
    │   │   │   └── WorkingHour.java
    │   │   │
    │   │   ├── dto/                           # Request / response shapes
    │   │   │   ├── appointmentDto/
    │   │   │   ├── branchDto/
    │   │   │   ├── serviceDto/
    │   │   │   ├── timeSlotDto/
    │   │   │   └── userDto/
    │   │   │
    │   │   ├── factory/                       # DTO → Entity mapping
    │   │   │   ├── AppointmentFactory.java
    │   │   │   ├── BranchFactory.java
    │   │   │   ├── ServiceFactory.java
    │   │   │   ├── TimeSlotFactory.java
    │   │   │   └── UserFactory.java
    │   │   │
    │   │   ├── repository/                    # Spring Data interfaces
    │   │   │   ├── IAppointmentRepository.java
    │   │   │   ├── IBranchRepository.java
    │   │   │   ├── IServiceRepository.java
    │   │   │   ├── ITimeSlotRepository.java
    │   │   │   └── IUserRepository.java
    │   │   │
    │   │   ├── security/
    │   │   │   ├── CustomUserDetailsService.java
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   ├── JwtUtil.java
    │   │   │   └── SecurityConfig.java
    │   │   │
    │   │   ├── service/
    │   │   │   ├── IAppointmentService.java
    │   │   │   ├── IBranchService.java
    │   │   │   ├── IServiceService.java
    │   │   │   ├── ITimeSlotService.java
    │   │   │   ├── IUserService.java
    │   │   │   ├── AppointmentService.java
    │   │   │   ├── BranchService.java
    │   │   │   ├── EmailService.java
    │   │   │   ├── ServiceService.java
    │   │   │   ├── TimeSlotService.java
    │   │   │   └── UserService.java
    │   │   │
    │   │   └── util/
    │   │       ├── Helper.java               # Input validation helpers
    │   │       ├── OtpStore.java             # In-memory OTP map with TTL
    │   │       ├── TimeSlotGenerator.java    # Slot generation from working hours
    │   │       └── WorkingHourUtil.java      # Working-hours domain logic
    │   │
    │   └── resources/
    │       └── application.yaml
    │
    └── test/
        └── java/abs/co/za/
            ├── controller/   (5 controller tests)
            ├── factory/      (5 factory tests)
            ├── security/     JwtUtilTest
            ├── service/      (5 service tests)
            └── util/         HelperTest, OtpStoreTest, TimeSlotGeneratorTest, WorkingHourUtilTest
```

---

## Architecture

The backend follows a standard layered architecture:

```
HTTP Request
    │
    ▼
┌─────────────────────────────────┐
│  JwtAuthenticationFilter        │  Validates Bearer token on every request
│  (Spring Security filter chain) │  Populates SecurityContext
└─────────────────┬───────────────┘
                  │
┌─────────────────▼───────────────┐
│  Controller Layer               │  @RestController — receives DTOs, delegates
│  (6 controllers)                │  Returns ResponseEntity with DTO responses
└─────────────────┬───────────────┘
                  │
┌─────────────────▼───────────────┐
│  Service Layer                  │  Business logic, validation, transactions
│  (5 interfaces + 6 impls)       │  Throws IllegalArgumentException / IllegalStateException
└──────┬──────────────────┬───────┘
       │                  │
┌──────▼──────┐    ┌──────▼──────┐
│ Repository  │    │  Utilities  │  OtpStore, Helper, TimeSlotGenerator
│ (JPA repos) │    │  EmailService
└──────┬──────┘    └─────────────┘
       │
┌──────▼──────┐
│  PostgreSQL │  Schema managed by Hibernate DDL (ddl-auto: update)
└─────────────┘
```

**Factory pattern** — Each entity has a corresponding `XFactory` class responsible for mapping a request DTO to a domain object. Controllers never construct entities directly.

**DTO separation** — Request DTOs carry inbound data; response DTOs shape outbound JSON. Entities are never serialised directly.

---

## Domain Model

### Entity Relationship Diagram

```
User ──────────────────────────────────────────────────────┐
  uuid (PK)                                                 │
  firstName, lastName, email, phoneNumber                   │ 1:N
  nationalID, role, password, dateOfBirth                   │
  createdAt                                                 │
                                                            ▼
Branch ──────────── WorkingHour (embedded collection) Appointment
  branchID (PK)       dayOfWeek (String)          ID (PK)
  branchName          open  (LocalTime)           reason
  address             close (LocalTime)           createdAt
  phoneNumber                                     ──────────────────
  email                                           ManyToOne → User
  │ 1:N                                           ManyToOne → Branch
  │                                               ManyToOne → Service
  ▼                                               OneToOne  → TimeSlot
TimeSlot
  id (PK)
  startTime (LocalDateTime)
  endTime   (LocalDateTime)
  isAvailable (boolean)
  ManyToOne → Branch

Service
  ID (PK)
  name
  description
  requirements (List<String>)
```

### Entity Details

#### `User`
Table: `users`. UUID primary key generated with `@GeneratedValue`. Stores BCrypt-hashed passwords. Has a `@OneToMany(cascade = ALL)` to `Appointment`. `role` is a plain string (`USER` / `ADMIN`).

#### `Branch`
UUID PK (`branchID`). Holds an `@ElementCollection` of `WorkingHour` embedded objects stored in the `branch_working_hours` join table. Has `@OneToMany(cascade = ALL)` to both `TimeSlot` and `Appointment`.

#### `TimeSlot`
UUID PK. Stores `startTime` and `endTime` as `LocalDateTime`. `isAvailable` starts as `true`; set to `false` when an appointment claims it. Has a back-reference `@OneToOne(mappedBy = "timeSlot")` to `Appointment`.

#### `WorkingHour`
`@Embeddable`. Fields: `dayOfWeek` (e.g. `"MONDAY"`), `open` and `close` (`LocalTime`). Used exclusively as a collection within `Branch`.

#### `Service`
UUID PK. `description` is a plain text field. `requirements` is a `List<String>` stored via `@ElementCollection`.

#### `Appointment`
UUID PK. Has `ManyToOne` relationships to `User`, `Branch`, and `Service`; and a `@OneToOne` to `TimeSlot`. `createdAt` set at construction. `reason` is a free-text notes field.

---

## REST API Reference

All endpoints are prefixed with the context root (`/`). JWT is required on all endpoints except those in the public allowlist defined in `SecurityConfig`.

### User — `/user`

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/user/create` | Public | Register a new user |
| `POST` | `/user/login` | Public | Authenticate; returns `{ token, user }` |
| `PUT` | `/user/update` | Bearer | Update profile (requires current password in payload) |
| `GET` | `/user/find-by/{id}` | Bearer | Fetch user by UUID |
| `POST` | `/user/request-otp` | Public | Send 6-digit OTP to email for password reset |
| `POST` | `/user/reset-password` | Public | Validate OTP and set new password |

**Login response shape:**
```json
{
  "token": "eyJhbGci...",
  "user": {
    "uuid": "...",
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane@example.com",
    "phoneNumber": "0821234567",
    "nationalID": "9001015009087",
    "role": "USER",
    "dateOfBirth": "1990-01-01"
  }
}
```

### Appointment — `/appointment`

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/appointment/save` | Bearer | Book an appointment |
| `PUT` | `/appointment/update/{id}` | Bearer | Edit an existing appointment |
| `GET` | `/appointment/find-by/{id}` | Bearer | Fetch one appointment |
| `GET` | `/appointment/find-all` | Bearer | Fetch all appointments |
| `GET` | `/appointment/user/{userId}` | Bearer | Fetch all appointments for a user |
| `DELETE` | `/appointment/delete-by/{id}` | Bearer | Cancel appointment; frees the timeslot; sends cancellation email |

### Branch — `/branch`

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/branch/find-all` | Public | List all branches |
| `GET` | `/branch/find-by/{id}` | Public | Fetch one branch |
| `POST` | `/branch/save` | Bearer | Create a branch |
| `PUT` | `/branch/update/{id}` | Bearer | Update a branch |
| `DELETE` | `/branch/delete/{id}` | Bearer | Delete a branch |

### Service — `/service`

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/service/find-all` | Public | List all services |
| `GET` | `/service/find-by/{id}` | Public | Fetch one service |
| `POST` | `/service/save` | Bearer | Create a service |

### TimeSlot — `/timeslot`

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/timeslot/find-all` | Public | List all timeslots |
| `GET` | `/timeslot/find-by/{id}` | Public | Fetch one timeslot |
| `GET` | `/timeslot/branch/{branchId}` | Public | All slots for a branch |
| `GET` | `/timeslot/branch/{branchId}/available` | Public | Available slots within `?daysAhead=N` (default 20) |
| `POST` | `/timeslot/save` | Bearer | Create a timeslot |
| `PUT` | `/timeslot/update/{id}` | Bearer | Update a timeslot |
| `DELETE` | `/timeslot/delete/{id}` | Bearer | Delete a timeslot |

### Error Responses

Errors are handled globally by `GlobalExceptionHandler`:

| Exception | HTTP Status |
|---|---|
| `IllegalArgumentException` | 400 Bad Request |
| `IllegalStateException` | 409 Conflict |
| `UnsupportedOperationException` | 403 Forbidden |
| `MethodArgumentNotValidException` | 400 (field-level detail map) |
| Any other `Exception` | 500 Internal Server Error |

---

## Security

### JWT Authentication

- **Library**: JJWT 0.11.5 (`io.jsonwebtoken`)
- **Algorithm**: HMAC-SHA256 (`HS256`)
- **Secret**: injected via `@Value("${jwt.secret}")`, minimum 32 characters
- **Expiry**: configurable via `${jwt.expiration-ms}` (default 10 hours / 36 000 000 ms)
- **Claims**: `subject` = user email

### Filter Chain (`JwtAuthenticationFilter`)

On every request, the filter:
1. Extracts the `Authorization: Bearer <token>` header
2. Parses and validates the token using `JwtUtil`
3. Loads the `UserDetails` via `CustomUserDetailsService` (queries `IUserRepository` by email)
4. Sets the `UsernamePasswordAuthenticationToken` in the `SecurityContext`

### Public Endpoints (no JWT required)

```
POST  /user/create
POST  /user/login
POST  /user/request-otp
POST  /user/reset-password
GET   /branch/**
GET   /service/**
GET   /timeslot/**
```

Everything else requires a valid Bearer token.

### Password Security

- Passwords are stored as BCrypt hashes via Spring Security's `PasswordEncoder`
- `UserService.migratePlainPasswordIfNeeded(email, raw)` — called before every login attempt; if the stored password is not already a BCrypt hash (legacy plain-text data), it re-encodes and saves it transparently

### CORS

`CorsConfig` allows origins configured via `${CORS_ALLOWED_ORIGIN:http://localhost:3001}`. Permitted methods: GET, POST, PUT, DELETE, OPTIONS. All headers allowed.

---

## Service Layer

### `UserService`

Validation rules enforced before save/update:
- Email format (Apache Commons `EmailValidator`)
- Phone format (regex `^[0-9]{10}$`)
- SA ID format (regex `^(\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01]))\d{4}[01]\d{2}$`)
- Age ≥ 18 (derived from dateOfBirth)
- Password: min 6 chars, at least one uppercase, one lowercase, one digit, one special character
- Email uniqueness checked against repository before save

OTP operations delegated to `OtpStore`. Password reset validates OTP then BCrypt-encodes the new password.

### `AppointmentService`

- On save: validates `userId`, `branchId`, `serviceId`, `timeSlotId`; fetches `TimeSlot` by ID; checks `isAvailable`; checks slot is not in the past; marks slot unavailable; persists appointment; sends confirmation email
- On update: if the timeslot changes, frees the old slot and claims the new one; if branch/service change, those relations are updated
- On delete: restores `isAvailable = true` on the freed timeslot; sends cancellation email

### `BranchService`

`ensureTimeSlotsForDate(branchId, date)` — called by the scheduler and on-demand. Generates 15-minute slots from the branch's `WorkingHour` for the given date if none already exist for that day (checked via `existsByBranch_BranchIDAndStartTimeBetween`).

### `TimeSlotService`

`getAvailableTimeSlotsForBranch(branchId, daysAhead)` — triggers `ensureTimeSlotsForDate` for each day in the window, then queries available slots within that range.

### `EmailService`

Sends HTML-formatted emails using `JavaMailSender`. Two templates:
- **Booking confirmation** — branch name, address, service, time, notes
- **Booking cancellation** — appointment reference, branch, original time

---

## Utility Classes

### `Helper.java`

Static utility methods for all input validation. Used by `UserService`.

| Method | Rule |
|---|---|
| `isValidEmail(String)` | Apache Commons `EmailValidator` |
| `isValidPhoneNumber(String)` | `^[0-9]{10}$` |
| `isValidIdNumber(String)` | 13-digit SA ID regex + Luhn-style structure |
| `isValidPassword(String)` | Length ≥ 6, upper, lower, digit, special char |
| `isAtLeast18(LocalDate)` | Period calculation from DOB to today |

### `OtpStore.java`

An in-memory, thread-safe store (`ConcurrentHashMap`) for OTP verification:

- `generate(email)` — creates a 6-digit random OTP with a TTL (default 10 minutes); stores it case-folded (lowercase email)
- `verify(email, otp)` — checks the stored OTP; **does not remove** the entry on mismatch (wrong OTP does not consume the code); removes and returns `true` on match; returns `false` if absent, expired, or wrong
- OTP entries expire via TTL comparison at verify-time (no background thread needed)

### `TimeSlotGenerator.java`

Generates a list of `TimeSlot` entities for a given `Branch` and `LocalDate`:

- Reads the branch's `WorkingHour` for the matching `dayOfWeek`
- Generates contiguous 15-minute slots from `open` to `close`
- Partial slots at the end (window < 15 minutes) are excluded
- All generated slots start with `isAvailable = true`

### `WorkingHourUtil.java`

Helper that extracts a `WorkingHour` from a `Branch` for a given `DayOfWeek`. Returns an `Optional` — callers handle the absent case gracefully.

---

## Configuration

### `DataInitializerConfig.java`

Runs once on application startup (`@PostConstruct`) if the `Branch` table is empty. Seeds:

- Several Capitec branch records with realistic addresses, contact info, and working hours
- A set of standard banking services (Account opening, Card replacement, etc.)
- Calls `ensureTimeSlotsForDate` for each branch for the next 7 days

This means the app is fully functional with demo data immediately after `docker-compose up`.

### `TimeSlotScheduler.java`

A `@Scheduled` task (Spring `@EnableScheduling`) that runs nightly at midnight. For every branch, it calls `ensureTimeSlotsForDate` for the next 7 days, ensuring the booking horizon always stays populated without requiring a manual trigger.

---

## Testing

The test suite covers all layers using **JUnit 5** and **Mockito** (no Spring context — pure unit tests using `MockitoAnnotations.openMocks`).

### Test Coverage by Layer

| Layer | Test Files | Key Scenarios |
|---|---|---|
| Service | `UserServiceTest`, `AppointmentServiceTest`, `BranchServiceTest`, `ServiceServiceTest`, `TimeSlotServiceTest` | Valid/invalid inputs, entity not found, duplicate email, slot unavailable, update/delete side-effects |
| Controller | `UserControllerTest`, `AppointmentControllerTest`, `BranchControllerTest`, `ServiceControllerTest`, `TimeSlotControllerTest` | HTTP status codes, request/response mapping |
| Factory | `UserFactoryTest`, `AppointmentFactoryTest`, `BranchFactoryTest`, `ServiceFactoryTest`, `TimeSlotFactoryTest` | DTO → entity field mapping |
| Security | `JwtUtilTest` | Token generation, claims extraction, expiry (throws `ExpiredJwtException`) |
| Utilities | `HelperTest`, `OtpStoreTest`, `TimeSlotGeneratorTest`, `WorkingHourUtilTest` | All validation rules, OTP TTL/mismatch, slot generation edge cases |

### Notable Test Patterns

- **`JwtUtilTest`** — uses reflection to inject `@Value` fields (`jwtSecret`, `expirationMs`) and calls `afterPropertiesSet()` without a Spring context
- **Expired token** — asserts `assertThrows(ExpiredJwtException.class, ...)` because JJWT 0.11 throws on parsing, not returns false
- **`OtpStoreTest`** — verifies that a wrong OTP does not remove the entry (the correct OTP can still be used after a failed attempt)
- **`AppointmentServiceTest`** — mocks `timeSlotRepository.findById` (not `findByIdAndIsAvailableTrue`) to match the actual service call path

---

## Database

- **Engine**: PostgreSQL 15
- **Schema management**: Hibernate `ddl-auto: update` — tables are created/altered automatically on startup; no migration tool (Flyway/Liquibase) is configured
- **Connection**: configured via `${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}` (defaults to `localhost:5432/ABS_DB`)

### Key Tables

| Table | Source Entity | Notes |
|---|---|---|
| `users` | `User` | Manual UUID PK |
| `branch` | `Branch` | UUID PK |
| `branch_working_hours` | `WorkingHour` (embedded) | FK to `branch` |
| `time_slot` | `TimeSlot` | FK to `branch` |
| `appointment` | `Appointment` | FKs to user, branch, service, time_slot |
| `service` | `Service` | — |

---

## Docker

The `Dockerfile` uses a two-stage build:

```dockerfile
# Stage 1 — Build
FROM maven:3.9-eclipse-temurin-17 AS builder
COPY pom.xml .
RUN mvn dependency:go-offline          # cache deps layer
COPY src ./src
RUN mvn package -DskipTests

# Stage 2 — Runtime
FROM eclipse-temurin:17-jre
COPY --from=builder target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

In **docker-compose.yaml**, the backend service is configured with environment variable overrides for all `${...}` placeholders in `application.yaml` (DB URL, credentials, JWT secret, mail config). It `depends_on: postgres`.

---

## Environment Variables

All sensitive values are externalised. The table below lists each variable, its `application.yaml` property path, and its dev default.

| Variable | Property | Default |
|---|---|---|
| `DB_URL` | `spring.datasource.url` | `jdbc:postgresql://localhost:5432/ABS_DB` |
| `DB_USERNAME` | `spring.datasource.username` | `postgres` |
| `DB_PASSWORD` | `spring.datasource.password` | `password` |
| `JWT_SECRET` | `jwt.secret` | `ChangeThisDevSecretToAStrongRandomValue` |
| `JWT_EXPIRATION_MS` | `jwt.expiration-ms` | `36000000` (10 hours) |
| `MAIL_HOST` | `spring.mail.host` | `smtp.gmail.com` |
| `MAIL_PORT` | `spring.mail.port` | `587` |
| `MAIL_USERNAME` | `spring.mail.username` | — |
| `MAIL_PASSWORD` | `spring.mail.password` | — |
| `CORS_ALLOWED_ORIGIN` | (CorsConfig) | `http://localhost:3001` |

> **Never commit real credentials.** The dev defaults are placeholders only; override them via environment variables or a `.env` file that is listed in `.gitignore`.

---

## Local Development

```bash
cd ABS-backend

# Run with Maven wrapper (requires a running PostgreSQL instance)
./mvnw spring-boot:run

# Run tests only (no app start)
./mvnw test

# Compile tests without running them
./mvnw test-compile -DskipTests

# Build production JAR
./mvnw package -DskipTests
```
