
package com.airtribe.meditrack.strategy;

public class StandardBilling implements BillingStrategy {

    @Override
    public double calculateDiscount(double amount) {
        return 0;
    }

    @Override
    public String getStrategyName() {
        return "Standard";
    }
}
