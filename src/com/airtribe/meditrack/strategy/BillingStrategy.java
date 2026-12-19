
package com.airtribe.meditrack.strategy;

public interface BillingStrategy {

    double calculateDiscount(double amount);

    String getStrategyName();
}
