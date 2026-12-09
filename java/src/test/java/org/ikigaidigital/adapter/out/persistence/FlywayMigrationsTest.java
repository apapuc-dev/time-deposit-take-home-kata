package org.ikigaidigital.adapter.out.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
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

/** The schema migrations and the demo seed callback, against a real PostgreSQL, without a Spring context. */
@Testcontainers
class FlywayMigrationsTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private static final String SCHEMA = "classpath:db/migration";
    private static final String DEMO_SEED = "classpath:db/seed";

    private static Flyway flyway(String... locations) {
        return Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .cleanDisabled(false)
                .locations(locations)
                .load();
    }

    @BeforeEach
    void startFromAnEmptyDatabase() {
        flyway(SCHEMA).clean();
    }

    @Test
    void demoSeedLoadsEveryDepositAndWithdrawalWithAgesRelativeToToday() throws SQLException {
        flyway(SCHEMA, DEMO_SEED).migrate();

        assertThat(count("timeDeposits")).isEqualTo(7);
        assertThat(count("withdrawals")).isEqualTo(4);
        // Ages relative to today, well away from the 30/45/366-day boundaries
        assertThat(rows("SELECT \"id\" || ':' || \"planType\" || ':' || (CURRENT_DATE - \"openedDate\")"
                + " FROM \"timeDeposits\" ORDER BY \"id\""))
                .containsExactly("1:basic:700", "2:basic:10", "3:student:200", "4:student:500",
                        "5:premium:400", "6:premium:38", "7:gold:300");
        assertThat(rows("SELECT count(*) FROM \"withdrawals\" w JOIN \"timeDeposits\" d"
                + " ON d.\"id\" = w.\"timeDepositId\""
                + " WHERE w.\"date\" <= d.\"openedDate\" OR w.\"date\" >= CURRENT_DATE"))
                .containsExactly("0");
    }

    @Test
    void aLaterSchemaMigrationStillAppliesAfterTheDemoSeed() throws SQLException {
        flyway(SCHEMA, DEMO_SEED).migrate();

        assertThatCode(() -> flyway(SCHEMA, DEMO_SEED, "classpath:db/probe").migrate())
                .doesNotThrowAnyException();
        assertThat(count("flywayProbe")).isZero();
    }

    @Test
    void theDemoProfileCanBeSwitchedOffAndOnAgainOnTheSameDatabase() throws SQLException {
        flyway(SCHEMA, DEMO_SEED).migrate();

        assertThatCode(() -> flyway(SCHEMA).migrate()).doesNotThrowAnyException();
        assertThatCode(() -> flyway(SCHEMA, DEMO_SEED).migrate()).doesNotThrowAnyException();

        assertThat(count("timeDeposits")).isEqualTo(7);
        assertThat(count("withdrawals")).isEqualTo(4);
        assertThat(rows("SELECT count(*) FROM \"flyway_schema_history\" WHERE \"script\" ILIKE '%seed%'"))
                .containsExactly("0");
    }

    private static java.util.List<String> rows(String sql) throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            java.util.List<String> result = new java.util.ArrayList<>();
            while (rs.next()) {
                result.add(rs.getString(1));
            }
            return result;
        }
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
