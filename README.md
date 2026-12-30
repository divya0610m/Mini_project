# An Intelligent Web-Based Food Redistribution Framework

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-brightgreen)
![React](https://img.shields.io/badge/React-18.2-blue)
![Tests](https://img.shields.io/badge/tests-21%20passing-success)

A role-based web platform that connects **donors, NGOs, volunteers and administrators** to rescue surplus food before it spoils. Unlike a static donation notice board, the system estimates **spoilage risk**, keeps **re-ranking donations by priority** as expiry approaches, **matches suitable recipients** and tracks every donation through a clear **status lifecycle**.

---

## Table of Contents
1. [Problem Statement](#problem-statement)
2. [Key Features](#key-features)
3. [System Architecture](#system-architecture)
4. [Algorithms](#algorithms)
5. [Donation Status Lifecycle](#donation-status-lifecycle)
6. [Technology Stack](#technology-stack)
7. [Project Structure](#project-structure)
8. [Getting Started](#getting-started)
9. [API Overview](#api-overview)
10. [Testing](#testing)
11. [Screenshots](#screenshots)
12. [SDG Alignment](#sdg-alignment)
13. [Limitations and Future Work](#limitations-and-future-work)
14. [Team](#team)
15. [References](#references)

---

## Problem Statement
Surplus food from restaurants, hotels, events and households is often wasted while NGOs and people in need struggle to access meals. Most donation platforms only list food. They do not check how urgent a pickup is, how quickly the food is spoiling, whether the NGO has space to store it, how far it must travel, or whether a volunteer can reach it in time.

This project builds one platform that evaluates all of these factors together and keeps a record of each donation from posting to delivery.

## Key Features
| Module | Description |
|---|---|
| **Authentication and roles** | Stateless JWT login with BCrypt password hashing and four roles: `ROLE_DONOR`, `ROLE_RECEIVER`, `ROLE_VOLUNTEER`, `ROLE_ADMIN`. |
| **Donation management** | Donors post food type, quantity, preparation time, safe-until time, packaging, storage condition and pickup location. |
| **Spoilage-risk assessment** | Combines remaining shelf life, food perishability and storage condition into a risk index. |
| **Dynamic prioritisation** | A weighted priority score is recalculated as expiry, demand, distance and availability change. |
| **Recipient matching** | Hard filters (capacity, food type, delivery time) remove ineligible NGOs, then the rest are ranked by a match score. |
| **Volunteer coordination** | Volunteers see feasible pickups and manage active deliveries. |
| **Status lifecycle** | A finite state machine controls every status change. Only one party can hold a donation at a time. |
| **Automatic expiry** | A scheduled job runs every 60 seconds to expire past-due donations and cancel orphaned pending requests. |
| **Maps** | Leaflet with OpenStreetMap tiles, markers, radius filters and routes, with no paid API key. |
| **Impact dashboard** | Meals saved, food diverted, registered users and pending NGO verifications. |

## System Architecture

```mermaid
flowchart LR
    subgraph Client["Presentation layer (React + Vite)"]
        D[Donor portal]
        N[NGO portal]
        V[Volunteer page]
        A[Admin dashboard]
    end
    subgraph Server["Application layer (Spring Boot)"]
        API[REST controllers]
        SEC[Spring Security + JWT]
        subgraph Intel["Intelligence layer"]
            R[Spoilage risk]
            P[Priority engine]
            M[Matching engine]
            F[Status state machine]
            S[Expiry scheduler]
        end
    end
    DB[(H2 dev / PostgreSQL prod)]
    Client -->|Axios + JWT| API
    API --> SEC
    API --> Intel
    Intel --> DB
```

## Algorithms

### 1. Spoilage-risk index
Normalised remaining shelf life:

```
τ(t) = (T_exp − t_curr) / (T_exp − T_prep),   τ(t) ∈ [0, 1]
```

Spoilage-risk index (α + β + γ = 1):

```
S(t) = α·(1 − τ(t)) + β·π + γ·σ
```

| Perishability π | Value | Storage factor σ | Value |
|---|---|---|---|
| Cooked | 1.0 | Ambient | 1.0 |
| Dairy | 0.8 | Heated | 0.6 |
| Bakery | 0.5 | Chilled | 0.3 |
| Dry / packaged | 0.1 | | |

### 2. Dynamic priority score
```
P(t) = 0.30·U + 0.25·S + 0.15·D + 0.15·(1 − d) + 0.15·A
```
`U = 1 − τ` (urgency), `S` spoilage risk, `D` recipient demand, `d` normalised Haversine distance, `A` availability of volunteers and recipients.

**Illustrative example (hypothetical values, not measured results):**

| Item | U | S | D | 1 − d | A | Score P |
|---|---|---|---|---|---|---|
| A: cooked meals, little shelf life left | 0.90 | 0.90 | 0.80 | 0.70 | 0.60 | **0.810** |
| B: bakery assortment | 0.50 | 0.40 | 0.60 | 0.90 | 0.80 | 0.595 |
| C: sealed dry grain | 0.10 | 0.10 | 0.70 | 0.50 | 0.90 | 0.370 |

### 3. Recipient matching
```
M(i, r) = λ1·F + λ2·Q + λ3·(1 − d) + λ4·N
```
`F` food suitability, `Q` capacity fit, `d` normalised distance, `N` recipient demand.

```text
for each active donation i, in descending P(i):
    R ← recipients where food type is accepted,
        capacity(r) ≥ qty(i) and arrival_time(i, r) < expiry(i)
    rank R by match score M(i, r)
    r ← best recipient in R
    v ← available volunteer with a feasible route (i, r)
    recommend v to the coordinator / NGO
    if confirmed: status(i) ← Requested
    else: status(i) stays Available; recalculate P(i) at next tick
```

## Donation Status Lifecycle

| From | To | Trigger |
|---|---|---|
| Available | Requested | NGO requests the donation |
| Requested | Accepted | Donor accepts the NGO request |
| Accepted | Picked Up | Volunteer collects the food |
| Picked Up | Delivered | Delivery handover completed |
| Accepted | Available | Volunteer or NGO cancels |
| Available | Cancelled | Donor cancels the post |
| Available | Expired | Safe-until time passes |

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 (LTS), JavaScript (ES6+/JSX), HTML5, CSS3, SQL |
| Backend | Spring Boot 3.2.4, Spring Web MVC, Spring Security 6, JJWT 0.11.5, Spring Data JPA / Hibernate, Jakarta Bean Validation, Spring Scheduler, SpringDoc OpenAPI 2.2.0 |
| Frontend | React 18.2.0, Vite 5.4.21, React Router, Axios, Leaflet 1.9.4, React-Leaflet 4.2.1, Lucide React |
| Database | H2 in-memory (`dev` and `test` profiles), PostgreSQL (`prod` profile) |
| Testing | JUnit 5, Mockito |
| Build tools | Apache Maven 3.9, Node.js v24, npm v11 |
| Editor | Visual Studio Code |

## Project Structure
> Adjust the folder names below to match your repository.

```text
food-redistribution/
├── app/
│   ├── backend/                    # Spring Boot application
│   │   ├── pom.xml
│   │   └── src/
│   │       ├── main/java/com/foodshare/
│   │       │   ├── config/         # DataInitializer (demo data seeding)
│   │       │   ├── security/       # JwtAuthenticationFilter, security config
│   │       │   ├── service/        # priority, matching, spoilage, expiry scheduler
│   │       │   └── FoodRedistributionApplication.java
│   │       ├── main/resources/     # application properties (dev / test / prod)
│   │       └── test/java/com/foodshare/   # 21 automated tests
│   ├── frontend/                   # React + Vite single-page app
│   ├── start-all.ps1               # start backend and frontend
│   ├── verify-system.ps1           # verification script
│   └── run-mvn.ps1                 # Maven wrapper script
├── docs/                           # project report, diagrams, screenshots
└── README.md
```

## Getting Started

### Prerequisites
- Java 17
- Apache Maven 3.9 (or use the bundled `tools/` Maven through `run-mvn.ps1`)
- Node.js v24 and npm v11
- PostgreSQL (only for the `prod` profile)

### 1. Clone the repository
```bash
git clone https://github.com/<your-username>/<your-repo-name>.git
cd <your-repo-name>/app
```

### 2. Run everything (Windows PowerShell)
```powershell
.\start-all.ps1
```

### 3. Or run each part manually

**Backend** (runs on port 8080 with the `dev` profile and an in-memory H2 database):
```bash
cd backend
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```
The Vite dev server proxies API calls to `http://localhost:8080`.

### 4. Useful URLs
| URL | Purpose |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Interactive API documentation |
| `http://localhost:8080/h2-console` | H2 database console (dev only, JDBC URL `jdbc:h2:mem:foodsharedb`) |
| Frontend URL printed by Vite | Web application |

### 5. Demo accounts
Demo users and sample donations are seeded automatically by `DataInitializer` when the app starts in the `dev` profile.

| Role | Email | Password |
|---|---|---|
| Donor | `<add>` | `<add>` |
| NGO / Receiver | `<add>` | `<add>` |
| Volunteer | `<add>` | `<add>` |
| Admin | `<add>` | `<add>` |

### 6. Production profile
```bash
mvn clean package
java -jar target/food-redistribution-backend-1.0.0.jar --spring.profiles.active=prod
```
Set your PostgreSQL URL, username, password and JWT secret as environment variables. Do not commit secrets.

## API Overview
| Base path | Description |
|---|---|
| `/api/auth` | Register and log in |
| `/api/donations` | Create, list, filter and update donations |
| `/api/requests` | NGO requests for donations |
| `/api/tasks` | Volunteer pickup and delivery tasks |
| `/api/impact` | Impact figures for the dashboard |

The full list of endpoints and request/response schemas is available in Swagger UI.

## Testing
Run the backend test suite:

```bash
cd app/backend
mvn test
```

**Result of the run on 16 December 2026:** 21 tests, 0 failures, 0 errors, 0 skipped, `BUILD SUCCESS`.

| Test class | Tests |
|---|---|
| Algorithm1HardFilterTest | 4 |
| AuthControllerIntegrationTest | 3 |
| DonationExpirySchedulerTest | 1 |
| DonationFsmTransitionTest | 2 |
| DynamicPriorityEngineTest | 1 |
| FoodRequestSeenIntegrationTest | 4 |
| MatchingEngineTest | 3 |
| SpoilageRiskCalculatorTest | 3 |

These tests cover the backend only. They do not measure real-world outcomes such as pickup time or food saved.

## Screenshots
Add your screenshots to `docs/screenshots/` and link them here.

| Landing page | Donor portal |
|---|---|
| ![Landing](landing.png) | ![Donor](donor.png) |

| NGO portal | Volunteer page |
|---|---|
| ![NGO](ngo.png) | ![Volunteer](volunteer.png) |

| Admin dashboard |
|---|
| ![Admin](admin.png) |

## SDG Alignment
- **SDG 2, Zero Hunger:** redirects surplus food to people in need.
- **SDG 11, Sustainable Cities and Communities:** supports community food recovery.
- **SDG 12, Responsible Consumption and Production:** reduces avoidable food waste.
- **SDG 13, Climate Action:** less food waste means lower emissions.
- **SDG 17, Partnerships for the Goals:** connects donors, NGOs and volunteers.

## Limitations and Future Work
- Risk estimates depend on donors entering correct preparation time and storage details.
- Scoring weights are design choices that need calibration with real data.
- No measured field results are reported yet.
- Planned: native mobile apps, multi-stop route optimisation, IoT cold-chain temperature sensors, shelf-life prediction and demand forecasting, notifications and multilingual support.

## Team
| Name | Register No. |
|---|---|
| Divya Lakshmi M | 212224040082 |
| Rushmitha R | 212224040281 |
| Shreyeshkar Sekar | 212224220099 |

**Supervisors:** Dr. J. Varalakshmi, Ms. Pavai D
**Head of Department:** Dr. G. Nagappan, Department of CSE
**Institution:** Saveetha Engineering College, Thandalam, Chennai 602105 (Autonomous, affiliated to Anna University, Chennai 600 025)

## References
1. Z. R. Shi et al., "Improving Efficiency of Volunteer-Based Food Rescue Operations," AAAI, 2020.
2. Z. R. Shi et al., "Bandit Data-Driven Optimization for Crowdsourcing Food Rescue Platforms," AAAI, 2022.
3. J. Dalal, "Food Donation Management under Supply and Demand Uncertainties in COVID-19: A Robust Optimization Approach," Socio-Economic Planning Sciences, 2022.
4. R. R. Prova et al., "A Web and Mobile Based Approach to Redistribute Consumable Food Waste," ICCCNT, 2021.
5. G. Yadav and P. Gupta, "Smart Surplus Food Redistribution System Using Weighted Priority-Based NGO Selection," ICSSIT, 2026.

See the project report in `docs/` for the full reference list.

## License
Copyright (C) 2026 Divya Lakshmi M, Rushmitha R, Shreyeshkar Sekar.

This project is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, either version 3 of
the License, or (at your option) any later version. It is distributed WITHOUT ANY WARRANTY.
See the [LICENSE](LICENSE) file for details.
