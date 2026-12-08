package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

/**
 * Pays one month of a fixed annual rate ({@code balance * annualRate / 12}) while the deposit's age is inside
 * the plan's window. The calculator only consults rules once a deposit is older than 30 days, so the window
 * only states what the plan adds on top of that.
 */
public abstract class AnnualRateInterestRule implements InterestRule {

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
        if (!isEligible(ageInDays)) {
            return 0;
        }
        // Same expression and evaluation order as the original calculator, so the doubles match bit for bit.
        return deposit.getBalance() * annualRate / MONTHS_PER_YEAR;
    }

    /** Plan-specific age window; the calculator has already checked the 30-day minimum. */
    protected abstract boolean isEligible(long ageInDays);
}
