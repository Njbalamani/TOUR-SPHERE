# TourSphere

**AI-Powered Intelligent Tourism & Destination Operations Platform**

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-61DAFB.svg)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6.svg)](https://www.typescriptlang.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791.svg)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

TourSphere is a full-stack tourism operations platform that combines destination
discovery, trip planning, bookings, reviews, analytics, and an AI-assisted
recommendation engine into a single, deployable system.

> This project is deployed inside the [`Tour-Sphere/`](Tour-Sphere) folder of the
> repository. All application code, services, and infrastructure live there.

---

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API & Documentation](#api--documentation)
- [Recommendation Engine](#recommendation-engine)
- [Testing](#testing)
- [Security](#security)
- [Demo Accounts](#demo-accounts)
- [Honest Notes](#honest-notes)
- [Contributing](#contributing)
- [License](#license)

---

## Overview

TourSphere serves multiple tourism stakeholders through a single platform:

- **Visitors** discover destinations, generate itineraries, estimate budgets,
  book guides and services, and receive personalised recommendations.
- **Guides & businesses** manage listings, availability, and booking requests.
- **Destination managers & tourism authorities** monitor capacity, crowding,
  sustainability, and visitor analytics.
- **Administrators** oversee users, verification, and audit trails.

The system is designed to be run locally or deployed via Docker Compose with a
single command.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | React 18, TypeScript, Vite, React Router |
| Backend | Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA |
| Database | PostgreSQL 16 + PostGIS (H2 for the dev profile) |
| Caching | Redis |
| AI / ML | Python 3, FastAPI, scikit-learn-style TF-IDF / cosine ranking |
| Migrations | Flyway |
| API Docs | OpenAPI / Swagger UI |
| Containerisation | Docker, Docker Compose, Nginx |
| CI / Quality | Maven, Pytest, TypeScript compiler |

---

## Features

- **Authentication & RBAC** — JWT auth with visitor, guide, business owner,
  destination manager, tourism authority, and admin roles.
- **Destination Discovery** — categories, attractions, facilities, images, and
  coordinate-backed records.
- **Geospatial Search** — Haversine-based "nearby" queries, PostGIS-ready.
- **AI Recommendations** — personalised destination ranking via the FastAPI
  service, with a transparent heuristic fallback.
- **Itinerary Management** — create, edit, share, and export day-wise itineraries.
- **Trip Planner** — baseline day-wise itinerary generator plus a travel budget
  estimator with a configurable cost breakdown.
- **Weather Intelligence** — live Open-Meteo integration with an explicit
  "unavailable" state (no fabricated data).
- **Bookings & Requests** — reservations, booking requests, and payment status
  workflows.
- **Reviews & Ratings** — target-scoped reviews with aggregation.
- **Analytics Dashboards** — real DB-backed metrics for visitor and
  sustainability insights.
- **Notifications** — in-app notifications and unread counts.
- **Audit Trail** — filterable audit logging for operational transparency.

---

## Architecture

```
                    +---------------------------+
                    |        Browser (SPA)      |
                    |  React + TypeScript + Vite|
                    +-------------+-------------+
                                  |
                          Nginx (reverse proxy)
                        /api  /ws  /actuator  -> backend
                                  |
          +-----------------------+-----------------------+
          |                                               |
  +-------v--------+                             +--------v--------+
  | Spring Boot API|  --- REST / WebSocket --->  |  FastAPI        |
  | JWT + JPA      |                             |  Recommendation |
  +---+--------+---+                             +--------+--------+
      |        |                                          |
  +---v--+  +--v----+                                    |
  |Postgres| Redis |  <-------------------------------  |
  |+PostGIS| cache |
  +--------+-------+
```

- The frontend is served as static assets by Nginx and proxies `/api`, `/ws`,
  and `/actuator` to the backend, avoiding CORS in production.
- The backend persists to PostgreSQL (Flyway-managed schema) and caches in Redis.
- The recommendation service is a standalone FastAPI Python service consumed by
  the backend with a graceful fallback.

---

## Project Structure

```
TOUR-SPHERE/
├── README.md                     # this file
├── LICENSE
├── .gitignore
└── Tour-Sphere/                  # application (deployed project)
    ├── README.md
    ├── LICENSE
    ├── .env.example
    ├── backend/                  # Spring Boot API
    │   ├── src/main/java/com/toursphere/
    │   ├── src/main/resources/
    │   └── Dockerfile
    ├── frontend/                 # React + Vite SPA
    │   ├── src/
    │   ├── Dockerfile
    │   └── nginx.conf
    ├── recommendation-service/   # FastAPI recommendation engine
    │   ├── app/
    │   └── Dockerfile
    ├── infrastructure/           # Docker Compose + DB init
    │   └── docker-compose.yml
    ├── docs/
    └── scripts/
```

---

## Getting Started

### Prerequisites

- Docker Desktop (recommended), or
- Java 21, Node.js 20+, Python 3.12+, PostgreSQL 16 + PostGIS, Redis (manual)

### Run with Docker (recommended)

```bash
docker compose -f Tour-Sphere/infrastructure/docker-compose.yml up --build
```

| Service | URL |
|---------|-----|
| Web app | http://localhost:5173 |
| API / Swagger UI | http://localhost:8081/swagger-ui/index.html |
| Recommendation health | http://localhost:8000/health |

### Run locally

```bash
# Backend (dev profile, H2)
cd Tour-Sphere/backend
..\..\.tools\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run

# Frontend
cd Tour-Sphere/frontend
npm install
npm run dev

# Recommendation service
cd Tour-Sphere/recommendation-service
pip install -r requirements.txt
uvicorn app.main:app --port 8000
```

---

## Configuration

Copy `Tour-Sphere/.env.example` to `.env` and adjust values. Key variables:

| Variable | Purpose |
|----------|---------|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | Signing secret (use a long random value) |
| `CORS_ORIGINS` | Allowed frontend origins |
| `RECOMMENDATION_SERVICE_URL`, `RECOMMENDATION_ENABLED` | AI service wiring |
| `SEED_DATA` | Seed demo data on startup |
| `VITE_API_BASE_URL` | Frontend API base (blank = same-origin via proxy) |
| `WEATHER_ENABLED` | Toggle live Open-Meteo calls |

Never commit real secrets.

---

## API & Documentation

- Interactive API docs: `/swagger-ui/index.html` (Swagger UI).
- Health check: `/actuator/health`.
- Feature areas include `/api/auth`, `/api/destinations`, `/api/businesses`,
  `/api/guides`, `/api/events`, `/api/activities`, `/api/reservations`,
  `/api/itineraries`, `/api/reviews`, `/api/notifications`, `/api/weather`,
  `/api/budget`, `/api/recommendations`, and analytics endpoints.

---

## Recommendation Engine

The standalone FastAPI service (`recommendation-service/`) ranks destinations
using a transparent TF-IDF / cosine-similarity baseline over destination
attributes and user interests. When the service is unreachable, the backend
falls back to a clearly-labelled heuristic (`fallback-heuristic-v1`) so the
feature degrades gracefully instead of failing silently.

---

## Testing

```bash
# Backend unit + integration tests
cd Tour-Sphere/backend
..\..\.tools\apache-maven-3.9.9\bin\mvn.cmd test

# Recommendation service
cd Tour-Sphere/recommendation-service
python -m pytest -q

# Frontend typecheck + production build
cd Tour-Sphere/frontend
npm run build
```

---

## Security

- Stateless JWT authentication with role-based access control.
- Request rate limiting and structured audit logging.
- Parameterised persistence via JPA; Flyway-validated schema.
- Secrets supplied via environment variables (never committed).
- CORS restricted to configured origins; same-origin proxying in production.

---

## Demo Accounts

| Role | Email | Password |
|------|-------|----------|
| Visitor | `visitor@toursphere.local` | `Visitor@12345` |
| Guide | `guide1@toursphere.local` | `Guide@12345` |
| Business | `business@toursphere.local` | `Business@12345` |
| Authority | `authority@toursphere.local` | `Authority@12345` |
| Admin | `admin@toursphere.local` | `Admin@12345` |

> Demo credentials are for seeded development data only. Disable seeding and
> change all credentials before any public deployment.

---

## Honest Notes

- Recommendation ranking is a transparent TF-IDF / cosine **baseline** (with a
  heuristic fallback) — not a claimed trained production ML model.
- Visitor and sustainability metrics shown in dashboards are seeded/simulated
  sample data.
- Payment handling is a tracked status workflow; no real payment provider is
  integrated unless explicitly configured.

---

## Contributing

1. Create a feature branch from `main`.
2. Keep changes focused and add/update tests.
3. Ensure backend tests, the recommendation test suite, and the frontend build
   all pass.
4. Open a pull request describing the change and its motivation.

---

## License

Released under the [MIT License](LICENSE).

---

## Repository

https://github.com/Njbalamani/TOUR-SPHERE.git
