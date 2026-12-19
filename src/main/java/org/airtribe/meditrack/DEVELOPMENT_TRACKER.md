# MediTrack — Development Tracker

> **Purpose:** Coordination and handoff record for the four-member sequential development relay.  
> **Project root package:** `org.airtribe.meditrack`  
> **Baseline:** Java 20 · Gradle Kotlin DSL · JUnit 5 · Git/GitHub  
> **Overall status:** NOT STARTED  
>
> Update this file at every stage handoff. Do not mark work complete without evidence from the repository and an executed build/test run.

## 1. Project Overview

MediTrack is a console-based Medical Appointment Management System. The team will deliver a runnable MVP through four dependent stages. Each member works only on their assigned stage, adds tests, runs the complete Gradle verification, and hands off a compiling project.

**MVP workflow:** create patients and doctors; search/view records; book, view, confirm and cancel appointments; generate bills; show in-app appointment notifications; save data; restart with `--loadData`; pass the complete JUnit suite.

**Shared rules**
- Application and test code: Java 20. Gradle configuration: Kotlin DSL only.
- Use the Gradle Wrapper; do not require a locally installed Gradle.
- Preserve the package root `org.airtribe.meditrack` and approved APIs in `API_CONTRACTS.md`.
- Use `BigDecimal` for money and `java.time` for dates/times.
- Keep business logic out of `Main`; inject shared stores into services.
- One shared `org.airtribe.meditrack.test.TestRunner`; JUnit 5 remains the automated test framework.
- No database, ORM, web server, external AI API, or real email provider in the MVP.
- Do not silently change shared APIs, overwrite another member's work, or implement future stages.

## 2. Four-Member Stage Ownership

| Member | Stage | Ownership | Branch |
|---|---|---|---|
| Member 1 | Foundation | Project/package foundation, entities, shared types, validation, setup docs, shared TestRunner and foundation tests | `feature/member-1-foundation` |
| Member 2 | Services and Search | DataStore, ID/date utilities, CRUD services, appointment operations, search, sorting, analytics and service tests | `feature/member-2-services` |
| Member 3 | Billing, Patterns and AI | Bill hierarchy, strategies/factory/singletons, appointment reminders/observer integration, deterministic AI helper and tests | `feature/member-3-billing` |
| Member 4 | Integration, Persistence and Documentation | Console application, service wiring, CSV/serialization, loading, JVM report, JavaDocs, final README and end-to-end tests | `feature/member-4-integration` |

**Relay order:** Member 1 → Member 2 → Member 3 → Member 4. The next member starts only after the preceding stage is reviewed, merged, and passes its handoff gate.

## 3. Status Legend

Use exactly one status per task or stage:

- `NOT STARTED` — no implementation work recorded.
- `IN PROGRESS` — actively being implemented.
- `BLOCKED` — cannot proceed until a dependency, decision, or issue is resolved.
- `COMPLETED` — implementation and required verification are complete.

All tasks below start as `NOT STARTED`. Update them from actual repository evidence; do not infer completion.

## 4. Member Task Checklists

### Member 1 — Foundation

**Stage status:** NOT STARTED

| Task | Status | Notes |
|---|---|---|
| Initialize repository/project structure and Gradle Kotlin DSL wrapper setup | NOT STARTED | Existing repository configuration must be inspected first; exact setup files TBD |
| Create canonical packages under `org.airtribe.meditrack` | NOT STARTED | `constants`, `entity`, `enums`, `exception`, `interfaces`, `util`; test package as contracted |
| Implement `Constants`, enums and custom exceptions | NOT STARTED | `Specialization`, `AppointmentStatus`, `InvalidDataException`, `AppointmentNotFoundException` |
| Implement `Validator` and entity hierarchy | NOT STARTED | `MedicalEntity`, `Person`, `Patient`, `Doctor`, `Appointment` |
| Implement shared interfaces | NOT STARTED | `Searchable`, `Payable`, `AppointmentListener` |
| Implement equality, validation, state transitions and copy/clone behavior | NOT STARTED | Follow exact shallow/deep-copy semantics in API contract |
| Add `BasicsDemo` | NOT STARTED | Java fundamentals required by Master Prompt |
| Add README skeleton and setup instructions | NOT STARTED | `README.md`, `docs/Setup_Instructions.md`; screenshot placeholders if needed |
| Create the single shared `TestRunner` and foundation JUnit tests | NOT STARTED | Include validation, constructors, equality/hash, status transitions, shallow/deep copy |
| Run full Gradle verification and prepare handoff | NOT STARTED | Gate: `.\gradlew.bat clean test build` passes |

**Planned files (confirm actual paths/names during implementation):**
- `src/main/java/org/airtribe/meditrack/constants/Constants.java`
- `src/main/java/org/airtribe/meditrack/entity/` — `MedicalEntity`, `Person`, `Patient`, `Doctor`, `Appointment`
- `src/main/java/org/airtribe/meditrack/enums/` — `Specialization`, `AppointmentStatus`
- `src/main/java/org/airtribe/meditrack/exception/` — both custom exceptions
- `src/main/java/org/airtribe/meditrack/interfaces/` — `Searchable`, `Payable`, `AppointmentListener`
- `src/main/java/org/airtribe/meditrack/util/Validator.java`
- `src/main/java/org/airtribe/meditrack/` — `BasicsDemo.java`
- `src/test/java/org/airtribe/meditrack/test/TestRunner.java` and foundation test classes
- `README.md`, `docs/Setup_Instructions.md`

**Files created/modified (actual):** TBD  
**Tests written:** TBD  
**Test/build result:** TBD — command, date, pass/fail, and failure summary  
**Dependencies/blockers:** Repository baseline and existing Gradle wrapper/configuration must be inspected. Any existing implementation or contract mismatch: BLOCKED pending review.  
**Handoff to Member 2:** Confirm all contracted entity/interface/validation APIs exist; share merged commit/PR; provide successful full-build output and list any known issues.

### Member 2 — Services and Search

**Stage status:** NOT STARTED

| Task | Status | Notes |
|---|---|---|
| Review merged Member 1 code, API contracts and existing tests | NOT STARTED | Do not duplicate foundation types |
| Implement generic `DataStore<T>` | NOT STARTED | ArrayList + HashMap, synchronized operations, snapshot iteration |
| Implement `IdGenerator` | NOT STARTED | Stable singleton API; counter-backed at this stage |
| Implement `DateUtil` | NOT STARTED | Use approved date/time formats and exception behavior |
| Implement `PatientService` CRUD | NOT STARTED | Inject shared patient and appointment stores |
| Implement `DoctorService` CRUD | NOT STARTED | Inject shared doctor and appointment stores |
| Implement `AppointmentService` operations | NOT STARTED | Book/view/confirm/cancel; listener registration as contracted |
| Implement patient and doctor search | NOT STARTED | Overloads, `Searchable`, case-insensitive matching |
| Implement sorting and stream analytics | NOT STARTED | Fee/name sorting, specialization filter, fee average, appointment counts |
| Add service, CRUD, search, analytics and listener tests | NOT STARTED | Register demonstrations with shared TestRunner where appropriate |
| Run full Gradle verification and prepare handoff | NOT STARTED | Gate: full build passes and core CRUD/appointment flow works |

**Planned files (confirm actual paths/names during implementation):**
- `src/main/java/org/airtribe/meditrack/util/` — `DataStore.java`, `IdGenerator.java`, `DateUtil.java`
- `src/main/java/org/airtribe/meditrack/service/` — `PatientService.java`, `DoctorService.java`, `AppointmentService.java`
- `src/test/java/org/airtribe/meditrack/` — service and utility test classes

**Files created/modified (actual):** TBD  
**Tests written:** TBD  
**Test/build result:** TBD — command, date, pass/fail, and failure summary  
**Dependencies/blockers:** Member 1 handoff must be merged and buildable. Required entity constructors, interfaces, exceptions and `Validator` must match API contracts.  
**Handoff to Member 3:** Share store/service APIs, listener behavior, ID generator API, test evidence, merged commit/PR and unresolved issues.

### Member 3 — Billing, Design Patterns and AI

**Stage status:** NOT STARTED

| Task | Status | Notes |
|---|---|---|
| Review merged Member 1 and Member 2 work and tests | NOT STARTED | Verify exact constructors and public APIs before coding |
| Implement bill hierarchy and immutable summary | NOT STARTED | `Bill`, `ConsultationBill`, `FollowUpBill`, `EmergencyBill`, `BillSummary` |
| Implement billing strategies | NOT STARTED | Standard, Insurance and Senior Citizen rules from API contract |
| Implement `BillFactory` | NOT STARTED | Preserve contracted signature and bill-type behavior |
| Implement eager `AppConfig` singleton | NOT STARTED | Package/signatures per API contract |
| Convert `IdGenerator` internals to lazy thread-safe singleton | NOT STARTED | Preserve public API; use `AtomicInteger` |
| Implement appointment reminder observer/task | NOT STARTED | Console/in-app reminder; cancel pending task; clean shutdown |
| Integrate reminders through existing appointment listener API | NOT STARTED | Do not break `AppointmentService` API |
| Implement deterministic `AIHelper` | NOT STARTED | Rule-based only; no external model/API |
| Add billing, pattern, observer and AI tests | NOT STARTED | Include strategy calculations, factory branches, singleton identity and reminder lifecycle |
| Run full Gradle verification and prepare handoff | NOT STARTED | Gate: full build passes; no external services required |

**Planned files (confirm actual paths/names during implementation):**
- `src/main/java/org/airtribe/meditrack/entity/` — bill hierarchy and `BillSummary.java`
- `src/main/java/org/airtribe/meditrack/service/` — `BillFactory.java`, `AppConfig.java` (API contract package takes precedence)
- `src/main/java/org/airtribe/meditrack/service/strategy/` — strategy interface and implementations
- `src/main/java/org/airtribe/meditrack/service/observer/` — reminder service/task
- `src/main/java/org/airtribe/meditrack/util/AIHelper.java`
- `src/test/java/org/airtribe/meditrack/` — billing, strategy, singleton, observer and AI tests

**Files created/modified (actual):** TBD  
**Tests written:** TBD  
**Test/build result:** TBD — command, date, pass/fail, and failure summary  
**Dependencies/blockers:** Member 1 and Member 2 stages must be merged and buildable. Billing rules and all signatures must follow the approved API contract.  
**Handoff to Member 4:** Provide bill/factory/strategy APIs, reminder registration and shutdown behavior, AI helper behavior, tests, merged commit/PR and known limitations.

### Member 4 — Integration, Persistence and Documentation

**Stage status:** NOT STARTED

| Task | Status | Notes |
|---|---|---|
| Review all merged stages, contracts, tests and repository state | NOT STARTED | Resolve missing dependencies before integration |
| Implement `Main` and required eight-option console menu | NOT STARTED | Menu coordinates input/services; business logic remains outside Main |
| Wire shared stores, services and reminder lifecycle | NOT STARTED | One store per entity type; constructor injection |
| Implement CSV save/load | NOT STARTED | Patients, doctors, appointments; contracted headers and `LoadReport` |
| Implement Java serialization | NOT STARTED | Dedicated `DataSnapshot`; do not serialize services/stores/UI |
| Implement `--loadData` startup flow | NOT STARTED | Load patients, doctors, appointments in order |
| Add JVM report | NOT STARTED | `docs/JVM_Report.md` topics from Master Prompt |
| Add JavaDocs and verify generation | NOT STARTED | Public classes, interfaces, constructors and methods |
| Complete README | NOT STARTED | Features, stack, structure, wrapper commands, run/load/test, team contributions |
| Add persistence and end-to-end tests | NOT STARTED | CSV round-trip/errors, serialization, load flow and console workflow |
| Run full Gradle verification and acceptance workflow | NOT STARTED | Gate: full build and complete MVP workflow pass |

**Planned files (confirm actual paths/names during implementation):**
- `src/main/java/org/airtribe/meditrack/Main.java`
- `src/main/java/org/airtribe/meditrack/util/` — `CSVUtil.java`, `LoadReport.java`, `LoadError.java`, `DataSnapshot.java`, `SerializationUtil.java`
- `src/test/java/org/airtribe/meditrack/` — persistence and end-to-end test classes
- `docs/JVM_Report.md`, final `README.md`

**Files created/modified (actual):** TBD  
**Tests written:** TBD  
**Test/build result:** TBD — command, date, pass/fail, and failure summary  
**Dependencies/blockers:** All earlier stages must be merged. CSV format, snapshot and load-result types must match API contracts.  
**Final handoff:** Provide final build/test evidence, run instructions, known limitations, team contributions and exact merged commit/PR references.

## 5. Files Created or Modified — Stage Log

Record only actual repository changes. Use one row per file or a concise grouped path when appropriate.

| Stage / Member | File path | Change (created/modified/deleted) | Purpose | Status |
|---|---|---|---|---|
| Member 1 | TBD | TBD | TBD | NOT STARTED |
| Member 2 | TBD | TBD | TBD | NOT STARTED |
| Member 3 | TBD | TBD | TBD | NOT STARTED |
| Member 4 | TBD | TBD | TBD | NOT STARTED |

## 6. Tests Written and Test Results

| Stage / Member | Test classes / behaviors covered | Command executed | Result | Evidence / failure notes |
|---|---|---|---|---|
| Member 1 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Member 2 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Member 3 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Member 4 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Final integration | Full JUnit suite + shared TestRunner + end-to-end workflow | `.\gradlew.bat clean test build` | NOT STARTED | TBD |

**Verification rule:** Never record PASS/COMPLETED unless the command was actually executed successfully. Record failing test names and relevant error summaries; do not weaken tests to obtain a passing build.

## 7. Dependencies and Blockers

### Sequential dependencies

| Needed by | Dependency | Required from | Status | Notes |
|---|---|---|---|---|
| Member 2 | Foundation entities, enums, exceptions, Validator and interfaces | Member 1 | NOT STARTED | Must be merged and pass full build |
| Member 3 | Shared stores, ID/date utilities and CRUD/search services | Member 2 | NOT STARTED | Must preserve Member 1 APIs |
| Member 4 | Billing, strategies, reminders and AI helper | Member 3 | NOT STARTED | Must be merged and pass full build |
| Final acceptance | Integrated menu, persistence, docs and end-to-end tests | Member 4 | NOT STARTED | Depends on all prior handoffs |

### Open issues / blockers

| Issue or decision | Affected stage | Status | Owner | Resolution / approval |
|---|---|---|---|---|
| Existing repository structure and current Git working-tree state | Member 1 / all | TBD | TBD | Inspect repository before changes |
| Any mismatch between existing code and approved API contracts | Relevant member | TBD | TBD | Stop conflicting work; propose smallest compatible fix and obtain approval |
| Other blockers discovered during implementation | TBD | NOT STARTED | TBD | Record exact dependency, impact and next action |

**Scope guard:** External email/SMS delivery, external AI services, databases/ORM, web UI, authentication and advanced scheduling/billing behavior are outside the MVP unless approved through a contract update.

## 8. Handoff Notes Between Members

Complete this section at each handoff.

### Member 1 → Member 2
- **Merged branch / PR / commit:** TBD
- **Build command and result:** TBD
- **Available APIs and completed packages:** TBD
- **Tests added and result:** TBD
- **Known issues / deviations:** TBD
- **Instructions for Member 2:** Confirm the foundation APIs and tests before implementing services.

### Member 2 → Member 3
- **Merged branch / PR / commit:** TBD
- **Build command and result:** TBD
- **Available stores, services and listener APIs:** TBD
- **Tests added and result:** TBD
- **Known issues / deviations:** TBD
- **Instructions for Member 3:** Preserve service signatures and use the existing shared stores/listener mechanism.

### Member 3 → Member 4
- **Merged branch / PR / commit:** TBD
- **Build command and result:** TBD
- **Available billing, pattern, reminder and AI APIs:** TBD
- **Tests added and result:** TBD
- **Known issues / deviations:** TBD
- **Instructions for Member 4:** Wire existing APIs; do not duplicate services or business logic in the console layer.

### Member 4 → Final Review
- **Merged branch / PR / commit:** TBD
- **Build command and result:** TBD
- **Run instructions verified:** TBD
- **Persistence/load workflow verified:** TBD
- **Known issues / limitations:** TBD
- **Final reviewer / approval:** TBD

## 9. Final Integration and Acceptance Checklist

Mark each item `COMPLETED` only after verification.

| Acceptance item | Status | Evidence / notes |
|---|---|---|
| All four feature branches reviewed and merged in relay order | NOT STARTED | TBD |
| Canonical package root is `org.airtribe.meditrack` throughout | NOT STARTED | TBD |
| Gradle Kotlin DSL and Java 20 configuration preserved | NOT STARTED | TBD |
| Gradle Wrapper works on the target environment | NOT STARTED | TBD |
| One shared TestRunner exists in the test source set | NOT STARTED | TBD |
| Full JUnit test suite passes | NOT STARTED | TBD |
| Patient creation and viewing/search work | NOT STARTED | TBD |
| Doctor creation and viewing/search work | NOT STARTED | TBD |
| Appointment booking, viewing, confirmation and cancellation work | NOT STARTED | TBD |
| Invalid state transitions and missing records are handled correctly | NOT STARTED | TBD |
| Bill generation and strategy selection work | NOT STARTED | TBD |
| Booking/cancellation notifications work; reminder resources close cleanly | NOT STARTED | TBD |
| Deterministic AI recommendations work without external AI integration | NOT STARTED | TBD |
| Analytics menu functionality works | NOT STARTED | TBD |
| CSV save/load handles valid and malformed rows without silently losing errors | NOT STARTED | TBD |
| Java serialization round-trip works using the approved snapshot | NOT STARTED | TBD |
| Restart with `--loadData` restores saved records | NOT STARTED | TBD |
| Invalid console input does not crash the application | NOT STARTED | TBD |
| README, setup instructions and JVM report are complete | NOT STARTED | TBD |
| JavaDocs generate successfully | NOT STARTED | TBD |
| Final command `.\gradlew.bat clean test build` succeeds | NOT STARTED | TBD |
| End-to-end MVP workflow succeeds from the command line | NOT STARTED | TBD |
| Known limitations, deferred scope and team contributions are documented | NOT STARTED | TBD |

---

## Update Protocol

At every stage handoff:

1. Update task statuses and actual files created/modified.
2. List test classes and the exact commands executed with real results.
3. Record blockers, contract deviations and decisions; do not resolve material conflicts by guessing.
4. Add the merged branch, PR/commit reference and concise handoff notes.
5. Keep future-stage tasks `NOT STARTED` until that member begins.
