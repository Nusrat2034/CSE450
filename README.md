# Paperflow v2 — LLM Brief

> **You are a coding agent landing in this repo.** Read this file end-to-end before touching anything. It is the single source of truth for what this project is, how it is laid out, and the rules that keep it consistent. When in doubt, prefer the file over your priors.

---

## 1. What this project is

Paperflow is an academic conference management system. End users sign up, chair conferences, submit papers, get assigned as reviewers, write reviews, and watch a paper's status change as the workflow unfolds. The product surface is one Next.js web app; everything behind it is a small fleet of Spring Boot services that talk to each other over RabbitMQ.

The user-visible flow:

1. A user registers (team1) and is replicated as a read-only row into every other service.
2. A chair creates a conference (team2) and invites reviewers.
3. An author submits a paper to a conference (team3) — the conference is verified via the local replica; PDF is stored on disk.
4. The chair assigns reviewers (team4); reviewers submit scores/recommendations.
5. Aggregated reviews decide the paper's final status; everything that touches the paper sees the change through propagated events.

---

## 2. Live architecture (this is the system you must reason about)

```
┌─────────────────────────────────────── Browser ───────────────────────────────────────┐
│  Next.js gateway-frontend  http://localhost:3000                                       │
│  next.config.mjs rewrites:  /api/identity/* → :8081  ·  /api/conference/* → :8082      │
│                              /api/submission/* → :8083  ·  /api/review/* → :8084      │
└────────────────────────┬───────────────────────────┬───────────────────────────────────┘
                         │ REST                       │ REST
   ┌─────────────────────▼──┐  ┌──────────────────────▼──┐  ┌──────────────────────┐  ┌──────────────────────┐
   │ team1-identity  :8081  │  │ team2-conference :8082  │  │ team3-submission     │  │ team4-review-workflow│
   │ DB paperflow_identity  │  │ DB paperflow_conference │  │ :8083  paperflow_…   │  │ :8084  paperflow_…   │
   │ SoT: users, auth       │  │ SoT: conferences, invs  │  │ SoT: papers          │  │ SoT: assignments,    │
   └──────────┬─────────────┘  └──────────┬──────────────┘  └──────────┬───────────┘  │      reviews         │
              │                            │                            │              └──────────┬───────────┘
              │   AMQP (RabbitMQ :5672)    │                            │                         │
              ▼                            ▼                            ▼                         ▼
       identity.exchange         conference.exchange           submission.exchange         review.exchange
       (user.*, user.delete.requested → SoT consumes; user.created/updated/deleted → replicas)
```

There is **one source of truth (SoT) per aggregate**:

| Aggregate    | SoT service           | Read-only replicas in                          |
| ------------ | --------------------- | ---------------------------------------------- |
| `users`      | team1-identity        | `users_local` in team2, team3, team4           |
| `conferences`| team2-conference      | `conferences_local` in team3, team4            |
| `user_roles` | team2-conference      | replicated into team4 (per-conference role + token; PC chair / reviewer / author within a given conference). Role mutations originate at team2 and propagate; downstream services must not write `user_roles` directly. |
| `papers`     | team3-submission      | `papers_local` in team4                        |

Note the split on user state: **team1 owns identity** (email, password, full name, affiliation) — the answer to "who is this person?". **team2 owns membership** — the answer to "what role does this person hold in this conference?". A reviewer flip from `REVIEWER` to `PC_CHAIR` is a team2 change that propagates to team4 via the conference exchange, not a team1 change.

Replicas **never write through to the SoT directly**. They either consume broadcast events (`user.created`, `conference.deleted`, `paper.deleted`, …) or, when they want to mutate an aggregate they don't own, they publish a `*.delete.requested` event toward the SoT; the SoT performs the change and broadcasts the resulting `*.deleted` event back. This is the **deletion contract** — preserve it.

---

## 3. Repo layout that matters

```
paperflow_v2/
├── common-shared/                       Maven jar — every event DTO lives here.
│   └── src/main/java/com/paperflow/common/messaging/
│       ├── UserCreatedEvent.java                   (UUID + email + fullName + affiliation)
│       ├── UserUpdatedEvent.java                   (same shape as Created)
│       ├── UserDeletedEvent.java                   (UUID only)
│       ├── UserDeleteRequestedEvent.java           (replica → identity SoT)
│       ├── ConferenceDeletedEvent.java             (SoT → replicas)
│       ├── ConferenceDeleteRequestedEvent.java     (replica → conference SoT)
│       ├── PaperSubmittedEvent.java                (UUIDs, never Strings)
│       ├── PaperDeletedEvent.java                  (SoT → replicas)
│       ├── PaperDeleteRequestedEvent.java          (replica → submission SoT)
│       └── ReviewSubmittedEvent.java
│
├── team1-identity/        Spring Boot, port 8081.   AuthService + UserCreatedProducer + UserLifecycleProducer.
├── team2-conference/      Spring Boot, port 8082.   ConferenceService + ConferenceLifecycleProducer + UserDeleteRequestedProducer.
│                          Also SoT for `user_roles` (ConferenceUserRole entity, @Table("user_roles")) — chair/reviewer/author assignments live here, not in team1.
├── team3-submission/      Spring Boot, port 8083.   PaperService + PaperSubmittedProducer + PaperLifecycleProducer + …RequestedProducers.
├── team4-review-workflow/ Spring Boot, port 8084.   AssignmentService + ReviewSubmittedProducer.
├── gateway-frontend/      Next.js 14 + TS + Tailwind.  Talks to services only via /api/<service>/* rewrites.
└── run_all.py             Convenience launcher: mvn install common-shared, then mvn spring-boot:run for each service in its own terminal tab.
```

Authoritative schema document: **`paperflow_schema_corrected.md`** at the repo root. If you change a table, change that file in the same commit.

Seed data: **`paperflow_seed.sql`** at the repo root, targets `paperflow_identity` only. Passwords are bcrypt hashes of `password123`.

---

## 4. Conventions you must follow

### 4.1 Java / Spring Boot

- Java 21+, Spring Boot 3.5, Hibernate 6, Maven (no wrapper).
- All entity ids are `UUID` and columns use `columnDefinition = "uuid"`. Never introduce `String`-typed ids on the wire or in entities.
- Replica tables are suffixed `_local` (`users_local`, `papers_local`, `conferences_local`, `paper_authors_local`). Their id is assigned **from the incoming event**, never auto-generated.
- Spring profile defaults: every service uses `spring.jpa.hibernate.ddl-auto=update`. Don't switch to `create-drop` without flagging it — replicas would lose state on every restart.
- Listener containers have `setDefaultRequeueRejected(false)` (see each `cms/messaging/RabbitMQConfig.java`). A poison message is dropped after one failure; do not re-enable infinite requeue.
- Passwords are bcrypt-hashed via `BCryptPasswordEncoder` in `team1-identity/.../service/AuthService.java`. Never store plaintext or compare with `.equals`.

### 4.2 Eventing

- Events are JSON-serialized with `Jackson2JsonMessageConverter`; the `__TypeId__` header lets multi-handler listeners (`@RabbitHandler` on `@RabbitListener`-class) dispatch by payload type. Keep that pattern when adding consumers.
- Exchanges (topic) and standard routing keys:
  - `identity.exchange`: `user.created`, `user.updated`, `user.deleted`, `user.delete.requested`
  - `conference.exchange`: `conference.deleted`, `conference.delete.requested`
  - `submission.exchange`: `paper.submitted`, `paper.deleted`, `paper.delete.requested`
  - `review.exchange`: `review.submitted`
- Queue naming: `<service>.<topic>.sync` for read replication queues (`conference.user.sync`, `submission.paper.delete.requests`, etc.). Stay consistent when adding new ones.

### 4.3 Replica reconciliation

When the replica's local UUID for a user diverges from the SoT's (typically after a re-seed), the consumers call **`UserReplicaReconciler.rekeyUser(...)`** instead of deleting the stale row. Each service has its own reconciler that:

1. Native `UPDATE`s every dependent FK column from `staleId` to `canonicalId`.
2. Then `UPDATE users_local SET id = canonicalId WHERE id = staleId`.

If you add a new table with a FK to `users_local.id` (or `conferences_local.id`, `papers_local.id`), **add it to the corresponding reconciler** in the same commit. Otherwise the next id drift will surface as a foreign-key constraint violation at runtime.

The team2 reconciler already re-points `user_roles.user_id` alongside `conferences.chair_id` and `conference_invitations.user_id`. If team4 grows a local replica of `user_roles` (the schema doc designs for this), the team4 reconciler must repoint it too.

### 4.4 Frontend

- Next.js 14 App Router, TypeScript, Tailwind. Components live under `paperflow_v2/gateway-frontend/components/`, API helpers under `lib/api.ts`.
- All fetches go through paths that start with `/api/<service>/…`. Never hard-code `http://localhost:808X`; the rewrite layer handles that.

---

## 5. Required workflow for non-trivial changes

1. **Read `paperflow_schema_corrected.md`** if your change touches data.
2. **Locate the SoT.** If you're tempted to write to a `_local` table, you're probably wrong — emit/handle an event instead.
3. **Update `common-shared`** if the event shape changes, then `mvn install` it so the four services pick up the new classes.
4. **Update every consumer** that listens to the changed routing key. A new field on `UserCreatedEvent` means team2/3/4 consumers must all be touched.
5. **Update the reconciler** if your change adds a FK to a replica table.
6. **Update `paperflow_seed.sql`** if you add a column on `users` that the seed inserts into.
7. **Update `how to setup.md`** if you introduce a new process, port, or external dependency.
8. **Verify by running everything** — `paperflow_v2/run_all.py` boots all four services; the frontend at `:3000` is the end-to-end smoke test. See `how to setup.md` for the exact bring-up order.

---

## 6. Things to avoid

- Adding a second `UserCreatedConsumer` (or any duplicate listener) bound to the same queue. The repo previously had two and they fought each other.
- Calling `userRepository.delete(existing)` to "fix" an id mismatch — dependents will pin the row and Postgres will refuse. Use the reconciler.
- Holding a Maven jar that doesn't match the sources (`common-shared/target/*.jar`). Always rebuild `common-shared` before debugging a "cannot find symbol" error in a downstream service.
- Skipping `mvn install` on `common-shared` and using `mvn package` — downstream services resolve from your local `~/.m2`, not from `target/`.
- Sending a UUID as a `String` in any event payload. The wire format is UUIDs everywhere.

---

## 7. Quick map for the most common asks

| Ask                                | Start at                                                                 |
| ---------------------------------- | ------------------------------------------------------------------------ |
| "Add a field to users"             | `team1/.../domain/User.java` → emit on `UserCreatedProducer` / `UserLifecycleProducer` → update every replica consumer + their `User.java`. |
| "Change a user's role in a conference" | team2 — mutate `ConferenceUserRole` (`@Table("user_roles")`) and emit a conference-exchange event for replicas. Do not touch team1's `users` table. |
| "Add a new event"                  | New class in `common-shared/.../messaging/` → bind queue in service's `RabbitMQConfig` → write producer/consumer. |
| "Delete X end-to-end"              | Use existing pattern: replica `*DeleteRequestedProducer` → SoT consumer calls service `deleteX(...)` → SoT `*LifecycleProducer.publishXDeleted(...)` → replicas drop locally. |
| "Why is login failing for seeded user?" | `team1/.../AuthService.login()` must use `BCryptPasswordEncoder.matches`, not `.equals`. The seed is bcrypt. |
| "Frontend page is 404 / CORS"      | Make sure the request path starts with `/api/<service>/…` — see `gateway-frontend/next.config.mjs`. |

That's the contract. Build inside it.
