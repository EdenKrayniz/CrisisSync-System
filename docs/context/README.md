# AI Context — read this first

Every team member works with their own AI tool. To keep the model, the code and the documents consistent,
give your AI **the same context files** before every task.

## Files to give your AI before every task

1. `docs/context/README.md` — this file (project rules)
2. `docs/context/NAMING.md` — the shared names (packages, classes, enums, messages, files)
3. `REQUIREMENTS.md` — Assignment 1 requirements and acceptance tests (repository root)
4. `docs/context/use-case-specifications.md` — Assignment 1 use case specifications
5. The **Context files** section of your GitHub task — the extra files for that task

Also attach these two PDFs from Moodle (they are not stored here because the repository is public):

- The CrisisSync project story
- Assignment 2

## Rules every AI must follow (from Assignment 2)

General
- All text in the model, the code, the SQL and the documentation is in professional English.
- No class or entity named `System` appears in any diagram.
- Tools: Visual Paradigm 18.1, IntelliJ IDEA Ultimate, BellSoft Liberica Full JDK 25 LTS, MySQL, OCSF, GitHub.

Activity diagrams
- Swimlanes separate the external actors from the system's controller classes.
- Initial node, actions, Fork/Join for parallel actions, Decision with a `[guard]` on every exit, Merge, Activity Final.
- Built from the use case specifications: every step is an action, every extension is a Decision with a guard.

Class diagram (ECB)
- Every class is `<<entity>>`, `<<control>>` or `<<boundary>>`.
- Boundary classes talk only to control classes — never directly to entities or to the DAO layer.
- Several focused controllers on the client and on the server, not one super-controller.
- Business attributes and methods only (no empty constructors, getters, setters); enums for statuses and roles.
- The only arrow is inheritance (`--|>`). Association: solid line with a verb and multiplicity. Aggregation `o--`, composition `*--`.
- Shows the OCSF base classes (`AbstractServer`, `AbstractClient` / `ObservableClient`), the JavaFX layer and the DAO/JDBC layer.
- At least one design pattern (not Singleton), with a visible Note saying where it is and which requirement it serves.

Sequence diagrams
- Every lifeline is an instance of a class in the Class Diagram (`objectName : ClassType`).
- Every message matches a method in the target class exactly: same name, same parameters.
- ECB icons, focus of control, `<<create>>` arrows, `alt` / `opt` / `loop` frames.

Package diagram
- Layered architecture, no cyclic dependencies, `<<import>>` / `<<access>>` dependencies.

Prototype
- 1 server + 3 clients on 4 computers. Only the server accesses MySQL, through a DAO layer with `PreparedStatement`.
- The client enters the server IP and port on the login screen. No hardcoded `localhost`.
- Live updates with `sendToAllClients`; concurrency control so that only one client can reserve the same item.

## Where things go

| What | Where |
|---|---|
| Every diagram, as text for the AI | `diagrams/<name>.puml` |
| Every diagram, as an image | `diagrams/<name>.png` |
| The Visual Paradigm model | `G17_Assignment2.vpp` |
| The SQL script | `crisissync_proto.sql` |
| Source code | by package, as in the Package Diagram |

Diagram file names: `activity_reserve`, `activity_sla`, `class_diagram`, `sequence_reserve`, `sequence_sla`, `package_diagram`.

The AI reads the `.puml` text, not the `.vpp` file. After you change a diagram in Visual Paradigm,
update its `.puml` file so the next person's AI sees the current version.

## When something changes

- A name changes → update `NAMING.md` in the same commit.
- A diagram changes → update its `.puml` and `.png` in the same commit.
