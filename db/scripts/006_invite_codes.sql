-- liquibase formatted sql

-- changeset gym-progress:006_invite_codes

CREATE TABLE invite_codes (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code        VARCHAR(50) UNIQUE NOT NULL,
    used        BOOLEAN DEFAULT false,
    used_by     UUID REFERENCES users(id) ON DELETE SET NULL,
    created_by  UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT now(),
    used_at     TIMESTAMP WITH TIME ZONE
);

-- Add admin flag to users
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_admin BOOLEAN DEFAULT false;

-- rollback DROP TABLE invite_codes; ALTER TABLE users DROP COLUMN IF EXISTS is_admin;
