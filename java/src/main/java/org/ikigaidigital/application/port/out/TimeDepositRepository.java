package org.ikigaidigital.application.port.out;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public interface TimeDepositRepository {

    /** All deposits with their withdrawals, ordered by id. */
    List<TimeDeposit> findAll();

    /** All deposits, ordered by id, locked against concurrent updates until the transaction ends. */
    List<TimeDeposit> findAllForUpdate();

    /** Stores the balance and last-interest-applied date of each deposit. */
    void saveBalances(List<TimeDeposit> deposits);
}
