
package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.strategy.BillingStrategy;

public class ConsultationBill extends Bill {

    public ConsultationBill(String id, String patient,
                            double amount, double taxRate) {
        super(id, patient, amount, taxRate);
    }

    @Override
    public String getBillType() {
        return "Consultation";
    }

    @Override
    public BillSummary generateBill(BillingStrategy strategy) {
        return super.generateBill(strategy);
    }
}
