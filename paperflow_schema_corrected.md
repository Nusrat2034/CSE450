# PaperFlow v2 — Fixed Database Schema
_DBMS: PostgreSQL 15+_
_Architecture: Microservices with RabbitMQ Eventual Consistency_

---

## team1-identity



### users
| Column         | Type         | Constraints             |
| -------------- | ------------ | ----------------------- |
| id             | UUID         | PK, NOT NULL            |
| email          | VARCHAR(255) | UNIQUE, NOT NULL        |
| password       | VARCHAR(255) | NOT NULL                |
| full_name      | VARCHAR(255) | NOT NULL                |
| affiliation    | VARCHAR(255) | nullable                |
| country        | VARCHAR(128) | nullable                |
| email_verified | BOOLEAN      | NOT NULL, default false |



### verification_tokens
| Column     | Type         | Constraints                                      |
| ---------- | ------------ | ------------------------------------------------ |
| id         | UUID         | PK, NOT NULL                                     |
| token      | VARCHAR(255) | UNIQUE, NOT NULL                                 |
| user_id    | UUID         | FK → users.id, NOT NULL                          |
| expires_at | TIMESTAMP    | NOT NULL                                         |
| created_at | TIMESTAMP    | NOT NULL, default now()                          |
| type       | Varchar(32)  | Enum: verification , change password  ; not null |

### Relations
- users (1) → user_roles (N)
- users (1) → verification_tokens (N)

---

## team2-conference

> Each service maintains a local read-only copy of users synced via RabbitMQ UserCreatedEvent.

### users_local (replicated from team1)
| Column    | Type         | Constraints             |
| --------- | ------------ | ----------------------- |
| id        | UUID         | PK, NOT NULL            |
| email     | VARCHAR(255) | UNIQUE, NOT NULL        |
| full_name | VARCHAR(255) | NOT NULL                |


### conferences
| Column          | Type         | Constraints                                                                                                             |
| --------------- | ------------ | ----------------------------------------------------------------------------------------------------------------------- |
| id              | UUID         | PK, NOT NULL                                                                                                            |
| title           | VARCHAR(255) | NOT NULL                                                                                                                |
| acronym         | VARCHAR(64)  | nullable                                                                                                                |
| research_area   | VARCHAR(255) | NOT NULL                                                                                                                |
| venue           | VARCHAR(255) | nullable                                                                                                                |
| submission_type | VARCHAR(32)  | ENUM: SINGLE_BLIND, DOUBLE_BLIND, default DOUBLE_BLIND                                                                  |
| status          | VARCHAR(32)  | ENUM: OPEN for paper submission , CLOSED for paper submission , UNDER_REVIEW, ENDED , Archived — NOT NULL, default OPEN |
| chair_id        | UUID         | Logical FK → users_local.id, NOT NULL                                                                                   |

| submission_deadline   | TIMESTAMP WITH TIME ZONE | NOt null  |
| --------------------- | ------------------------ | --------- |
| start_date            | TIMESTAMP WITH TIME ZONE | NOT NULL  |
| end_date              | TIMESTAMP WITH TIME ZONE | nullablel |


### conference_invitations
| Column        | Type         | Constraints                                                   |
| ------------- | ------------ | ------------------------------------------------------------- |
| id            | UUID         | PK, NOT NULL                                                  |
| conference_id | UUID         | FK → conferences.id, NOT NULL                                 |
| email         | VARCHAR(255) | NOT NULL                                                      |
| user_id       | UUID         | Logical FK → users_local.id, nullable                         |
| role          | VARCHAR(32)  | ENUM: REVIEWER, PC_CHAIR — NOT NULL                           |
| status        | VARCHAR(32)  | ENUM: PENDING, ACCEPTED, DECLINED — NOT NULL, default PENDING |

### User roles  

| column     | type         | constraints                                                  |
| ---------- | ------------ | ------------------------------------------------------------ |
| id         | UUID         | PK                                                           |
| user_id    | UUID         | Fk , logical copy , soft reference to the copied users table |
| Role       | varchar (32) | ENUM : pc chair / reviewer ,reviewer/author                  |
| conf_id    | UUID         | Fk , references , conferences.conf_id ,                      |
| token      | VARCHAR(255) | UNIQUE, NOT NULL                                             |



### Relations
- users_local (1) → conferences (N) — chair owns conferences
- conferences (1) → conference_invitations (N)
- users_local (1) → conference_invitations (N)

---

## team3-submission


 *it wont have to copy the users_token_local from team 2 , becuase , we just need to see that the pc chair doesnt submit , so not that much database  operation is needed , so we dont copy the db here , but we sent an event to the team2 seciton to confirm , and that will send a cofirmation event back*
 
### users_local (replicated from team1)
| Column    | Type         | Constraints      |
| --------- | ------------ | ---------------- |
| id        | UUID         | PK, NOT NULL     |
| email     | VARCHAR(255) | UNIQUE, NOT NULL |
| full_name | VARCHAR(255) | NOT NULL         |


### conferences_local (replicated from team2)
| Column              | Type                     | Constraints  |
| ------------------- | ------------------------ | ------------ |
| id                  | UUID                     | PK, NOT NULL |
| title               | VARCHAR(255)             | NOT NULL     |
| submission_deadline | TIMESTAMP WITH TIME ZONE | nullable     |
| status              | VARCHAR(32)              | NOT NULL     |


### papers
| Column        | Type         | Constraints                                                                                                                                         |
| ------------- | ------------ | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| id            | UUID         | PK, NOT NULL                                                                                                                                        |
| conference_id | UUID         | Logical FK → conferences_local.id, NOT NULL                                                                                                         |
| created_by    | UUID         | Logical FK → users_local.id, NOT NULL                                                                                                               |
| title         | VARCHAR(512) | NOT NULL                                                                                                                                            |
| research_area | VARCHAR(255) | nullable                                                                                                                                            |
| status        | VARCHAR(32)  | ENUM: SUBMITTED, RECEIVED, UNDER_REVIEW, REVISION_REQUIRED, RESUBMITTED, ACCEPTED, DESK_REJECTED, REJECTED, WITHDRAWN — NOT NULL, default SUBMITTED |



### Paper_contents 
| Column   | type | constraints                              |
| -------- | ---- | ---------------------------------------- |
| paper_id | UUID | FK , references paper id in papers table |
| id       | UUID | pk                                       |
| version  | INT  | not null                                 |

| file_url    | VARCHAR(1024) | nullable                |
| ----------- | ------------- | ----------------------- |
| uploaded_at | TIMESTAMP     | NOT NULL, default now() |
*just in case the reviewer wants to see what changes the author has made to this paper from the last version* 

### paper_authors
| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK, NOT NULL |
| paper_id | UUID | FK → papers.id, NOT NULL |
| user_id | UUID | Logical FK → users_local.id, nullable (handles unregistered authors) |
| author_email | VARCHAR(255) | NOT NULL |
| author_name | VARCHAR(255) | NOT NULL |
| position | INT | NOT NULL, author order |

### Relations
- conferences_local (1) → papers (N)
- users_local (1) → papers (N) — submitter
- papers (N) ↔ paper_authors (N)
- papers(N) <-> paper_contents(N) 

---

## team4-review-workflow

_users_local ( copied from team 2 )
if anything needs to change , it will send an event to the team2 , then team2's verification token will change using roles , then , it will propagate to this section  

| column  | type         | constraints                                                                |
| ------- | ------------ | -------------------------------------------------------------------------- |
| id      | UUID         | PK                                                                         |
| user_id | UUID         | Fk , logical copy , soft reference to the copied users table               |
| Role    | varchar (32) | ENUM : pc chair + reviewer ,reviewer+author (pc chairs cannot be authors ) |
| conf_id | UUID         | Fk , references , conferences.conf_id ,                                    |
| token   | VARCHAR(255) | UNIQUE, NOT NULL                                                           |


### users_local (replicated from team1)
| Column      | Type         | Constraints      |
| ----------- | ------------ | ---------------- |
| id          | UUID         | PK, NOT NULL     |
| email       | VARCHAR(255) | UNIQUE, NOT NULL |
| Affiliation | VARCHAR(255) | NOT NULL         |
| user_id     | UUID         | nullable         |


 *email is needed because using the assignment table we will determine who to send notification emails*
### papers_local (replicated from team3)
| Column        | Type         | Constraints            |
| ------------- | ------------ | ---------------------- |
| paper_id      | UUID         | PK, NOT NULL, paper id |
| conference_id | UUID         | NOT NULL               |
| title         | VARCHAR(512) | NOT NULL               |
| status        | VARCHAR(32)  | NOT NULL               |
### paper authors (replicated from team 3 )

| column    | type | constraints        |
| --------- | ---- | ------------------ |
| id        | UUID | PK                 |
| paper_id  | UUId | from papers local  |
| author_id | UUID | from users local   |

check_local (replicated from team 5 )

| Column               | Type         | Constraints            |
| -------------------- | ------------ | ---------------------- |
| paper_id             | UUID         | PK, NOT NULL, paper id |
| conference_id        | UUID         | NOT NULL               |
| copy_checker_status  | VARCHAR(512) | nullable               |
| self_referral_status | VARCHAR(32)  | Nullable               |

### assignments
| Column        | Type        | Constraints                                                                       |
| ------------- | ----------- | --------------------------------------------------------------------------------- |
| id            | UUID        | PK, NOT NULL                                                                      |
| paper_id      | UUID        | Logical FK → papers_local.id, NOT NULL                                            |
| reviewer_id   | UUID        | Logical FK → users_local.id, NOT NULL                                             |
| status        | VARCHAR(32) | ENUM: ASSIGNED, PENDING, REVIEW_SUBMITTED, COMPLETED — NOT NULL, default ASSIGNED |
| deadline      | TIMESTAMP   | Not null                                                                          |


### reviews
| Column         | Type        | Constraints                                        |
| -------------- | ----------- | -------------------------------------------------- |
| assignment_id  | UUID        | FK → assignments.id, NOT NULL, PK                  |
| score          | INT         | NOT NULL                                           |
| confidence     | VARCHAR(32) | ENUM: LOW, MEDIUM, HIGH — nullable                 |
| recommendation | VARCHAR(32) | ENUM: ACCEPT, REJECT, REVISION_REQUIRED — NOT NULL |
| Remarks        | Text        | Not null                                           |




### Relations
- papers_local (1) → assignments (N)
- users_local (1) → assignments (N) — reviewer
- assignments (1) → reviews (1)
- papers_local (N) ↔ assingnments while computing conflict of interest using paper_authors and users table 



---

###  team 5: Copy checkers and self referral checks 

papers_local(replicated from team 3 )

| column   | type           | constraints      |
| -------- | -------------- | ---------------- |
| paper_id | UUID           | PK               |
| file_url | varchar (1024) | link to the pdf  |



| Column                      | Type          | Constraints                    |
| --------------------------- | ------------- | ------------------------------ |
| paper_id                    | UUID          | PK, NOT NULL, paper id         |
| copy_checker_status         | VARCHAR(512)  | nullable                       |
| self_referral_status        | VARCHAR(32)   | Nullable                       |
| link_to_copy_checker_report | varchar(1024) | we will be using turnitin api  |
