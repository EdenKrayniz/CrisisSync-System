# Shared Names — single source of truth

Every team member and every AI uses the names in this file.
When a name is added or changed, update this file **in the same commit**.

Lines marked **TO DECIDE** are open: the team decides them in the task named on the line.

## Packages

From Assignment 2 (Package Diagram section):

| Package | Contents |
|---|---|
| `client.boundary` | Client screens (JavaFX) |
| `client.control` | Client logic and the connection to the server (OCSF) |
| `common.entity` | Data classes shared by client and server |
| `common.protocol` | Messages between client and server |
| `server.boundary` | Server Monitor UI (JavaFX) |
| `server.control` | Server logic (OCSF server) |
| `server.dao` | Database access (JDBC) |

Infrastructure: `javafx`, `ocsf`, `jdbc`.

- **DECIDED (#3 Package Diagram):** The Server Monitor UI (JavaFX) is located in `server.boundary`.

## Classes

Fill in during **#9 Class Diagram**. Every prototype class must appear here and in the Class Diagram with the same name.

| Class | Stereotype | Package | Notes |
|---|---|---|---|
| `Equipment` | entity | `common.entity` | One row of the `Equipment` table; `Serializable` (#8) |
| `EquipmentStatus` | enum | `common.entity` | `Available`, `Reserved`, `OutOfService` — same text as the `status` column (#8) |
| `EquipmentType` | enum | `common.entity` | `Ambulance`, `FireTruck`, `Bulldozer`, `DecontaminationTent`, `Generator` — same text as the `equipment_type` column (#8) |
| `ClientResourceController` | control | `client.control` | `loadAllEquipment(): CompletableFuture<List<Equipment>>`, `updateEquipment(equipmentId, newStatus, stationId, expectedVersion): CompletableFuture<EquipmentUpdateResult>`. Extracts server response envelopes and forwards equipment updates through `setEquipmentUpdateListener(listener: Consumer<Equipment>)` (#15) |
| `EquipmentScreen` | boundary | `client.boundary` | Displays equipment, validates user input, shows update results and refreshes the table automatically through `Platform.runLater`. Preserves the selected equipment version for optimistic locking (#15) |
| `EquipmentUpdateResult` | enum | `client.control` | `SUCCESS`, `CONFLICT`, `FAILURE`. Represents the update result returned by `ClientResourceController` without exposing the communication protocol to the screen (#15) |
| `LoginScreen` | boundary | `client.boundary` | Creates the login view, validates connection details and establishes the server connection through `ClientUserController` on a background thread (#14, #15) |
| `MessageType` | enum | `common.protocol` | The action inside `MessageEnvelope`: 26 request actions (one per client-controller method that needs the server; `ClientReportController.selectReport` is local) + 3 pushes (`EQUIPMENT_UPDATED`, `CREW_UPDATED`, `EVENT_UPDATED`); full list in the Class Diagram (#9). The prototype uses `GET_ALL_EQUIPMENT`, `UPDATE_EQUIPMENT`, `EQUIPMENT_UPDATED` (#8) |
| `UpdateEquipmentRequest` | entity | `common.protocol` | Payload of `UPDATE_EQUIPMENT`: `equipmentId`, `newStatus`, `stationId`, `expectedVersion`; `Serializable` (#8, aligned with #9) |
| `MessageEnvelope` | entity | `il.ac.braude.ocsfplus.protocol` (course framework) | Every message between client and server; `ResponseStatus` `OK` / `CONFLICT` for answers (reused, not ours) |
| `EquipmentDAO` | control | `server.dao` | `findAll(): List<Equipment>`, `findById(equipmentId: int): Equipment`, `insert(item: Equipment)`, `updateIfVersionMatches(equipmentId: int, newStatus: EquipmentStatus, stationId: int, expectedVersion: int): boolean` — `true` = 1 row updated, `false` = conflict; reserving also needs status `Available` (#11) |
| `DatabaseConnector` | control | `server.dao` | `openConnection(): Connection`; attributes `url`, `username`; the password comes from the `DB_PASSWORD` environment variable (#11) |
| `AllocationStrategy` | control (abstract) | `server.control` | Strategy pattern: `rankCandidates(candidates: List<Resource>, event: EmergencyEvent): List<Resource>` (#9, #10) |
| `NearestResourceStrategy` | control | `server.control` | Concrete strategy: closest resources first (#9, #10) |
| `LeastUsedResourceStrategy` | control | `server.control` | Concrete strategy: least-used resources first (#9, #10) |
| `ReportScreen` | boundary | `client.boundary` | `showReports(reports: List<Report>)` shows the stored reports; `showReport(report: Report)` shows one (#9, #21) |
| `ClientReportController` | control | `client.control` | `selectReport(reportId: int)` picks a report from the list already loaded by `GET_REPORTS` — local, no server call (#9, #21) |
| `EmergencyEvent` | entity | `common.entity` | `handlingTime(): Duration` = from `openedAt` to the moment its last task reached a final state (latest `completedAt` or `cancelledAt` of its tasks), used by the SLA report (UC-07, FR-06). `elapsedTime()` is the live time for the timeline (#9, #21) |
| `EventDAO` | control | `server.dao` | `findCompletedInMonth(month: YearMonth)` returns events that are not cancelled, have at least one task, and whose last task reached a final state (`Completed` or `Cancelled`) in that month (UC-07, FR-06) (#9, #21) |
| `Task` | entity | `common.entity` | `cancelledAt: LocalDateTime [0..1]` is set when the task is cancelled, so a cancelled last task still gives the event its end time (#9, #21) |
| `SlaReport` | entity | `common.entity` | No `note` field. A type with no completed events has no entry in `averageTimeByEventType`; an empty map = no completed events in the month. `ReportScreen.showReport` then shows the note "No completed events" (UC-07 2.a, TC-09) (#9, #21) |
| `AuditLogController` | control | `server.control` | `record(action, userId, eventId, details)` for user actions; `recordSystemAction(action: AuditAction, details: String)` for actions with no user (the month-end reports). So `AuditLogEntry` → `User` is `0..1` (UC-08 2.a, 3.a) (#9, #21) |
| `AuditAction` | enum | `common.entity` | Adds `ReportGenerationFailed`: written when one monthly report fails; the other report is still generated (UC-08 2.a, 3.a) (#9, #21) |
| `EventStatusScreen` | boundary | `client.boundary` | Reservation (#20): `onReservePackage()` and `onConfirmReservation()` call the controller; the screen then shows the result itself with `showReservationOptions(requiredPackage, availableResources)`, `showMissingItems(items)`, `showConfirmation(message)`, `showConflict(message)` |
| `ClientTaskController` | control | `client.control` | `cancelTask(taskId)` and `reportCompletion(taskId)` return `CompletableFuture<List<String>>` (empty list = success) to the screen (#20, sequence scenarios c and d) |
| `ClientReservationController` | control | `client.control` | Returns results to the screen and never calls it (one direction, #20): `loadReservationOptions(taskId): CompletableFuture<List<Resource>>` sends `GET_RESERVATION_OPTIONS`; `checkSelection(taskId, resourceIds): List<String>` runs `ResourcePackage.findMissingItems` locally; `reservePackage(taskId, resourceIds): CompletableFuture<List<String>>` sends `RESERVE_PACKAGE` (empty list = success) |
| `ReservationController` | control | `server.control` | `getReservationOptions(taskId): List<Resource>` = available resources matching the task's package; `validateSelection(taskId, resourceIds): List<String>` checks type and quantity only (non-empty → `BAD_REQUEST`); `reservePackage(taskId, resourceIds): List<String>` = failures from the DAO (empty = success, non-empty → `CONFLICT`) (#20) |
| `ReservationDAO` | control | `server.dao` | `reserveAllOrNothing(taskId, commanderId, resourceIds): List<String>` — one transaction: task first (`state = 'Ready'`), then resources in the fixed order (crew, then equipment, ascending id) with `status = 'Available'` and `version + 1`; on success also inserts the `Reservation` rows and the `ResourcesReserved` audit entry. Empty list = success. A retry for a task that is already Active with exactly these resources returns an empty list (#20) |
| `ResourcePackage` | entity | `common.entity` | `findMissingItems(selected: List<Resource>): List<String>` — one resource per item, exactly one Field Commander, no resource twice, nothing extra. Empty list = valid. Used by both client and server (#20) |
| `ResourceController` | control | `server.control` | `getResources(resourceIds): List<Resource>` loads resources by id whatever their status, for `validateSelection` (#20); `getEquipment(equipmentId): Equipment` re-reads one item after a successful `updateEquipment`, so the server can push it (#12) |
| `TaskController` / `TaskDAO` | control | `server.control` / `server.dao` | `getTask(taskId): Task` / `findById(taskId): Task` (#20) |
| `AuditAction` | enum | `common.entity` | Adds `ResourcesReserved` (UC-16 step 4) (#20) |
| `ServerLauncher` | control | `server.control` | `createServer(port): CrisisSyncServer` builds the server with its controller and DAO; `ServerApp` calls it. **DECIDED (#18):** the JAR entry points are `server.boundary.ServerApp` and `client.boundary.ClientApp` (they open the windows); the skeleton `ClientLauncher` was removed. |
| `ServerActivityListener` | control | `server.control` | Abstract listener: `showClientConnected(clientId, ip, hostName)`, `showClientDisconnected(clientId)`, `appendLog(line)`. `CrisisSyncServer.setListener(...)` reports to it and `ServerMonitorScreen` extends it, so the server never depends on the screen (#13). |
| Prototype subset | — | `client.control`, `client.boundary` | The Class Diagram models the full system. The prototype implements only the connection part of the login: `logIn(host, port): String` (no username or password yet) and `showMainScreen()` opens the Equipment screen (no role yet). The full signatures stay in the diagram for Assignment 3. |
| `ClientApp` / `ServerApp` | boundary | `client.boundary` / `server.boundary` | The JavaFX `Application` classes. They open the windows, so they are boundary. A screen switches screens by calling `ClientApp.showMainScreen(role)` / `showEventStatus(eventId)` itself; controllers never switch screens. |
| One-way rule (no package cycle) | — | `client.control`, `server.control` | A control class never imports a `*.boundary` class. Client controllers return `CompletableFuture<...>` (or a plain result) and the screen calls its own `show...`; pushes reach screens through listeners (`CrisisSyncClient.onPush`). On the server, `CrisisSyncServer` reports to `ServerMonitorScreen` through a listener interface that the screen implements (#13). |

- **DECIDED (#15):** Client controllers extract data and interpret response statuses from `MessageEnvelope`. Client screens receive application-level data and results, without importing `common.protocol` or OCSF+ protocol classes. Screens are responsible for input validation and displaying user-friendly messages.

## Enums and fixed values

From Assignment 1 (`use-case-specifications.md`) and the project story:

| Name | Values |
|---|---|
| Task state | Blocked, Ready, Active, Completed, Cancelled |
| Event state | Open, Closed, Cancelled |
| Crew member status | Available, Reserved, Unavailable |
| Equipment status (full system) | Available, Reserved, Faulty / In Maintenance |
| Event type | Building collapse, Fire, Road accident, Hazardous materials leak, Natural disaster |
| User role (actors) | System Administrator, Logistics & Resources Officer, Dispatcher, Field Commander, Field Crew Member |

From Assignment 2 (prototype database):

| Name | Values |
|---|---|
| Equipment status (prototype) | Available, Reserved, OutOfService |
| Equipment type (prototype) | Ambulance, FireTruck, Bulldozer, DecontaminationTent, Generator |

- **DECIDED (#9 Class Diagram):** one name for both. `EquipmentStatus` is `Available`, `Reserved`, `OutOfService` in the model and in the prototype ("Faulty / In Maintenance" = `OutOfService`).

## Prototype database

Schema `crisissync_proto`, table `Equipment`:

| Column | Type |
|---|---|
| `equipment_id` | INT, primary key |
| `equipment_type` | VARCHAR(50) |
| `status` | VARCHAR(30) |
| `current_station_id` | INT |
| `engine_hours` | INT |
| `last_status_update` | DATETIME |
| `version` | INT, default 1 (optimistic locking) |

## Messages between client and server

**DECIDED (#8, aligned with the Class Diagram #9):** every message is the course `MessageEnvelope` (braude-ocsf-plus).
Its action is a `common.protocol.MessageType`. The server is `CrisisSyncServer extends EnhancedServer`.
The answer to a request comes back with the same action and a `ResponseStatus` (`OK` or `CONFLICT`).

| `MessageType` | Kind | Request payload | Answer |
|---|---|---|---|
| `GET_ALL_EQUIPMENT` | request, client → server | `null` | `OK` + `ArrayList<Equipment>` (all rows) |
| `UPDATE_EQUIPMENT` | request, client → server | `UpdateEquipmentRequest` (with the `expectedVersion` the client saw) | `OK` + the updated `Equipment`, or `CONFLICT` + reason |
| `EQUIPMENT_UPDATED` | push, server → all clients (`sendToAllClients`) | the updated `Equipment` | — |

- **DECIDED (#9):** the Class Diagram shows the full model (`Equipment` extends `Resource` and is linked to `Station`). The prototype code keeps a flat `Equipment` (`equipmentId`, `currentStationId`), the same as the table. This is a prototype simplification, to be explained in `ARCHITECTURE.md`.

## Files

| File | Name |
|---|---|
| Visual Paradigm model | `G17_Assignment2.vpp` |
| Server JAR | `G17_Prototype_Server.jar` |
| Client JAR | `G17_Prototype_Client.jar` |
| Submission archive | `G17_Assignment2.zip` |
| Diagrams | `diagrams/activity_reserve`, `diagrams/activity_sla`, `diagrams/class_diagram`, `diagrams/sequence_reserve`, `diagrams/sequence_sla`, `diagrams/package_diagram` (`.puml` + `.png`) |
| SQL script | `crisissync_proto.sql` |
| Documentation | `SPRINT_BACKLOG.md`, `ARCHITECTURE.md` |