package com.airtribe.meditrack.observer;

import java.util.Timer;
import java.util.TimerTask;

public class AppointmentReminder implements AppointmentObserver {

    private final Timer timer = new Timer(true);

    @Override
    public void onAppointmentBooked(String appointmentId) {

        System.out.println(
                "Appointment booked: " + appointmentId
        );

        timer.schedule(new TimerTask() {

            @Override
            public void run() {
                System.out.println(
                        "Reminder: Appointment " + appointmentId
                                + " is scheduled."
                );
            }

        }, 5000);
    }

    @Override
    public void onAppointmentCancelled(String appointmentId) {

        System.out.println(
                "Appointment cancelled: " + appointmentId
        );
    }

    public void shutdown() {
        timer.cancel();
    }
}