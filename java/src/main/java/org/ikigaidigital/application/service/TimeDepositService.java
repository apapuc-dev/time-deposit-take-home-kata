package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.RetrieveTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class TimeDepositService implements RetrieveTimeDepositsUseCase, UpdateBalancesUseCase {

    private final TimeDepositRepository repository;
    private final TimeDepositCalculator calculator;
    private final Clock clock;

    public TimeDepositService(TimeDepositRepository repository, TimeDepositCalculator calculator, Clock clock) {
        this.repository = repository;
        this.calculator = calculator;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDeposit> getAllTimeDeposits() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public List<TimeDeposit> updateBalances(LocalDate asOfDate) {
        List<TimeDeposit> deposits = repository.findAllForUpdate();
        calculator.updateBalance(deposits, asOfDate);
        repository.saveBalances(deposits);
        // What was just stored: both the response and the database go through Money.toAmount.
        return deposits;
    }

    @Override
    @Transactional
    public List<TimeDeposit> updateBalancesAsOfToday() {
        return updateBalances(LocalDate.now(clock));
    }
}
