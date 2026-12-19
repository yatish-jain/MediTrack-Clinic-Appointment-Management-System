
package com.airtribe.meditrack.entity;

public final class BillSummary {

    private final String billId;
    private final String billType;
    private final String patientName;
    private final String strategyName;
    private final double baseAmount;
    private final double discount;
    private final double tax;
    private final double totalAmount;

    public BillSummary(
            String billId,
            String billType,
            String patientName,
            String strategyName,
            double baseAmount,
            double discount,
            double tax,
            double totalAmount) {

        this.billId = billId;
        this.billType = billType;
        this.patientName = patientName;
        this.strategyName = strategyName;
        this.baseAmount = baseAmount;
        this.discount = discount;
        this.tax = tax;
        this.totalAmount = totalAmount;
    }

    public String getBillId() {
        return billId;
    }

    public String getBillType() {
        return billType;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTax() {
        return tax;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        return "\n----- BILL SUMMARY -----"
                + "\nBill ID: " + billId
                + "\nBill Type: " + billType
                + "\nPatient: " + patientName
                + "\nStrategy: " + strategyName
                + "\nBase Amount: " + baseAmount
                + "\nDiscount: " + discount
                + "\nTax: " + tax
                + "\nTotal: " + totalAmount;
    }
}
