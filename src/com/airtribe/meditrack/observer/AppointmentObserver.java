package com.airtribe.meditrack.observer;

public interface AppointmentObserver {

    void onAppointmentBooked(String appointmentId);

    void onAppointmentCancelled(String appointmentId);
}