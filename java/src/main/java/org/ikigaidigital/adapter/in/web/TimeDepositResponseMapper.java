package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.adapter.in.web.api.model.Withdrawal;
import org.ikigaidigital.domain.Money;
import org.ikigaidigital.domain.TimeDeposit;

final class TimeDepositResponseMapper {

    private TimeDepositResponseMapper() {
    }

    static org.ikigaidigital.adapter.in.web.api.model.TimeDeposit toResponse(TimeDeposit deposit) {
        return new org.ikigaidigital.adapter.in.web.api.model.TimeDeposit(
                deposit.getId(),
                deposit.getPlanType(),
                Money.toAmount(deposit.getBalance()),
                deposit.getOpenedDate(),
                deposit.getLastInterestAppliedDate(),
                deposit.getWithdrawals().stream().map(TimeDepositResponseMapper::toResponse).toList());
    }

    private static Withdrawal toResponse(org.ikigaidigital.domain.Withdrawal withdrawal) {
        return new Withdrawal(withdrawal.id(), withdrawal.amount(), withdrawal.date());
    }
}
