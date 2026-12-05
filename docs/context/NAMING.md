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
| `Message` | entity | `common.protocol` | Envelope sent over OCSF: `type` + `payload`; `Serializable` (#8) |
| `MessageType` | enum | `common.protocol` | The six message types below (#8) |
| `EquipmentDAO` | control (DAO) | `server.dao` | `findAll(): List<Equipment>`, `findById(equipmentId: int): Equipment`, `update(changed: Equipment): boolean` — `true` = 1 row updated, `false` = version changed (conflict) (#11) |
| `DatabaseConfig` | control (DAO) | `server.dao` | MySQL URL, user and password; the password comes from the `DB_PASSWORD` environment variable (#11) |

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

- **TO DECIDE (#9 Class Diagram):** the full system uses "Faulty / In Maintenance" and the prototype uses "OutOfService". Decide whether the model uses one name for both.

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

**DECIDED (#8):** every message is a `common.protocol.Message` with a `MessageType` and a `payload`.
The receiver reads `getType()` and casts `getPayload()` according to this table.

| `MessageType` | Sent by | `payload` |
|---|---|---|
| `GET_ALL_EQUIPMENT` | client → server | `null` |
| `EQUIPMENT_LIST` | server → that client | `ArrayList<Equipment>` (all rows) |
| `UPDATE_EQUIPMENT` | client → server | `Equipment` with the new `status` and `currentStationId`, and the `version` the client saw |
| `UPDATE_OK` | server → that client | the updated `Equipment` (new `version`) |
| `CONFLICT` | server → that client | `String` reason |
| `EQUIPMENT_UPDATED` | server → all clients (`sendToAllClients`) | the updated `Equipment` |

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