# JTime (JTime120007)

**JTime** is a desktop application for **project and task time management**, built for coursework in the *Metodologie di Programmazione e Gestione della Complessità* track at **Università di Camerino (UNICAM)**. It provides a JavaFX UI to manage projects, estimate and record effort, plan work on a calendar day, enforce daily workload visibility, and generate structured reports—all behind a clean **layered architecture** with pluggable persistence.

---

## Table of contents

- [Capabilities](#capabilities)
- [Architecture](#architecture)
- [Technology stack](#technology-stack)
- [Repository layout](#repository-layout)
- [Prerequisites](#prerequisites)
- [Build and run](#build-and-run)
- [Configuration](#configuration)
- [Data and persistence](#data-and-persistence)
- [Design notes](#design-notes)
- [Testing](#testing)
- [License and attribution](#license-and-attribution)

---

## Capabilities

| Area | Behavior |
|------|----------|
| **Projects** | Create projects, attach tasks, close completed projects, and persist state. |
| **Tasks** | Tasks carry estimated duration, optional actual duration, status (`PLANNED` / `COMPLETED`), and optional planned date. |
| **Planning** | Assign tasks to specific dates; **daily workload** is computed and surfaced in the UI (with an 8-hour threshold warning). |
| **Reporting** | Build project-level reports; optional **date-range filtering** for task inclusion in reports. |
| **Persistence** | In-memory repositories backed by **file-based Java serialization** via a strategy/adapter pattern; data directory is configurable. |

---

## Architecture

The codebase follows a **classic separation of concerns**:

```mermaid
flowchart TB
    subgraph presentation["Presentation (JavaFX)"]
        App["App — composition root"]
        MainView["MainView + dialogs"]
        Binder["ViewControllerBinder"]
    end
    subgraph application["Application / controllers"]
        PC["ProjectController"]
        TC["TaskController"]
        PlC["PlanningController"]
        RC["ReportController"]
    end
    subgraph domain["Domain & services"]
        Model["Project, Task, Planning"]
        Svc["ProjectClosure, TaskCompletion, TaskScheduling, ReportBuilder"]
    end
    subgraph infra["Infrastructure"]
        Repo["InMemory*Repository"]
        Adapter["PersistenceAdapter"]
        Strat["FilePersistenceStrategy"]
    end
    App --> MainView
    MainView --> Binder
    Binder --> PC & TC & PlC & RC
    PC & TC & PlC & RC --> Model & Svc
    PC & TC --> Repo
    Repo --> Adapter
    Adapter --> Strat
```

- **`view`**: JavaFX scenes, lists, dialogs, and `ViewControllerBinder` to connect UI actions to controllers without embedding business rules in controls.
- **`controller`**: Thin **operations** classes implementing controller interfaces (`ProjectOperations`, `TaskOperations`, etc.) orchestrating repositories and services.
- **`model`**: Interfaces and basic implementations for **projects**, **tasks**, and **planning** abstractions.
- **`service`**: Domain services (closure rules, completion, scheduling against `Planning`, report DTO assembly).
- **`persistence`**: Repository contracts, in-memory stores, **serialization strategies**, and **adapters** mapping between storage and domain types.

`App` acts as the **composition root**: it wires strategies, repositories, factories, services, controllers, and the main view in one place—keeping the rest of the graph testable and replaceable.

---

## Technology stack

| Component | Version / choice |
|-----------|------------------|
| **Language** | Java **17** |
| **UI** | JavaFX **21.0.4** (`javafx.controls`) via OpenJFX Gradle plugin **0.0.14** |
| **Build** | Gradle **8.10.2** (wrapper included) |
| **Tests** | JUnit Jupiter **5.10.2** (platform configured; extend with `src/test/java`) |

---

## Repository layout

```
src/main/java/it/unicam/cs/mpgc/jtime120007/
├── controller/          # Application use-cases (operations + interfaces)
├── model/               # Domain: project, task, planning
├── persistence/
│   ├── adapter/         # Map-based adapters over serialization
│   ├── repository/      # In-memory repositories
│   └── serialization/   # File persistence strategy
├── service/             # Domain services + report DTOs
└── view/                # JavaFX UI, App entry point
```

**Gradle module name:** `JTime120007` (`settings.gradle`).  
**Main class:** `it.unicam.cs.mpgc.jtime120007.view.App`

---

## Prerequisites

- **JDK 17** (aligned with `sourceCompatibility` / `targetCompatibility` in `build.gradle`).
- Network access on first build (Gradle downloads the wrapper distribution and dependencies unless already cached).

---

## Build and run

From the project root (directory containing `gradlew` / `gradlew.bat`):

**Windows**

```bat
gradlew.bat run
```

**macOS / Linux**

```bash
chmod +x gradlew
./gradlew run
```

**Assemble a distributable (application plugin)**

```bash
./gradlew installDist
```

Outputs are under `build/install/JTime120007/` (layout depends on Gradle application plugin defaults).

**Run tests**

```bash
./gradlew test
```

---

## Configuration

| System property | Purpose | Default |
|-----------------|---------|---------|
| `jtime.data.dir` | Base directory for serialized repository files | `data` (relative to the process working directory) |

Example:

```bash
./gradlew run -Djtime.data.dir=/path/to/your/data
```

On Windows (PowerShell), JVM properties are often passed similarly depending on your invocation; ensure the property reaches the JVM that launches JavaFX.

---

## Data and persistence

- Projects and tasks are persisted as **Java serialized** maps under the configured data directory, typically:
  - `projects.ser`
  - `tasks.ser`
- **Pluggable design**: `PersistenceStrategy` + `PersistenceAdapter` allow swapping storage (e.g. JSON, database) without rewriting controllers—only the composition root in `App` would change.

Treat these files as **opaque binary backups**; version changes to serialized types may require migration strategies in future iterations.

---

## Design notes

- **Validation** is centralized in services (`TaskValidationException`, `ProjectValidationException`, etc.) so UI and controllers share consistent rules.
- **Reporting** produces DTOs (`ProjectReportDTO`, `TaskReportDTO`) suitable for display or future export formats.
- **Workload** for a selected date is derived from the planning model to support realistic day-level capacity awareness.

---

## Testing

The build is wired for **JUnit 5**. Add tests under `src/test/java` mirroring the package structure; run `./gradlew test` in CI or locally before releases.

---

## License and attribution

This project is submitted as **academic coursework** (student identifier **120007** in the module naming).  
If you reuse or extend it, retain appropriate attribution to **UNICAM** and the course context, and comply with your institution’s policies on plagiarism and code reuse.

For questions about the codebase structure or extension points, refer to `App.java` (composition) and the `controller` / `service` packages (behavior).
