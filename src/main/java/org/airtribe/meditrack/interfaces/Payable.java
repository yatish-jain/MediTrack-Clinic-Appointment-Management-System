package org.airtribe.meditrack.interfaces;

import java.math.BigDecimal;

/**
 * Implemented by anything that has an amount to be paid (for example, bills).
 */
public interface Payable {

    /**
     * Calculates the total amount payable.
     *
     * @return a non-null, non-negative amount
     */
    BigDecimal calculateTotal();

    /**
     * Tells whether the calculated total is a valid payable amount.
     *
     * @return {@code true} if the total is non-null and not negative
     */
    default boolean isPayable() {
        BigDecimal total = calculateTotal();
        return total != null && total.signum() >= 0;
    }
}