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

The same database can be started with or without the `demo` profile: the demo data is a Flyway callback that
only inserts missing rows, so switching between `mvn spring-boot:run` and a plain start is safe.

> **Database left over from an earlier version of this solution?** The app still starts (Flyway ignores the old
> `V100` demo migration it recorded), but it keeps the old demo rows with fixed 2024–2026 dates, so the expected
> results below won't match, and a future schema migration numbered below 100 would be refused on it. Run
> `docker compose down` once (in `java/`) to get the relative-date demo data.

## Call the endpoints with Swagger

1. Open **<http://localhost:8080/swagger-ui.html>**. It shows the contract in
   [`src/main/resources/static/openapi.yaml`](src/main/resources/static/openapi.yaml) (also served at
   <http://localhost:8080/openapi.yaml>).
2. **Retrieve all time deposits:** expand `GET /time-deposits`, click **Try it out**, then **Execute**.
3. **Update all balances:** expand `POST /time-deposits/balance-updates`, click **Try it out**, leave `date`
   empty (today), then **Execute**. The response lists the deposits after the update. On fresh demo data:

   | id | plan    | balance before | after       | why                          |
   |----|---------|---------------:|------------:|------------------------------|
   | 1  | basic   |   1234567.00   | 1235595.81  | 700 days old: earns 1%       |
   | 2  | basic   |       100.00   |     100.00  | 10 days old: too young       |
   | 3  | student |      5000.00   |    5012.50  | 200 days old: earns 3%       |
   | 4  | student |      8000.00   |    8000.00  | 500 days old: too old        |
   | 5  | premium |     25000.00   |   25104.17  | 400 days old: earns 5%       |
   | 6  | premium |     15000.00   |   15000.00  | 38 days old: not yet 45      |
   | 7  | gold    |      1000.00   |    1000.00  | unknown plan                 |

   Deposits 1, 3 and 5 also get today's date as `lastInterestAppliedDate`. To run as of another day, type a
   date such as `2027-06-30` in `date`; a date before a deposit's opening date earns it nothing.

Each update call applies one more month of interest, exactly like the production calculator, so a second call
grows the balances of 1, 3 and 5 again.

The same with curl:

```bash
curl http://localhost:8080/time-deposits
curl -X POST  http://localhost:8080/time-deposits/balance-updates                  # as of today
curl -X POST "http://localhost:8080/time-deposits/balance-updates?date=2027-06-30"  # as of a given date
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
rate with an age window) and add it to `domain/interest/ProductionInterestRules`. That list is the only place
plans are registered: both `new TimeDepositCalculator()` and the application use it. The calculator, the API
and the database do not change.

Assumptions are listed in [`../ASSUMPTIONS.md`](../ASSUMPTIONS.md) and AI usage in
[`../AI_USAGE.md`](../AI_USAGE.md).
