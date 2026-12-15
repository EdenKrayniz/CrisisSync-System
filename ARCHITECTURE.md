# CrisisSync Architecture

**Course:** 61756 - Software Engineering Methods

**Institution:** ORT Braude College

**Academic Year:** 2026-2027

**Assignment:** 2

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

## System Diagrams

### Package Diagram

![Package Diagram](diagrams/package_diagram.png)

### Class Diagram

![Class Diagram](diagrams/class_diagram.png)

### Activity Diagram - Resource Reservation

![Resource Reservation Activity Diagram](diagrams/activity_reserve.png)

### Activity Diagram - SLA Reports

![SLA Activity Diagram](diagrams/activity_sla.png)

### Sequence Diagram - Resource Reservation

![Resource Reservation Sequence Diagram](diagrams/sequence_reserve.png)

### Sequence Diagram - SLA Reports

![SLA Sequence Diagram](diagrams/sequence_sla.png)

---

## Design Pattern: Strategy

The Strategy design pattern supports automatic resource allocation according to a criterion selected by the Dispatcher.

- **Context:** `ReservationController`
- **Abstract Strategy:** `AllocationStrategy`
- **Concrete Strategies:**
  - `NearestResourceStrategy` ranks available resources by proximity to the emergency event.
  - `LeastUsedResourceStrategy` ranks available resources by lowest utilization.

Each strategy defines its own ranking logic through the `rankCandidates(candidates, event)` method.

The `ReservationController` selects the appropriate strategy according to the requested criterion.

New allocation criteria can be introduced by extending `AllocationStrategy` and registering the new strategy using `registerStrategy()`, without modifying the existing `autoAllocate()` logic.

This design satisfies the project requirement for extensible automatic resource allocation.

---

## Concurrency: Preventing Double Reservations

### The Problem
Two Dispatchers may try to reserve the same ambulance at the same moment.
Both screens show it as Available, so both send a reservation request.
Without protection, both updates succeed and the ambulance is reserved twice
(a lost update caused by a race condition). NFR-03 requires zero double reservations.

### The Solution: Optimistic Locking
Each Equipment row has a `version` column. The client sends the version it saw,
and the server runs a single conditional update:

```sql
UPDATE Equipment
SET status = ?, current_station_id = ?, last_status_update = NOW(), version = version + 1
WHERE equipment_id = ? AND version = ? AND (? <> 'Reserved' OR status = 'Available')
```

If exactly one row is updated, the change succeeded. If zero rows are updated,
someone changed the item first, and the request is rejected.
The check and the write happen in one statement, which the database executes atomically,
so no other request can slip in between them. A separate SELECT followed by an UPDATE
would leave that gap open. No row is locked while the user is working.

### Two Checks, Two Purposes
The WHERE clause contains two conditions, and each one protects against a different problem:

| Condition | Protects against | Example |
|---|---|---|
| `version = ?` | Acting on stale data: the item changed after the client loaded it | B clicks "Reserve" without knowing that A has just reserved the ambulance |
| `status = 'Available'` (only when reserving) | Breaking a business rule, even with fresh data | B refreshes, sees the ambulance at version 2 as Reserved, and still tries to reserve it |

The version check alone is not enough: after a refresh the client holds the current version,
so the version matches. The status check is what stops a second reservation of an item that is not Available.
It applies only to reservations, so other updates (for example, returning an item to service) are not blocked by it.

### Why Optimistic and Not Pessimistic
With pessimistic locking (for example `SELECT ... FOR UPDATE`), the row is locked
until the transaction ends, and competing updates may wait for the lock.
This has two costs:
- **Waiting:** if the first user is slow, everyone else is blocked.
- **Deadlock risk:** if A locks item 101 and waits for 102 while B locks 102 and waits for 101,
  both wait forever until the database aborts one of them.

Optimistic locking holds no database lock while the user works. The conditional UPDATE may briefly acquire a row lock, but it reduces lock duration and contention.
(Reserving a whole package updates several rows in one transaction; see "Reserving a Package" below for how deadlock is prevented there.)
Its cost is that the losing request must be retried. In our system that cost is low:
two Dispatchers clicking the same item in the same second is rare,
and when it happens the second one only needs to refresh and choose another resource.

### What the Client Sees
When the DAO returns `false`, the server answers the request with
`ResponseStatus.CONFLICT`, sent only to the client that made the request.
The screen tells the user that the item was changed by someone else and reloads it,
so the user sees the current status and version and can choose again.
When the update succeeds, the server answers `OK` with the updated item and also
pushes `EQUIPMENT_UPDATED` to all connected clients, so every screen shows the new status
(NFR-01: within 2 seconds).

### Where in the Code and How We Tested It
- `EquipmentDAO.updateIfVersionMatches(equipmentId, newStatus, stationId, expectedVersion)`
  runs the conditional UPDATE and returns `true` if one row was updated, `false` on conflict.
- `ResourceController.updateEquipment()` delegates the update to `EquipmentDAO` and returns the boolean result to the server request-handling layer.
- `EquipmentDAOManualCheck` tests the three cases against the real database:
  A reserves with the current version → `true`; B reserves with the old version → `false`;
  reserving item 103 (OutOfService) with the correct version → `false`, row unchanged.
- `crisissync_proto.sql` resets the table (all versions = 1) before each test run.
- Integration testing (#16) was completed successfully. Client-server communication, equipment retrieval, equipment updates, and MySQL persistence were verified.
- Concurrent reservation testing (#17) was completed successfully using three client instances on a single computer.
    - All three clients attempted to reserve equipment 101 using version 1.
    - CLIENT-3 succeeded, reserving the equipment for station 2.
    - CLIENT-1 and CLIENT-2 received CONFLICT responses.
    - All three clients displayed the same updated equipment state.
    - MySQL confirmed the Reserved status, station ID 2, and version 2.
    - Client disconnection and reconnection were verified in the Server Monitor.
- Large-scale load testing for NFR-03 remains planned and has not yet been performed.

## Reserving a Package (several resources at once)

This section describes the full-system design. The current prototype implements single-equipment updates through EquipmentDAO.

A package (for example ambulance + fire truck + one Field Commander) must be reserved **all or nothing** (UC-16 step 4).
This is a different problem from updating one item, so it uses a short transaction instead of a single statement.
The full flow is in `diagrams/sequence_reserve.puml`.

### How it works
`ReservationDAO.reserveAllOrNothing(taskId, commanderId, resourceIds)` runs one transaction:

1. `UPDATE Task SET state = 'Active', commander_id = ?, activated_at = NOW() WHERE task_id = ? AND state = 'Ready'`
   — the task first. 0 rows means the task is no longer Ready (cancelled, blocked, or another Dispatcher reserved it).
2. For each resource, in a fixed order:
   `UPDATE Resource SET status = 'Reserved', version = version + 1 WHERE resource_id = ? AND status = 'Available'`.
   0 rows means the resource is no longer available.
3. Every 0-row update is added to a list of failures. All rows are checked, so the Dispatcher learns every problem at once.
4. If the list is empty: `INSERT` one `Reservation` row per resource and the audit entry (`ResourcesReserved`), then `COMMIT`.
   Otherwise `ROLLBACK`: nothing is reserved and the task stays Ready.

The method returns the list of failures. An empty list means success.

### Design decisions
| Decision | Why |
|---|---|
| Task, resources, `Reservation` rows and audit entry in **one transaction** | A crash between them can never leave reserved resources for a Ready task, or a reservation without its record. |
| The **task is updated first**, with `state = 'Ready'` | Two Dispatchers reserving different resources for the same task: the second fails. A double-clicked confirmation or a retry after a lost answer must not create a duplicate reservation. |
| **Fixed lock order**: task, then crew members, then equipment, by ascending id | Each `UPDATE` keeps its row lock until `COMMIT`/`ROLLBACK`. If two transactions lock the same rows in different orders, each waits for the other (deadlock). A consistent lock order prevents circular waits between transactions that follow the same order and reduces deadlock risk. Resource ids are unique across crew and equipment (`Resource.resourceId`). |
| Check `status = 'Available'`, not `version` | For a reservation the only question is "is it free now?". A version check would also reject reservations after an unrelated change (for example engine hours). The window is small, because the options are loaded fresh from the server each time the Dispatcher opens the selection. |
| The reservation still **increments `version`** | A Logistics Officer with a stale screen cannot then move or edit a reserved item: his `UPDATE_EQUIPMENT` fails with CONFLICT. |
| Validation of type and quantity runs **before** the transaction, availability **inside** it | `validateSelection` loads the selected resources by id and checks them against the package (`ResourcePackage.findMissingItems`) → `BAD_REQUEST`. Availability is decided only by the DAO, so a race is always reported as `CONFLICT`, never as a client error. |
| The same rule runs on the client first | Instant feedback for an incomplete selection, without a server call; the server still re-checks, because the client is never trusted. |

## Rules for Every Operation That Changes a Task or a Resource

Reserving, cancelling a task or an event, completing a task, replacing equipment, reporting a fault and updating equipment
all change the same rows. To keep every pair of them safe when they run at the same time, each one must:

1. **Check and write in the same statement** (`UPDATE ... WHERE <condition>`), never a `SELECT` followed by an `UPDATE`.
   An `UPDATE` reads the latest committed row (current read), even under MySQL's default `REPEATABLE READ`.
2. **Lock in the global order**: tasks, then crew members, then equipment, each by ascending id.
3. **Increment `version`** of every resource it changes.
4. **Keep the transaction short**: it never waits for a user.
5. Set a short `innodb_lock_wait_timeout` for these transactions (for example 3 seconds instead of the default 50).
6. **Always call `rollback()` in a `finally` block** when anything fails, and answer `CONFLICT` for a deadlock (1213) or a lock wait timeout (1205).

Known open point (outside #20): closing an event checks "all tasks are final" and then closes it in two statements.
A task added at the same moment can be left inside a closed event. It should follow rule 1.

## Evidence: Locking Tested on MySQL

`crisissync-server/src/test/java/server/dao/LockingExperiments.java` runs five experiments against the prototype
database (`crisissync_proto`, InnoDB, default `REPEATABLE READ`). Each JDBC connection plays one Dispatcher.
It is not part of the JAR; run it from IntelliJ with `DB_PASSWORD` set, like `EquipmentDAOManualCheck`.
Result on 2026-12-07: **5 of 5 behaved as expected.**

| # | Experiment | Result |
|---|---|---|
| 1 | One package = 101 (Available) + 103 (OutOfService) in one transaction | 101 updated, 103 updated 0 rows → `ROLLBACK`. 101 was Available again: no half package. |
| 2 | A reads 101, B reserves it and commits, A reads again, then A runs the conditional `UPDATE` | A's second `SELECT` still showed Available (old snapshot); A's `UPDATE ... WHERE status = 'Available'` updated **0 rows**. A `SELECT` can be stale; the conditional `UPDATE` cannot. |
| 3 | Opposite order: A locks 101 then 102, B locks 102 then 101 | B got **`1213 Deadlock`** after 30 ms; MySQL rolled back B, and A received 102. |
| 4 | Same ascending order: both start with 101 | **No deadlock.** B waited about 0.5 s in line, then updated **0 rows** (101 already Reserved) → "no longer available". |
| 5 | `innodb_lock_wait_timeout = 3` | B got **`1205 Lock wait timeout`** after 3.0 s. A third connection was still blocked on 102: **B kept its earlier lock**. After `B.rollback()`, 102 was free at once (1 ms). This is why rule 6 requires `rollback()` in `finally`. |

## Concurrency Test Plan (for the implementation)

| # | Scenario | Expected | Mechanism |
|---|---|---|---|
| 1 | Two Dispatchers reserve the same resource | One succeeds, the other gets CONFLICT naming it | `status = 'Available'` |
| 2 | Two Dispatchers reserve for the same task | One succeeds, the other gets "task no longer Ready" | Task updated first |
| 3 | Overlapping packages in opposite orders (2 or 3 users) | No deadlock; the later ones get CONFLICT | Fixed lock order |
| 4 | A resource is marked faulty / a crew member leaves the shift during selection | Reservation fails with CONFLICT | `status = 'Available'` |
| 5 | The task or the whole event is cancelled during selection | "task no longer Ready"; or, if the reservation won, the cancellation releases it | Task updated first, fixed order |
| 6 | Logistics updates a reserved item from a stale screen | CONFLICT for the Logistics Officer | `version` incremented by the reservation |
| 7 | Incomplete selection, two commanders, the same resource twice | Rejected on the client; re-rejected on the server with BAD_REQUEST | `findMissingItems` |
| 8 | Server crash before / after COMMIT | Before: nothing saved. After: reservation remains saved, and a retry must not create a duplicate reservation | Transaction, task-state check |
| 9 | Double click on Confirm | One reservation only | Task updated first |
| 10 | 100 simultaneous requests for one resource, 1000 times (NFR-03) | Zero double and zero partial reservations | All of the above (planned, not yet tested) |

---

## AI Tools Disclosure

In line with the course AI policy, each team member lists the AI tools they used and how.
Every submitted artifact was reviewed by its owner, who can explain and justify it.

| Team Member | Tool | How it was used |
|---|---|---|
| Dvir Klein | Claude (Anthropic) | Reviewing the class, package and sequence diagrams against the code; checking PlantUML syntax; auditing the ECB layering (imports per layer); explaining optimistic locking and the race scenario for study; drafting team messages and step-by-step Visual Paradigm instructions. All changes were applied and verified by me (Maven build, running both JARs, race test). |
| Eden Krainits | Claude (Anthropic) | Step-by-step guidance while I wrote the OCSF server (`CrisisSyncServer`, `ResourceController`) and the Server Monitor UI (`ServerActivityListener`, `ServerMonitorScreen`, `ServerApp`): each class, method and name was explained before I typed it. Writing `RaceTestClient` (three concurrent clients reserving item 101), which I reviewed line by line and ran against MySQL. Explaining and checking the Maven build of both JARs (`clean` + `package`, shade, JAR content checks, running them from the terminal). Checking the repository against the Assignment 2 requirements and organizing the GitHub issues, labels and milestones. I tested every change and can explain all of my code. |
| Joe Abou Ghannam | ChatGPT (OpenAI) | Assisting with the design and refinement of activity and class diagrams; generating and reviewing PlantUML code; checking consistency between system requirements, use cases, UML diagrams and Java implementation; verifying the optimistic locking mechanism; providing step-by-step guidance for Visual Paradigm, Git and Maven; assisting with building, running and testing JAR files; and explaining architectural decisions and technical concepts. All AI suggestions were reviewed, and changes were applied and verified by me. |
| Moshe Ben Shabat | ChatGPT (OpenAI) | Understanding assignment requirements and software engineering concepts; designing, reviewing and refining UML diagrams; assisting with PlantUML syntax and diagram consistency; supporting code development, debugging and concurrency testing; reviewing consistency between the system architecture, class diagrams, sequence diagrams and source code; and assisting with technical documentation and GitHub task management. AI-generated suggestions were reviewed and adapted as needed. I take responsibility for the submitted work, technical decisions and understanding of the system. |
