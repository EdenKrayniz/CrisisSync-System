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

The JARs need BellSoft Liberica Full JDK 25 (it includes JavaFX).
Check with `java --list-modules | grep javafx`.

### Server (one computer, with MySQL)

1. Run `crisissync_proto.sql` (see Database below).
2. Pass the MySQL password in the `DB_PASSWORD` environment variable, then start the server.
   `DB_USER` and `DB_URL` can override the defaults (`root`, `localhost:3306`).

macOS / Linux:

```
read -s DB_PASSWORD
export DB_PASSWORD
java -jar crisissync-server/target/G17_Prototype_Server.jar [port]
```

Windows (cmd):

```
set DB_PASSWORD=<password>
java -jar crisissync-server\target\G17_Prototype_Server.jar [port]
```

The default port is 5555. The Server Monitor window opens with the connected clients and the log.
On Windows, allow the firewall prompt the first time, otherwise clients cannot connect.

3. Find the server's IP address for the clients: `ipconfig getifaddr en0` (macOS) or `ipconfig` → IPv4 Address (Windows).

### Client (each of the 3 client computers)

```
java -jar crisissync-client/target/G17_Prototype_Client.jar
```

Enter the server's IP address and port 5555, then click Connect. On the server computer itself, use 127.0.0.1.
```

## Database

Run `crisissync_proto.sql` in MySQL Workbench (or the IntelliJ Database console) on the server computer before starting the server.
