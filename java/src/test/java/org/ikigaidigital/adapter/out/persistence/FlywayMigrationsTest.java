package org.ikigaidigital.adapter.out.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/** The migrations themselves, against a real PostgreSQL, without a Spring context. */
@Testcontainers
class FlywayMigrationsTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private static Flyway flyway(String... locations) {
        return Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations(locations)
                .load();
    }

    @Test
    void demoSeedLoadsEveryDepositAndWithdrawalAndAFutureSchemaMigrationStillApplies() throws SQLException {
        flyway("classpath:db/migration", "classpath:db/seed").migrate();

        assertThat(count("timeDeposits")).isEqualTo(7);
        assertThat(count("withdrawals")).isEqualTo(4);

        assertThatCode(() -> flyway("classpath:db/migration", "classpath:db/seed", "classpath:db/probe").migrate())
                .doesNotThrowAnyException();
        assertThat(count("flywayProbe")).isZero();
    }

    private static int count(String table) throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT count(*) FROM \"" + table + "\"")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
