
package com.airtribe.meditrack.strategy;

public class InsuranceBilling implements BillingStrategy {

    @Override
    public double calculateDiscount(double amount) {
        return amount * 0.80;
    }

    @Override
    public String getStrategyName() {
        return "Insurance";
    }
}
