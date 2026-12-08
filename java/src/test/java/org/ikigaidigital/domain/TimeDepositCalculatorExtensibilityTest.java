package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.InterestRule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositCalculatorExtensibilityTest {

    @Test
    void aNewPlanIsAddedByRegisteringARuleWithoutChangingTheCalculator() {
        InterestRule flatBonus = new InterestRule() {
            @Override
            public String planType() {
                return "bonus";
            }

            @Override
            public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
                return 12.345;
            }
        };
        TimeDeposit deposit = new TimeDeposit(1, "bonus", 100.00, LocalDate.of(2024, 1, 1));

        new TimeDepositCalculator(List.of(flatBonus)).updateBalance(List.of(deposit), LocalDate.of(2024, 1, 2));

        assertThat(deposit.getBalance()).isEqualTo(112.35);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 1, 2));
    }
}
