--liquibase formatted sql
--changeset gymprogress:007_user_preferences

ALTER TABLE users ADD COLUMN IF NOT EXISTS hidden_body_parts TEXT[] DEFAULT '{}';
ALTER TABLE users ADD COLUMN IF NOT EXISTS hidden_equipment TEXT[] DEFAULT '{}';
