
package com.airtribe.meditrack.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AIHelper {

    // Temporary doctor model.
    // Later we will replace this with Member 1's Doctor class.
    public static class DoctorProfile {

        private final String name;
        private final String specialization;
        private final List<String> availableSlots;

        public DoctorProfile(
                String name,
                String specialization,
                List<String> availableSlots) {

            if (name == null || name.trim().isEmpty()
                    || specialization == null
                    || specialization.trim().isEmpty()
                    || availableSlots == null) {
                throw new IllegalArgumentException(
                        "Invalid doctor information");
            }

            this.name = name;
            this.specialization = specialization;
            this.availableSlots =
                    new ArrayList<>(availableSlots);
        }

        public String getName() {
            return name;
        }

        public String getSpecialization() {
            return specialization;
        }

        public List<String> getAvailableSlots() {
            return Collections.unmodifiableList(availableSlots);
        }
    }

    // Result returned by AIHelper
    public static class Recommendation {

        private final String specialization;
        private final List<DoctorProfile> doctors;
        private final boolean urgentCareRequired;

        public Recommendation(
                String specialization,
                List<DoctorProfile> doctors,
                boolean urgentCareRequired) {

            this.specialization = specialization;
            this.doctors = new ArrayList<>(doctors);
            this.urgentCareRequired = urgentCareRequired;
        }

        public String getSpecialization() {
            return specialization;
        }

        public List<DoctorProfile> getDoctors() {
            return Collections.unmodifiableList(doctors);
        }

        public boolean isUrgentCareRequired() {
            return urgentCareRequired;
        }
    }

    // Identify specialization from symptoms
    public String recommendSpecialization(String symptoms) {

        if (symptoms == null || symptoms.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Symptoms cannot be empty");
        }

        String input = symptoms.toLowerCase(Locale.ROOT);

        // Emergency warning signs
        if (input.contains("chest pain")
                || input.contains("breathing difficulty")
                || input.contains("difficulty breathing")
                || input.contains("severe bleeding")
                || input.contains("stroke")) {

            return "URGENT_MEDICAL_CARE";
        }

        if (input.contains("tooth")
                || input.contains("teeth")
                || input.contains("gum")) {

            return "DENTIST";
        }

        if (input.contains("skin")
                || input.contains("rash")
                || input.contains("acne")
                || input.contains("itching")) {

            return "DERMATOLOGIST";
        }

        if (input.contains("heart")
                || input.contains("palpitation")) {

            return "CARDIOLOGIST";
        }

        if (input.contains("bone")
                || input.contains("joint")
                || input.contains("fracture")) {

            return "ORTHOPEDIC";
        }

        if (input.contains("eye")
                || input.contains("vision")) {

            return "OPHTHALMOLOGIST";
        }

        if (input.contains("fever")
                || input.contains("cough")
                || input.contains("cold")) {

            return "GENERAL_PHYSICIAN";
        }

        return "GENERAL_PHYSICIAN";
    }

    // Find doctors matching the specialization
    public List<DoctorProfile> recommendDoctors(
            String specialization,
            List<DoctorProfile> doctors) {

        if (specialization == null || doctors == null) {
            throw new IllegalArgumentException(
                    "Invalid recommendation input");
        }

        List<DoctorProfile> result = new ArrayList<>();

        for (DoctorProfile doctor : doctors) {

            if (doctor != null
                    && doctor.getSpecialization()
                    .equalsIgnoreCase(specialization)) {

                result.add(doctor);
            }
        }

        return result;
    }

    // Suggest available appointment slots
    public List<String> suggestSlots(
            List<DoctorProfile> doctors) {

        List<String> slots = new ArrayList<>();

        for (DoctorProfile doctor : doctors) {

            for (String slot : doctor.getAvailableSlots()) {

                if (!slots.contains(slot)) {
                    slots.add(slot);
                }
            }
        }

        return slots;
    }

    // Complete recommendation
    public Recommendation recommend(
            String symptoms,
            List<DoctorProfile> doctors) {

        String specialization =
                recommendSpecialization(symptoms);

        if ("URGENT_MEDICAL_CARE".equals(specialization)) {

            return new Recommendation(
                    specialization,
                    Collections.emptyList(),
                    true
            );
        }

        List<DoctorProfile> matchingDoctors =
                recommendDoctors(specialization, doctors);

        return new Recommendation(
                specialization,
                matchingDoctors,
                false
        );
    }
}
