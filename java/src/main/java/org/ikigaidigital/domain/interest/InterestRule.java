package org.ikigaidigital.domain.interest;

/**
 * Interest calculation for one plan type.
 * <p>
 * New plans, or more complex rules for an existing plan (tiers, withdrawals, penalties...),
 * are added by writing a new implementation and listing it in {@link ProductionInterestRules};
 * the calculator itself does not change (open/closed).
 */
public interface InterestRule {

    /** The {@code planType} value this rule applies to (case-sensitive). */
    String planType();

    /**
     * The unrounded interest earned for one monthly run. Only called for deposits older than 30 days.
     *
     * @param context the deposit, the as-of date and the deposit's age
     * @return the interest, or {@code 0} when nothing is earned
     */
    double monthlyInterest(InterestContext context);
}
