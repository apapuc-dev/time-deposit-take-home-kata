package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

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
     * The unrounded interest earned for one monthly run.
     *
     * @param deposit   the deposit, with its balance before this run
     * @param ageInDays whole days between the opening date and the as-of date
     * @return the interest, or {@code 0} when nothing is earned
     */
    double monthlyInterest(TimeDeposit deposit, long ageInDays);
}
