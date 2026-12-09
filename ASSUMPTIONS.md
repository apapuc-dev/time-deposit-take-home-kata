# Assumptions

Details the brief leaves open, what I assumed, and why.

## Calculator

1. **Refactoring the calculator's internals is allowed; its results are not.** The brief says to keep the
   behaviour unchanged but also asks for an extensible design. I first pinned the production behaviour with
   literal-value tests, then moved each plan into its own `InterestRule` (strategy). The no-arg constructor,
   the method `updateBalance(List<TimeDeposit>, LocalDate)` and every expected value are unchanged.
   `TimeDepositCalculator` and `TimeDeposit` did move from `org.ikigaidigital` to `org.ikigaidigital.domain`,
   to separate the domain from the adapters. Nothing in this codebase called them from the old package, so an
   external caller would only need an import change; I added no compatibility shims.
2. **The code wins over the README, including its quirks.** Rounding uses `new BigDecimal(double)`, so the
   *binary* value is rounded: an interest of 0.015 is really 0.01499... and rounds down (tested: 18.00 basic
   becomes 18.01, not 18.02). The date is stamped when the *unrounded* interest is above zero, so a tiny
   balance can get `lastInterestAppliedDate` with 0.00 added. Both are kept.
3. **Plan types are free text and case-sensitive.** `Basic` or `gold` are stored and returned but earn
   nothing, as in the calculator. No database constraint limits the values, so new plans need no migration.
4. **The calculator keeps using `double`.** Changing it to `BigDecimal` would change some results. Balances
   are converted only at the edges: stored as `NUMERIC(19,2)` and returned with 2 decimals, rounding the
   double half-up to cents (for example 10008.329999999999927 is stored as 10008.33).
5. **The 30-day minimum applies to every plan, including future ones.** The original code checked
   `age > 30` before looking at the plan type at all, so the calculator keeps that check itself and consults
   no interest rule for a deposit 30 days old or younger.

## Update endpoint

6. **Each call is one monthly run and is not idempotent.** The calculator adds a month of interest on every
   call and never reads `lastInterestAppliedDate`, so calling twice for the same date pays twice. I kept that,
   documented it in the contract and tested it; deciding when to run it (e.g. a monthly scheduler) is the
   caller's job.
7. **"Today" is the server's date.** It uses the JVM time zone unless `TIME_DEPOSITS_TIME_ZONE` is set
   (e.g. `Europe/Bucharest`), so the default date is predictable around midnight.
8. **Any date is accepted, past or future.** A date before a deposit's opening date gives a negative age,
   so that deposit earns nothing, as in the calculator. Input validation was out of scope.
9. **Shape: `POST /time-deposits/balance-updates?date=yyyy-MM-dd`, returning the updated deposits.**
   `POST` because the call is not idempotent; the response saves a second call to see the result.
10. **A run is all-or-nothing.** It runs in one transaction and locks the deposit rows, so two concurrent runs
   cannot interleave and lose an update.

## Data

11. **Withdrawals are history only.** The calculator ignores them and the brief only asks to return them, so
    they do not change interest or balances. Seeded balances already reflect the seeded withdrawals.
12. **Ids are assigned by the seed data.** There is no create endpoint, so the tables have plain integer
    primary keys rather than generated ones.
13. **Ordering:** deposits by `id`, withdrawals by `date` then `id`.
14. **Table and column names are kept exactly as given** (`timeDeposits`, `planType`, ...), quoted in
    PostgreSQL so the camelCase survives.
15. **Single currency**, as stated: amounts carry no currency field.
16. **Seed data is demo data, not part of the schema.** It is a Flyway SQL callback (`db/seed/afterMigrate.sql`),
    not a migration, loaded only by the `demo` profile (on for `mvn spring-boot:run`). It inserts only missing rows
    and is never recorded in the schema history, so a real database gets the schema alone, the same database can
    be started with or without `demo`, and the seed never blocks future schema migrations.

## Scope

17. **Only the Java starter is used.** The other language folders are left untouched as they were provided.
