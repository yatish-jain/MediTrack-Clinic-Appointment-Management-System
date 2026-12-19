# MediTrack – Clinic & Appointment Management System

MediTrack is a modular, menu-driven console application written in **core Java** (no frameworks, no JUnit). It models patients, doctors, appointments and billing, and demonstrates object-oriented design, collections, exception handling, file I/O, serialization, concurrency basics, design patterns and Java 8+ streams.

Base package: `com.airtribe.meditrack`

---

## Table of Contents

1. [Features](#features)
2. [Folder Structure](#folder-structure)
3. [Requirements](#requirements)
4. [Compile and Run](#compile-and-run)
5. [Usage](#usage)
6. [Persistence and `--loadData`](#persistence-and---loaddata)
7. [Running the Tests](#running-the-tests)
8. [Generating JavaDocs](#generating-javadocs)
9. [Design Overview](#design-overview)
10. [Sample Run Output](#sample-run-output)
11. [Documentation](#documentation)
12. [Team and Contributions](#team-and-contributions)

---

## Features

**Core**
- CRUD for **patients** and **doctors**
- **Appointments**: create, view, confirm and cancel, tracked with the `AppointmentStatus` enum (`CONFIRMED`, `CANCELLED`, `PENDING`)
- **Billing** with tax and multiple billing strategies
- **Dynamic search** for doctors and patients (by ID, name or age; doctors sortable by fee or name)
- Centralized validation through `Validator`
- Custom exceptions: `InvalidDataException`, `AppointmentNotFoundException`

**Advanced OOP**
- Inheritance: `MedicalEntity` → `Person` → `Doctor` / `Patient`
- Polymorphism: overloaded `searchPatient()`, overridden `generateBill()`
- Deep vs shallow copy via `Cloneable` on `Patient` and `Appointment`
- Immutable `BillSummary` (final class, final fields, no setters)
- Enums (`Specialization`, `AppointmentStatus`), static blocks, generic `DataStore<T>`

**Bonus features**
- **A. File I/O and persistence**: save/load via CSV and Java serialization, `--loadData` startup flag
- **B. Design patterns**: Strategy (billing), Factory (bills), Singleton (`AppConfig`, `IdGenerator`), Observer (appointment reminders)
- **C. AI helper**: rule-based doctor recommendation from symptoms and free-slot suggestion
- **D. Streams and lambdas**: filter by specialization, average fee, appointments per doctor, count by status

---

## Folder Structure

> This reflects the planned structure. Check it against the final repository before submitting.

```
MediTrack/
├── README.md
├── docs/
│   ├── Setup_Instructions.md
│   ├── JVM_Report.md
│   └── Design_Decisions.md
└── src/main/java/com/airtribe/meditrack/
    ├── Main.java                      # menu-driven console UI
    ├── config/
    │   └── AppConfig.java             # eager singleton
    ├── constants/
    │   └── Constants.java             # tax rate, file paths
    ├── entity/
    │   ├── MedicalEntity.java         # abstract base class
    │   ├── Person.java
    │   ├── Doctor.java
    │   ├── Patient.java
    │   ├── Appointment.java
    │   ├── Specialization.java        # enum
    │   ├── AppointmentStatus.java     # enum
    │   ├── Bill.java
    │   ├── ConsultationBill.java
    │   ├── FollowUpBill.java
    │   ├── EmergencyBill.java
    │   └── BillSummary.java           # immutable
    ├── exception/
    │   ├── InvalidDataException.java
    │   └── AppointmentNotFoundException.java
    ├── factory/
    │   └── BillFactory.java
    ├── interfaces/                    # "interface" is a reserved Java keyword
    │   ├── Searchable.java
    │   └── Payable.java
    ├── observer/
    │   ├── AppointmentObserver.java
    │   └── AppointmentReminder.java
    ├── service/
    │   ├── DoctorService.java
    │   ├── PatientService.java
    │   └── AppointmentService.java
    ├── strategy/
    │   ├── BillingStrategy.java
    │   ├── StandardBilling.java
    │   ├── InsuranceBilling.java
    │   └── SeniorCitizenBilling.java
    ├── util/
    │   ├── Validator.java
    │   ├── DateUtil.java
    │   ├── CSVUtil.java
    │   ├── IdGenerator.java           # lazy singleton (AtomicInteger)
    │   ├── DataStore.java             # generic DataStore<T>
    │   └── AIHelper.java
    └── test/
        ├── TestRunner.java            # manual tests (no JUnit)
        ├── BillingTest.java
        ├── SingletonTest.java
        ├── AIHelperTest.java
        └── AppointmentObserverTest.java
```

> The `interfaces` package is named with an "s" because `interface` is a reserved word in Java and cannot be used as a package name.

---

## Requirements

- **JDK 8 or higher** (the project uses streams and lambdas). Replace this with the exact version your team used.
- A terminal (Command Prompt, PowerShell, bash or zsh)
- Git (for cloning)

Check your installation:

```bash
java -version
javac -version
```

Detailed installation steps with screenshots are in [`docs/Setup_Instructions.md`](docs/Setup_Instructions.md).

---

## Compile and Run

Run all commands from the project root folder.

### 1. Compile

**Linux / macOS**
```bash
find src/main/java -name "*.java" > sources.txt
javac -d out @sources.txt
```

**Windows (Command Prompt)**
```bat
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt
```

Compiled classes are written to the `out/` folder.

### 2. Run

```bash
java -cp out com.airtribe.meditrack.Main
```

### 3. Run and load previously saved data

```bash
java -cp out com.airtribe.meditrack.Main --loadData
```

---

## Usage

When the program starts it shows a menu-driven console interface:

```
1. Patients
2. Doctors
3. Appointments
4. Billing
5. AI Recommendation
6. Analytics
7. Save Data
8. Exit
```

> Match this list and its numbering to the final `Main.java`.

| Option | What it does |
|---|---|
| **Patients** | Add, view, update, delete and search patients (by ID, name or age) |
| **Doctors** | Add, view, update, delete and search doctors; sort by fee or name |
| **Appointments** | Book, view, confirm and cancel appointments |
| **Billing** | Generate a bill using the standard, insurance or senior-citizen strategy, with tax applied |
| **AI Recommendation** | Enter symptoms to get a suggested specialization and doctors, plus free appointment slots |
| **Analytics** | Stream-based reports: doctors by specialization, average fee, appointments per doctor, count by status |
| **Save Data** | Save patients, doctors and appointments to CSV and/or Java serialization |
| **Exit** | Close the application |

Invalid input and all custom exceptions are caught and shown as clear messages instead of crashing the program.

---

## Persistence and `--loadData`

Data can be saved from the **Save Data** menu option in two formats:

| Format | Implementation |
|---|---|
| **CSV** | `CSVUtil`, using `String.split(",")` and try-with-resources |
| **Java serialization** | `ObjectOutputStream` / `ObjectInputStream` |

File locations are defined in `constants/Constants.java`.

When the application is started with `--loadData`, previously saved patients, doctors and appointments are loaded before the menu appears. Without the flag, the application starts empty.

---

## Running the Tests

The project uses a manual test runner (no JUnit). After compiling:

```bash
java -cp out com.airtribe.meditrack.test.TestRunner
```

The tests cover:
- Entities, including deep copy vs shallow copy behavior
- Services and search
- Billing and billing strategies
- Singleton, AI helper and observer behavior
- Persistence (CSV and serialization)

Each check prints a pass/fail line, and all checks should pass.

---

## Generating JavaDocs

```bash
javadoc -d docs/javadoc -sourcepath src/main/java -subpackages com.airtribe.meditrack
```

Open `docs/javadoc/index.html` in a browser to view the generated documentation.

---

## Design Overview

| Concept | Where it is used |
|---|---|
| Encapsulation | Private fields with getters/setters; validation centralized in `Validator` |
| Inheritance | `MedicalEntity` → `Person` → `Doctor`, `Patient`; `Bill` → `ConsultationBill`, `FollowUpBill`, `EmergencyBill` |
| Polymorphism | Overloaded `searchPatient()`; overridden `generateBill()` shown through dynamic dispatch |
| Abstraction | Abstract `MedicalEntity`; interfaces `Searchable` and `Payable` with default methods |
| Immutability | `BillSummary` |
| Cloning | `Patient` and `Appointment` implement `Cloneable` (deep copy of nested objects) |
| Generics | `DataStore<T>` backed by an `ArrayList` and a `HashMap` |
| Strategy | `BillingStrategy` with `StandardBilling`, `InsuranceBilling`, `SeniorCitizenBilling` |
| Factory | `BillFactory` creates the right `Bill` subtype |
| Singleton | `AppConfig` (eager), `IdGenerator` (lazy, `AtomicInteger`) |
| Observer | `AppointmentObserver` / `AppointmentReminder` print console reminders using `TimerTask` |
| Streams and lambdas | Analytics in the service layer |

More detail is in [`docs/Design_Decisions.md`](docs/Design_Decisions.md).

---

## Sample Run Output

> Run the application and paste your real output here. Replace the placeholders below.

```
<paste the main menu here>
```

**Adding a patient**
```
<paste output here>
```

**Booking and cancelling an appointment**
```
<paste output here>
```

**Generating a bill**
```
<paste output here>
```

**Test runner**
```
<paste TestRunner output here>
```

---

## Documentation

| Document | Description |
|---|---|
| [`docs/Setup_Instructions.md`](docs/Setup_Instructions.md) | Installing and configuring the JDK, with screenshots |
| [`docs/JVM_Report.md`](docs/JVM_Report.md) | Class Loader, runtime data areas, execution engine, JIT vs interpreter, "Write Once, Run Anywhere" |
| [`docs/Design_Decisions.md`](docs/Design_Decisions.md) | Reasons behind the main design choices |

---

## Team and Contributions

The project was built as a relay: each member pulled the previous member's code, built on top of it and handed off.

| Member | Responsibility |
|---|---|
| **Member 1** – **Yatish Jain** | Foundation: repository and package structure, `Constants`, entities (`MedicalEntity`, `Person`, `Doctor`, `Patient`, `Appointment`), enums, exceptions, interfaces, `Validator`, cloning, `BasicsDemo`, `Setup_Instructions.md`, entity tests |
| **Member 2** – **Devesh Revanwar** | Services and search: `DataStore<T>`, `IdGenerator`, `DateUtil`, `PatientService`, `DoctorService`, `AppointmentService`, overloaded search, comparators, streams analytics, service tests |
| **Member 3** – **Aditya Jaiswal** | Billing, design patterns and AI: `Bill` hierarchy, `BillSummary`, Strategy, Factory, Singleton, Observer, `AIHelper`, related tests |
| **Member 4** – **Aditya Bhadane** | Integration, persistence and docs: `Main.java` menu UI, `CSVUtil`, Java serialization, `--loadData`, persistence tests, full test run, JavaDocs, `JVM_Report.md`, final README |
