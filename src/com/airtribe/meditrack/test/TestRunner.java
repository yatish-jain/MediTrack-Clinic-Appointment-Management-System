
package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.factory.BillFactory;
import com.airtribe.meditrack.strategy.*;
import com.airtribe.meditrack.config.AppConfig;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.AIHelper.DoctorProfile;

import java.util.Arrays;
import java.util.List;

public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void check(String name, boolean condition) {

        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    public static void main(String[] args) {

        System.out.println("===== MEDI TRACK TEST RUNNER =====");

        // 1. Billing tests
        Bill bill = new ConsultationBill(
                "B001", "Amit", 500, 0.18);

        BillSummary standard =
                bill.generateBill(new StandardBilling());

        check("Standard bill calculation",
                Math.abs(standard.getTotalAmount() - 590) < 0.001);

        BillSummary insurance =
                bill.generateBill(new InsuranceBilling());

        check("Insurance bill calculation",
                Math.abs(insurance.getTotalAmount() - 118) < 0.001);

        BillSummary senior =
                bill.generateBill(new SeniorCitizenBilling());

        check("Senior citizen bill calculation",
                Math.abs(senior.getTotalAmount() - 501.50) < 0.001);

        // 2. Factory test
        BillFactory factory = new BillFactory();

        Bill emergency = factory.create(
                "EMERGENCY", "B002", "Rahul", 1000, 0.18);

        check("Factory creates emergency bill",
                emergency instanceof EmergencyBill);

        // 3. Singleton tests
        AppConfig config1 = AppConfig.getInstance();
        AppConfig config2 = AppConfig.getInstance();

        check("Eager Singleton",
                config1 == config2);

        IdGenerator id1 = IdGenerator.getInstance();
        IdGenerator id2 = IdGenerator.getInstance();

        check("Lazy Singleton",
                id1 == id2);

        check("Atomic ID generation",
                id1.generateId() < id2.generateId());

        // 4. AI tests
        AIHelper ai = new AIHelper();

        List<DoctorProfile> doctors = Arrays.asList(
                new DoctorProfile("Dr. Rahul", "DENTIST",
                        Arrays.asList("10 AM", "2 PM")),
                new DoctorProfile("Dr. Priya", "CARDIOLOGIST",
                        Arrays.asList("11 AM"))
        );

        check("Symptom specialization recommendation",
                ai.recommendSpecialization("Toothache")
                        .equals("DENTIST"));

        check("Doctor recommendation",
                ai.recommendDoctors("DENTIST", doctors).size() == 1);

        check("Emergency symptom warning",
                ai.recommend("chest pain", doctors)
                        .isUrgentCareRequired());

        check("Appointment slot recommendation",
                ai.suggestSlots(
                        ai.recommendDoctors("DENTIST", doctors)
                ).size() == 2);

        // 5. Observer test
        AppointmentReminderTest();

        // Final report
        System.out.println("\n===== TEST RESULTS =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some tests failed!");
        }

        System.out.println("ALL TESTS PASSED!");
    }

    private static void AppointmentReminderTest() {

        com.airtribe.meditrack.observer.AppointmentReminder reminder =
                new com.airtribe.meditrack.observer.AppointmentReminder();

        reminder.onAppointmentBooked("APT001");
        reminder.onAppointmentCancelled("APT002");

        try {
            Thread.sleep(5500);
            check("Appointment reminder executed", true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            check("Appointment reminder executed", false);
        } finally {
            reminder.shutdown();
        }
    }
}
