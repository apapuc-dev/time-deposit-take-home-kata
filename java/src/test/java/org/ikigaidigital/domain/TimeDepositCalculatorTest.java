package org.ikigaidigital.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterisation tests for the production calculator.
 * <p>
 * Every expected value is a literal captured from the original (pre-refactoring) implementation.
 * They must keep passing unchanged after any refactoring of {@link TimeDepositCalculator}.
 */
class TimeDepositCalculatorTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    private static TimeDeposit deposit(String planType, double balance) {
        return new TimeDeposit(1, planType, balance, OPENED);
    }

    private TimeDeposit runOnce(String planType, double balance, int ageInDays) {
        TimeDeposit deposit = deposit(planType, balance);
        calculator.updateBalance(List.of(deposit), OPENED.plusDays(ageInDays));
        return deposit;
    }

    @Test
    void basicPlanFromTheOriginalPlaceholderTest() {
        TimeDeposit deposit = deposit("basic", 1234567.00);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1235595.81);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Nested
    class AgeBoundaries {

        @ParameterizedTest(name = "{0} plan, age {1} days -> {2}")
        @CsvSource({
                // planType, ageInDays, expectedBalance, interestApplied
                "basic,     0, 10000.00, false",
                "basic,    30, 10000.00, false",
                "basic,    31, 10008.33, true",
                "basic,    45, 10008.33, true",
                "basic,   365, 10008.33, true",
                "basic,   366, 10008.33, true",
                "basic,   400, 10008.33, true",

                "student,   0, 10000.00, false",
                "student,  30, 10000.00, false",
                "student,  31, 10025.00, true",
                "student,  45, 10025.00, true",
                "student, 365, 10025.00, true",
                "student, 366, 10000.00, false",
                "student, 400, 10000.00, false",

                "premium,   0, 10000.00, false",
                "premium,  30, 10000.00, false",
                "premium,  31, 10000.00, false",
                "premium,  45, 10000.00, false",
                "premium,  46, 10041.67, true",
                "premium, 365, 10041.67, true",
                "premium, 400, 10041.67, true",
        })
        void appliesOneMonthOfInterestOnlyInsideThePlanWindow(String planType, int ageInDays,
                                                               double expectedBalance, boolean interestApplied) {
            TimeDeposit deposit = runOnce(planType, 10000.00, ageInDays);

            assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
            assertThat(deposit.getLastInterestAppliedDate())
                    .isEqualTo(interestApplied ? OPENED.plusDays(ageInDays) : null);
        }
    }

    @Nested
    class UnknownPlanTypes {

        @ParameterizedTest(name = "\"{0}\" earns nothing")
        @CsvSource({"gold", "Basic", "PREMIUM", "''"})
        void earnNothing(String planType) {
            TimeDeposit deposit = runOnce(planType, 10000.00, 400);

            assertThat(deposit.getBalance()).isEqualTo(10000.00);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }
    }

    @Nested
    class Rounding {

        @ParameterizedTest(name = "{0} {1} -> {2}")
        @CsvSource({
                "premium, 12345.67, 60, 12397.11",
                "student,   987.65, 100, 990.12",
                "basic,       6.00, 31,   6.01",
                // 18.00 * 0.01 / 12 is 0.015 on paper but 0.01499... as a double:
                // the reference rounds the binary value, so it rounds DOWN
                "basic,      18.00, 31,  18.01",
                // 1.20 * 0.05 / 12 is just above 0.005 as a double, so it rounds UP
                "premium,     1.20, 60,   1.21",
        })
        void roundsTheBinaryInterestValueHalfUpToTwoDecimals(String planType, double balance, int ageInDays,
                                                            double expectedBalance) {
            assertThat(runOnce(planType, balance, ageInDays).getBalance()).isEqualTo(expectedBalance);
        }

        @Test
        void stampsTheDateEvenWhenTheInterestRoundsToZero() {
            TimeDeposit deposit = runOnce("basic", 0.50, 31);

            assertThat(deposit.getBalance()).isEqualTo(0.50);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(OPENED.plusDays(31));
        }
    }

    @Nested
    class Runs {

        @Test
        void updatesEveryDepositInTheListInPlace() {
            TimeDeposit basic = new TimeDeposit(1, "basic", 10000.00, OPENED);
            TimeDeposit student = new TimeDeposit(2, "student", 10000.00, OPENED);
            TimeDeposit premium = new TimeDeposit(3, "premium", 10000.00, OPENED);
            TimeDeposit unknown = new TimeDeposit(4, "gold", 10000.00, OPENED);

            calculator.updateBalance(List.of(basic, student, premium, unknown), LocalDate.of(2024, 2, 20));

            assertThat(basic.getBalance()).isEqualTo(10008.33);
            assertThat(student.getBalance()).isEqualTo(10025.00);
            assertThat(premium.getBalance()).isEqualTo(10041.67);
            assertThat(unknown.getBalance()).isEqualTo(10000.00);
        }

        @Test
        void addsAnotherMonthOfInterestOnEveryCallEvenForTheSameDate() {
            TimeDeposit deposit = deposit("premium", 10000.00);
            LocalDate asOf = OPENED.plusDays(50);

            calculator.updateBalance(List.of(deposit), asOf);
            calculator.updateBalance(List.of(deposit), asOf);

            assertThat(deposit.getBalance()).isEqualTo(10083.51);
        }

        @Test
        void keepsThePreviousInterestDateWhenNothingIsEarned() {
            LocalDate previous = LocalDate.of(2024, 12, 1);
            TimeDeposit deposit = new TimeDeposit(1, "student", 10000.00, OPENED, previous);

            calculator.updateBalance(List.of(deposit), OPENED.plusDays(400));

            assertThat(deposit.getBalance()).isEqualTo(10000.00);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(previous);
        }
    }
}
