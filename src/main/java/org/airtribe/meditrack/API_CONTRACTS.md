# MediTrack — Shared API Contracts (MVP)

**Status:** Approved implementation baseline for the four-member sequential relay  
**Root package:** `org.airtribe.meditrack`  
**Application language:** Java 20  
**Build:** Gradle Kotlin DSL (`build.gradle.kts`)  
**Tests:** JUnit 5 + shared `TestRunner`  
**Scope:** A runnable console MVP first. Advanced behavior is explicitly deferred rather than allowed to block integration.

## 1. Rules that every member must follow

1. This document is the single source of truth for shared public APIs.
2. Use Java for all application code. Kotlin is used only for `build.gradle.kts`.
3. Preserve the package root `org.airtribe.meditrack`.
4. Do not rename, move, duplicate, or silently change a public API defined here.
5. Each member implements only their stage, adds tests, runs the full test suite, and hands off a compiling project.
6. Use `BigDecimal` for money. Use `java.time` for dates and times.
7. Required strings are trimmed and must not be null or blank.
8. Required object references must not be null.
9. Domain validation failures throw `InvalidDataException`. Missing appointments throw `AppointmentNotFoundException`. Invalid state transitions throw `IllegalStateException`.
10. Keep business logic out of `Main`. `Main` coordinates services and user input only.
11. No database, ORM, web server, external AI API, or real email provider is part of this MVP.

## 2. MVP user workflow and acceptance criteria

The application is considered runnable when this console workflow succeeds:

1. Add a patient.
2. Add a doctor.
3. View/search patients and doctors.
4. Book an appointment for an existing patient and doctor.
5. View, confirm, and cancel appointments.
6. Generate a bill for an appointment.
7. Display an in-app notification when an appointment is booked or cancelled.
8. Save data, exit, restart with `--loadData`, and see the saved records.
9. Run all JUnit tests successfully.

The required final menu remains:

```text
1. Patients
2. Doctors
3. Appointments
4. Billing
5. AI Recommendation
6. Analytics
7. Save Data
8. Exit
```

If a feature is not ready, the menu must show a clear “not available in this MVP” message rather than crash or pretend the feature works.

## 3. Canonical package structure

All paths are relative to `src/main/java/org/airtribe/meditrack/`.

```text
constants/
    Constants.java
entity/
    MedicalEntity.java
    Person.java
    Patient.java
    Doctor.java
    Appointment.java
    Bill.java
    ConsultationBill.java
    FollowUpBill.java
    EmergencyBill.java
    BillSummary.java
enums/
    Specialization.java
    AppointmentStatus.java
exception/
    InvalidDataException.java
    AppointmentNotFoundException.java
interfaces/
    Searchable.java
    Payable.java
    AppointmentListener.java
util/
    Validator.java
    DataStore.java
    IdGenerator.java
    DateUtil.java
    AIHelper.java
    CSVUtil.java
    LoadReport.java
    LoadError.java
    DataSnapshot.java
    SerializationUtil.java
service/
    PatientService.java
    DoctorService.java
    AppointmentService.java
    BillFactory.java
    AppConfig.java
    service/strategy/
        BillingStrategy.java
        StandardBillingStrategy.java
        InsuranceBillingStrategy.java
        SeniorCitizenBillingStrategy.java
    service/observer/
        AppointmentReminderService.java
        AppointmentReminderTask.java
Main.java
```

Tests live under `src/test/java/org/airtribe/meditrack/`. The shared runner is `org.airtribe.meditrack.test.TestRunner` in the test source set only.

## 4. Shared enums, constants, and exceptions

### 4.1 `Specialization`

Package: `org.airtribe.meditrack.enums`

```java
public enum Specialization {
    GENERAL_PHYSICIAN,
    CARDIOLOGY,
    DERMATOLOGY,
    NEUROLOGY,
    ORTHOPEDICS,
    PEDIATRICS,
    GYNECOLOGY,
    OPHTHALMOLOGY,
    DENTISTRY,
    PSYCHIATRY,
    EMERGENCY_MEDICINE,
    OTHER
}
```

Persist enum values using `name()`, never ordinal values.

### 4.2 `AppointmentStatus`

```java
public enum AppointmentStatus {
    BOOKED,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}
```

Allowed transitions:
- New appointment starts as `BOOKED`.
- `BOOKED` → `CONFIRMED` or `CANCELLED`.
- `CONFIRMED` → `CANCELLED` or `COMPLETED`.
- `CANCELLED` and `COMPLETED` are terminal.
- Setting the current status again is a no-op.
- Any other transition throws `IllegalStateException`.

The MVP menu needs book, confirm, and cancel. `COMPLETED` is retained for analytics/future use; no completion menu action is required.

### 4.3 `Constants`

Package: `org.airtribe.meditrack.constants`

```java
public final class Constants {
    public static final BigDecimal TAX_RATE;
    public static final String DATA_DIRECTORY;
    public static final String PATIENT_CSV_PATH;
    public static final String DOCTOR_CSV_PATH;
    public static final String APPOINTMENT_CSV_PATH;
    public static final String SERIALIZED_DATA_PATH;
    public static final String DATE_PATTERN;
    public static final String DATE_TIME_PATTERN;
    public static final LocalTime CLINIC_OPEN_TIME;
    public static final LocalTime CLINIC_CLOSE_TIME;
    public static final int APPOINTMENT_SLOT_MINUTES;

    private Constants();
}
```

MVP defaults:
- `TAX_RATE = new BigDecimal("0.00")`. Keep tax calculation wired but disabled until the team confirms a tax rate. Do not assume medical tax treatment.
- Data directory: `data`.
- CSV files: `data/patients.csv`, `data/doctors.csv`, `data/appointments.csv`.
- Serialized snapshot: `data/meditrack.ser`.
- Date patterns: `yyyy-MM-dd` and `yyyy-MM-dd HH:mm`.
- Clinic slot defaults for the deterministic AI slot suggestion: 09:00–17:00, 30-minute intervals. These are assignment/demo defaults, not a real clinic policy.
- Initialize constants in a static initializer if derived values are needed. Never create files or start threads in a static initializer.

### 4.4 Exceptions

Package: `org.airtribe.meditrack.exception`

```java
public class InvalidDataException extends Exception {
    public InvalidDataException(String message);
    public InvalidDataException(String message, Throwable cause);
}

public class AppointmentNotFoundException extends Exception {
    public AppointmentNotFoundException(String message);
    public AppointmentNotFoundException(String message, Throwable cause);
}
```

Both are checked exceptions and must preserve causes.

## 5. Validation and entity contracts — Member 1

### 5.1 `Validator`

Package: `org.airtribe.meditrack.util`

```java
public final class Validator {
    public static String requireText(String value, String fieldName)
            throws InvalidDataException;
    public static String requireId(String value, String fieldName)
            throws InvalidDataException;
    public static int requireNonNegative(int value, String fieldName)
            throws InvalidDataException;
    public static int requirePositive(int value, String fieldName)
            throws InvalidDataException;
    public static BigDecimal requireNonNegative(BigDecimal value, String fieldName)
            throws InvalidDataException;
    public static <T> T requireNonNull(T value, String fieldName)
            throws InvalidDataException;
    private Validator();
}
```

`requireText` trims and rejects null/blank. `requireId` uses the same rule. Numeric methods enforce the named bound. `requireNonNull` returns the same reference after validation.

### 5.2 Entity inheritance

```text
MedicalEntity (abstract, Serializable)
└── Person (abstract)
    ├── Patient
    └── Doctor

Appointment extends MedicalEntity
```

`MedicalEntity` owns the immutable ID. `Appointment` is an entity, not a person. All serializable classes declare `serialVersionUID`.

### 5.3 `MedicalEntity`

Package: `org.airtribe.meditrack.entity`

```java
public abstract class MedicalEntity implements Serializable {
    protected MedicalEntity(String id) throws InvalidDataException;
    public final String getId();
    @Override public boolean equals(Object other);
    @Override public int hashCode();
    @Override public String toString();
}
```

Field: `private final String id`.

Equality requires the same concrete runtime class and equal IDs. IDs are immutable.

### 5.4 `Person`

```java
public abstract class Person extends MedicalEntity {
    protected Person(String id, String name, int age, String phone, String email)
            throws InvalidDataException;

    public String getName();
    public void setName(String name) throws InvalidDataException;
    public int getAge();
    public void setAge(int age) throws InvalidDataException;
    public String getPhone();
    public void setPhone(String phone) throws InvalidDataException;
    public String getEmail();
    public void setEmail(String email) throws InvalidDataException;
}
```

Fields: `name`, `age`, `phone`, `email`, all private.

Validation:
- Name, phone, and email are required.
- Age must be 0–130 inclusive.
- Phone accepts digits and common formatting characters; do not enforce a country-specific pattern.
- Email receives basic validation: one `@`, nonempty local/domain parts, and a dot in the domain.
- Setters apply the same validation as constructors.

### 5.5 `Patient`

```java
public class Patient extends Person implements Cloneable {
    public Patient(String id, String name, int age, String phone, String email)
            throws InvalidDataException;
    public Patient(Patient source) throws InvalidDataException;
    @Override public Patient clone();
    public Patient deepCopy();
}
```

No additional fields in the MVP. `clone()` and `deepCopy()` return distinct objects with the same ID and values. Since all current fields are immutable values, both are equivalent field-wise copies. `clone()` must not declare a checked exception; wrap an impossible copy failure in `IllegalStateException`.

### 5.6 `Doctor`

```java
public class Doctor extends Person implements Searchable {
    public Doctor(String id, String name, int age, String phone, String email,
                  Specialization specialization, BigDecimal consultationFee)
            throws InvalidDataException;
    public Doctor(Doctor source) throws InvalidDataException;

    public Specialization getSpecialization();
    public void setSpecialization(Specialization specialization)
            throws InvalidDataException;
    public BigDecimal getConsultationFee();
    public void setConsultationFee(BigDecimal consultationFee)
            throws InvalidDataException;
}
```

Specialization is required. Consultation fee must be non-negative. Doctor is not required to implement `Cloneable`; its copy constructor supports Appointment deep-copy behavior.

### 5.7 `Appointment`

```java
public class Appointment extends MedicalEntity implements Cloneable {
    public Appointment(String id, Patient patient, Doctor doctor,
                       LocalDateTime appointmentDateTime, String reason)
            throws InvalidDataException;
    public Appointment(Appointment source) throws InvalidDataException;

    public Patient getPatient();
    public Doctor getDoctor();
    public LocalDateTime getAppointmentDateTime();
    public void setAppointmentDateTime(LocalDateTime value) throws InvalidDataException;
    public String getReason();
    public void setReason(String reason) throws InvalidDataException;
    public AppointmentStatus getStatus();
    public void setStatus(AppointmentStatus status) throws InvalidDataException;
    public void confirm();
    public void cancel();

    public static Appointment restore(String id, Patient patient, Doctor doctor,
            LocalDateTime dateTime, String reason, AppointmentStatus status)
            throws InvalidDataException;

    @Override public Appointment clone();
    public Appointment deepCopy();
}
```

Fields: `patient`, `doctor`, `appointmentDateTime`, `reason`, `status`. ID comes from `MedicalEntity`.

Rules:
- All fields are required; new appointments start as `BOOKED`.
- `restore(...)` is persistence-only and restores a valid status without simulating transitions.
- Null status throws `InvalidDataException`; an illegal transition throws `IllegalStateException`.
- `confirm()` and `cancel()` follow the transition table.
- Patient and Doctor are shared identity-bearing records. Appointment getters return those references; do not mutate them through appointment-specific code.
- `clone()` is shallow: new Appointment, same Patient and Doctor references.
- `deepCopy()` creates new Patient and Doctor copies using their copy constructors.
- Both copies preserve appointment ID, status, date/time, and reason.
- MVP does not reject past appointments or overlapping appointments. Do not invent additional scheduling constraints.

### 5.8 Shared interfaces

Package: `org.airtribe.meditrack.interfaces`

```java
public interface Searchable {
    boolean matches(String query);
    default boolean matchesIgnoreCase(String value, String query);
}

public interface Payable {
    BigDecimal calculateTotal();
    default boolean isPayable() {
        BigDecimal total = calculateTotal();
        return total != null && total.signum() >= 0;
    }
}

public interface AppointmentListener {
    void onAppointmentBooked(Appointment appointment);
    void onAppointmentCancelled(Appointment appointment);
}
```

`Searchable.matches` returns false for null/blank queries. Doctor implements `Searchable` and searches name and specialization, case-insensitively. `Payable.calculateTotal()` returns a non-null, non-negative `BigDecimal`. `AppointmentListener` is created in Member 1 so Member 2 can compile its listener registration API without depending on a future Member 3 file.

## 6. Storage and date utilities — Member 2

### 6.1 `DataStore<T>`

Package: `org.airtribe.meditrack.util`

```java
public class DataStore<T> implements Iterable<T> {
    public DataStore(Function<T, String> idExtractor);
    public synchronized void add(T entity);
    public synchronized void update(T entity);
    public synchronized boolean remove(String id);
    public synchronized Optional<T> findById(String id);
    public synchronized List<T> getAll();
    public synchronized int size();
    public synchronized boolean isEmpty();
    @Override public synchronized Iterator<T> iterator();
}
```

Rules:
- Use an `ArrayList<T>` for insertion order and `HashMap<String,T>` for ID lookup.
- `idExtractor` is required. Its output must be a nonblank ID.
- `add` rejects null and duplicate IDs with `IllegalArgumentException`.
- `update` replaces an existing ID while preserving its list position; absent ID throws `NoSuchElementException`.
- `remove` returns false if absent.
- `findById` returns `Optional.empty()` for null/blank/missing IDs.
- `getAll` returns a new snapshot list. `iterator()` iterates over a snapshot.
- Keep both internal structures consistent. DataStore does not generate or mutate IDs.
- Do not add `Serializable` as a generic bound; DataStore itself is not serialized.

### 6.2 `IdGenerator`

```java
public final class IdGenerator {
    public static IdGenerator getInstance();
    public String generateId(String prefix);
    private IdGenerator();
}
```

Member 2 implements a counter-backed implementation behind this stable singleton API. Member 3 may change internals to a lazy, thread-safe singleton using `AtomicInteger`, but must preserve these signatures. IDs use `PREFIX-number`, with prefix trimmed and uppercased. No public reset method.

### 6.3 `DateUtil`

```java
public final class DateUtil {
    public static LocalDate parseDate(String value) throws InvalidDataException;
    public static String formatDate(LocalDate value) throws InvalidDataException;
    public static LocalDateTime parseDateTime(String value) throws InvalidDataException;
    public static String formatDateTime(LocalDateTime value) throws InvalidDataException;
    public static boolean isValidDate(String value);
    private DateUtil();
}
```

Use the patterns in `Constants`. Parsing/formatting failures become `InvalidDataException` with the original cause. `isValidDate` returns false rather than throwing.

## 7. Service contracts — Member 2

All services receive shared stores through constructors. They must not create private duplicate stores.

### 7.1 `PatientService`

```java
public class PatientService {
    public PatientService(DataStore<Patient> store,
            DataStore<Appointment> appointmentStore, IdGenerator idGenerator);

    public Patient createPatient(String name, int age, String phone, String email)
            throws InvalidDataException;
    public Optional<Patient> getPatientById(String id);
    public List<Patient> getAllPatients();
    public Patient updatePatient(String id, String name, int age, String phone, String email)
            throws InvalidDataException;
    public boolean deletePatient(String id);
    public List<Patient> searchPatient(String id);
    public List<Patient> searchPatient(int age);
    public List<Patient> searchPatient(String name, boolean partial);
}
```

IDs use prefix `PAT`. Search by ID is exact; age is exact; name is case-insensitive exact/substring according to `partial`. Update preserves ID and throws `NoSuchElementException` when absent. Delete returns false when absent and throws `IllegalStateException` if any appointment references the patient. The appointment store dependency exists only to protect referential integrity.

### 7.2 `DoctorService`

```java
public class DoctorService {
    public DoctorService(DataStore<Doctor> store,
            DataStore<Appointment> appointmentStore, IdGenerator idGenerator);

    public Doctor createDoctor(String name, int age, String phone, String email,
            Specialization specialization, BigDecimal consultationFee)
            throws InvalidDataException;
    public Optional<Doctor> getDoctorById(String id);
    public List<Doctor> getAllDoctors();
    public Doctor updateDoctor(String id, String name, int age, String phone, String email,
            Specialization specialization, BigDecimal consultationFee)
            throws InvalidDataException;
    public boolean deleteDoctor(String id);
    public List<Doctor> searchDoctors(String query);
    public List<Doctor> getDoctorsBySpecialization(Specialization specialization);
    public List<Doctor> getDoctorsSortedByFee();
    public List<Doctor> getDoctorsSortedByName();
    public double getAverageConsultationFee();
    public Map<String, Long> countAppointmentsPerDoctor(List<Appointment> appointments);
}
```

IDs use prefix `DOC`. Search is case-insensitive. Sorting returns new lists; fee ascending then name, and name case-insensitive ascending. Average fee returns `0.0` for an empty store. Appointment counts exclude cancelled appointments. Delete returns false when absent and throws `IllegalStateException` if any appointment references the doctor.

### 7.3 `AppointmentService`

```java
public class AppointmentService {
    public AppointmentService(DataStore<Appointment> store,
            PatientService patientService, DoctorService doctorService,
            IdGenerator idGenerator);

    public Appointment bookAppointment(String patientId, String doctorId,
            LocalDateTime dateTime, String reason) throws InvalidDataException;
    public Optional<Appointment> getAppointmentById(String appointmentId);
    public List<Appointment> getAllAppointments();
    public Appointment confirmAppointment(String appointmentId)
            throws AppointmentNotFoundException;
    public Appointment cancelAppointment(String appointmentId)
            throws AppointmentNotFoundException;
    public List<Appointment> getAppointmentsByPatient(String patientId);
    public List<Appointment> getAppointmentsByDoctor(String doctorId);
    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status);
    public Map<AppointmentStatus, Long> countAppointmentsByStatus();
    public void addAppointmentListener(AppointmentListener listener);
    public void removeAppointmentListener(AppointmentListener listener);
    public void shutdown();
}
```

Rules:
- IDs use prefix `APT`.
- Booking resolves existing Patient and Doctor; a missing record throws `InvalidDataException`.
- Booking stores the new appointment before publishing `onAppointmentBooked`.
- Confirm/cancel throw `AppointmentNotFoundException` when missing.
- Cancellation publishes `onAppointmentCancelled` only when the status changes.
- Listener registration rejects null and avoids duplicates. Removal is idempotent.
- Notify listeners after the store operation and outside the store lock. Give listeners an Appointment shallow clone.
- A listener `RuntimeException` must not undo a saved appointment or prevent other listeners from running. Report it to standard error.
- `shutdown()` clears listeners only. Main owns and closes the reminder service.
- No overlap, opening-hours, or past-date validation in the core booking service.

## 8. Billing and patterns — Member 3

### 8.1 Billing APIs

Package: `org.airtribe.meditrack.entity`

```java
public abstract class Bill implements Payable {
    protected Bill(String billId, Patient patient, Appointment appointment,
            BigDecimal baseAmount, BillingStrategy strategy)
            throws InvalidDataException;
    public String getBillId();
    public Patient getPatient();
    public Appointment getAppointment();
    public BigDecimal getBaseAmount();
    public BillingStrategy getStrategy();
    public abstract BillSummary generateBill();
    @Override public BigDecimal calculateTotal();
}

public class ConsultationBill extends Bill {
    public ConsultationBill(String billId, Patient patient, Appointment appointment,
            BigDecimal baseAmount, BillingStrategy strategy) throws InvalidDataException;
    @Override public BillSummary generateBill();
}
public class FollowUpBill extends Bill {
    public FollowUpBill(String billId, Patient patient, Appointment appointment,
            BigDecimal baseAmount, BillingStrategy strategy) throws InvalidDataException;
    @Override public BillSummary generateBill();
}
public class EmergencyBill extends Bill {
    public EmergencyBill(String billId, Patient patient, Appointment appointment,
            BigDecimal baseAmount, BillingStrategy strategy) throws InvalidDataException;
    @Override public BillSummary generateBill();
}
```

Bill requires a patient, appointment, strategy, and non-negative base amount. The Patient ID must equal `appointment.getPatient().getId()`. `generateBill()` returns `BillSummary`; `calculateTotal()` returns `BigDecimal`. These are separate methods and must not be conflated.

### 8.2 `BillSummary`

```java
public final class BillSummary {
    public BillSummary(String billId, String billType, String patientId,
            BigDecimal baseAmount, BigDecimal discountAmount,
            BigDecimal taxAmount, BigDecimal totalAmount, LocalDateTime generatedAt);
    public String getBillId();
    public String getBillType();
    public String getPatientId();
    public BigDecimal getBaseAmount();
    public BigDecimal getDiscountAmount();
    public BigDecimal getTaxAmount();
    public BigDecimal getTotalAmount();
    public LocalDateTime getGeneratedAt();
}
```

All fields are `private final`; no setters. Validate IDs/type, non-negative monetary values, and timestamp. Use scale 2 and `RoundingMode.HALF_UP` for tax and total.

### 8.3 Billing strategies

Package: `org.airtribe.meditrack.service.strategy`

```java
public interface BillingStrategy {
    BigDecimal calculateDiscount(BigDecimal baseAmount, Patient patient);
    String getStrategyName();
}
```

Implement `StandardBillingStrategy`, `InsuranceBillingStrategy`, and `SeniorCitizenBillingStrategy`, each with a public no-argument constructor.

MVP demonstration rules (configurable later; not real-world insurance/tax guidance):
- Standard: 0% discount.
- Insurance: 10% discount.
- Senior Citizen: 15% discount when patient age is at least 60; otherwise 0%.
- Every strategy returns a non-null amount between zero and base amount.

### 8.4 BillFactory

Package: `org.airtribe.meditrack.service`

```java
public class BillFactory {
    public BillFactory();
    public Bill create(String billType, String billId, Patient patient,
            Appointment appointment, BigDecimal baseAmount, BillingStrategy strategy)
            throws InvalidDataException;
}
```

Accepted types, case-insensitive: `CONSULTATION`, `FOLLOW_UP`, `EMERGENCY`. Unknown/blank type throws `InvalidDataException`. Factory is an instance factory; it has one public no-argument constructor.

### 8.5 `AppConfig` and `IdGenerator`

Package: `org.airtribe.meditrack.util`.

```java
public final class AppConfig {
    public static AppConfig getInstance();
    public BigDecimal getTaxRate();
    public String getDataDirectory();
    private AppConfig();
}
```

AppConfig is an eager singleton and reads values from `Constants`. It has no public setters. Member 3 converts `IdGenerator` internals to a lazy thread-safe singleton using `AtomicInteger`; public signatures remain unchanged.

### 8.6 Observer and reminder contracts

Package: `org.airtribe.meditrack.service.observer`

```java
public class AppointmentReminderService
        implements AppointmentListener, AutoCloseable {
    public AppointmentReminderService();
    public void start();
    public void onAppointmentBooked(Appointment appointment);
    public void onAppointmentCancelled(Appointment appointment);
    @Override public void close();
}

public class AppointmentReminderTask extends TimerTask {
    public AppointmentReminderTask(Appointment appointment);
    @Override public void run();
}
```

MVP behavior:
- Appointment booking schedules an in-app console reminder 30 minutes before the appointment.
- If the calculated reminder time is already past, do not schedule it.
- Cancellation cancels the corresponding pending task.
- `close()` cancels all tasks and the Timer; it is safe to call more than once.
- Main creates the reminder service, calls `start()`, registers it with AppointmentService, and closes it on exit.
- No actual email is sent. Console output is the notification implementation.
- `AppointmentListener` remains in the `interfaces` package; do not create another listener interface.

### 8.7 `AIHelper`

Package: `org.airtribe.meditrack.util`

```java
public final class AIHelper {
    public static Specialization recommendSpecialization(String symptoms);
    public static List<Doctor> recommendDoctors(String symptoms, List<Doctor> doctors);
    public static List<LocalDateTime> suggestAvailableSlots(
            Doctor doctor, List<Appointment> appointments,
            LocalDate date, int numberOfSlots);
    private AIHelper();
}
```

Deterministic rule-based MVP only. It is not connected to an AI model.
- Empty symptoms recommend `GENERAL_PHYSICIAN`.
- Implement a small documented keyword map; unknown symptoms fall back to `GENERAL_PHYSICIAN`.
- Doctor recommendations filter by the recommended specialization. If no match exists, return an empty list.
- Slot suggestions use `Constants` clinic hours and slot interval; exclude occupied non-cancelled slots for that doctor and slots earlier than the current local time (`LocalTime.now()`). Do not mutate input lists.
- Return at most `numberOfSlots`; reject negative count with `IllegalArgumentException`.

## 9. Persistence and application integration — Member 4

### 9.1 Load result types

Package: `org.airtribe.meditrack.util`

```java
public final class LoadError {
    public LoadError(int lineNumber, String message);
    public int getLineNumber();
    public String getMessage();
}

public final class LoadReport<T> {
    public LoadReport(List<T> records, List<LoadError> errors);
    public List<T> getRecords();
    public List<LoadError> getErrors();
    public boolean hasErrors();
    public boolean isSuccessful();
}
```

Lists are defensive immutable snapshots. `isSuccessful()` means there were no row-level errors.

### 9.2 CSVUtil

```java
public final class CSVUtil {
    public static void savePatients(Path path, List<Patient> patients) throws IOException;
    public static LoadReport<Patient> loadPatients(Path path) throws IOException;
    public static void saveDoctors(Path path, List<Doctor> doctors) throws IOException;
    public static LoadReport<Doctor> loadDoctors(Path path) throws IOException;
    public static void saveAppointments(Path path, List<Appointment> appointments)
            throws IOException;
    public static LoadReport<Appointment> loadAppointments(Path path,
            Map<String, Patient> patientsById, Map<String, Doctor> doctorsById)
            throws IOException;
    private CSVUtil();
}
```

CSV rules:
- UTF-8, one header line, comma-separated fields, one record per line.
- Use `String.split(",")` as required by the Master Prompt.
- The MVP does not support commas inside field values. Writers must reject values containing commas rather than write ambiguous records.
- Patient columns: `id,name,age,phone,email`.
- Doctor columns: `id,name,age,phone,email,specialization,consultationFee`.
- Appointment columns: `id,patientId,doctorId,dateTime,reason,status`.
- Use try-with-resources.
- A missing file returns an empty successful report. File-system read/write failures propagate as `IOException`; malformed individual rows are captured in `LoadReport.errors`.

- A malformed row is added to `LoadReport.errors`; valid rows are still returned.
- Appointment loading resolves patient and doctor references by ID and uses `Appointment.restore(...)`.
- Do not silently discard malformed rows; Main prints the row number and message.

### 9.3 Java serialization

```java
public final class DataSnapshot implements Serializable {
    public DataSnapshot(List<Patient> patients, List<Doctor> doctors,
            List<Appointment> appointments);
    public List<Patient> getPatients();
    public List<Doctor> getDoctors();
    public List<Appointment> getAppointments();
    private static final long serialVersionUID = 1L;
}
```

The constructor rejects null lists and stores defensive snapshots. Getters return immutable snapshots. The contained entity objects remain the serialized domain records.

```java
public final class SerializationUtil {
    public static void save(Path path, DataSnapshot snapshot) throws IOException;
    public static DataSnapshot load(Path path)
            throws IOException, ClassNotFoundException;
    private SerializationUtil();
}
```

Serialize only the snapshot and entity graph. Never serialize services, DataStore, listeners, Timer, TimerTask, or UI objects. Entity relationships must remain valid after deserialization.

### 9.4 Main

Package: `org.airtribe.meditrack`

```java
public final class Main {
    public static void main(String[] args);
    private Main();
}
```

Main responsibilities:
- Construct one shared DataStore for each entity type before constructing services.
- Construct one IdGenerator and inject the shared patient, doctor, and appointment stores into services. PatientService and DoctorService also receive the appointment store to prevent deleting referenced records.
- Create/start/register AppointmentReminderService.
- Display the required eight-option menu.
- Patient and Doctor submenus expose create, view, search, update, and delete operations.
- Prevent deletion of a Patient or Doctor referenced by any appointment; the corresponding service enforces this rule.
- Handle invalid input without terminating the application.
- Catch and display domain, lookup, and I/O errors.
- On `--loadData`, load CSV data at startup in this order: patients, doctors, appointments.
- Without `--loadData`, start with empty stores; provide a small optional demo-data helper only if clearly labelled.
- On exit, unregister listeners and close the reminder service.
- Keep all business rules in services/entities, not menu methods.
- Billing menu may use the doctor consultation fee as the base amount and Standard strategy by default, while allowing the user to select bill type and strategy.
- Save Data writes all three CSV files. Serialization may be offered as an additional option, but does not replace CSV.

## 10. Shared testing contract

Test source root: `src/test/java/org/airtribe/meditrack/`.

```java
public final class TestRunner {
    public static void check(String name, boolean condition);
    public static int getPassedCount();
    public static int getFailedCount();
    public static void reset();
    private TestRunner();
}
```

Rules:
- `check` increments the appropriate counter, prints PASS/FAIL, and throws `AssertionError` on failure. This ensures a JUnit test invoking it fails instead of silently passing.
- JUnit 5 is the actual test runner. Do not manually invoke test methods from TestRunner.
- Each stage adds ordinary JUnit test classes. Tests may call `TestRunner.check` for required shared demonstrations, but JUnit assertions remain primary.
- `reset()` is used only for test isolation.
- Do not create a second TestRunner in production source.
- Every stage must run `.\gradlew.bat clean test build` before handoff.

Minimum tests:
- Member 1: validation, constructors, equals/hashCode, status transitions, shallow vs deep clone.
- Member 2: DataStore consistency, ID generation, CRUD, search, sorting, analytics, appointment listener calls.
- Member 3: all bill factory branches, strategy calculations, total/rounding, singleton identity, reminder scheduling/cancellation, AI keyword/fallback/slot filtering.
- Member 4: CSV round-trip and malformed rows, serialization round-trip, `--loadData`, console workflow, complete test suite.

## 11. Sequential implementation and handoff

### Member 1 — Foundation

Implement:
- Project/package structure, constants, enums, exceptions, Validator.
- MedicalEntity, Person, Patient, Doctor, Appointment.
- Searchable, Payable, and AppointmentListener.
- BasicsDemo, README skeleton, Setup_Instructions, TestRunner, foundation tests.

**Member 1 handoff gate:** `.\gradlew.bat clean test build` passes. All entity and interface APIs in §§4–5 exist.

### Member 2 — Services and search

Implement:
- DataStore, IdGenerator, DateUtil.
- PatientService, DoctorService, AppointmentService.
- Search, comparators, stream analytics.
- Service tests.

**Member 2 handoff gate:** full build passes; patient/doctor/appointment CRUD and booking/confirm/cancel work against the shared stores.

### Member 3 — Billing, patterns, and AI

Implement:
- Bill hierarchy, BillSummary, strategies, BillFactory.
- AppConfig and IdGenerator singleton internal conversion.
- AppointmentReminderService/Task and listener integration.
- AIHelper deterministic recommendations and slot suggestions.
- Tests for each feature.

**Member 3 handoff gate:** full build passes; appointment events trigger/cancel reminders; billing and AI features work without external services.

### Member 4 — Integration and persistence

Implement:
- Main menu and full service wiring.
- CSVUtil, LoadReport/LoadError, DataSnapshot, SerializationUtil.
- `--loadData`, JVM report, JavaDocs, final README.
- End-to-end tests.

**Member 4 handoff gate:** clean build passes; application can add patient, doctor, book appointment, generate bill, display notification, save, restart with `--loadData`, and display saved data.

## 12. Deferred / explicitly out of MVP scope

These must not block the first runnable release:
- Real email/SMS delivery or external notification services.
- External AI model/API integration.
- Database, ORM, authentication, web UI, or multi-user concurrency.
- Complex clinic scheduling rules, recurring appointments, or conflict resolution beyond excluding occupied slots in AI suggestions.
- Configurable insurance products, coverage caps, and production billing/tax policy.
- Advanced persistence migration/versioning and merging CSV with serialized snapshots.
- Sophisticated audit logging and reporting.

If the assignment evaluator requires a deferred feature, add it through an approved contract update before implementation. Do not invent hidden behavior.

---

**End of MVP API contracts.**
