package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Conversions between the calculator's {@code double} balances and the 2-decimal amounts
 * that are stored and exposed (single currency).
 */
public final class Money {

    public static final int SCALE = 2;

    private Money() {
    }

    /** Shortest decimal form of the double, rounded half-up to cents: 10008.329999999999927 becomes 10008.33. */
    public static BigDecimal toAmount(double value) {
        return BigDecimal.valueOf(value).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static double toDouble(BigDecimal amount) {
        return amount.doubleValue();
    }
}
