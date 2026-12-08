package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

/**
 * Pays one month of a fixed annual rate ({@code balance * annualRate / 12}) while the deposit's age
 * is inside the plan's window. No plan earns anything during the first {@value #MINIMUM_AGE_IN_DAYS} days.
 */
public abstract class AnnualRateInterestRule implements InterestRule {

    static final long MINIMUM_AGE_IN_DAYS = 30;
    private static final int MONTHS_PER_YEAR = 12;

    private final String planType;
    private final double annualRate;

    protected AnnualRateInterestRule(String planType, double annualRate) {
        this.planType = planType;
        this.annualRate = annualRate;
    }

    @Override
    public final String planType() {
        return planType;
    }

    @Override
    public final double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays <= MINIMUM_AGE_IN_DAYS || !isEligible(ageInDays)) {
            return 0;
        }
        // Same expression and evaluation order as the original calculator, so the doubles match bit for bit.
        return deposit.getBalance() * annualRate / MONTHS_PER_YEAR;
    }

    /** Plan-specific age window, checked on top of the common minimum age. */
    protected abstract boolean isEligible(long ageInDays);
}
