
package com.airtribe.meditrack.test;

import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.AIHelper.DoctorProfile;
import com.airtribe.meditrack.util.AIHelper.Recommendation;

import java.util.Arrays;
import java.util.List;

public class AIHelperTest {

    public static void main(String[] args) {

        AIHelper ai = new AIHelper();

        // Create temporary doctors
        DoctorProfile doctor1 = new DoctorProfile(
                "Dr. Rahul",
                "DENTIST",
                Arrays.asList("10:00 AM", "02:00 PM")
        );

        DoctorProfile doctor2 = new DoctorProfile(
                "Dr. Amit",
                "DENTIST",
                Arrays.asList("11:00 AM", "03:00 PM")
        );

        DoctorProfile doctor3 = new DoctorProfile(
                "Dr. Priya",
                "CARDIOLOGIST",
                Arrays.asList("09:00 AM")
        );

        List<DoctorProfile> doctors = Arrays.asList(
                doctor1, doctor2, doctor3
        );

        // Patient symptoms
        String symptoms = "I have a toothache";

        // Get recommendation
        Recommendation result =
                ai.recommend(symptoms, doctors);

        System.out.println("AI DOCTOR RECOMMENDATION");

        System.out.println(
                "Specialization: "
                + result.getSpecialization()
        );

        System.out.println("\nRecommended Doctors:");

        for (DoctorProfile doctor : result.getDoctors()) {

            System.out.println(doctor.getName());
        }

        System.out.println("\nAvailable Slots:");

        for (String slot : ai.suggestSlots(result.getDoctors())) {

            System.out.println(slot);
        }

        // Test urgent warning
        Recommendation emergency =
                ai.recommend("I have chest pain", doctors);

        System.out.println("\nUrgent care required: "
                + emergency.isUrgentCareRequired());

        System.out.println(
                "Emergency recommendation: "
                + emergency.getSpecialization()
        );
    }
}
