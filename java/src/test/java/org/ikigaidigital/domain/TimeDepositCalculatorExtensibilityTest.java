package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.InterestContext;
import org.ikigaidigital.domain.interest.InterestRule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositCalculatorExtensibilityTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    /** A new plan written directly against the interface: always pays a flat 12.345. */
    private static final InterestRule FLAT_BONUS = new InterestRule() {
        @Override
        public String planType() {
            return "bonus";
        }

        @Override
        public double monthlyInterest(InterestContext context) {
            return 12.345;
        }
    };

    /** A date-based plan: pays a flat 5.00 only for runs dated in December. */
    private static final InterestRule DECEMBER_PROMOTION = new InterestRule() {
        @Override
        public String planType() {
            return "december";
        }

        @Override
        public double monthlyInterest(InterestContext context) {
            return context.asOfDate().getMonthValue() == 12 ? 5.00 : 0;
        }
    };

    private final TimeDepositCalculator calculator = new TimeDepositCalculator(List.of(FLAT_BONUS, DECEMBER_PROMOTION));

    @Test
    void aNewPlanIsAddedByRegisteringARuleWithoutChangingTheCalculator() {
        TimeDeposit deposit = new TimeDeposit(1, "bonus", 100.00, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(31));

        assertThat(deposit.getBalance()).isEqualTo(112.35);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(OPENED.plusDays(31));
    }

    @Test
    void theThirtyDayMinimumAppliesToEveryPlanIncludingNewOnes() {
        TimeDeposit deposit = new TimeDeposit(1, "bonus", 100.00, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(30));

        assertThat(deposit.getBalance()).isEqualTo(100.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void aRuleCanUseTheAsOfDate() {
        TimeDeposit november = new TimeDeposit(1, "december", 100.00, OPENED);
        TimeDeposit december = new TimeDeposit(2, "december", 100.00, OPENED);

        calculator.updateBalance(List.of(november), LocalDate.of(2024, 11, 30));
        calculator.updateBalance(List.of(december), LocalDate.of(2024, 12, 1));

        assertThat(november.getBalance()).isEqualTo(100.00);
        assertThat(december.getBalance()).isEqualTo(105.00);
    }
}
