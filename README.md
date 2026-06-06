# Paperflow 

A conference management system that covers the full lifecycle of an academic paper — from submission through peer review to a final decision.

**Stack**

| Layer    | Technology            |
| -------- | --------------------- |
| Frontend | Next.js  , TypeScript |
| Core API | Spring Boot , Java 21 |
| Workflow | FastAPI , Pydantic    |
| Database | PostgreSQL            |

---

## Table of Contents

1. [Project Structure](#1-project-structure)
2. [System Architecture](#2-system-architecture)
3. [Prerequisites](#3-prerequisites)
4. [Database Setup](#4-database-setup)
5. [Backend — Spring Boot](#5-backend--spring-boot)
6. [Backend — FastAPI](#6-backend--fastapi)
7. [Frontend — Next.js](#7-frontend--nextjs)
8. [Running Everything](#8-running-everything)
9. [Loading Dummy Data](#9-loading-dummy-data)
10. [API Reference](#10-api-reference)

---

## 1. Project Structure

To regenerate this tree from the project root:

```bash
tree -I "node_modules|.next|target|__pycache__|.venv|.venv312|*.class|*.pyc|dist|.vscode|.idea|*.iml|tsconfig.tsbuildinfo|next-env.d.ts"
```

```
paperflow/
├── backend-spring/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/
│           │       └── paperflow/
│           │           └── cms/
│           │               ├── CmsApplication.java
│           │               ├── config/
│           │               │   ├── BackendConfig.java
│           │               │   └── CorsConfig.java
│           │               ├── domain/
│           │               │   ├── Assignment.java
│           │               │   ├── AssignmentStatus.java
│           │               │   ├── ConferenceInvitation.java
│           │               │   ├── Conference.java
│           │               │   ├── ConflictOfInterest.java
│           │               │   ├── DecisionRecommendation.java
│           │               │   ├── Notification.java
│           │               │   ├── NotificationType.java
│           │               │   ├── PaperAuthorId.java
│           │               │   ├── PaperAuthor.java
│           │               │   ├── Paper.java
│           │               │   ├── PaperStatus.java
│           │               │   ├── Review.java
│           │               │   ├── User.java
│           │               │   ├── UserRole.java
│           │               │   └── VerificationToken.java
│           │               ├── repository/
│           │               │   ├── AssignmentRepository.java
│           │               │   ├── ConferenceInvitationRepository.java
│           │               │   ├── ConferenceRepository.java
│           │               │   ├── PaperRepository.java
│           │               │   ├── ReviewRepository.java
│           │               │   └── UserRepository.java
│           │               ├── service/
│           │               │   ├── AssignmentService.java
│           │               │   ├── AuthService.java
│           │               │   ├── ConferenceService.java
│           │               │   ├── PaperService.java
│           │               │   └── WorkflowClient.java
│           │               └── web/
│           │                   ├── AuthController.java
│           │                   ├── ConferenceController.java
│           │                   ├── GlobalExceptionHandler.java
│           │                   ├── PaperController.java
│           │                   ├── ReviewController.java
│           │                   └── dto/
│           │                       ├── AuthDtos.java
│           │                       ├── ConferenceDtos.java
│           │                       ├── PaperDtos.java
│           │                       ├── ReviewDtos.java
│           │                       └── ReviewerAssignmentDtos.java
│           └── resources/
│               └── application.yml
├── docs/
│   ├── api_documentation.md
│   ├── data_pipeline.md
│   ├── inception_report.md
│   └── spec.md
├── frontend/
│   ├── app/
│   │   ├── auth/
│   │   │   ├── login/
│   │   │   │   └── page.tsx
│   │   │   └── signup/
│   │   │       └── page.tsx
│   │   ├── conferences/
│   │   │   ├── [id]/
│   │   │   │   └── submit/
│   │   │   │       └── page.tsx
│   │   │   ├── new/
│   │   │   │   └── page.tsx
│   │   │   └── page.tsx
│   │   ├── reviewer/
│   │   │   ├── assignments/
│   │   │   │   └── [assignmentId]/
│   │   │   │       └── page.tsx
│   │   │   └── page.tsx
│   │   ├── layout.tsx
│   │   └── page.tsx
│   ├── components/
│   │   ├── dashboard/
│   │   │   ├── AdminConferencesSection.tsx
│   │   │   ├── AssignReviewersModal.tsx
│   │   │   ├── ReviewerDashboard.tsx
│   │   │   └── ShowAssignmentsModal.tsx
│   │   ├── layout/
│   │   │   ├── AppShell.tsx
│   │   │   ├── Sidebar.tsx
│   │   │   └── Topbar.tsx
│   │   └── ui/
│   │       ├── Button.tsx
│   │       ├── Card.tsx
│   │       ├── Input.tsx
│   │       └── ResultCard.tsx
│   ├── lib/
│   │   ├── api.ts
│   │   └── mockAssignmentStore.ts
│   ├── next.config.mjs
│   ├── package.json
│   ├── package-lock.json
│   ├── postcss.config.mjs
│   ├── styles/
│   │   └── globals.css
│   ├── tailwind.config.ts
│   └── tsconfig.json
├── workflow-fastapi/
│   ├── main.py
│   └── requirements.txt
├── dummydata.sql
└── README.md

35 directories, 81 files
```

---

## 2. System Architecture

```
Browser (localhost:3000)
        │
        │  HTTP / JSON
        ▼
 ┌─────────────┐
 │  Next.js    │  All API calls go through lib/api.ts
 │  Frontend   │  NEXT_PUBLIC_API_BASE_URL → Spring Boot
 └──────┬──────┘
        │
        │  REST  /paperflow/v1/...
        ▼
 ┌─────────────────────────────────┐
 │       Spring Boot (port 8080)   │
 │                                 │
 │  Controllers → Services → JPA   │
 │                   │             │
 │            WorkflowClient       │
 └─────────┬─────────┴─────────────┘
           │                │
           │ JDBC            │ HTTP POST
           ▼                ▼
    ┌────────────┐   ┌─────────────────────┐
    │ PostgreSQL │   │ FastAPI (port 8001)  │
    │ port 5432  │   │ /internal/workflow/ │
    └────────────┘   └─────────────────────┘
```

**Data flow for a review submission:**

1. Reviewer submits form → `POST /paperflow/v1/reviews`
2. Spring saves `Review`, marks `Assignment` as `REVIEW_SUBMITTED`
3. Spring calls FastAPI `POST /internal/workflow/reviews/submit`
4. FastAPI returns `suggestedStatus` (ACCEPTED / REJECTED / REVISION_REQUIRED)
5. Spring updates `Paper.status` in PostgreSQL
6. Frontend reflects new status on next load

---

## 3. Prerequisites

| Tool          | Minimum version | Check                    |
|---------------|-----------------|--------------------------|
| Java (JDK)    | 21              | `java -version`          |
| Maven         | 3.9+            | `mvn -version`           |
| Python        | 3.12+           | `python --version`       |
| Node.js       | 18+             | `node -v`                |
| npm           | 9+              | `npm -v`                 |
| PostgreSQL    | 15+             | `psql --version`         |

> **Note:** The Maven wrapper (`./mvnw`) is not included. Use the system `mvn` directly.

---

## 4. Database Setup

### 4.1 Install PostgreSQL

**Fedora / RHEL:**
```bash
sudo dnf install postgresql postgresql-server
sudo postgresql-setup --initdb
sudo systemctl enable --now postgresql
```

**Ubuntu / Debian:**
```bash
sudo apt install postgresql postgresql-contrib
sudo systemctl enable --now postgresql
```


Inside the `psql` shell run:

```sql
CREATE USER paperflow WITH PASSWORD 'paperflow';
CREATE DATABASE paperflow OWNER paperflow;
GRANT ALL PRIVILEGES ON DATABASE paperflow TO paperflow;
\q
```

---

### 4.3 Environment variables

Spring Boot reads these at startup. Defaults match the values above, so no export is needed for a local setup with default credentials.

| Variable      | Default                                      | Description          |
|---------------|----------------------------------------------|----------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/paperflow` | JDBC connection URL  |
| `DB_USER`     | `paperflow`                                  | PostgreSQL username  |
| `DB_PASSWORD` | `paperflow`                                  | PostgreSQL password  |

Override only if you use different credentials:

```bash
export DB_URL=jdbc:postgresql://myhost:5432/paperflow
export DB_USER=myuser
export DB_PASSWORD=mysecret
```

> `ddl-auto: update` is set in `application.yml`. Hibernate creates all tables automatically on first startup — **no manual schema migration needed**.

---

## 5. Backend — Spring Boot

**Directory:** `backend-spring/`

### 5.1 Configuration

All configuration lives in `src/main/resources/application.yml`. The relevant section:

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/paperflow}
    username: ${DB_USER:paperflow}
    password: ${DB_PASSWORD:paperflow}
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update

server:
  port: 8080

paperflow:
  fastapi-base-url: ${FASTAPI_BASE_URL:http://localhost:8001}
```

### 5.2 Install dependencies

```bash
cd backend-spring
mvn dependency:resolve
```

### 5.3 Run

```bash
cd backend-spring
mvn spring-boot:run
```

With non-default credentials or a remote FastAPI:

```bash
DB_URL=jdbc:postgresql://localhost:5432/paperflow \
DB_USER=paperflow \
DB_PASSWORD=paperflow \
FASTAPI_BASE_URL=http://localhost:8001 \
mvn spring-boot:run
```

Spring Boot starts on **http://localhost:8080**.

On the very first run Hibernate will log `CREATE TABLE ...` statements as it creates all tables. This is expected.

---

## 6. Backend — FastAPI

**Directory:** `workflow-fastapi/`

This is a lightweight helper that Spring Boot calls internally when a reviewer submits a review. It has no direct contact with the database or the frontend.But to perfom LLM 
operations we need it . 

### 6.1 Create a virtual environment

```bash
cd workflow-fastapi
python -m venv .venv
source .venv/bin/activate      # Windows: .venv\Scripts\activate
```

### 6.2 Install dependencies

```bash
pip install -r requirements.txt
```

`requirements.txt` contains:
```
fastapi>=0.110.0
uvicorn[standard]>=0.29.0
pydantic>=2.0.0
```

### 6.3 Run

```bash
uvicorn main:app --host 0.0.0.0 --port 8001 --reload
```

FastAPI starts on **http://localhost:8001**.

Interactive API docs are available at `http://localhost:8001/docs`.

---

## 7. Frontend — Next.js

**Directory:** `frontend/`

### 7.1 Install dependencies

```bash
cd frontend
npm install
```

### 7.2 Environment variables

Create a file named `.env.local` inside `frontend/`:

```bash
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

This tells the frontend where to reach Spring Boot. If you change Spring Boot's port, update this value.

### 7.3 Run

```bash
cd frontend
npm run dev
```

The app starts on **http://localhost:3000**.

---

## 8. Running Everything

Start the three services in this order (each in its own terminal):

**Terminal 1 — FastAPI**
```bash
cd workflow-fastapi
source .venv/bin/activate
uvicorn main:app --host 0.0.0.0 --port 8001 --reload
```

**Terminal 2 — Spring Boot**
```bash
cd backend-spring
mvn spring-boot:run
```

**Terminal 3 — Next.js**
```bash
cd frontend
npm run dev
```

**Service map:**

| Service     | URL                       |
|-------------|---------------------------|
| Frontend    | http://localhost:3000     |
| Spring Boot | http://localhost:8080     |
| FastAPI     | http://localhost:8001     |
| PostgreSQL  | localhost:5432/paperflow  |

---

## 9. Loading Dummy Data

After Spring Boot has started at least once (so Hibernate has created the tables), load the sample dataset:

```bash
psql -U paperflow -d paperflow -f dummydata.sql
```

This seeds the following data:

| Table                    | Rows | Content                                    |
|--------------------------|------|--------------------------------------------|
| `users`                  | 5    | 1 Chair · 2 Reviewers · 2 Authors          |
| `user_roles`             | 5    | One role per user                          |
| `conferences`            | 2    | ICML 2026 · NeurIPS 2026                   |
| `papers`                 | 4    | Various statuses (SUBMITTED → ACCEPTED)    |
| `conference_invitations` | 4    | Both reviewers invited to both conferences |
| `assignments`            | 4    | 3 reviewed · 1 still pending               |
| `reviews`                | 3    | ACCEPT · ACCEPT · REVISE                   |

**Login credentials for all seed accounts** (passwords stored plain-text — prototype only):

| Email                | Password      | Role     |
| -------------------- | ------------- | -------- |
| `chair1@univ.edu`    | `password123` | CHAIR    |
| `reviewer1@univ.edu` | `password123` | REVIEWER |
| `reviewer2@univ.edu` | `password123` | REVIEWER |
| `author1@univ.edu`   | `password123` | AUTHOR   |
| `author2@univ.edu`   | `password123` | AUTHOR   |

> The email prefix determines the role on registration: emails starting with `chair` → CHAIR, `reviewer` → REVIEWER, anything else → AUTHOR.

---

## 10. API Reference

All Spring Boot endpoints are prefixed with `/paperflow/v1`.

### Auth

| Method | Path                   | Description                    |
|--------|------------------------|--------------------------------|
| POST   | `/auth/register`       | Register a new user            |
| POST   | `/auth/login`          | Log in, returns a mock JWT     |

### Conferences

| Method | Path            | Description                         |
|--------|-----------------|-------------------------------------|
| GET    | `/conferences`  | List all conferences (with filters) |
| POST   | `/conferences`  | Create a new conference             |

### Papers

| Method | Path       | Description                                   |
|--------|------------|-----------------------------------------------|
| GET    | `/papers`  | List papers (filter by `userId` or `conferenceId`) |
| POST   | `/papers`  | Submit a paper to a conference                |

### Reviewer Assignment

| Method | Path                                   | Description                              |
|--------|----------------------------------------|------------------------------------------|
| POST   | `/conferences/{id}/invite`             | Invite reviewers by email                |
| POST   | `/conferences/{id}/assign`             | Auto-assign invited reviewers to papers  |
| GET    | `/conferences/{id}/assignments`        | List all paper–reviewer assignments      |
| POST   | `/assignments`                         | Manually assign a reviewer to a paper    |

### Reviews

| Method | Path                           | Description                                    |
|--------|--------------------------------|------------------------------------------------|
| GET    | `/reviews/pending`             | Pending assignments for a reviewer             |
| POST   | `/reviews`                     | Submit a review (triggers FastAPI decision)    |
| GET    | `/reviews/reviewer-dashboard`  | All papers assigned to a reviewer              |

### FastAPI (internal — called by Spring Boot only)

| Method | Path                               | Description                        |
|--------|------------------------------------|------------------------------------|
| POST   | `/internal/workflow/reviews/submit`| Suggest paper status from review   |
