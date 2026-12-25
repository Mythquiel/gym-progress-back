-- liquibase formatted sql

-- changeset gymprogress:009_enable_rls splitStatements:false
-- Supabase exposes every table in the public schema through its PostgREST API.
-- With RLS off, the `anon` / `authenticated` roles can read them. Turning RLS on
-- without any policy denies that access. The backend connects as the table owner
-- (postgres), which bypasses RLS, so the application is not affected.
DO $$
DECLARE
    t record;
BEGIN
    FOR t IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' LOOP
        EXECUTE format('ALTER TABLE public.%I ENABLE ROW LEVEL SECURITY', t.tablename);
    END LOOP;
END $$;

-- rollback ALTER TABLE public.databasechangelog DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.databasechangeloglock DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.exercises DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.invite_codes DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.sets DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.users DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.workout_exercises DISABLE ROW LEVEL SECURITY;
-- rollback ALTER TABLE public.workouts DISABLE ROW LEVEL SECURITY;
