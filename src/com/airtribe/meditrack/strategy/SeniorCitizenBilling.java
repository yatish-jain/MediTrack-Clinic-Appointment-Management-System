
package com.airtribe.meditrack.strategy;

public class SeniorCitizenBilling implements BillingStrategy {

    @Override
    public double calculateDiscount(double amount) {
        return amount * 0.15;
    }

    @Override
    public String getStrategyName() {
        return "Senior Citizen";
    }
}
