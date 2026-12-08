package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

import java.time.LocalDate;

/**
 * Everything an {@link InterestRule} may use for one deposit in one run. New inputs are added here, so existing
 * rules do not change when a future rule needs more.
 *
 * @param deposit   the deposit, with its balance before this run
 * @param asOfDate  the date of the run
 * @param ageInDays whole days between the deposit's opening date and {@code asOfDate}
 */
public record InterestContext(TimeDeposit deposit, LocalDate asOfDate, long ageInDays) {
}
