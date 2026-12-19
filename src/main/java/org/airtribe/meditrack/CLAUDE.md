# CLAUDE.md — MediTrack Project Instructions

## 1. Project

MediTrack is a Java-based Medical Appointment Management System developed by a four-member team using a sequential, dependent implementation workflow.

The team must deliver a runnable MVP before adding optional or advanced functionality.

## 2. Canonical Project Configuration

- **Application language:** Java
- **Java version:** 20
- **Build system:** Gradle
- **Gradle build script:** Kotlin DSL (`build.gradle.kts`)
- **Testing framework:** JUnit 5
- **Root package:** `org.airtribe.meditrack`

Use the configuration already present in the repository. Do not migrate between Gradle Groovy DSL and Kotlin DSL.

If the actual repository configuration conflicts with this section, stop and report the discrepancy before changing build files or package declarations.

## 3. Mandatory Documents

Before starting any implementation task, read these files completely:

1. `MASTER_PROMPT.md`
2. `API_CONTRACTS.md`
3. `DEVELOPMENT_TRACKER.md`

Treat them as the project requirements and coordination documents.

### Source-of-truth order

If documents appear to conflict:

1. Follow the latest explicitly approved API contract for shared class and method signatures.
2. Follow the Master Prompt for assignment requirements and expected features.
3. Follow the Development Tracker for stage ownership, sequencing, and handoff status.
4. Follow this file for Claude's operating rules.

Do not resolve a material conflict by guessing. Explain the conflict, identify affected files/APIs, propose the smallest compatible correction, and wait for approval.

Do not silently edit any of the mandatory documents. Only edit them when explicitly asked.

## 4. Stage and Ownership Restrictions

- Implement **only the stage explicitly assigned by the user/developer**.
- Do not generate or implement future-stage functionality.
- Do not create placeholder implementations of future members' classes unless the approved API contract explicitly assigns that placeholder to your current stage.
- Do not duplicate existing classes, interfaces, enums, tests, or utilities.
- Do not overwrite another member's implementation.
- Do not change approved public APIs, package names, field names, constructor signatures, method signatures, return types, or checked-exception declarations without approval.
- Do not add dependencies or frameworks unless required by the approved documents or explicitly approved.
- Keep implementation focused on the runnable MVP. Deferred features must not become blockers.

Before coding, inspect the repository and identify existing files, completed work, and the assigned stage's dependencies.

## 5. Coding and Compatibility Rules

- Use Java 20 for application and test code.
- Use the root package `org.airtribe.meditrack` and the package structure defined in `API_CONTRACTS.md`.
- Use `BigDecimal` for monetary values.
- Use `java.time` for date and time handling.
- Follow the exact shared API contracts.
- Keep business logic in the appropriate entities and service classes, not in the console entry point.
- Use constructor injection for shared stores and service dependencies as defined in the contract.
- Validate inputs consistently and use the specified exceptions.
- Avoid unnecessary abstractions, speculative features, and premature complexity.
- Preserve existing naming and formatting conventions where they do not conflict with approved contracts.
- Do not introduce external services, databases, real email delivery, or external AI APIs unless explicitly assigned and approved.

## 6. Shared Testing Rules

- Preserve the single shared `TestRunner` defined by the API contract.
- Do not create a second `TestRunner`.
- Add JUnit 5 tests for all functionality implemented in your stage.
- Never remove, weaken, skip, or rewrite existing tests merely to make the build pass.
- Keep all previous members' tests passing.
- Test both normal and invalid-input paths where applicable.
- Run the complete test suite after implementation.

Use the repository's Gradle wrapper. For Windows PowerShell, the expected verification command is:

```powershell
.\gradlew.bat clean test build
```

For macOS/Linux:

```bash
./gradlew clean test build
```

If the wrapper is absent or the command cannot run, report that accurately. Do not claim tests passed unless the command completed successfully.

## 7. Git Safety

- Never commit directly to `main`.
- Never force-push.
- Never merge branches.
- Never delete another member's branch.
- Never execute destructive Git operations without explicit approval.
- Do not stage or commit another member's unfinished work.
- Before making changes, inspect `git status` and preserve unrelated working-tree changes.
- Do not reset, clean, or discard user changes.

## 8. Conflict and Blocker Procedure

If an existing implementation or API conflicts with the assigned stage:

1. Stop work on the conflicting part.
2. State the exact conflict and identify the affected contract section/files.
3. Explain why proceeding would cause a compile-time, runtime, or integration problem.
4. Propose the smallest backward-compatible resolution.
5. Wait for explicit approval before changing the shared API or another member's work.

If a required dependency from an earlier stage is missing, do not fabricate a competing implementation. Report the missing dependency and request the correct handoff.

## 9. Required Workflow for Every Stage

### Before implementation

- Read all mandatory documents.
- Inspect the repository and Git working tree.
- Confirm the assigned stage and its boundaries.
- List the required APIs and earlier-stage dependencies.
- Report any conflicts before coding.

### During implementation

- Implement only the assigned stage.
- Follow approved APIs exactly.
- Add or update only files owned by the assigned stage.
- Preserve existing code and tests.
- Keep changes small enough to review and hand off.

### After implementation

- Run the full Gradle test/build command.
- Inspect the final diff and check for accidental changes to other stages.
- Report actual results, including failures. Do not conceal or work around failing tests by weakening them.

## 10. Mandatory Completion Report

At the end of every stage, provide:

1. **Created files** — list each new file and its purpose.
2. **Modified files** — list each changed existing file and why it changed.
3. **Tests added** — list test classes and the behaviors covered.
4. **Build results** — exact command and actual pass/fail result.
5. **Known issues** — unresolved bugs, limitations, or failed tests.
6. **Contract deviations** — state “None” if there were none; otherwise identify each one and its approval status.
7. **Next-stage dependencies** — APIs or completed work the next member can rely on.
8. **Handoff instructions** — concise steps for the next member to pull, build, and continue.

Never claim successful completion without verifying the build and tests.

---

**Core principle:** Preserve the shared contract, implement only your assigned stage, keep the project buildable after every handoff, and prioritize a working MediTrack MVP over optional complexity.
