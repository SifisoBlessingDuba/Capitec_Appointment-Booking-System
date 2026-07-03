# ABS Frontend

The client-facing Single Page Application for the Capitec Appointment Booking System. Built with Vue 3 (Composition API), TypeScript, and Vite. Communicates with the ABS Spring Boot REST API via Axios, uses TanStack Vue Query for server-state management, and Font Awesome 6 for iconography.

---

## Table of Contents

1. [Technology Stack](#technology-stack)
2. [Project Structure](#project-structure)
3. [Architecture Overview](#architecture-overview)
4. [Routing & Navigation Guards](#routing--navigation-guards)
5. [Authentication & Session Management](#authentication--session-management)
6. [Components](#components)
7. [Composables](#composables)
8. [API Layer](#api-layer)
9. [Design System](#design-system)
10. [Features](#features)
11. [Development Setup](#development-setup)
12. [Build & Production](#build--production)
13. [Environment Variables](#environment-variables)

---

## Technology Stack

| Layer | Technology | Version |
|---|---|---|
| UI Framework | Vue 3 (Composition API / `<script setup>`) | ^3.5 |
| Language | TypeScript | ~5.9 |
| Build Tool | Vite | ^7.2 |
| Routing | Vue Router 4 | ^4.6 |
| Server State | TanStack Vue Query | ^5.101 |
| HTTP Client | Axios | ^1.13 |
| Icons | Font Awesome 6 Free Solid | ^6.5 |
| Linting | ESLint + eslint-plugin-vue | ^9 / ^10 |
| Formatting | Prettier | ^3.7 |

---

## Project Structure

```
ABS_Frontend/
├── index.html
├── vite.config.ts
├── tsconfig.json
├── nginx.conf                  # Production Nginx config
├── Dockerfile                  # Multi-stage build
│
└── src/
    ├── main.ts                 # App bootstrap, FA library, Vue Query setup
    ├── App.vue                 # Root component (router-view only)
    ├── style.css               # Global CSS variables and resets
    │
    ├── api/                    # Raw Axios call functions
    │   ├── appointments.ts
    │   ├── branches.ts
    │   ├── services.ts
    │   ├── timeslots.ts
    │   └── users.ts
    │
    ├── components/             # Vue SFC pages/views
    │   ├── Landing.vue         # Branch search, pagination, booking entry
    │   ├── Login.vue           # Sign-in form
    │   ├── Signup.vue          # Multi-step registration (2 steps)
    │   ├── ForgotPassword.vue  # OTP-based password reset (2 steps)
    │   ├── Profile.vue         # View and edit user profile
    │   ├── ViewMyAppointments.vue  # Active / archived appointment tabs
    │   ├── BookAppointment.vue     # Modal: book or edit an appointment
    │   └── BranchView.vue          # Modal: branch details
    │
    ├── composables/            # TanStack Query + mutation hooks
    │   ├── useAuth.ts          # login, signup, updateUser, requestOtp, resetPassword
    │   ├── useAppointments.ts  # userAppointments, bookAppointment, updateAppointment, deleteAppointment
    │   ├── useBranches.ts      # branches list
    │   ├── useServices.ts      # services list
    │   └── useTimeslots.ts     # availableTimeslots for a branch
    │
    └── services/               # Cross-cutting singletons
        ├── api.ts              # Axios instance with JWT interceptors
        ├── auth.ts             # localStorage token/user store + JWT expiry
        └── router.ts           # Vue Router config with beforeEach guard
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      Vue Component Layer                      │
│  (Landing, Login, Signup, Profile, Appointments, Modals)     │
│                                                              │
│  Reads/writes reactive state via composables                 │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│               TanStack Vue Query (composables/)              │
│                                                              │
│  useQuery  → caches GET results; auto-refetch on stale      │
│  useMutation → POST/PUT/DELETE; invalidates queries after   │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│                   API Layer (api/)                           │
│                                                              │
│  Pure async functions — one file per domain entity          │
│  All use the shared Axios instance from services/api.ts     │
└────────────────────┬────────────────────────────────────────┘
                     │  Axios with Authorization: Bearer <JWT>
┌────────────────────▼────────────────────────────────────────┐
│              ABS Spring Boot REST API (:8080)                │
└─────────────────────────────────────────────────────────────┘
```

**Data flow for a booking:**
1. `Landing.vue` fetches branches via `useBranches` (cached query)
2. User clicks "Book" → `BookAppointment.vue` modal opens
3. Modal fetches available timeslots via `useAvailableTimeslots(branchId)` and services via `useServices()`
4. User submits → `useBookAppointment` mutation calls `POST /appointment/save`
5. On success, the `appointments` query cache is invalidated, triggering a re-fetch in `ViewMyAppointments`

---

## Routing & Navigation Guards

### Route Table

| Path | Component | Auth Required |
|---|---|---|
| `/` | — | — (redirects to `/home`) |
| `/home` | `Landing` | Yes |
| `/login` | `Login` | No (public) |
| `/signup` | `Signup` | No (public) |
| `/forgot` | `ForgotPassword` | No (public) |
| `/appointments` | `ViewMyAppointments` | Yes |
| `/profile` | `Profile` | Yes |
| `/:pathMatch(.*)` | — | — (redirects to `/home`) |

### Guard Behaviour (`router.ts` — `beforeEach`)

```
Authenticated + visiting public path  → replace('/home')   [no back-nav to login]
Unauthenticated + visiting private path → replace('/login') [no back-nav to app]
Otherwise → allow
```

Both redirects use `replace: true` to overwrite the history entry, preventing the browser back button from navigating into the wrong state.

The router also listens for the global `auth:logout` DOM event (dispatched by `auth.ts` when the JWT timer fires) and pushes to `/login`.

---

## Authentication & Session Management

### `services/auth.ts`

All auth state lives in `localStorage` under two keys: `token` (raw JWT string) and `user` (JSON-serialised user object).

| Function | Purpose |
|---|---|
| `setAuth(token, user)` | Persist both values and arm the auto-logout timer |
| `clearAuth()` | Remove both values, cancel the timer |
| `isAuthenticated()` | Decode JWT `exp` claim; return `true` only if present and not expired |
| `parseJwt(token)` | Base64url-decode the JWT payload; no signature verification |
| `scheduleAutoLogout(redirect?)` | `setTimeout` fires at exact JWT expiry: calls `clearAuth()` + dispatches `auth:logout` event |
| `clearAutoLogout()` | Cancels any pending timer (called on manual sign-out) |

### `services/api.ts` (Axios instance)

- **Request interceptor** — attaches `Authorization: Bearer <token>` on every outgoing request
- **Response interceptor** — on 401 or 403 responses for non-public routes, calls `clearAuth()` and dispatches `auth:logout`, allowing the router listener to navigate to `/login`

Public endpoints (`/timeslot`, `/service`, `/branch` GETs) are whitelisted and do not trigger forced logout on 401.

### Login flow

```
Login.vue → useLogin mutation → POST /user/login
  ← { token: "...", user: {...} }
  → auth.setAuth(token, user)
  → router.replace('/home')
```

### Sign-out flow

```
Profile.vue → auth.clearAuth()
           → window.location.replace('/login')  [overwrites /profile in history]
```

---

## Components

### `Landing.vue`
The main authenticated screen. Displays the branch list with live search filtering and pagination.

- **Search** — `v-model` bound `query` ref; computed `filteredBranches` filters by branch name, address, and email
- **Pagination** — 6 branches per page; `watch(query)` resets page to 0 on new search; `<` / `>` chevron buttons
- **Branch cards** — show name, address (location-dot icon), phone and email (phone/envelope icons), next available slot; "View" opens `BranchView` modal; "Book" opens `BookAppointment` modal
- **Post-booking confirmation** — a backdrop card with booking summary (branch, time, service, notes)
- **Header** — logo, profile initial + display name; clicking either navigates to `/profile`
- **Embedded modals** — `BranchView`, `BookAppointment`, and `ViewMyAppointments` are all lazy-mounted here

### `Login.vue`
Standard email + password form. On success calls `router.replace('/home')` (not `push`) so login cannot be reached via back button.

### `Signup.vue`
Two-step multi-page form:

- **Step 1** — First name, last name, email, phone
- **Step 2** — ID type (SA ID / Passport), ID number, date of birth (auto-populated from SA ID digits), password, confirm password

Client-side validation runs before each step advance. SA ID format validated against the 13-digit regex `YYMMDD + 4 digits + [01] + 2 digits`. Age must be ≥ 18. Password requires min 6 chars.

### `ForgotPassword.vue`
Two-step OTP password reset:

- **Step 1** — Enter email → `POST /user/request-otp` → advance
- **Step 2** — Enter 6-digit OTP + new password + confirm → `POST /user/reset-password`

Uses `router.replace('/login')` (not `window.location.href`) for consistent history management.

### `Profile.vue`
Displays logged-in user's account details in a two-column card layout. Edit mode shows inline inputs; saving requires the user to re-enter their current password. Detail keys are labelled with contextual icons (calendar-days, envelope, user, id-card, phone). Sign-out calls `auth.clearAuth()` + `window.location.replace('/login')`.

### `ViewMyAppointments.vue`
Tabbed view of the user's appointments:

- **Active tab** — appointments whose timeslot start is today or in the future
- **Archived tab** — past appointments

Each row shows: service name, branch (with building/location/phone/email icons), time slot (clock icon), notes, and action buttons (edit pen, cancel trash). Edit opens `BookAppointment` in `editMode`. Cancel calls `DELETE /appointment/delete-by/{id}` with a confirmation dialog.

### `BookAppointment.vue`
Modal used for both booking and editing appointments.

- Fetches available timeslots for the selected branch
- In **editMode**: pre-populates service, date, slot, and notes; injects the current timeslot (even if no longer available) as a synthetic option so it appears in the selector
- On success: emits `booked` event with a confirmation summary object consumed by `Landing.vue`

### `BranchView.vue`
Read-only branch detail modal showing address, email, phone (with icons), next available slot, and operating hours (rendered as a grid of day-time chips). "Book appointment" button emits a `book` event back to `Landing.vue`.

---

## Composables

Each composable wraps TanStack Vue Query's `useQuery` or `useMutation` and exposes loading/error state alongside the data.

| Composable | Exported hooks | Backend endpoint(s) |
|---|---|---|
| `useAuth.ts` | `useLogin`, `useSignup`, `useUpdateUser`, `useRequestOtp`, `useResetPassword` | `POST /user/login`, `POST /user/create`, `PUT /user/update`, `POST /user/request-otp`, `POST /user/reset-password` |
| `useAppointments.ts` | `useUserAppointments`, `useBookAppointment`, `useUpdateAppointment`, `useDeleteAppointment` | `GET /appointment/user/{userId}`, `POST /appointment/save`, `PUT /appointment/update/{id}`, `DELETE /appointment/delete-by/{id}` |
| `useBranches.ts` | `useBranches` | `GET /branch/find-all` |
| `useServices.ts` | `useServices` | `GET /service/find-all` |
| `useTimeslots.ts` | `useAvailableTimeslots(branchId)` | `GET /timeslot/branch/{branchId}/available?daysAhead=20` |

Mutations that modify appointments invalidate the `['appointments', userId]` query key to trigger an automatic re-fetch of the appointments list.

---

## API Layer

Each file in `src/api/` exports pure async functions used exclusively by the composables. They import the shared Axios instance from `services/api.ts`.

### `appointments.ts`
- `createAppointment(payload)` — `POST /appointment/save`
- `updateAppointment(id, payload)` — `PUT /appointment/update/{id}`
- `deleteAppointment(id)` — `DELETE /appointment/delete-by/{id}`
- `getAppointmentsByUser(userId)` — `GET /appointment/user/{userId}`

### `branches.ts`
- `getBranches()` — `GET /branch/find-all`

### `services.ts`
- `getServices()` — `GET /service/find-all`

### `timeslots.ts`
- `getAvailableTimeslots(branchId)` — `GET /timeslot/branch/{branchId}/available?daysAhead=20`

### `users.ts`
- `loginUser(credentials)` — `POST /user/login`
- `createUser(dto)` — `POST /user/create`
- `updateUser(dto)` — `PUT /user/update`
- `requestOtp(email)` — `POST /user/request-otp`
- `resetPassword(dto)` — `POST /user/reset-password`

---

## Design System

### CSS Custom Properties (`:root` in `style.css`)

| Variable | Value | Usage |
|---|---|---|
| `--capitec-blue` | `#0066cc` | Primary brand colour, buttons, links, icons |
| `--capitec-blue-soft` | `#e8f1fb` | Hover backgrounds, soft accents |
| `--text` | `#0f172a` | Primary text |
| `--muted` | `#64748b` | Secondary text, labels |
| `--border` | `#e5e9f2` | Card borders, input borders |
| `--bg` | `#f6f8fc` | Page background |
| `--card` | `#ffffff` | Card backgrounds |
| `--shadow` | `0 8px 24px rgba(15,23,42,0.06)` | Card elevation |

### Button Classes

| Class | Appearance | Usage |
|---|---|---|
| `.btn.primary` | Capitec blue fill, white text | Primary actions (Book, Sign in, Save) |
| `.btn.secondary` | White fill, border | Cancel, Back, secondary actions |
| `.btn.danger` | Red fill, white text | Sign out, destructive actions |

### Icon Usage (Font Awesome 6 Free Solid)

Icons are registered globally in `main.ts` and used as `<font-awesome-icon icon="..." />`.

| Icon | `icon` prop | Where used |
|---|---|---|
| Magnifying glass | `magnifying-glass` | Search button |
| Location dot | `location-dot` | Branch address |
| Phone | `phone` | Branch phone |
| Envelope | `envelope` | Branch/user email |
| Calendar days | `calendar-days` | Appointments button, date fields, profile DOB |
| Calendar plus | `calendar-plus` | Book appointment button |
| Clock | `clock` | Timeslot, archived tab |
| Building | `building` | Branch name in appointment row |
| User | `user` | Profile name, First/Last name labels |
| User plus | `user-plus` | Create account button |
| Right to bracket | `right-to-bracket` | Sign in button |
| Right from bracket | `right-from-bracket` | Sign out button |
| Arrow left | `arrow-left` | Back buttons |
| Lock | `lock` | Password fields |
| Key | `key` | OTP field |
| ID card | `id-card` | National ID fields |
| Paper plane | `paper-plane` | Send OTP button |
| Xmark | `xmark` | Modal close buttons |
| Circle check | `circle-check` | Success messages |
| Circle exclamation | `circle-exclamation` | Error messages |
| Chevron left/right | `chevron-left` / `chevron-right` | Pagination |
| Pen | `pen` | Edit appointment |
| Trash | `trash` | Delete appointment |

### Responsiveness

All layouts use CSS Grid with `@media (max-width: 900px)` breakpoints that collapse multi-column grids to single columns. The profile avatar and name collapse to a compact row on mobile. Branch cards and appointment rows reflow to stacked layouts below 880px.

---

## Features

### Branch Search & Pagination
- Live filtering on branch name, address, and email
- 6 branches per page; search automatically resets to page 1
- Chevron icon buttons; page counter shows `current / total`

### Route Guards
- Authenticated users cannot navigate back to `/login` or `/signup` using the browser back button
- Unauthenticated users are redirected to `/login` with history replacement (no accumulation of dead entries)
- Auto-logout on JWT expiry dispatches a global event that the router listener catches

### Multi-step Signup
- SA ID format validated client-side; DOB auto-populated from ID digits
- Age gate (18+) enforced before submission

### OTP Password Reset
- Two-step flow entirely within `ForgotPassword.vue`
- All navigation uses `router.replace` (no `window.location.href`) to stay within the SPA

### Appointment Management
- Active vs. archived separation based on timeslot start date vs. today
- Edit mode pre-populates all fields; current (possibly unavailable) slot injected as synthetic option
- Cancel prompts with `window.confirm`, then calls delete endpoint and invalidates cache

---

## Development Setup

```bash
cd ABS_Frontend
npm install
npm run dev          # Vite dev server at http://localhost:3001
```

The Vite config (`vite.config.ts`) proxies `/api` requests to `http://localhost:8080` so the frontend can call the backend without CORS issues in development.

Useful scripts:

```bash
npm run lint         # ESLint check
npm run lint:fix     # ESLint auto-fix
npm run build        # Type-check + Vite production build → dist/
npm run preview      # Serve the dist/ build locally
```

---

## Build & Production

The `Dockerfile` uses a two-stage build:

1. **Builder** (`node:20-bullseye-slim`) — `npm install` + `npx vite build` → outputs to `dist/`
2. **Runtime** (`nginx:stable-alpine`) — copies `dist/` into the Nginx web root; uses `nginx.conf` which serves `index.html` for all routes (SPA fallback)

The final image exposes port 80.

---

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8080` | Base URL for all API calls |

Set at build time via Docker Compose's `build.args` or a `.env` file in the project root.
