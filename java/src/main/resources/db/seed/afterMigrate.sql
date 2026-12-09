-- Demo data. This is a Flyway SQL callback, not a migration: Flyway runs it after every migrate, so on every
-- start with the `demo` profile, and never records it in flyway_schema_history. The profile can therefore be
-- switched on and off on the same database. It inserts only rows that are missing (ON CONFLICT DO NOTHING),
-- so existing rows are never duplicated or overwritten.
--
-- Every date is relative to the database's current date, so the demo covers each plan window whenever it
-- is first started. Ages stay well away from the 30/45/366-day boundaries, so a one-day time-zone
-- difference between the database and the application cannot move a deposit across one.
--
-- | id | plan    | age (days) | window on first start        |
-- |----|---------|-----------:|------------------------------|
-- | 1  | basic   |        700 | earns                        |
-- | 2  | basic   |         10 | too young                    |
-- | 3  | student |        200 | earns                        |
-- | 4  | student |        500 | too old                      |
-- | 5  | premium |        400 | earns                        |
-- | 6  | premium |         38 | older than 30, not yet 45    |
-- | 7  | gold    |        300 | unknown plan, never earns    |
--
-- Balances already reflect the withdrawals below.
INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
VALUES (1, 'basic',   CURRENT_DATE - 700, NULL, 1234567.00),
       (2, 'basic',   CURRENT_DATE - 10,  NULL,     100.00),
       (3, 'student', CURRENT_DATE - 200, NULL,    5000.00),
       (4, 'student', CURRENT_DATE - 500, NULL,    8000.00),
       (5, 'premium', CURRENT_DATE - 400, NULL,   25000.00),
       (6, 'premium', CURRENT_DATE - 38,  NULL,   15000.00),
       (7, 'gold',    CURRENT_DATE - 300, NULL,    1000.00)
ON CONFLICT ("id") DO NOTHING;

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
VALUES (1, 1, 10000.00, CURRENT_DATE - 500),
       (2, 1,  2500.00, CURRENT_DATE - 200),
       (3, 3,   250.00, CURRENT_DATE - 100),
       (4, 5,  1000.00, CURRENT_DATE - 150)
ON CONFLICT ("id") DO NOTHING;
