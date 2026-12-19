
package com.airtribe.meditrack.factory;

import com.airtribe.meditrack.entity.*;

public class BillFactory {

    public Bill create(
            String type,
            String billId,
            String patientName,
            double amount,
            double taxRate) {

        if (type == null) {
            throw new IllegalArgumentException("Bill type is required");
        }

        switch (type.trim().toUpperCase()) {

            case "CONSULTATION":
                return new ConsultationBill(
                        billId, patientName, amount, taxRate);

            case "FOLLOWUP":
                return new FollowUpBill(
                        billId, patientName, amount, taxRate);

            case "EMERGENCY":
                return new EmergencyBill(
                        billId, patientName, amount, taxRate);

            default:
                throw new IllegalArgumentException(
                        "Unknown bill type: " + type);
        }
    }
}
