package org.ikigaidigital.domain.interest;

/** {@code premium}: 5% a year once the deposit is older than 45 days. */
public class PremiumInterestRule extends AnnualRateInterestRule {

    private static final long MINIMUM_PREMIUM_AGE_IN_DAYS = 45;

    public PremiumInterestRule() {
        super("premium", 0.05);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > MINIMUM_PREMIUM_AGE_IN_DAYS;
    }
}
