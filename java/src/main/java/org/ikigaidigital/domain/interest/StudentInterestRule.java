package org.ikigaidigital.domain.interest;

/** {@code student}: 3% a year while the deposit is between 31 and 365 days old. */
public class StudentInterestRule extends AnnualRateInterestRule {

    private static final long MAXIMUM_AGE_IN_DAYS_EXCLUSIVE = 366;

    public StudentInterestRule() {
        super("student", 0.03);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays < MAXIMUM_AGE_IN_DAYS_EXCLUSIVE;
    }
}
