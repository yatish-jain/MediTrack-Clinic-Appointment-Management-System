package com.airtribe.meditrack.test;

import com.airtribe.meditrack.observer.AppointmentReminder;

public class AppointmentObserverTest {

    public static void main(String[] args) throws InterruptedException {

        AppointmentReminder reminder = new AppointmentReminder();

        reminder.onAppointmentBooked("APT001");

        reminder.onAppointmentCancelled("APT002");

        Thread.sleep(6000);

        reminder.shutdown();
    }
}