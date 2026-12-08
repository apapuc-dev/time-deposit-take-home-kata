package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end: HTTP -> controller -> service -> calculator -> PostgreSQL (Testcontainers).
 * Expected balances are literals, the same values the production calculator produces.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({TestcontainersConfiguration.class, TimeDepositApiIntegrationTest.FixedClock.class})
class TimeDepositApiIntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {
        /** "Today" for the default-date test: 2024-03-01 in UTC. */
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2024-03-01T10:00:00Z"), ZoneId.of("UTC"));
        }
    }

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping handlerMapping;

    RestClient http;

    @BeforeEach
    void setUp() {
        http = RestClient.create("http://localhost:" + port);

        jdbc.update("DELETE FROM \"withdrawals\"");
        jdbc.update("DELETE FROM \"timeDeposits\"");
        jdbc.update("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (1, 'basic',   DATE '2024-01-01', NULL,              1234567.00),
                       (2, 'student', DATE '2024-01-01', NULL,                10000.00),
                       (3, 'premium', DATE '2024-01-01', DATE '2023-12-01',  10000.00),
                       (4, 'gold',    DATE '2024-01-01', NULL,                10000.00),
                       (5, 'basic',   DATE '2024-01-01', NULL,                   18.00)
                """);
        jdbc.update("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (1, 1, 500.00, DATE '2024-01-20'),
                       (2, 1, 100.50, DATE '2024-01-10')
                """);
    }

    @Test
    void retrievesAllDepositsWithEveryRequiredField() {
        String body = http.get().uri("/time-deposits").retrieve().body(String.class);

        assertThat(body).isEqualTo("["
                + "{\"id\":1,\"planType\":\"basic\",\"balance\":1234567.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":null,\"withdrawals\":["
                + "{\"id\":2,\"amount\":100.50,\"date\":\"2024-01-10\"},"
                + "{\"id\":1,\"amount\":500.00,\"date\":\"2024-01-20\"}]},"
                + "{\"id\":2,\"planType\":\"student\",\"balance\":10000.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":null,\"withdrawals\":[]},"
                + "{\"id\":3,\"planType\":\"premium\",\"balance\":10000.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":\"2023-12-01\",\"withdrawals\":[]},"
                + "{\"id\":4,\"planType\":\"gold\",\"balance\":10000.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":null,\"withdrawals\":[]},"
                + "{\"id\":5,\"planType\":\"basic\",\"balance\":18.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":null,\"withdrawals\":[]}"
                + "]");
    }

    @Test
    void updatesAndStoresBalancesAsOfTheGivenDate() {
        http.post().uri("/time-deposits/balance-updates?date=2024-02-15").retrieve().toBodilessEntity();

        // age 45 days: basic and student earn, premium (needs > 45) and the unknown plan do not
        assertThat(storedBalances()).containsExactly(
                "1|1235595.81|2024-02-15",
                "2|10025.00|2024-02-15",
                "3|10000.00|2023-12-01",
                "4|10000.00|null",
                "5|18.01|2024-02-15");
    }

    @Test
    void returnsTheUpdatedDepositsExactlyAsStored() {
        String updated = http.post().uri("/time-deposits/balance-updates?date=2024-02-16").retrieve().body(String.class);

        assertThat(updated).isEqualTo("["
                + "{\"id\":1,\"planType\":\"basic\",\"balance\":1235595.81,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":\"2024-02-16\",\"withdrawals\":["
                + "{\"id\":2,\"amount\":100.50,\"date\":\"2024-01-10\"},"
                + "{\"id\":1,\"amount\":500.00,\"date\":\"2024-01-20\"}]},"
                + "{\"id\":2,\"planType\":\"student\",\"balance\":10025.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":\"2024-02-16\",\"withdrawals\":[]},"
                + "{\"id\":3,\"planType\":\"premium\",\"balance\":10041.67,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":\"2024-02-16\",\"withdrawals\":[]},"
                + "{\"id\":4,\"planType\":\"gold\",\"balance\":10000.00,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":null,\"withdrawals\":[]},"
                + "{\"id\":5,\"planType\":\"basic\",\"balance\":18.01,\"openedDate\":\"2024-01-01\","
                + "\"lastInterestAppliedDate\":\"2024-02-16\",\"withdrawals\":[]}"
                + "]");
        assertThat(http.get().uri("/time-deposits").retrieve().body(String.class)).isEqualTo(updated);
    }

    @Test
    void defaultsTheDateToToday() {
        http.post().uri("/time-deposits/balance-updates").retrieve().toBodilessEntity();

        // today is 2024-03-01 (fixed clock): age 60 days, all three known plans earn
        assertThat(storedBalances()).containsExactly(
                "1|1235595.81|2024-03-01",
                "2|10025.00|2024-03-01",
                "3|10041.67|2024-03-01",
                "4|10000.00|null",
                "5|18.01|2024-03-01");
    }

    @Test
    void eachCallAddsAnotherMonthOfInterest() {
        http.post().uri("/time-deposits/balance-updates?date=2024-02-20").retrieve().toBodilessEntity();
        http.post().uri("/time-deposits/balance-updates?date=2024-02-20").retrieve().toBodilessEntity();

        assertThat(storedBalances()).containsExactly(
                "1|1236625.47|2024-02-20",
                "2|10050.06|2024-02-20",
                "3|10083.51|2024-02-20",
                "4|10000.00|null",
                "5|18.03|2024-02-20");
    }

    @Test
    void exposesExactlyTwoApiEndpoints() {
        Set<String> apiEndpoints = handlerMapping.getHandlerMethods().entrySet().stream()
                .filter(e -> e.getValue().getBeanType().getPackageName().startsWith("org.ikigaidigital"))
                .map(e -> describe(e.getKey()))
                .collect(Collectors.toSet());

        assertThat(apiEndpoints).containsExactlyInAnyOrder(
                "[GET] [/time-deposits]",
                "[POST] [/time-deposits/balance-updates]");
    }

    private static String describe(RequestMappingInfo info) {
        return info.getMethodsCondition().getMethods() + " " + info.getPathPatternsCondition().getPatternValues();
    }

    private java.util.List<String> storedBalances() {
        return jdbc.query(
                "SELECT \"id\", \"balance\", \"lastInterestAppliedDate\" FROM \"timeDeposits\" ORDER BY \"id\"",
                (rs, i) -> rs.getInt(1) + "|" + rs.getBigDecimal(2) + "|" + rs.getDate(3));
    }
}
