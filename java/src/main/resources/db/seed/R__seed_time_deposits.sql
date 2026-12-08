-- Demo data, loaded only with the `demo` profile. Repeatable and idempotent: re-running it never
-- duplicates or overwrites rows.
-- Covers every plan and age window. Balances already reflect the withdrawals below.
INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
VALUES (1, 'basic',   DATE '2024-01-01', NULL, 1234567.00),
       (2, 'basic',   DATE '2026-11-20', NULL,     100.00),
       (3, 'student', DATE '2026-06-01', NULL,    5000.00),
       (4, 'student', DATE '2025-01-10', NULL,    8000.00),
       (5, 'premium', DATE '2025-03-15', NULL,   25000.00),
       (6, 'premium', DATE '2026-11-01', NULL,   15000.00),
       (7, 'gold',    DATE '2025-05-05', NULL,    1000.00)
ON CONFLICT ("id") DO NOTHING;

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
VALUES (1, 1, 10000.00, DATE '2024-06-30'),
       (2, 1,  2500.00, DATE '2025-02-14'),
       (3, 3,   250.00, DATE '2026-09-01'),
       (4, 5,  1000.00, DATE '2025-12-24')
ON CONFLICT ("id") DO NOTHING;
