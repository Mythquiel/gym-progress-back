-- liquibase formatted sql

-- changeset gymprogress:008_password_reset
ALTER TABLE users ADD COLUMN password_reset_token_hash VARCHAR(64) UNIQUE;
ALTER TABLE users ADD COLUMN password_reset_expires_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE users ADD COLUMN password_reset_requested_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE users ADD COLUMN session_version INTEGER NOT NULL DEFAULT 0;

-- rollback ALTER TABLE users DROP COLUMN session_version;
-- rollback ALTER TABLE users DROP COLUMN password_reset_requested_at;
-- rollback ALTER TABLE users DROP COLUMN password_reset_expires_at;
-- rollback ALTER TABLE users DROP COLUMN password_reset_token_hash;
