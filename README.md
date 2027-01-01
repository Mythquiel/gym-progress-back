# Gymmetry API

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

REST API for **Gymmetry**, a personal strength-training log. Spring Boot + PostgreSQL.

This is the **backend**. The PWA frontend lives in the [`gym-tracker-front`](https://github.com/Mythquiel/gym-tracker-front) repository.

## Tech stack

- Java 25, Spring Boot 3.5.7
- Spring Data JPA + PostgreSQL
- Spring Security + JWT (JJWT 0.12.5)
- Liquibase (database migrations)
- MapStruct + Lombok
- Gradle

## Architecture

```
iPhone (PWA) → Vercel (frontend) → Fly.io (this API) → Supabase (PostgreSQL)
```

## Project structure

```
src/main/java/com/gymprogress/
├── api/            # REST controllers + DTOs + mappers
├── app/            # services + repositories
├── domain/         # JPA entities + enums
└── security/       # JWT + SecurityConfig
db/                 # Liquibase changelog and SQL migrations
.github/workflows/  # CI/CD (migrations + Fly.io deploy)
```

## Getting started

Requirements: JDK 25, Docker.

### 1. Database

```bash
docker compose up -d      # PostgreSQL 16 on localhost:5432 (user/password/db: gym / gym / gym_progress)
```

### 2. Configuration

```bash
cp .env.example .env      # then edit the values; .env is git-ignored
```

| Variable | Description |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | JDBC connection |
| `JWT_SECRET` | signing key, at least 32 characters. Use a different one in production |
| `JWT_EXPIRATION_MS`, `JWT_REFRESH_EXPIRATION_MS` | access / refresh token lifetime (defaults: 1 h / 7 days) |
| `CORS_ALLOWED_ORIGINS` | frontend origin(s), exactly as in the browser (no trailing `/`) |
| `PASSWORD_RESET_ENABLED` | enables the password-reset flow (default `false`) |
| `FRONTEND_URL` | public frontend URL used in reset e-mails |
| `MAIL_*` | SMTP settings, see [Password reset](#password-reset) |

### 3. Migrations

`./gradlew liquibaseUpdate` reads `liquibase.properties` (git-ignored). Create it for your local database:

```properties
changeLogFile=db/changelog.yaml
url=jdbc:postgresql://localhost:5432/gym_progress
username=gym
password=gym
```

```bash
./gradlew liquibaseUpdate
```

> `liquibase.properties` takes precedence over `LIQUIBASE_COMMAND_*` environment variables, so Gradle will quietly use
> the local database even if you export production settings. For any non-local database use the Docker command in
> [Manual migration](#manual-migration).

### 4. Run and test

```bash
./gradlew bootRun         # http://localhost:8080
./gradlew test
```

Health check: `GET /actuator/health`.

### First user

Registration requires an invite code and a fresh database has none. Create the first one in SQL:

```sql
INSERT INTO invite_codes (code) VALUES ('your-first-code');
```

After registering you can make yourself an admin (`UPDATE users SET is_admin = true WHERE email = '...';`).
Admins can generate and list further codes through the API.

## API

All endpoints except those marked *public* require `Authorization: Bearer <access token>`.

### Auth (`/api/auth`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/register` | Register with an invite code (*public*) |
| POST | `/login` | Log in, returns access and refresh tokens (*public*) |
| POST | `/refresh` | Refresh the access token (*public*) |
| GET | `/me` | Current user |
| PUT | `/password` | Change password |
| POST | `/forgot-password` | Request a reset e-mail (*public*) |
| POST | `/reset-password` | Set a new password with a reset token (*public*) |
| POST | `/invite-codes` | Generate an invite code (admin). Optional body `{ "email": "...", "language": "pl\|en" }` also e-mails the code; the response has `emailSent` |
| GET | `/invite-codes` | List all invite codes with their status and who used them (admin) |

### Workouts (`/api/workouts`)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | List workouts (paginated) |
| POST | `/` | Create a workout |
| GET | `/{id}` | Workout details |
| PUT | `/{id}` | Update a workout |
| DELETE | `/{id}` | Delete a workout |
| POST | `/{id}/exercises` | Add an exercise to a workout |
| PUT | `/{id}/exercises/order` | Reorder the exercises: body `{"workoutExerciseIds": [...]}` must list exactly all of the workout's exercises |
| DELETE | `/{id}/exercises/{weId}` | Remove an exercise from a workout |
| POST | `/{id}/exercises/{weId}/sets` | Add a set |

### Exercises, sets, profile, migration

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/exercises` | Exercise catalog (built-in + own) |
| POST | `/api/exercises` | Create a custom exercise |
| DELETE | `/api/exercises/{id}` | Delete a custom exercise |
| PUT | `/api/sets/{id}` | Update a set |
| DELETE | `/api/sets/{id}` | Delete a set |
| GET | `/api/profile` | User settings |
| PUT | `/api/profile` | Update settings |
| POST | `/api/migrate` | Import data from the old localStorage version |

## Database schema

```
users ──< workouts ──< workout_exercises ──< sets
                              │
exercises ────────────────────┘
```

- **users** — accounts and preferences (units, theme, rest time)
- **exercises** — exercise catalog (700+ built-in plus per-user custom ones)
- **workouts** — training sessions
- **workout_exercises** — exercises within a workout
- **sets** — sets (reps, weight, duration, distance)
- **invite_codes** — registration invitations

Migrations live in `db/scripts/` and are listed in `db/changelog.yaml`. Add a new numbered SQL file and include it there.

## CI/CD (GitHub Actions)

`.github/workflows/deploy.yml` runs on every push or merge to `main`:

1. **Liquibase update** on Supabase (`db/changelog.yaml`)
2. **`flyctl deploy`** to Fly.io (app `gymmetry-api`)

A failed migration stops the deploy, so new code never runs against an old schema. The frontend is deployed
separately by Vercel on every merge to `main`.

### Commit message tags

Put a tag anywhere in the commit message (for a squash merge: the PR title or description). Case-insensitive.

| Tag | Liquibase | Fly deploy |
|---|---|---|
| *(none)* | yes | yes |
| `[NO-DB]` | skipped | yes |
| `[DB-ONLY]` | yes | skipped |
| `[NO-DEPLOY]` | skipped | skipped |

`[NO-DEPLOY]` wins over the others. `[NO-DB]` together with `[DB-ONLY]` contradict each other, so nothing runs.
GitHub's built-in `[skip ci]` also works (skips the whole workflow).

### Manual run

Actions → *Deploy backend* → *Run workflow* → `mode`: `all`, `db-only` or `deploy-only`.

### One-time setup

In the GitHub repository: **Settings → Secrets and variables → Actions → New repository secret**.

| Secret | Value |
|---|---|
| `SUPABASE_DB_URL` | `jdbc:postgresql://<session-pooler-host>:5432/postgres?sslmode=require` |
| `SUPABASE_DB_USER` | `postgres.<project-ref>` |
| `SUPABASE_DB_PASSWORD` | Supabase database password |
| `FLY_API_TOKEN` | output of `flyctl tokens create deploy -a gymmetry-api` |

Use Supabase's *session* pooler (port 5432), not the transaction pooler (6543). Optional approval gate:
**Settings → Environments → production → Required reviewers** makes every migration wait for your approval.

The runtime configuration of the API lives in Fly secrets (`flyctl secrets set ...`): `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `FRONTEND_URL`, `PASSWORD_RESET_ENABLED`, `MAIL_PASSWORD`.
Changing a secret restarts the machine. `fly.toml` runs a single always-on `shared-cpu-1x` machine with 512 MB.
The JVM needs roughly 225 MB, and 256 MB machines ran out of memory under load in testing.

### Manual migration

Run Liquibase through Docker with explicit parameters:

```bash
read -s DBPASS
docker run --rm -v "$PWD:/liquibase/changelog" liquibase/liquibase:4.28 \
  --searchPath=/liquibase/changelog --changelog-file=db/changelog.yaml \
  --url='jdbc:postgresql://<session-pooler-host>:5432/postgres?sslmode=require' \
  --username='postgres.<project-ref>' --password="$DBPASS" update
unset DBPASS
```

### Security notes

- Never commit `.env`, passwords or tokens. Only placeholders belong in `.env.example` and in docs.
- Supabase exposes tables of the `public` schema through its own REST API. This API connects as the `postgres` role
  and doesn't use that, so consider enabling Row Level Security (without policies) on all tables to close it off.

## Password reset

The frontend provides `/forgot-password` and `/reset-password`. The API:

- `POST /api/auth/forgot-password` — `{ "email": "user@example.com", "language": "pl" }`; returns `202` with no body
  whether or not the account exists. Language: `pl` (default) or `en`.
- `POST /api/auth/reset-password` — `{ "token": "...", "newPassword": "..." }`; `204` on success, `400` with code
  `INVALID_RESET_TOKEN` for an expired or used token.

The e-mail is sent through Gmail SMTP (`smtp.gmail.com:587`, STARTTLS) from `Gymmetry <gymmetry.app@gmail.com>`.
No custom domain is needed.

1. On the sender account enable 2-step verification.
2. Create an app password at <https://myaccount.google.com/apppasswords>.
3. Put the 16-character password (no spaces) in `MAIL_PASSWORD`: in your private `.env` locally, and as a
   Fly secret in production (`flyctl secrets set MAIL_PASSWORD=...`). Use the Google *app password*, not the account
   password, and never put it in `application.properties`, `fly.toml` or `.env.example`.
4. Set `PASSWORD_RESET_ENABLED=true` and `FRONTEND_URL` to the real frontend URL (not the backend's). Without
   `PASSWORD_RESET_ENABLED` the feature stays off.

For local testing you can use a mail catcher such as Mailpit: `MAIL_HOST=localhost`, `MAIL_PORT=1025`,
`MAIL_SMTP_AUTH=false`, `MAIL_STARTTLS_ENABLED=false`, `MAIL_FROM=noreply@gymmetry.test`.

How it behaves:

- The link expires after 15 minutes, is single-use and replaces any earlier link.
- Only a hash of the token is stored. The token travels in the URL fragment (`#token=...`), so it doesn't reach
  frontend server logs or the `Referer` header.
- The e-mail address must match the one on the account.
- Sending is asynchronous after the transaction commits; at most one message per minute per account. SMTP errors are
  logged without addresses or tokens. The queue is in memory, so a process restart may require requesting a new link.
- A reset invalidates earlier access and refresh tokens (session version in the database). A normal password change
  invalidates pending reset links.
- Behind a public reverse proxy, rate-limit `/api/auth/forgot-password` and `/api/auth/reset-password` per IP.
- An SMTP failure doesn't mark the API as unhealthy (`management.health.mail.enabled=false`).
