
## Conference Management System (CMS)
**Module Documentation**


1. Registration Module
Purpose
The Registration Module enables any individual, irrespective of their intended role in the conference, to create and activate an account in the system.
Functionalities
    • Account Creation: Any user (author, reviewer, chair, or PC chair) must create an account to access the system.
    • Email Verification: Upon successful registration, the system sends a verification email to validate the user’s email address.
    • Automatic Redirection: After first-time registration and verification, the user is redirected directly to the system without requiring an additional login.

2. Profile Module
Purpose
The Profile Module maintains user identity, role-related information, and participation history across conferences.
Functionalities
    • Personal Information:
        ◦ Full name
        ◦ Email address (verified and non-editable)
        ◦ Affiliation / Institution
        ◦ Country
        ◦ Contact details (optional)
    • User History:
        ◦ Conferences created by the user
        ◦ Conferences participated in as an author
        ◦ Conferences participated in as a reviewer
    • Notifications:
        ◦ Invitations to act as Reviewer or PC Chair
        ◦ System alerts related to conferences and deadlines

3. Homepage Module
Purpose
The Homepage acts as the main dashboard and entry point after login.
Functionalities
    • Conference Banner: Displays an attractive virtual banner containing key conference information.
    • Ongoing and Upcoming Conferences: Lists currently active and future conferences.
    • Notification Panel: Shows invitations, announcements, and alerts.

4. Conference Module
Purpose
This module presents detailed information about individual conferences.
Functionalities
    • Conference name and description
    • Organizer details
    • Conference dates and important deadlines
    • Review period information
    • Option to join the conference as an author

5. Author / Submission Module
Purpose
The Author Module allows authors to submit and manage research papers.
Functionalities
    • Paper Submission:
        ◦ Paper title
        ◦ Author(s) name(s)
        ◦ Abstract
        ◦ Paper file upload
        ◦ Submission type (Single-blind / Double-blind)
    • Paper Status Tracking:
        ◦ Submitted for review
        ◦ Under review
        ◦ Accepted
        ◦ Rejected
    • Editing Policy:
        ◦ Paper editing is disabled once the review process begins.

6. Conference Creation (CFP Module)
Purpose
This module enables authorized users (Chair / PC Chair) to create and configure a conference.
Functionalities
    • Conference type
    • Conference title
    • Start date and submission deadline
    • Venue
    • Research area (e.g., Computer Science, Physics)
    • Organizer / Institution name
    • Contact information
    • Additional notes and instructions
    • Payment configuration (based on number of papers, if applicable)

7. Reviewer Module
Purpose
The Reviewer Module allows reviewers to view assigned papers and submit reviews.
Functionalities
    • Reviewed Papers:
        ◦ Conference name
        ◦ Paper title
        ◦ Review deadline
    • Unreviewed Papers:
        ◦ Conference name
        ◦ Paper title
        ◦ Review status

8. Review Module
Purpose
This module supports the peer-review process.
Functionalities
    • Abstract and full paper access
    • Author identity visibility based on submission type
        ◦ Visible in single-blind review
        ◦ Hidden in double-blind review
    • Review evaluation:
        ◦ Score
        ◦ Recommendation (Accept / Reject / Strong Accept / Strong Reject)
        ◦ Reviewer confidence level

9. Chair Module
Purpose
The Chair Module provides administrative control over the conference.
Submodules
    • Reviewer and PC Chair Invitation:
        ◦ Invite via email, username, or Google Scholar ID
        ◦ Bulk upload reviewers using Excel/CSV
        ◦ Track invitation acceptance status
    • Conference Editing:
        ◦ Extend submission or review deadlines
        ◦ Update conference title, venue, and dates
        ◦ Notify authors and reviewers via email
    • Paper Assignment:
        ◦ Manual assignment based on expertise
        ◦ Automatic assignment with conflict and expertise checks

10. PC Chair Module
Purpose
The PC Chair assists the Chair in managing reviews and reviewer coordination.
Functionalities
    • Monitor review progress
    • Coordinate reviewer assignments
    • Assist in decision-making processes

11. Paper Management Module
Purpose
This module tracks the relationship between papers and reviewers.
Functionalities
    • View paper title, assigned reviewer(s), and review status
    • View reviewer-wise paper assignments and progress

12. Reminder and Notification Module
Purpose
This module ensures timely communication with authors and reviewers.
Functionalities
    • Email templates for reminders
    • Automatic and manual email sending options
    • Reviewer-wise summary:
        ◦ Assigned papers
        ◦ Review status
        ◦ Number of pending reviews
    • Paper status notifications (Accepted / Rejected)

13. Backend Support Modules
Components
    • Payment Module: Supports free and paid conferences
    • Email Service: Handles all system-generated emails
    • Conflict Resolution Module: Detects conflicts of interest
    • Flagging Module: Allows reporting of issues or inconsistencies


---

## Microservice Breakdown

The 13 modules above map onto the following backend microservices. Module 3 (Homepage) is treated as a frontend concern (Next.js), not a backend service.

### Strict breakdown — 9 backend microservices

| # | Microservice | Spec modules covered | Owns |
|---|---|---|---|
| 1 | **Identity** | 1 Registration, 2 Profile | Users, roles, verification tokens, profile data, participation history |
| 2 | **Conference** | 4 Conference, 6 Conference Creation (CFP), 9 Chair (edit) | Conferences, CFPs, deadlines, venue, research area |
| 3 | **Submission** | 5 Author / Submission | Papers, abstracts, PDF storage, single/double-blind metadata, paper status |
| 4 | **Assignment** | 9 Chair (invite + paper assignment), 13 Conflict Resolution | Invitations, reviewer↔paper assignments, COI detection, manual + auto assign |
| 5 | **Review** | 7 Reviewer dashboard, 8 Review, 11 Paper Management views | Reviews, scores, confidence, recommendations |
| 6 | **Decision / Workflow** | 10 PC Chair coordination, decision aggregation | Stateless. Aggregates reviews, suggests Accept/Reject/Revise. *Implemented today as the FastAPI service.* |
| 7 | **Notification** | 12 Reminder & Notification, 13 Email Service | Email templates, in-app notifications, reminders, status alerts |
| 8 | **Payment** | 13 Payment Module | Conference billing config, per-paper or flat fees, payment records |
| 9 | **Flagging / Moderation** | 13 Flagging Module | Issue reports, moderation queue |

Plus the **Frontend (Next.js)** covering module 3 Homepage (banner, listings, notification panel) — UI, not a backend microservice.

### Pragmatic small-team grouping — 5 services (MVP)

Nine services is too many for a small team. For the MVP, group correlated domains under a single owner:

| Service | Combines spec modules | Suggested owner |
|---|---|---|
| **Identity + Notifications** | 1, 2, 12, 13 Email | Both touch the User entity — one dev |
| **Conference + Payment** | 4, 6, 9 edit, 13 Payment | Chair-facing flows together |
| **Submission** | 5 | File handling specialist (PDF upload, storage) |
| **Assignment + Review + Decision** | 7, 8, 9 assign, 10, 11, 13 COI + FastAPI | Logic-dense; strongest dev |
| **Flagging** | 13 Flagging | Deferred to post-MVP |

So: **5 services to start, 9 once you scale.** This is roughly the EasyChair shape — they ship reminder, payment, and COI as distinct subsystems, but you don't need to start that way.

### Boundary rules to make the split actually hold

The current monolith (`backend-spring/`) already has packages aligned with the strict 9. To prepare for an eventual split into separate processes:

- **No JPA relationships across service boundaries.** Cross-service references must use IDs only — never `@ManyToOne` to an entity owned by another service.
- **Each service exposes a DTO; nobody imports another service's entity.**
- **DB tables are owned by exactly one service.** Today they share a schema; mark each table's owner in a comment so teams don't reach in.
- **The Decision / Workflow service (FastAPI) is already split out** — treat it as the reference for how the others should look post-split.

Today's load-bearing cross-service references that would need to become HTTP/gRPC calls:
- `Paper.createdBy` → Identity service
- `Paper.conference` → Conference service
- `Assignment.reviewer` → Identity service
- `Assignment.paper` → Submission service


