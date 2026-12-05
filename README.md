# CrisisSync-System

Group 17 — 61756 Engineering Methods for Software Systems Development, Braude College.

## Project structure

Maven multi-module project (the structure recommended in Exercise 5):

| Module | Packages | Depends on |
|---|---|---|
| `braude-ocsf-plus` | `ocsf.*`, `il.ac.braude.ocsfplus.*` (course framework, do not edit) | — |
| `crisissync-common` | `common.entity`, `common.protocol` | — |
| `crisissync-server` | `server.boundary`, `server.control`, `server.dao` | ocsf-plus, common, MySQL Connector/J |
| `crisissync-client` | `client.boundary`, `client.control` | ocsf-plus, common |

Only `crisissync-server` depends on MySQL. JavaFX comes from BellSoft Liberica Full JDK 25.

## Build

Requires BellSoft Liberica Full JDK 25. In IntelliJ: Maven tool window → `crisissync-parent` → Lifecycle → `package`.
From a terminal in the repository root:

```
mvn clean package
```

Output:

- `crisissync-server/target/G17_Prototype_Server.jar`
- `crisissync-client/target/G17_Prototype_Client.jar`

## Run

```
java -jar crisissync-server/target/G17_Prototype_Server.jar [port]
java -jar crisissync-client/target/G17_Prototype_Client.jar
```

## Database

Run `crisissync_proto.sql` in MySQL Workbench (or the IntelliJ Database console) on the server computer before starting the server.
