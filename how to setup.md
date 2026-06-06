# How to Setup Paperflow

Three steps: database, Python venv, run the services.

---

## 1. Setup the Database (PostgreSQL)

Install PostgreSQL.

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

Enable password auth. Find the config file and switch the `host` lines for `127.0.0.1/32` and `::1/128` from `ident` to `scram-sha-256`:
```bash
sudo -u postgres psql -c "SHOW hba_file;"
sudo $EDITOR /var/lib/pgsql/data/pg_hba.conf   # path may differ
sudo systemctl reload postgresql
```

Create the user and database:
```bash
sudo -u postgres psql <<'SQL'
CREATE USER paperflow WITH PASSWORD 'paperflow';
CREATE DATABASE paperflow OWNER paperflow;
GRANT ALL PRIVILEGES ON DATABASE paperflow TO paperflow;
SQL
```

Verify:
```bash
psql -h localhost -U paperflow -d paperflow -c "SELECT 1;"
```

---

## 2. Setup the Python venv and install dependencies

```bash
cd workflow-fastapi
python -m venv .venv
source .venv/bin/activate          # Windows: .venv\Scripts\activate
pip install -r requirements.txt
```

---

## 3. Run the services

Open three terminals.

**Terminal 1 — FastAPI**
```bash
cd workflow-fastapi
source .venv/bin/activate
uvicorn main:app --host 0.0.0.0 --port 8001 --reload
```

**Terminal 2 — Spring Boot backend**
```bash
cd backend-spring
mvn spring-boot:run                                       # uses PostgreSQL (default)
# or
mvn spring-boot:run -Dspring-boot.run.profiles=h2         # uses in-memory H2 (no DB setup needed)
```

Skip step 1 entirely if you run with the `h2` profile — H2 lives in memory, schema is auto-created on startup, and data is dropped on shutdown.

**Terminal 3 — Next.js frontend**
```bash
cd frontend
npm install            # first time only
npm run dev
```

| Service     | URL                       |
| ----------- | ------------------------- |
| Frontend    | http://localhost:3000     |
| Spring Boot | http://localhost:8080     |
| FastAPI     | http://localhost:8001     |
| PostgreSQL  | localhost:5432/paperflow  |
