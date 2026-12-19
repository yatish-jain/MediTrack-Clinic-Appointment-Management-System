package org.airtribe.meditrack;

import org.airtribe.meditrack.entity.Doctor;
import org.airtribe.meditrack.entity.Patient;
import org.airtribe.meditrack.entity.Person;
import org.airtribe.meditrack.exception.InvalidDataException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Demonstrates core Java fundamentals required by the assignment:
 * access modifiers, primitive types, type casting, static versus instance
 * variables, and static/instance initialization blocks.
 *
 * <p>Run it from the command line after compiling:</p>
 * <pre>
 * java -cp build\classes\java\main org.airtribe.meditrack.BasicsDemo
 * </pre>
 *
 * <p>This class is a teaching demo. Its static counter is intentionally simple
 * and is not thread-safe.</p>
 */
public final class BasicsDemo {

    // ---------------------------------------------------------------------
    // Static state. Static members belong to the class and are shared.
    // Initialization runs in textual order: INIT_LOG first, then the block.
    // ---------------------------------------------------------------------

    private static final List<String> INIT_LOG = new ArrayList<>();

    /** Package-private static constant, assigned in the static initialization block. */
    static final String DEMO_TITLE;

    /** Static counter shared by every instance. */
    private static int instancesCreated;

    static {
        DEMO_TITLE = "MediTrack Java Basics Demo";
        INIT_LOG.add("static block: ran once, when the class was first initialized");
    }

    // ---------------------------------------------------------------------
    // Instance state. Every object has its own copy.
    // ---------------------------------------------------------------------

    private final int instanceNumber;

    {
        INIT_LOG.add("instance initializer block: ran before the constructor body");
    }

    /** Creates a demo instance and numbers it using the shared static counter. */
    public BasicsDemo() {
        instancesCreated++;
        this.instanceNumber = instancesCreated;
        INIT_LOG.add("constructor body: ran for instance #" + instanceNumber);
    }

    /**
     * Returns this instance's own number (instance variable).
     *
     * @return the instance number, starting at 1
     */
    public int getInstanceNumber() {
        return instanceNumber;
    }

    /**
     * Returns how many instances have been created (static variable).
     *
     * @return the shared count
     */
    public static int getInstancesCreated() {
        return instancesCreated;
    }

    /**
     * Returns a copy of the initialization log.
     *
     * @return an unmodifiable snapshot of the log
     */
    public static List<String> getInitializationLog() {
        return Collections.unmodifiableList(new ArrayList<>(INIT_LOG));
    }

    /**
     * Narrows an int to a byte using an explicit cast. Values outside
     * -128 to 127 wrap around.
     *
     * @param value the int to narrow
     * @return the narrowed byte
     */
    public static byte narrowToByte(int value) {
        return (byte) value;
    }

    /**
     * Program entry point for the demo.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        try {
            runAll();
        } catch (InvalidDataException e) {
            System.err.println("Demo failed: " + e.getMessage());
        }
    }

    /**
     * Runs every demonstration in order.
     *
     * @throws InvalidDataException if the sample entity data is rejected
     */
    public static void runAll() throws InvalidDataException {
        System.out.println(DEMO_TITLE);
        demonstrateAccessModifiers();
        demonstratePrimitiveTypes();
        demonstrateTypeCasting();
        demonstrateStaticVersusInstance();
        demonstrateInitializationOrder();
    }

    // ---------------------------------------------------------------------
    // 1. Access modifiers
    // ---------------------------------------------------------------------

    /** Sample class with one field for each access level. */
    static class AccessSample {
        public String publicField = "visible everywhere";
        protected String protectedField = "visible in the same package and in subclasses";
        String packageField = "visible in the same package only";
        private String privateField = "visible inside AccessSample only";

        /** Public accessor: the controlled way to expose the private field. */
        public String readPrivate() {
            return privateField;
        }
    }

    /** A subclass can read the protected field through inheritance. */
    static class AccessSampleChild extends AccessSample {
        String readProtectedFromSubclass() {
            return protectedField;
        }
    }

    /** Shows what each access modifier allows. */
    public static void demonstrateAccessModifiers() {
        section("1. Access modifiers");
        AccessSample sample = new AccessSample();
        AccessSampleChild child = new AccessSampleChild();

        System.out.println("public    : " + sample.publicField);
        System.out.println("protected : " + sample.protectedField + " (read by this class: same package)");
        System.out.println("            via subclass -> " + child.readProtectedFromSubclass());
        System.out.println("package   : " + sample.packageField);
        System.out.println("private   : " + sample.readPrivate() + " (reached only through a public getter)");

        System.out.println();
        System.out.println("Modifier   | same class | same package | subclass | everywhere");
        System.out.println("private    | yes        | no           | no       | no");
        System.out.println("(default)  | yes        | yes          | no*      | no");
        System.out.println("protected  | yes        | yes          | yes      | no");
        System.out.println("public     | yes        | yes          | yes      | yes");
        System.out.println("* a subclass in a different package cannot see package-private members");

        System.out.println();
        System.out.println("In MediTrack: Person is abstract with a protected constructor, so");
        System.out.println("  'new Person(...)' does not compile; only Patient and Doctor can call it.");
        System.out.println("  Fields are private; state is reached through validated getters/setters.");
    }

    // ---------------------------------------------------------------------
    // 2. Primitive types
    // ---------------------------------------------------------------------

    /** Shows the eight primitive types and two classic numeric pitfalls. */
    public static void demonstratePrimitiveTypes() {
        section("2. Primitive types");
        byte tinyNumber = Byte.MAX_VALUE;
        short shortNumber = Short.MAX_VALUE;
        int intNumber = Integer.MAX_VALUE;
        long longNumber = Long.MAX_VALUE;
        float floatNumber = 0.1f;
        double doubleNumber = 0.1;
        char letter = 'M';
        boolean flag = true;

        System.out.printf("byte    (8-bit)  : %d, range %d to %d%n", tinyNumber, Byte.MIN_VALUE, Byte.MAX_VALUE);
        System.out.printf("short   (16-bit) : %d, range %d to %d%n", shortNumber, Short.MIN_VALUE, Short.MAX_VALUE);
        System.out.printf("int     (32-bit) : %d, range %d to %d%n", intNumber, Integer.MIN_VALUE, Integer.MAX_VALUE);
        System.out.printf("long    (64-bit) : %d, range %d to %d%n", longNumber, Long.MIN_VALUE, Long.MAX_VALUE);
        System.out.printf("float   (32-bit) : %s, as a double it is %s%n", floatNumber, (double) floatNumber);
        System.out.printf("double  (64-bit) : %s%n", doubleNumber);
        System.out.printf("char    (16-bit) : '%c' has numeric value %d%n", letter, (int) letter);
        System.out.printf("boolean          : %s%n", flag);

        int wrapped = intNumber + 1;
        System.out.println();
        System.out.println("Integer overflow : Integer.MAX_VALUE + 1 = " + wrapped);

        double binarySum = 0.1 + 0.2;
        BigDecimal exactSum = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println("double  0.1 + 0.2 = " + binarySum + " (equals 0.3? " + (binarySum == 0.3) + ")");
        System.out.println("BigDecimal 0.1 + 0.2 = " + exactSum + " -> MediTrack uses BigDecimal for money");
    }

    // ---------------------------------------------------------------------
    // 3. Type casting
    // ---------------------------------------------------------------------

    /**
     * Shows implicit widening, explicit narrowing and reference casting.
     *
     * @throws InvalidDataException if the sample patient data is rejected
     */
    public static void demonstrateTypeCasting() throws InvalidDataException {
        section("3. Type casting");

        System.out.println("-- Widening (implicit, always safe) --");
        int smallNumber = 100;
        long widenedLong = smallNumber;
        double widenedDouble = widenedLong;
        System.out.println("int " + smallNumber + " -> long " + widenedLong + " -> double " + widenedDouble);

        System.out.println();
        System.out.println("-- Narrowing (explicit, may lose data) --");
        double price = 3.99;
        System.out.println("(int) 3.99      = " + (int) price + " (fraction truncated, not rounded)");
        System.out.println("(int) -3.99     = " + (int) -price);
        System.out.println("(byte) 130      = " + narrowToByte(130) + " (wraps past 127)");
        int tooBigForShort = 70000;
        System.out.println("(short) 70000   = " + (short) tooBigForShort);
        long threeBillion = 3_000_000_000L;
        System.out.println("(int) 3000000000L = " + (int) threeBillion);

        System.out.println();
        System.out.println("-- char and int --");
        char letter = 'A';
        int code = letter;
        char next = (char) (letter + 1);
        System.out.println("'A' as int = " + code + ", (char) ('A' + 1) = '" + next + "'");

        System.out.println();
        System.out.println("-- Integer versus floating-point division --");
        System.out.println("7 / 2          = " + (7 / 2));
        System.out.println("7 / 2.0        = " + (7 / 2.0));
        System.out.println("(double) 7 / 2 = " + ((double) 7 / 2));

        System.out.println();
        System.out.println("-- Reference casting (upcast and downcast) --");
        Person person = new Patient("PAT-DEMO", "Asha Verma", 34, "+91 98765 43210", "asha@example.com");
        System.out.println("Upcast (implicit): Person reference holds a " + person.getClass().getSimpleName());
        if (person instanceof Patient) {
            Patient patient = (Patient) person;
            System.out.println("Downcast (explicit) to Patient works: " + patient.getName());
        }
        try {
            Doctor wrong = (Doctor) person;
            System.out.println("Unexpected: " + wrong);
        } catch (ClassCastException e) {
            System.out.println("Downcast to Doctor fails at runtime: ClassCastException");
        }
    }

    // ---------------------------------------------------------------------
    // 4. Static versus instance variables
    // ---------------------------------------------------------------------

    /** Shows that static state is shared while instance state is per object. */
    public static void demonstrateStaticVersusInstance() {
        section("4. Static versus instance variables");
        BasicsDemo first = new BasicsDemo();
        BasicsDemo second = new BasicsDemo();
        BasicsDemo third = new BasicsDemo();

        System.out.println("Instance variable (instanceNumber), one per object:");
        System.out.println("  first = " + first.getInstanceNumber()
                + ", second = " + second.getInstanceNumber()
                + ", third = " + third.getInstanceNumber());
        System.out.println("Static variable (instancesCreated), one per class:");
        System.out.println("  BasicsDemo.getInstancesCreated() = " + BasicsDemo.getInstancesCreated());
        System.out.println("Static members are reached through the class name; instance members need an object.");
    }

    // ---------------------------------------------------------------------
    // 5. Static and instance initialization blocks
    // ---------------------------------------------------------------------

    /** Prints the recorded order in which initialization code ran. */
    public static void demonstrateInitializationOrder() {
        section("5. Initialization order");
        int step = 1;
        for (String entry : getInitializationLog()) {
            System.out.println(step + ". " + entry);
            step++;
        }
        System.out.println("The static block ran once; the instance block and constructor ran per object.");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}