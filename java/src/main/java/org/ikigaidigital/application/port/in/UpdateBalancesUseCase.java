package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;

import java.time.LocalDate;
import java.util.List;

public interface UpdateBalancesUseCase {

    /** Applies one monthly interest run to every deposit as of {@code asOfDate} and stores the result. */
    List<TimeDeposit> updateBalances(LocalDate asOfDate);

    /** Same as {@link #updateBalances(LocalDate)} for today's date. */
    List<TimeDeposit> updateBalancesAsOfToday();
}
