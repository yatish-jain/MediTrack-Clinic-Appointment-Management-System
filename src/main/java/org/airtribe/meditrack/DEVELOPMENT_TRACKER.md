# MediTrack — Development Tracker

> **Purpose:** Coordination and handoff record for the four-member sequential development relay.  
> **Project root package:** `org.airtribe.meditrack`  
> **Baseline:** Java 20 · Gradle Kotlin DSL · JUnit 5 · Git/GitHub  
> **Overall status:** IN PROGRESS — Stage 1 (Foundation) is implemented and verified locally; PR/merge pending. Stages 2–4 are NOT STARTED.  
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

**Stage status:** COMPLETED (implemented and verified locally on 2026-12-20; push, PR review and merge still pending)

| Task | Status | Notes |
|---|---|---|
| Initialize repository/project structure and Gradle Kotlin DSL wrapper setup | COMPLETED | Existing `build.gradle.kts` (Kotlin DSL, `application` plugin, JUnit BOM 5.9.1) and Gradle Wrapper (Gradle 8.5) used unchanged. Java 20 toolchain is not pinned; local JDK is 20.0.1 (see §7) |
| Create canonical packages under `org.airtribe.meditrack` | COMPLETED | Main: `constants`, `entity`, `enums`, `exception`, `interfaces`, `util`, plus `BasicsDemo` in the root package. Test: `test`, `util`, `entity`, `interfaces`, plus root |
| Implement `Constants`, enums and custom exceptions | COMPLETED | `Constants` (static initializer, no side effects), `Specialization`, `AppointmentStatus`, `InvalidDataException`, `AppointmentNotFoundException` (checked, preserve causes) |
| Implement `Validator` and entity hierarchy | COMPLETED | `Validator`, `MedicalEntity`, `Person`, `Patient`, `Doctor`, `Appointment` as contracted (§§5.1–5.7) |
| Implement shared interfaces | COMPLETED | `Searchable`, `Payable`, `AppointmentListener` (§5.8) |
| Implement equality, validation, state transitions and copy/clone behavior | COMPLETED | Equality by runtime class + ID; `Appointment` transition matrix; `clone()` shallow vs `deepCopy()` deep; `restore(...)` for persistence |
| Add `BasicsDemo` | COMPLETED | `src/main/java/org/airtribe/meditrack/BasicsDemo.java`; run with `java -cp build\classes\java\main org.airtribe.meditrack.BasicsDemo` |
| Add README skeleton and setup instructions | COMPLETED | `README.md` skeleton and `docs/Setup_Instructions.md`. Screenshot rows are PLACEHOLDERS (`docs/images/` not yet created) |
| Create the single shared `TestRunner` and foundation JUnit tests | COMPLETED | `TestRunner` in `org.airtribe.meditrack.test` plus 8 JUnit 5 test classes (see Tests written) |
| Run full Gradle verification and prepare handoff | COMPLETED | `.\gradlew.bat clean test build` reported BUILD SUCCESSFUL on 2026-12-20. Push, PR review and merge are still pending |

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

**Files created/modified (actual):** 26 files created (17 main/docs, 9 test); `DEVELOPMENT_TRACKER.md` modified. No existing source or build files were modified. Full list in §5.  
**Tests written:** `TestRunnerTest`, `ValidatorTest`, `FoundationTypesTest`, `PatientTest`, `DoctorTest`, `AppointmentTest`, `InterfacesTest`, `BasicsDemoTest` (JUnit 5), plus the shared `TestRunner`. Covers validation, constructors, setters, equals/hashCode, status-transition matrix, restore, shallow vs deep copy, Searchable/Payable defaults, enum/constant/exception contracts. Individual test counts not recorded; see `build/reports/tests/test/index.html`.  
**Test/build result:** `.\gradlew.bat clean test build` on 2026-12-20: BUILD SUCCESSFUL in 5s (8 actionable tasks executed, Gradle 8.5). Gradle also printed a deprecation notice ("incompatible with Gradle 9.0"); not investigated. Result reported from the developer's machine; no failures.  
**Dependencies/blockers:** None outstanding for the implementation. Open items (Java toolchain pin, Gradle deprecation notice, Stage 3 contract ambiguity) are tracked in §7.  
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
| Member 1 | `src/main/java/org/airtribe/meditrack/enums/Specialization.java` | created | Doctor specializations (12 values) | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/enums/AppointmentStatus.java` | created | Appointment lifecycle states | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/exception/InvalidDataException.java` | created | Checked validation exception with cause support | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/exception/AppointmentNotFoundException.java` | created | Checked lookup exception with cause support | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/constants/Constants.java` | created | Shared constants (tax rate, paths, date patterns, clinic hours) | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/util/Validator.java` | created | Central input validation helpers | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/interfaces/Searchable.java` | created | Free-text match interface with case-insensitive default | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/interfaces/Payable.java` | created | Payable interface with `isPayable()` default | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/interfaces/AppointmentListener.java` | created | Booked/cancelled event listener interface | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/entity/MedicalEntity.java` | created | Abstract root entity owning the immutable ID | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/entity/Person.java` | created | Abstract person with validated name/age/phone/email | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/entity/Patient.java` | created | Patient with `clone()` and `deepCopy()` | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/entity/Doctor.java` | created | Doctor with specialization, fee and search | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/entity/Appointment.java` | created | Appointment with status transitions, shallow/deep copy, `restore(...)` | COMPLETED |
| Member 1 | `src/main/java/org/airtribe/meditrack/BasicsDemo.java` | created | Java fundamentals demonstration | COMPLETED |
| Member 1 | `README.md` | created | README skeleton | COMPLETED |
| Member 1 | `docs/Setup_Instructions.md` | created | Setup instructions with screenshot placeholders | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/test/TestRunner.java` | created | The single shared TestRunner | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/test/TestRunnerTest.java` | created | Tests for TestRunner | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/util/ValidatorTest.java` | created | Validator tests | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/FoundationTypesTest.java` | created | Constants, enum and exception tests | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/entity/PatientTest.java` | created | Patient, Person validation, equality and copy tests | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/entity/DoctorTest.java` | created | Doctor, Searchable and copy tests | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/entity/AppointmentTest.java` | created | Appointment transitions, restore, shallow vs deep copy tests | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/interfaces/InterfacesTest.java` | created | Searchable/Payable defaults and listener tests | COMPLETED |
| Member 1 | `src/test/java/org/airtribe/meditrack/BasicsDemoTest.java` | created | BasicsDemo tests | COMPLETED |
| Member 1 | `DEVELOPMENT_TRACKER.md` | modified | Stage 1 status, results and handoff notes | COMPLETED |
| Member 2 | TBD | TBD | TBD | NOT STARTED |
| Member 3 | TBD | TBD | TBD | NOT STARTED |
| Member 4 | TBD | TBD | TBD | NOT STARTED |

## 6. Tests Written and Test Results

| Stage / Member | Test classes / behaviors covered | Command executed | Result | Evidence / failure notes |
|---|---|---|---|---|
| Member 1 | `TestRunnerTest`, `ValidatorTest`, `FoundationTypesTest`, `PatientTest`, `DoctorTest`, `AppointmentTest`, `InterfacesTest`, `BasicsDemoTest` | `.\gradlew.bat clean test build` | COMPLETED | 2026-12-20: BUILD SUCCESSFUL in 5s, 8 actionable tasks executed (Gradle 8.5), reported from developer's machine. Deprecation notice printed; no test failures |
| Member 2 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Member 3 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Member 4 | TBD | `.\gradlew.bat clean test build` | NOT STARTED | TBD |
| Final integration | Full JUnit suite + shared TestRunner + end-to-end workflow | `.\gradlew.bat clean test build` | NOT STARTED | TBD |

**Verification rule:** Never record PASS/COMPLETED unless the command was actually executed successfully. Record failing test names and relevant error summaries; do not weaken tests to obtain a passing build.

## 7. Dependencies and Blockers

### Sequential dependencies

| Needed by | Dependency | Required from | Status | Notes |
|---|---|---|---|---|
| Member 2 | Foundation entities, enums, exceptions, Validator and interfaces | Member 1 | IN PROGRESS | Implemented; full build passes locally (2026-12-20). Awaiting push, PR review and merge to `main` |
| Member 3 | Shared stores, ID/date utilities and CRUD/search services | Member 2 | NOT STARTED | Must preserve Member 1 APIs |
| Member 4 | Billing, strategies, reminders and AI helper | Member 3 | NOT STARTED | Must be merged and pass full build |
| Final acceptance | Integrated menu, persistence, docs and end-to-end tests | Member 4 | NOT STARTED | Depends on all prior handoffs |

### Open issues / blockers

| Issue or decision | Affected stage | Status | Owner | Resolution / approval |
|---|---|---|---|---|
| Existing repository structure and current Git working-tree state | Member 1 / all | TBD | TBD | Inspect repository before changes |
| Any mismatch between existing code and approved API contracts | Relevant member | TBD | TBD | Stop conflicting work; propose smallest compatible fix and obtain approval |
| Java 20 is not pinned in `build.gradle.kts` (no toolchain or `sourceCompatibility`); the build uses whichever JDK runs Gradle (local JDK 20.0.1) | All | OPEN | Team | Proposed, not applied: `java { toolchain { languageVersion.set(JavaLanguageVersion.of(20)) } }`. Needs explicit approval because it changes a build file |
| Gradle 8.5 prints "Deprecated Gradle features were used ... incompatible with Gradle 9.0" | All | OPEN | Team | Informational. Build succeeds. Run with `--warning-mode all` to see the source |
| `application` plugin `mainClass` is `org.airtribe.meditrack.Main`, which is delivered in Stage 4 | Member 4 | EXPECTED | Member 4 | `.\gradlew.bat run` fails until `Main` exists; `clean test build` is unaffected |
| API contract ambiguity: `AppConfig` is listed under `service/` in §3 but under `util` in §8.5; the §3 tree also shows `service/service/strategy/` and `service/service/observer/` | Member 3 | OPEN | Member 3 | Tracker says the contract package takes precedence, but the contract contradicts itself. Obtain a contract clarification before implementing Stage 3 |
| Other blockers discovered during implementation | TBD | NOT STARTED | TBD | Record exact dependency, impact and next action |

**Scope guard:** External email/SMS delivery, external AI services, databases/ORM, web UI, authentication and advanced scheduling/billing behavior are outside the MVP unless approved through a contract update.

## 8. Handoff Notes Between Members

Complete this section at each handoff.

### Member 1 → Member 2
- **Merged branch / PR / commit:** TBD — push, PR and merge not yet recorded. Stage 1 work belongs on `feature/member-1-foundation` (§2); confirm the branch name, then fill in the PR link and merge commit after review.
- **Build command and result:** `.\gradlew.bat clean test build` on 2026-12-20: BUILD SUCCESSFUL in 5s (8 actionable tasks, Gradle 8.5, JDK 20.0.1), reported from the developer's machine.
- **Available APIs and completed packages:** `constants.Constants`; `enums.Specialization`, `enums.AppointmentStatus`; `exception.InvalidDataException`, `exception.AppointmentNotFoundException` (both checked); `interfaces.Searchable`, `interfaces.Payable`, `interfaces.AppointmentListener`; `util.Validator`; `entity.MedicalEntity`, `Person`, `Patient`, `Doctor`, `Appointment`; `BasicsDemo` (root package). Shared test helper: `org.airtribe.meditrack.test.TestRunner`.
- **Tests added and result:** `TestRunnerTest`, `ValidatorTest`, `FoundationTypesTest`, `PatientTest`, `DoctorTest`, `AppointmentTest`, `InterfacesTest`, `BasicsDemoTest`; all passed in the build above.
- **Known issues / deviations:** No contract deviations. Java 20 toolchain not pinned; Gradle deprecation notice; `gradlew run` fails until Stage 4 `Main` exists (see §7). `README.md` and `docs/Setup_Instructions.md` contain marked placeholders (repository URL, team names, screenshots).
- **Behaviour notes for Member 2:** Entity IDs are trimmed and immutable; equality is by runtime class and ID. `Doctor.matches(query)` also matches the spaced specialization form (for example "general physician"). `Appointment.clone()` is shallow (shares Patient and Doctor); `deepCopy()` copies both. Use `Appointment.restore(...)` only for persistence. Status changes throw `IllegalStateException` for illegal transitions; `setStatus(null)` throws `InvalidDataException`. Listener events should receive `appointment.clone()` as the contract requires.
- **Instructions for Member 2:** Confirm the foundation APIs and tests before implementing services. Pull the merged `main`, run `.\gradlew.bat clean test build`, and do not duplicate or change any Stage 1 type.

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
| One shared TestRunner exists in the test source set | COMPLETED | `src/test/java/org/airtribe/meditrack/test/TestRunner.java` exists (Stage 1, verified 2026-12-20); re-verify at final integration |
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
