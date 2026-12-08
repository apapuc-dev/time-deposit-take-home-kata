# Time deposits API (Java)

A REST API and PostgreSQL persistence around the production `TimeDepositCalculator`.

## Run it

Prerequisites: JDK 17+, Maven 3.9+, Docker (running).

```bash
cd java
mvn spring-boot:run
```

Spring Boot starts PostgreSQL from `compose.yaml`, Flyway creates the tables, the `demo` profile loads demo
data, and the API listens on <http://localhost:8080>.

To use your own database instead, run the jar with `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` set. The jar
creates the schema only; add `SPRING_PROFILES_ACTIVE=demo` if you also want the demo data.

> **Upgrading from an earlier version of this solution?** Its local database recorded the demo data as
> migration `V100`, which no longer exists, so Flyway refuses to start. Reset it once with
> `docker compose down` (in `java/`) and start again.

## Call the endpoints with Swagger

1. Open **<http://localhost:8080/swagger-ui.html>**. It shows the contract in
   [`src/main/resources/static/openapi.yaml`](src/main/resources/static/openapi.yaml) (also served at
   <http://localhost:8080/openapi.yaml>).
2. **Retrieve all time deposits:** expand `GET /time-deposits`, click **Try it out**, then **Execute**.
3. **Update all balances:** expand `POST /time-deposits/balance-updates`, click **Try it out**, optionally
   enter a `date` such as `2024-02-15` (leave it empty for today), then **Execute**. The response lists the
   deposits after the update.

Each update call applies one more month of interest, exactly like the production calculator.

The same with curl:

```bash
curl http://localhost:8080/time-deposits
curl -X POST "http://localhost:8080/time-deposits/balance-updates?date=2024-02-15"
curl -X POST  http://localhost:8080/time-deposits/balance-updates        # as of today
```

Health check (not part of the API): <http://localhost:8080/actuator/health>.

## Tests

```bash
cd java
mvn test        # needs Docker for the Testcontainers PostgreSQL tests
```

- `domain/TimeDepositCalculatorTest`: characterisation tests written against the original calculator before
  any change: every plan, every age boundary, unknown plans, the binary half-up rounding and repeated runs,
  all with literal expected values. They pass unchanged after the refactoring.
- `adapter/in/web/TimeDepositApiIntegrationTest`: HTTP to PostgreSQL in a container, literal balances, the
  default date, and a check that exactly two endpoints exist.
- `application/service/TimeDepositServiceTest`: the use cases with an in-memory repository.

## Design

Hexagonal (ports and adapters), contract first:

```
adapter/in/web          TimeDepositController implements the interface generated from openapi.yaml
      |
application/port/in     RetrieveTimeDepositsUseCase, UpdateBalancesUseCase
application/service     TimeDepositService (transaction, today's date, orchestration)
application/port/out    TimeDepositRepository
      |
adapter/out/persistence JPA entities on timeDeposits / withdrawals, Flyway migrations

domain                  TimeDeposit, Withdrawal, TimeDepositCalculator   (no framework code)
domain/interest         InterestRule + Basic / Student / Premium rules  (strategy)
config                  wiring
```

**Adding or changing a plan:** write an `InterestRule` (or extend `AnnualRateInterestRule` for a fixed annual
rate with an age window) and register it as a bean in `config/ApplicationConfig`. The calculator, the API and
the database do not change.

Assumptions are listed in [`../ASSUMPTIONS.md`](../ASSUMPTIONS.md) and AI usage in
[`../AI_USAGE.md`](../AI_USAGE.md).
