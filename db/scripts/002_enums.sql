-- liquibase formatted sql

-- changeset gym-progress:002_enums
CREATE TYPE exercise_category AS ENUM ('STRENGTH', 'CARDIO', 'FLEXIBILITY', 'CUSTOM');
-- rollback DROP TYPE IF EXISTS exercise_category;
