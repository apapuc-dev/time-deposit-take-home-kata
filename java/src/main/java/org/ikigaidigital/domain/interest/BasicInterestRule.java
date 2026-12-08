package org.ikigaidigital.domain.interest;

/** {@code basic}: 1% a year once the deposit is older than 30 days. */
public class BasicInterestRule extends AnnualRateInterestRule {

    public BasicInterestRule() {
        super("basic", 0.01);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return true;
    }
}
