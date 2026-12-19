
package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.strategy.BillingStrategy;

public class EmergencyBill extends Bill {

    public EmergencyBill(String id, String patient,
                         double amount, double taxRate) {
        super(id, patient, amount, taxRate);
    }

    @Override
    public String getBillType() {
        return "Emergency";
    }

    @Override
    public BillSummary generateBill(BillingStrategy strategy) {
        return super.generateBill(strategy);
    }
}
