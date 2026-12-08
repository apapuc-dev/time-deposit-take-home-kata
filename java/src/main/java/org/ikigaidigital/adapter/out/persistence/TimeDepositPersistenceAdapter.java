package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.Money;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
class TimeDepositPersistenceAdapter implements TimeDepositRepository {

    private final TimeDepositJpaRepository jpaRepository;

    TimeDepositPersistenceAdapter(TimeDepositJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return jpaRepository.findAllWithWithdrawals().stream().map(TimeDepositPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        return jpaRepository.findAllForUpdate().stream().map(TimeDepositPersistenceAdapter::toDomain).toList();
    }

    @Override
    public void saveBalances(List<TimeDeposit> deposits) {
        Map<Integer, TimeDepositEntity> entitiesById = jpaRepository
                .findAllById(deposits.stream().map(TimeDeposit::getId).toList())
                .stream()
                .collect(Collectors.toMap(TimeDepositEntity::getId, Function.identity()));

        for (TimeDeposit deposit : deposits) {
            entitiesById.get(deposit.getId())
                    .updateBalance(Money.toAmount(deposit.getBalance()), deposit.getLastInterestAppliedDate());
        }
        jpaRepository.flush();
    }

    private static TimeDeposit toDomain(TimeDepositEntity entity) {
        return new TimeDeposit(
                entity.getId(),
                entity.getPlanType(),
                Money.toDouble(entity.getBalance()),
                entity.getOpenedDate(),
                entity.getLastInterestAppliedDate(),
                entity.getWithdrawals().stream().map(TimeDepositPersistenceAdapter::toDomain).toList());
    }

    private static Withdrawal toDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount(), entity.getDate());
    }
}
