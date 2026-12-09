-- Test-only stand-in for a later schema migration (e.g. V2__...). Guards against the earlier V100 problem,
-- where the demo seed, as a high-numbered versioned migration, blocked any later schema migration.
CREATE TABLE "flywayProbe" ("id" INTEGER PRIMARY KEY);
