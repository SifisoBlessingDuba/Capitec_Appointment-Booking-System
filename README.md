# Capitec Appointment Booking System (ABS)

A full-stack web application that allows Capitec Bank clients to search for branches, view branch details and available time slots, and book, manage, or cancel appointments — all through a secure, authenticated portal.

---

## What It Does

ABS solves the problem of long branch queues by giving clients the ability to:

- **Find a branch** by name or suburb using a live search
- **View branch details** — address, contact info, operating hours, and next available slot
- **Book an appointment** at a specific branch for a specific service, date, and time
- **Manage appointments** — edit or cancel upcoming bookings; view a history of past ones
- **Reset a forgotten password** via a one-time OTP sent to their registered email
- **Manage their profile** — view and update personal details with password confirmation

Staff/admin can seed branch data and services through a data initialiser on first run. Time slots are auto-generated on demand by a scheduler and on booking.

---

## System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     Client Browser                       │
│              Vue 3 SPA  (port 3001 in dev)               │
│                                                          │
│  Landing → Login/Signup → Search Branches → Book Slot   │
│  Profile → View/Edit Appointments                        │
└────────────────────┬────────────────────────────────────┘
                     │  HTTPS / REST (JSON)
                     │  Authorization: Bearer <JWT>
┌────────────────────▼────────────────────────────────────┐
│              Spring Boot 3.2 REST API                    │
│                   (port 8080)                            │
│                                                          │
│  Controllers → Services → Repositories                   │
│  Spring Security + JJWT   |   JavaMail (OTP / confirm)  │
└────────────────────┬────────────────────────────────────┘
                     │  JDBC
┌────────────────────▼────────────────────────────────────┐
│               PostgreSQL 15 Database                     │
│                   (port 5432)                            │
│   users · branches · appointments · time_slots           │
│   services · branch_working_hours                        │
└─────────────────────────────────────────────────────────┘
```

---

## Key Features

| Feature | Details |
|---|---|
| Branch search & pagination | Live filter by name/suburb; 6 branches per page with chevron navigation |
| Branch detail modal | Address, hours, next available slot |
| Appointment booking | Service selection, date picker, available timeslot selector, notes |
| Appointment management | Edit (service/slot/notes) or cancel; active vs. archived tabs |
| JWT authentication | Tokens issued on login; auto-expiry logout with session timer |
| Route guards | Logged-in users cannot visit `/login`; unauthenticated users cannot visit protected pages |
| Password reset | Email OTP flow — request OTP → enter code + new password |
| Profile management | View/edit all personal fields with password confirmation |
| Email notifications | Booking confirmation and cancellation emails sent via SMTP |
| Auto time slot generation | Slots generated from branch working hours on demand and by nightly scheduler |

---

## Technology Stack

### Frontend
- **Vue 3** (Composition API, `<script setup>`)
- **TypeScript**
- **Vue Router 4** with navigation guards
- **TanStack Vue Query** for server-state caching
- **Axios** with JWT request interceptors
- **Font Awesome 6** (free-solid) for iconography
- **Vite** build tooling

### Backend
- **Spring Boot 3.2** (Java 17)
- **Spring Security** + **JJWT 0.11** (stateless JWT)
- **Spring Data JPA** / **Hibernate** on **PostgreSQL 15**
- **Spring Mail** (Gmail SMTP)
- **Lombok**, **Jakarta Validation**, **Apache Commons Validator**

### Infrastructure
- **Docker Compose** (three-container local stack)
- **Docker** multi-stage builds for both frontend and backend
- **Kubernetes** manifests in `k8s/base/` for cloud deployment
- **Nginx** serving the compiled Vue SPA in production

---

## Repository Structure

```
Capitec_Appointment-Booking-System/
├── docker-compose.yaml        # Local three-container stack
│
├── ABS_Frontend/              # Vue 3 + TypeScript SPA
│   ├── src/
│   │   ├── api/               # Raw Axios call modules
│   │   ├── components/        # Vue SFC pages/views
│   │   ├── composables/       # TanStack Query hooks
│   │   ├── services/          # Router, auth, Axios instance
│   │   └── main.ts
│   ├── Dockerfile
│   ├── nginx.conf
│   └── README.md              # Frontend deep-dive
│
└── ABS-backend/               # Spring Boot REST API
    ├── src/main/java/abs/co/za/
    │   ├── controller/        # REST endpoints
    │   ├── service/           # Business logic
    │   ├── domain/            # JPA entities
    │   ├── repository/        # Spring Data interfaces
    │   ├── security/          # JWT filter + config
    │   ├── config/            # CORS, data init, scheduler
    │   ├── dto/               # Request/response DTOs
    │   ├── factory/           # Entity-from-DTO factories
    │   └── util/              # Helper, OtpStore, generators
    ├── src/test/              # Unit tests (Mockito + JUnit 5)
    ├── Dockerfile
    └── README.md              # Backend deep-dive
```

---

## Getting Started

### Prerequisites

- Docker and Docker Compose installed
- A Gmail account (or SMTP relay) for email features

### 1. Clone the repository

```bash
git clone <repo-url>
cd Capitec_Appointment-Booking-System
```

### 2. Configure environment

Copy the example env block into a `.env` file at the repo root (or set variables directly):

```env
# Database
DB_URL=jdbc:postgresql://postgres:5432/ABS_DB
DB_USERNAME=postgres
DB_PASSWORD=your_db_password

# JWT
JWT_SECRET=YourStrongRandomSecretAtLeast32Characters
JWT_EXPIRATION_MS=36000000

# Mail (Gmail SMTP example)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your.email@gmail.com
MAIL_PASSWORD=your_app_password
```

### 3. Run with Docker Compose

```bash
docker-compose up --build
```

| Service | URL |
|---|---|
| Frontend | http://localhost:3001 |
| Backend API | http://localhost:8080 |
| PostgreSQL | localhost:5432 |

### 4. Run locally (development)

**Backend:**
```bash
cd ABS-backend
./mvnw spring-boot:run
```

**Frontend:**
```bash
cd ABS_Frontend
npm install
npm run dev        # http://localhost:3001
```

---

## Sub-project READMEs

- [Frontend README](./ABS_Frontend/README.md) — component architecture, routing, auth flow, design system, composables
- [Backend README](./ABS-backend/README.md) — domain model, REST API reference, security, services, database, testing

