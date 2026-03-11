-- Seed default keywords on first run.
-- MERGE (upsert) ensures this is safe to run repeatedly.
MERGE INTO keywords (name, active)
    KEY (name)
    VALUES ('java', true);

MERGE INTO keywords (name, active)
    KEY (name)
    VALUES ('kotlin', true);
