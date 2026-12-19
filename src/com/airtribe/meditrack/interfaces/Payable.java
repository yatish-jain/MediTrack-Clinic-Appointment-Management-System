
package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.strategy.BillingStrategy;

public interface Payable {

    BillSummary generateBill(BillingStrategy strategy);

    default boolean isPaymentValid(double amount) {
        return amount >= 0;
    }

    default String getPaymentStatus() {
        return "Payment pending";
    }
}

