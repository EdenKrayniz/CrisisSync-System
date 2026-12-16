# CrisisSync - Sprint Backlog

**Course:** 61756 - Software Engineering Methods
**Institution:** ORT Braude College
**Academic Year:** 2026-2027

## Group Information
- Group Number: 17
- Team Member 1:
    - Name: Joe Abou Ghannam
    - Student ID: 322470998
    - Academic Email: joe.abou.ghannam@e.braude.ac.il
- Team Member 2:
    - Name: Eden Krainits
    - Student ID: 211589742
    - Academic Email: eden.krainits@e.braude.ac.il 
- Team Member 3:
    - Name: Dvir Klein
    - Student ID: 318931169
    - Academic Email: dvir.klein@e.braude.ac.il
- Team Member 4:
    - Name: Moshe Ben Shabat
    - Student ID: 206394793
    - Academic Email: moshe.ben.shabat@e.braude.ac.il

---

## Team Roles and Responsibilities

| Team Member | Scrum Role | Primary Responsibilities |
|---|---|---|
| Eden Krainits | Product Owner | Requirements, backlog prioritization, activity and class diagrams, OCSF server, broadcast and server monitor UI |
| Moshe Ben Shabat | Scrum Master | Team coordination, package and SLA sequence diagrams, database, integration testing and documentation |
| Dvir Klein | Developer | Class, package and sequence diagrams, Java infrastructure, communication protocol, data access and concurrency |
| Joe Abou Ghannam | Developer | Activity and class diagrams, system design, OCSF client, JavaFX client UI and testing |

### Flexible Task Assignment

All team members actively participate in development.
Task assignments may change according to team availability,
project progress, dependencies and technical needs.

Primary responsibilities are not exclusive.
Team members collaborate, review each other's work,
and assist with tasks when necessary.

---

## Product Backlog

The Product Backlog contains the design, development,
integration, testing and documentation tasks required
for the CrisisSync system.

### Assignment 2 - Design and Prototype

| Issue | Task |
|---|---|
| #1 | Define team roles and responsibilities |
| #2 | Configure Git repository and .gitignore |
| #3 | Create Package Diagram |
| #4 | Create Activity Diagram - Resource Reservation |
| #5 | Create Activity Diagram - SLA Reports |
| #6 | Create MySQL database and Equipment table |
| #7 | Create IntelliJ project skeleton |
| #8 | Define Equipment entity and message protocol |
| #9 | Create ECB Class Diagram |
| #10 | Design Strategy pattern for resource allocation |
| #11 | Implement EquipmentDAO and optimistic locking |
| #12 | Implement OCSF server and broadcast |
| #13 | Implement Server Monitor UI |
| #14 | Implement OCSF client and login screen |
| #15 | Implement client equipment management screen |
| #16 | Perform client-server integration testing |
| #17 | Perform concurrent reservation testing |
| #18 | Build executable Server and Client JAR files |
| #19 | Perform distributed system rehearsal |
| #20 | Create Sequence Diagram - Resource Reservation |
| #21 | Create Sequence Diagram - SLA Reports |
| #22 | Verify model-code consistency |
| #23 | Create SPRINT_BACKLOG.md |
| #24 | Create ARCHITECTURE.md |
| #25 | Perform team code walkthrough |
| #26 | Prepare submission package |
| #48 | Add Fork/Join to SLA Activity Diagram |
| #49 | Finalize sprint statuses and responsibility table |
| #50 | Rebuild and test final Server and Client JAR files |

### Assignment 3 - Planned System Development

| ID | Task | Related Use Cases |
|---|---|---|
| PB-27 | Implement authentication | UC-01 |
| PB-28 | Implement accounts and permissions management | UC-02 |
| PB-29 | Implement initial data loading | UC-03 |
| PB-30 | Implement event history and audit log | UC-04 |
| PB-31 | Implement reporting and SLA calculations | UC-05, UC-06, UC-07, UC-08 |
| PB-32 | Implement equipment maintenance and transfers | UC-09, UC-10 |
| PB-33 | Implement crew availability management | UC-11, UC-26 |
| PB-34 | Implement event creation | UC-12 |
| PB-35 | Implement task tree and dependency management | UC-13, UC-14, UC-15, UC-28 |
| PB-36 | Implement atomic resource reservation and failure handling | UC-16, UC-29 |
| PB-37 | Implement automatic resource allocation strategies | UC-17, UC-30 |
| PB-38 | Implement faulty equipment replacement | UC-18 |
| PB-39 | Implement task and event cancellation | UC-19, UC-20, UC-31 |
| PB-40 | Implement event closure and billing settlement | UC-21, UC-22, UC-32 |
| PB-41 | Implement real-time event tracking | UC-23 |
| PB-42 | Implement task completion and resource release | UC-24 |
| PB-43 | Implement equipment fault reporting | UC-25 |
| PB-44 | Implement assigned task details | UC-27 |
| PB-45 | Execute functional acceptance tests | FR-01 to FR-07 |
| PB-46 | Execute performance, security, reliability and usability tests | NFR-01 to NFR-04 |

The Assignment 3 backlog is a preliminary development
plan derived from the approved requirements and use
case specifications. It will be refined as the
project progresses.

---

## Sprint Backlog

### Planning and Status Policy

Each sprint lasts one week.

The backlog follows the four-sprint structure described
in the assignment instructions. The grading table refers
to five sprints, but no clarification has been received.

Task assignments are flexible and may be adjusted
according to team availability, progress and dependencies.

The first two sprints were reconstructed retrospectively
from the assignment guidelines and GitHub history.

Hour estimates are planning estimates, not actual
recorded working hours.

Owners without an official GitHub assignment are
proposed and subject to team confirmation.

During an active sprint, tasks may be marked as
Planned or In Progress.

At the end of each sprint, every task is marked
as Done or Carried over.

Status snapshot: 16-12-2026.

### Sprint 1: November 20 - November 26, 2026

**Sprint Goal:** Define the layered architecture
and create the initial activity and package diagrams.

| Issue | Task | Owner | Estimated Hours | Status |
|---|---|---|---:|---|
| #3 | Package Diagram | Moshe | 3 | Carried over |
| #4 | Resource Reservation Activity Diagram | Eden & Joe | 4 | Carried over |
| #5 | SLA Activity Diagram | Eden & Joe | 4 | Carried over |

**Sprint Review:**

No completion of these tasks was recorded in GitHub
during this sprint. The tasks were carried forward.

### Sprint 2: November 27 - December 3, 2026

**Sprint Goal:** Complete the system design,
ECB Class Diagram, Strategy pattern and sequence diagrams.

| Issue | Task | Owner | Estimated Hours | Status |
|---|---|---|---:|---|
| #2 | Git repository configuration | Eden | 1 | Done |
| #3 | Package Diagram | Moshe | 3 | Carried over |
| #4 | Resource Reservation Activity Diagram | Eden & Joe | 4 | Done |
| #5 | SLA Activity Diagram | Eden & Joe | 4 | Carried over |
| #9 | ECB Class Diagram | Eden & Joe | 8 | Carried over |
| #10 | Strategy Design Pattern | Eden & Joe | 3 | Carried over |
| #20 | Resource Reservation Sequence Diagram | Dvir | 4 | Carried over |
| #21 | SLA Sequence Diagram | Moshe | 4 | Carried over |

**Sprint Review:**

The Git repository configuration and the first
Activity Diagram were completed.

The remaining design tasks were carried forward.

### Sprint 3: December 4 - December 10, 2026

**Sprint Goal:** Complete the remaining architectural
design and establish the distributed prototype,
including database access, OCSF communication
and optimistic locking.

| Issue | Task | Owner | Estimated Hours | Status |
|---|---|---|---:|---|
| #1 | Team roles and responsibilities | Moshe | 1 | Carried over |
| #3 | Package Diagram | Moshe | 3 | Done |
| #5 | SLA Activity Diagram | Eden & Joe | 4 | Done |
| #6 | MySQL database and Equipment table | Moshe | 2 | Done |
| #7 | IntelliJ project skeleton | Dvir | 3 | Done |
| #8 | Equipment entity and message protocol | Dvir | 2 | Done |
| #9 | ECB Class Diagram | Eden & Joe | 8 | Done |
| #10 | Strategy Design Pattern | Eden & Joe | 3 | Done |
| #11 | EquipmentDAO and optimistic locking | Dvir | 4 | Done |
| #12 | OCSF server and broadcast | Eden | 5 | Done |
| #13 | Server Monitor UI | Eden | 3 | Done |
| #14 | OCSF client and login screen | Joe | 4 | Done |
| #15 | Client equipment management screen | Joe | 5 | Done |
| #16 | Client-server integration testing | Moshe | 3 | Done |
| #17 | Concurrent reservation testing | Moshe | 3 | Done |
| #23 | Sprint Backlog documentation | Moshe | 3 | Done |

**Sprint Review:**

Sprint 3 was completed on December 10, 2026.

The distributed prototype was successfully integrated and tested.
Client-server communication, database access, equipment updates,
and optimistic locking were verified.

Concurrent reservation testing (#17), originally planned for
Sprint 4, was completed ahead of schedule.

The remaining work includes final diagram synchronization,
model-code consistency verification, JAR packaging,
and the full distributed system rehearsal.

### Sprint 4: December 11 - December 17, 2026

**Sprint Goal:** Complete the distributed prototype,
verify concurrency and model-code consistency,
and prepare Assignment 2 for submission.

| Issue | Task | Owner | Estimated Hours | Status |
|---|---|---|---:|---|
| #1 | Team roles and responsibilities | Moshe | 1 | Done |
| #18 | Build Server and Client JAR files | Eden & Dvir | 2 | Done |
| #19 | Distributed system rehearsal | Moshe | 3 | Carried over |
| #20 | Resource Reservation Sequence Diagram | Dvir | 4 | Done |
| #21 | SLA Sequence Diagram | Moshe & Dvir | 4 | Done |
| #22 | Model-code consistency check | Eden | 3 | Done |
| #24 | Architecture documentation | Moshe | 3 | Done |
| #25 | Team code walkthrough | Moshe | 3 | Carried over |
| #26 | Prepare submission package | Moshe | 2 | Done |
| #48 | SLA Activity Diagram Fork/Join | Eden & Joe | TBD | Not planned |
| #49 | Final sprint statuses and responsibility table | Moshe | TBD | Done |
| #50 | Rebuild and test final JAR files | Eden | TBD | Done |

**Sprint Review:**

The distributed prototype and both sequence diagrams were completed.
The SLA Activity Diagram remained unchanged following
the team's decision to close issue #48 as Not planned.
The final Server and Client JAR files were rebuilt and tested.

Model-code consistency verification and architecture
documentation were completed.
Team roles and responsibilities were finalized.
Submission packaging is scheduled for completion on December 16, 2026.

The distributed system rehearsal (#19) and team code
walkthrough (#25) were carried over to the defense
preparation scheduled for December 24, 2026.

---

## Backlog Maintenance

The Product Owner maintains the priorities
of the Product Backlog.

The Scrum Master facilitates sprint reviews
and coordination.

All team members are responsible for reporting
their progress and maintaining accurate task statuses.

The Sprint Backlog is reviewed at the end
of every sprint and synchronized with GitHub.