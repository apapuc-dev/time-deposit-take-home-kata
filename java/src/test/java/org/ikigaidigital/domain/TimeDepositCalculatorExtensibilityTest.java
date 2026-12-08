package org.ikigaidigital.domain;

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
        public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
            return 12.345;
        }
    };

    private final TimeDepositCalculator calculator = new TimeDepositCalculator(List.of(FLAT_BONUS));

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
}
