
package com.airtribe.meditrack.config;

public class AppConfig {

    // Eager Singleton: object created when class loads
    private static final AppConfig INSTANCE = new AppConfig();

    private final double taxRate = 0.18;
    private final String applicationName = "MediTrack";

    // Private constructor prevents external object creation
    private AppConfig() {
        System.out.println("AppConfig initialized");
    }

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public String getApplicationName() {
        return applicationName;
    }
}
