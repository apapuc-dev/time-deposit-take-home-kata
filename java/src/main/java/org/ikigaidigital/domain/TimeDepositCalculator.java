package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.InterestContext;
import org.ikigaidigital.domain.interest.InterestRule;
import org.ikigaidigital.domain.interest.ProductionInterestRules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Applies one monthly interest run to a list of time deposits, in place.
 * <p>
 * The plan-specific maths lives in {@link InterestRule}s; this class handles what is common to every plan,
 * exactly as the original code did: the deposit's age, the {@value #MINIMUM_AGE_IN_DAYS}-day minimum (no rule
 * is consulted before it), rounding, and recording when interest was applied. Plan types without a rule earn
 * nothing.
 */
public class TimeDepositCalculator {

    private static final int INTEREST_SCALE = 2;

    /** No plan, current or future, earns anything while the deposit is this many days old or younger. */
    static final long MINIMUM_AGE_IN_DAYS = 30;

    private final Map<String, InterestRule> rulesByPlanType;

    /** The production plans, as listed in {@link ProductionInterestRules}. */
    public TimeDepositCalculator() {
        this(ProductionInterestRules.all());
    }

    public TimeDepositCalculator(Collection<? extends InterestRule> rules) {
        this.rulesByPlanType = rules.stream()
                .collect(Collectors.toUnmodifiableMap(InterestRule::planType, Function.identity()));
    }

    public void updateBalance(List<TimeDeposit> xs, LocalDate asOfDate) {
        for (TimeDeposit deposit : xs) {
            applyMonthlyInterest(deposit, asOfDate);
        }
    }

    private void applyMonthlyInterest(TimeDeposit deposit, LocalDate asOfDate) {
        long ageInDays = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
        double interest = interestFor(new InterestContext(deposit, asOfDate, ageInDays));

        deposit.setBalance(deposit.getBalance() + roundHalfUp(interest));
        if (interest > 0) {
            deposit.setLastInterestAppliedDate(asOfDate);
        }
    }

    private double interestFor(InterestContext context) {
        if (context.ageInDays() <= MINIMUM_AGE_IN_DAYS) {
            return 0;
        }
        InterestRule rule = rulesByPlanType.get(context.deposit().getPlanType());
        return rule == null ? 0 : rule.monthlyInterest(context);
    }

    /**
     * Rounds the exact binary value of the double (not its decimal string), exactly as production does.
     * For example 0.015 is stored as 0.01499... and rounds to 0.01.
     */
    private static double roundHalfUp(double interest) {
        return new BigDecimal(interest).setScale(INTEREST_SCALE, RoundingMode.HALF_UP).doubleValue();
    }
}
