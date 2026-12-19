
package com.airtribe.meditrack.test;

import com.airtribe.meditrack.config.AppConfig;
import com.airtribe.meditrack.util.IdGenerator;

public class SingletonTest {

    public static void main(String[] args) {

        AppConfig config1 = AppConfig.getInstance();
        AppConfig config2 = AppConfig.getInstance();

        System.out.println("Eager Singleton:");
        System.out.println(config1 == config2);

        System.out.println(config1.getApplicationName());
        System.out.println(config1.getTaxRate());

        IdGenerator id1 = IdGenerator.getInstance();
        IdGenerator id2 = IdGenerator.getInstance();

        System.out.println("\nLazy Singleton:");
        System.out.println(id1 == id2);

        System.out.println("Generated ID: " + id1.generateId());
        System.out.println("Generated ID: " + id2.generateId());
    }
}
