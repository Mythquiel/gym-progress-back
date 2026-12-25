--liquibase formatted sql
--changeset gymprogress:010_calorie_profile

-- Optional body data used (only when the user opts in) to estimate calories burned.
ALTER TABLE users ADD COLUMN IF NOT EXISTS calories_enabled BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS body_weight_kg NUMERIC(5,1);
ALTER TABLE users ADD COLUMN IF NOT EXISTS height_cm SMALLINT;
ALTER TABLE users ADD COLUMN IF NOT EXISTS age_years SMALLINT;
ALTER TABLE users ADD COLUMN IF NOT EXISTS sex VARCHAR(10);

-- rollback ALTER TABLE users DROP COLUMN IF EXISTS sex;
-- rollback ALTER TABLE users DROP COLUMN IF EXISTS age_years;
-- rollback ALTER TABLE users DROP COLUMN IF EXISTS height_cm;
-- rollback ALTER TABLE users DROP COLUMN IF EXISTS body_weight_kg;
-- rollback ALTER TABLE users DROP COLUMN IF EXISTS calories_enabled;
