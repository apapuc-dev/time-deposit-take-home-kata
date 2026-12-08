package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositServiceTest {

    private final InMemoryRepository repository = new InMemoryRepository();

    // 2024-02-29T23:30 in UTC is already 2024-03-01 in Bucharest
    private final Clock clock = Clock.fixed(Instant.parse("2024-02-29T23:30:00Z"), ZoneId.of("Europe/Bucharest"));

    private final TimeDepositService service = new TimeDepositService(repository, new TimeDepositCalculator(), clock);

    @Test
    void updatesAndSavesEveryDepositAsOfTheGivenDate() {
        repository.deposits.add(new TimeDeposit(1, "premium", 10000.00, LocalDate.of(2024, 1, 1)));

        List<TimeDeposit> result = service.updateBalances(LocalDate.of(2024, 2, 16));

        assertThat(repository.saved).hasSize(1);
        assertThat(result).as("returns exactly the deposits it saved, without reloading")
                .usingElementComparator((a, b) -> a == b ? 0 : 1)
                .containsExactlyElementsOf(repository.saved);
        assertThat(repository.findAllCalls).isZero();
        assertThat(result.get(0).getBalance()).isEqualTo(10041.67);
        assertThat(result.get(0).getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 16));
    }

    @Test
    void usesTodayInTheClocksTimeZoneWhenNoDateIsGiven() {
        repository.deposits.add(new TimeDeposit(1, "basic", 10000.00, LocalDate.of(2024, 1, 1)));

        List<TimeDeposit> result = service.updateBalancesAsOfToday();

        assertThat(result.get(0).getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 3, 1));
        assertThat(result.get(0).getBalance()).isEqualTo(10008.33);
    }

    private static final class InMemoryRepository implements TimeDepositRepository {
        final List<TimeDeposit> deposits = new ArrayList<>();
        final List<TimeDeposit> saved = new ArrayList<>();
        int findAllCalls;

        @Override
        public List<TimeDeposit> findAll() {
            findAllCalls++;
            return deposits;
        }

        @Override
        public List<TimeDeposit> findAllForUpdate() {
            return deposits;
        }

        @Override
        public void saveBalances(List<TimeDeposit> toSave) {
            saved.addAll(toSave);
        }
    }
}
