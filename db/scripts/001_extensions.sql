-- liquibase formatted sql

-- changeset gym-progress:001_extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- rollback DROP EXTENSION IF EXISTS "uuid-ossp";
