package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public interface RetrieveTimeDepositsUseCase {

    /** All time deposits with their withdrawals, ordered by id. */
    List<TimeDeposit> getAllTimeDeposits();
}
