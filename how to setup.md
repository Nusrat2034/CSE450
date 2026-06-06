# How to Setup Paperflow

Step-by-step setup for the database, backend (Spring Boot + FastAPI), and frontend (Next.js).

---

## 1. Prerequisites

| Tool       | Minimum version | Check command       |
| ---------- | --------------- | ------------------- |
| Java JDK   | 21              | `java -version`     |
| Maven      | 3.9+            | `mvn -version`      |
| Python     | 3.12+           | `python --version`  |
| Node.js    | 18+             | `node -v`           |
| npm        | 9+              | `npm -v`            |
| PostgreSQL | 15+             | `psql --version`    |

---

## 2. Database Setup (PostgreSQL)

### 2.1 Install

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

### 2.2 Enable password authentication

By default Postgres on Fedora/RHEL uses `ident` auth, which rejects password logins from apps. Switch it to `scram-sha-256`.

```bash
# Find the file
sudo -u postgres psql -c "SHOW hba_file;"
```

Open the printed path (commonly `/var/lib/pgsql/data/pg_hba.conf`) and change the `host` lines for `127.0.0.1/32` and `::1/128` from `ident` to `scram-sha-256`:

```
host    all    all    127.0.0.1/32    scram-sha-256
host    all    all    ::1/128         scram-sha-256
```

Reload Postgres:
```bash
sudo systemctl reload postgresql
```

### 2.3 Create the user and database

```bash
sudo -u postgres psql <<'SQL'
CREATE USER paperflow WITH PASSWORD 'paperflow';
CREATE DATABASE paperflow OWNER paperflow;
GRANT ALL PRIVILEGES ON DATABASE paperflow TO paperflow;
SQL
```

If the user already exists with a different password, run instead:
```bash
sudo -u postgres psql -c "ALTER USER paperflow WITH PASSWORD 'paperflow';"
```

### 2.4 Verify

```bash
psql -h localhost -U paperflow -d paperflow -c "SELECT 1;"
```
Password: `paperflow`. You should see `1` returned.

### 2.5 Load dummy data (after backend has run once)

The backend creates tables on first run. After that, load seed data:
```bash
psql -h localhost -U paperflow -d paperflow -f dummydata.sql
```

Seed accounts (all passwords: `password123`):

| Email                | Role     |
| -------------------- | -------- |
| `chair1@univ.edu`    | CHAIR    |
| `reviewer1@univ.edu` | REVIEWER |
| `reviewer2@univ.edu` | REVIEWER |
| `author1@univ.edu`   | AUTHOR   |
| `author2@univ.edu`   | AUTHOR   |

---

## 3. Backend — Spring Boot

**Directory:** `backend-spring/`

### 3.1 Configuration

`backend-spring/src/main/resources/application.yml` reads:

| Env var            | Default                                      |
| ------------------ | -------------------------------------------- |
| `DB_URL`           | `jdbc:postgresql://localhost:5432/paperflow` |
| `DB_USER`          | `paperflow`                                  |
| `DB_PASSWORD`      | `paperflow`                                  |
| `FASTAPI_BASE_URL` | `http://localhost:8001`                      |

Defaults match the database setup above — no env vars needed for local dev.

### 3.2 Install dependencies

```bash
cd backend-spring
mvn dependency:resolve
```

### 3.3 Run

```bash
mvn spring-boot:run
```

With non-default DB credentials:
```bash
DB_USER=myuser DB_PASSWORD=mysecret mvn spring-boot:run
```

Starts on **http://localhost:8080**. First run will print `CREATE TABLE ...` statements as Hibernate creates the schema.

---

## 4. Backend — FastAPI (workflow service)

**Directory:** `workflow-fastapi/`

Lightweight helper that Spring Boot calls when a reviewer submits a review. Does not touch the database or the frontend directly.

### 4.1 Create a virtual environment

```bash
cd workflow-fastapi
python -m venv .venv
source .venv/bin/activate          # Windows: .venv\Scripts\activate
```

### 4.2 Install dependencies

```bash
pip install -r requirements.txt
```

### 4.3 Run

```bash
uvicorn main:app --host 0.0.0.0 --port 8001 --reload
```

Starts on **http://localhost:8001**. Interactive API docs at `/docs`.

---

## 5. Frontend — Next.js

**Directory:** `frontend/`

### 5.1 Install dependencies

```bash
cd frontend
npm install
```

### 5.2 Environment

Create `frontend/.env.local`:
```bash
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

### 5.3 Run

```bash
npm run dev
```

Starts on **http://localhost:3000**.

---

## 6. Running Everything Together

Open three terminals.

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

| Service     | URL                       |
| ----------- | ------------------------- |
| Frontend    | http://localhost:3000     |
| Spring Boot | http://localhost:8080     |
| FastAPI     | http://localhost:8001     |
| PostgreSQL  | localhost:5432/paperflow  |

---

## 7. Troubleshooting

**`FATAL: Ident authentication failed for user "paperflow"`**
Postgres is using ident auth. Follow §2.2 to switch to `scram-sha-256`.

**`FATAL: password authentication failed for user "paperflow"`**
The role exists but the password is different. Run:
```bash
sudo -u postgres psql -c "ALTER USER paperflow WITH PASSWORD 'paperflow';"
```
Or override at runtime: `DB_PASSWORD=yourpass mvn spring-boot:run`.

**`FATAL: database "paperflow" does not exist`**
Create it (see §2.3).

**Frontend cannot reach backend**
Check `frontend/.env.local` has the right `NEXT_PUBLIC_API_BASE_URL` and the Spring Boot process is up on port 8080.

**Port already in use**
Kill the process holding the port, or override:
- Spring Boot: edit `server.port` in `application.yml`
- Next.js: `npm run dev -- -p 3001`
- FastAPI: `uvicorn main:app --port 8002`

**File upload fails on submit paper**
Spring Boot writes uploaded PDFs to `backend-spring/uploads/`. Make sure that directory is writable; Hibernate's first run does not create it. The service auto-creates it on first upload.
