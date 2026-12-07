# CrisisSync Architecture

Group 17, Assignment 2.

> Other sections (#24) are added by the team. This file currently contains the concurrency section.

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
while one user works on it, and every other request for that item waits.
This has two costs:
- **Waiting:** if the first user is slow, everyone else is blocked.
- **Deadlock risk:** if A locks item 101 and waits for 102 while B locks 102 and waits for 101,
  both wait forever until the database aborts one of them.

Optimistic locking holds no lock, so nobody waits and deadlock cannot happen.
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
- `ResourceController` turns `false` into `ResponseStatus.CONFLICT`, and `true` into `OK`
  plus an `EQUIPMENT_UPDATED` broadcast.
- `EquipmentDAOManualCheck` tests the three cases against the real database:
  A reserves with the current version → `true`; B reserves with the old version → `false`;
  reserving item 103 (OutOfService) with the correct version → `false`, row unchanged.
- `crisissync_proto.sql` resets the table (all versions = 1) before each test run.
- A load test with many simultaneous requests is planned in #17 to verify NFR-03.
