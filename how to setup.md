# Running Paperflow v2 locally

Five processes, in this order: **RabbitMQ → PostgreSQL → `common-shared` jar → 4 Spring Boot services → Next.js gateway**. All code lives under `paperflow_v2/`.

---

## 0. What you need installed

| Tool                | Min version | Check                |
| ------------------- | ----------- | -------------------- |
| Java JDK            | 21          | `java -version`      |
| Maven               | 3.9         | `mvn -version`       |
| Node.js + npm       | 18 / 9      | `node -v && npm -v`  |
| PostgreSQL          | 15          | `psql --version`     |
| RabbitMQ            | 3.12        | `rabbitmqctl status` |
| (optional) Docker   | any         | `docker --version`   |

If you'd rather not install RabbitMQ system-wide, `docker run -d --name paperflow-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management` is enough — management UI lives at `http://localhost:15672` (guest/guest).

---

## 1. PostgreSQL — one role, four databases

Each microservice owns its own database. Default credentials are `postgres` / `postgres` (see each service's `application.properties`). Adjust if yours differ.

```bash
sudo -u postgres psql <<'SQL'
ALTER USER postgres WITH PASSWORD 'postgres';
CREATE DATABASE paperflow_identity;
CREATE DATABASE paperflow_conference;
CREATE DATABASE paperflow_submission;
CREATE DATABASE paperflow_review;
SQL
```

Verify:
```bash
PGPASSWORD=postgres psql -h localhost -U postgres -l | grep paperflow_
```

### Seed the identity DB (optional but recommended)

`paperflow_seed.sql` in the repo root inserts five users with bcrypt-hashed `password123`. **It targets the identity DB only** — the other three databases get populated automatically via RabbitMQ events on first boot.

```bash
PGPASSWORD=postgres psql -h localhost -U postgres -d paperflow_identity \
    -f paperflow_seed.sql
```

> If you ever see `column "id" cannot be cast automatically to type uuid` on team1 boot, the identity DB has a stale `verification_tokens` table from a previous run. Fix:
> ```sql
> psql -h localhost -U postgres -d paperflow_identity \
>     -c 'DROP TABLE IF EXISTS verification_tokens CASCADE;'
> ```
> Hibernate recreates it on the next boot.

---

## 2. Start RabbitMQ

System install:
```bash
sudo systemctl enable --now rabbitmq-server
```

Or Docker:
```bash
docker run -d --name paperflow-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

Either way, the services connect to `localhost:5672` with `guest`/`guest`.

---

## 3. Build the shared event jar

The four services depend on `common-shared` for the event DTOs (`UserCreatedEvent`, `PaperDeletedEvent`, …). Build and install it once:

```bash
cd paperflow_v2/common-shared
mvn -q clean install -DskipTests
```

Re-run this whenever you change anything under `common-shared/src/main/java/`.

---

## 4. Run the four Spring Boot services

Each service is a standalone `mvn spring-boot:run`. The convenience script in `paperflow_v2/run_all.py` launches all four in tabs of your terminal (it auto-detects `gnome-terminal`, `ptyxis`, `konsole`, `tilix`, `xfce4-terminal`, `kitty`, `alacritty`, or `xterm`):

```bash
cd paperflow_v2
python3 run_all.py            # all four
python3 run_all.py team1 team3  # only the named ones
PAPERFLOW_TERMINAL=konsole python3 run_all.py   # force a specific terminal
```

Manual fallback — open four terminals and in each:

```bash
cd paperflow_v2/team1-identity        && mvn spring-boot:run   # :8081
cd paperflow_v2/team2-conference      && mvn spring-boot:run   # :8082
cd paperflow_v2/team3-submission      && mvn spring-boot:run   # :8083
cd paperflow_v2/team4-review-workflow && mvn spring-boot:run   # :8084
```

On first boot, team1 replays `UserCreatedEvent` for every row in its `users` table; team2/3/4 consume those and populate their own `users_local` replicas. Watch each tab's logs — you should see `[conference] UserCreatedEvent userId=…`, `[submission] …`, `[review] …` without stack traces.

---

## 5. Run the Next.js gateway frontend

```bash
cd paperflow_v2/gateway-frontend
npm install            # first time only
npm run dev
```

Open **http://localhost:3000**. Log in with any seeded user — e.g. `alice.chen@mit.edu` / `password123`.

The frontend never talks to the services directly: `next.config.mjs` rewrites `/api/identity/*` → `:8081`, `/api/conference/*` → `:8082`, `/api/submission/*` → `:8083`, `/api/review/*` → `:8084`.

---

## Service map (quick reference)

| Service             | Port | Database               | Owns                                       |
| ------------------- | ---- | ---------------------- | ------------------------------------------ |
| team1-identity      | 8081 | `paperflow_identity`   | users, auth, password hashes               |
| team2-conference    | 8082 | `paperflow_conference` | conferences, invitations, conference roles |
| team3-submission    | 8083 | `paperflow_submission` | papers, paper versions, paper authors      |
| team4-review-workflow | 8084 | `paperflow_review`   | assignments, reviews, conflict of interest |
| gateway-frontend    | 3000 | —                      | Next.js UI, proxies to all four services   |
| RabbitMQ            | 5672 | —                      | event bus + management UI on 15672         |

---

## Common troubleshooting

| Symptom                                                            | Fix                                                                 |
| ------------------------------------------------------------------ | ------------------------------------------------------------------- |
| `cannot find symbol: UserDeletedEvent`                             | Rebuild `common-shared` (§3) — your local jar is stale.             |
| `users_local_email_key` duplicate violation in a replica           | Restart the replica — `UserReplicaReconciler` will re-key on retry. |
| Login fails with "Invalid credentials" for seeded user             | You're hitting a non-bcrypt build. Re-pull and rebuild team1.       |
| Listener fails repeatedly on one message                           | Open RabbitMQ UI (`:15672`), purge the affected queue, then restart.|
| `connection refused` from a service                                | RabbitMQ or Postgres isn't running. Start them first.               |
