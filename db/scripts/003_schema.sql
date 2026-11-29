-- liquibase formatted sql

-- changeset gym-progress:003_schema

CREATE TABLE users (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username    VARCHAR(100) UNIQUE NOT NULL,
    email       VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100),
    weight_unit  VARCHAR(10) DEFAULT 'kg',
    dark_mode    BOOLEAN DEFAULT true,
    default_rest_time INTEGER DEFAULT 90,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE TABLE exercises (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name          VARCHAR(255) NOT NULL,
    category      exercise_category NOT NULL,
    muscle_groups TEXT[] DEFAULT '{}',
    equipment     TEXT[] DEFAULT '{}',
    image_url     VARCHAR(500),
    is_default    BOOLEAN DEFAULT false,
    user_id       UUID REFERENCES users(id) ON DELETE CASCADE,
    created_at    TIMESTAMP WITH TIME ZONE DEFAULT now(),
    CONSTRAINT chk_exercise_ownership CHECK (
        (is_default = true AND user_id IS NULL) OR
        (is_default = false AND user_id IS NOT NULL)
    )
);

CREATE TABLE workouts (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    date        DATE NOT NULL,
    duration    INTEGER,
    completed   BOOLEAN DEFAULT false,
    notes       TEXT,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE TABLE workout_exercises (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    workout_id  UUID NOT NULL REFERENCES workouts(id) ON DELETE CASCADE,
    exercise_id UUID NOT NULL REFERENCES exercises(id),
    order_index INTEGER NOT NULL DEFAULT 0,
    notes       TEXT,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE TABLE sets (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    workout_exercise_id UUID NOT NULL REFERENCES workout_exercises(id) ON DELETE CASCADE,
    reps                INTEGER,
    weight              DECIMAL(10,2),
    duration            INTEGER,
    distance            DECIMAL(10,2),
    completed           BOOLEAN DEFAULT false,
    notes               TEXT,
    order_index         INTEGER NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_exercises_user_id ON exercises(user_id);
CREATE INDEX idx_exercises_is_default ON exercises(is_default);
CREATE INDEX idx_workouts_user_id ON workouts(user_id);
CREATE INDEX idx_workouts_date ON workouts(date);
CREATE INDEX idx_workout_exercises_workout_id ON workout_exercises(workout_id);
CREATE INDEX idx_sets_workout_exercise_id ON sets(workout_exercise_id);

-- rollback DROP TABLE IF EXISTS sets CASCADE;
-- rollback DROP TABLE IF EXISTS workout_exercises CASCADE;
-- rollback DROP TABLE IF EXISTS workouts CASCADE;
-- rollback DROP TABLE IF EXISTS exercises CASCADE;
-- rollback DROP TABLE IF EXISTS users CASCADE;
