
package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.strategy.BillingStrategy;

import java.util.Objects;

public abstract class Bill implements Payable {

    private final String billId;
    private final String patientName;
    private final double baseAmount;
    private final double taxRate;

    public Bill(String billId, String patientName,
                double baseAmount, double taxRate) {

        if (billId == null || billId.isBlank()) {
            throw new IllegalArgumentException("Bill ID is required");
        }

        if (patientName == null || patientName.isBlank()) {
            throw new IllegalArgumentException("Patient name is required");
        }

        if (!Double.isFinite(baseAmount) || baseAmount < 0) {
            throw new IllegalArgumentException("Invalid base amount");
        }

        if (!Double.isFinite(taxRate) || taxRate < 0) {
            throw new IllegalArgumentException("Invalid tax rate");
        }

        this.billId = billId;
        this.patientName = patientName;
        this.baseAmount = baseAmount;
        this.taxRate = taxRate;
    }

    public abstract String getBillType();

    @Override
    public BillSummary generateBill(BillingStrategy strategy) {

        if (strategy == null) {
            throw new IllegalArgumentException("Billing strategy required");
        }

        double discount = strategy.calculateDiscount(baseAmount);

        if (!Double.isFinite(discount)
                || discount < 0 || discount > baseAmount) {
            throw new IllegalArgumentException("Invalid discount");
        }

        double taxableAmount = baseAmount - discount;
        double tax = taxableAmount * taxRate;
        double total = taxableAmount + tax;

        return new BillSummary(
                billId,
                getBillType(),
                patientName,
                strategy.getStrategyName(),
                baseAmount,
                discount,
                tax,
                total
        );
    }

    public String getBillId() {
        return billId;
    }

    public String getPatientName() {
        return patientName;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getTaxRate() {
        return taxRate;
    }

    @Override
    public String toString() {
        return getBillType() + "{"
                + "billId='" + billId + '\''
                + ", patientName='" + patientName + '\''
                + ", baseAmount=" + baseAmount
                + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Bill)) return false;

        Bill other = (Bill) obj;
        return Objects.equals(billId, other.billId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(billId);
    }
}
