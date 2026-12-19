
package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.strategy.BillingStrategy;

public class FollowUpBill extends Bill {

    public FollowUpBill(String id, String patient,
                        double amount, double taxRate) {
        super(id, patient, amount, taxRate);
    }

    @Override
    public String getBillType() {
        return "Follow-up";
    }

    @Override
    public BillSummary generateBill(BillingStrategy strategy) {
        return super.generateBill(strategy);
    }
}
