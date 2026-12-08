package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.adapter.in.web.api.TimeDepositsApi;
import org.ikigaidigital.application.port.in.RetrieveTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.domain.TimeDeposit;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Implements the interface generated from {@code openapi.yaml} (contract first). */
@RestController
class TimeDepositController implements TimeDepositsApi {

    private final RetrieveTimeDepositsUseCase retrieveTimeDeposits;
    private final UpdateBalancesUseCase updateBalances;

    TimeDepositController(RetrieveTimeDepositsUseCase retrieveTimeDeposits, UpdateBalancesUseCase updateBalances) {
        this.retrieveTimeDeposits = retrieveTimeDeposits;
        this.updateBalances = updateBalances;
    }

    @Override
    public ResponseEntity<List<org.ikigaidigital.adapter.in.web.api.model.TimeDeposit>> getTimeDeposits() {
        return ResponseEntity.ok(toResponse(retrieveTimeDeposits.getAllTimeDeposits()));
    }

    @Override
    public ResponseEntity<List<org.ikigaidigital.adapter.in.web.api.model.TimeDeposit>> updateBalances(LocalDate date) {
        List<TimeDeposit> updated = date == null
                ? updateBalances.updateBalancesAsOfToday()
                : updateBalances.updateBalances(date);
        return ResponseEntity.ok(toResponse(updated));
    }

    private static List<org.ikigaidigital.adapter.in.web.api.model.TimeDeposit> toResponse(List<TimeDeposit> deposits) {
        return deposits.stream().map(TimeDepositResponseMapper::toResponse).toList();
    }
}
