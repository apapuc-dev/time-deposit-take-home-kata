package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.BasicInterestRule;
import org.ikigaidigital.domain.interest.InterestRule;
import org.ikigaidigital.domain.interest.PremiumInterestRule;
import org.ikigaidigital.domain.interest.StudentInterestRule;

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
 * The plan-specific maths lives in {@link InterestRule}s; this class only handles what is common to
 * every plan: the deposit's age, rounding, and recording when interest was applied.
 * Plan types without a rule earn nothing.
 */
public class TimeDepositCalculator {

    private static final int INTEREST_SCALE = 2;

    private final Map<String, InterestRule> rulesByPlanType;

    /** The production plans: basic, student and premium. */
    public TimeDepositCalculator() {
        this(List.of(new BasicInterestRule(), new StudentInterestRule(), new PremiumInterestRule()));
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
        double interest = interestFor(deposit, ageInDays);

        deposit.setBalance(deposit.getBalance() + roundHalfUp(interest));
        if (interest > 0) {
            deposit.setLastInterestAppliedDate(asOfDate);
        }
    }

    private double interestFor(TimeDeposit deposit, long ageInDays) {
        InterestRule rule = rulesByPlanType.get(deposit.getPlanType());
        return rule == null ? 0 : rule.monthlyInterest(deposit, ageInDays);
    }

    /**
     * Rounds the exact binary value of the double (not its decimal string), exactly as production does.
     * For example 0.015 is stored as 0.01499... and rounds to 0.01.
     */
    private static double roundHalfUp(double interest) {
        return new BigDecimal(interest).setScale(INTEREST_SCALE, RoundingMode.HALF_UP).doubleValue();
    }
}
