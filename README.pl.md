# Gymmetry API

[🇬🇧 English](README.md) · 🇵🇱 Polski

REST API dla **Gymmetry**, osobistego dziennika treningów siłowych. Spring Boot + PostgreSQL.

To jest **backend**. Frontend (PWA) jest w repozytorium [`gym-tracker-front`](https://github.com/Mythquiel/gym-tracker-front).

## Stack

- Java 25, Spring Boot 3.5.7
- Spring Data JPA + PostgreSQL
- Spring Security + JWT (JJWT 0.12.5)
- Liquibase (migracje bazy danych)
- MapStruct + Lombok
- Gradle

## Architektura

```
iPhone (PWA) → Vercel (frontend) → Fly.io (to API) → Supabase (PostgreSQL)
```

## Struktura projektu

```
src/main/java/com/gymprogress/
├── api/            # kontrolery REST + DTO + mappery
├── app/            # serwisy + repozytoria
├── domain/         # encje JPA + enumy
└── security/       # JWT + SecurityConfig
db/                 # changelog Liquibase i migracje SQL
.github/workflows/  # CI/CD (migracje + deploy na Fly.io)
```

## Uruchomienie lokalne

Wymagania: JDK 25, Docker.

### 1. Baza danych

```bash
docker compose up -d      # PostgreSQL 16 na localhost:5432 (użytkownik/hasło/baza: gym / gym / gym_progress)
```

### 2. Konfiguracja

```bash
cp .env.example .env      # potem edytuj wartości; .env jest ignorowany przez Git
```

| Zmienna | Opis |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | połączenie JDBC |
| `JWT_SECRET` | klucz podpisu, minimum 32 znaki. Na produkcji użyj innego |
| `JWT_EXPIRATION_MS`, `JWT_REFRESH_EXPIRATION_MS` | czas życia tokenu dostępu / odświeżania (domyślnie 1 h / 7 dni) |
| `CORS_ALLOWED_ORIGINS` | adres(y) frontendu dokładnie tak, jak w przeglądarce (bez `/` na końcu) |
| `PASSWORD_RESET_ENABLED` | włącza odzyskiwanie hasła (domyślnie `false`) |
| `FRONTEND_URL` | publiczny adres frontendu używany w mailach resetu |
| `MAIL_*` | ustawienia SMTP, patrz [Odzyskiwanie hasła](#odzyskiwanie-hasła) |

### 3. Migracje

`./gradlew liquibaseUpdate` czyta `liquibase.properties` (ignorowany przez Git). Utwórz go dla lokalnej bazy:

```properties
changeLogFile=db/changelog.yaml
url=jdbc:postgresql://localhost:5432/gym_progress
username=gym
password=gym
```

```bash
./gradlew liquibaseUpdate
```

> `liquibase.properties` ma pierwszeństwo przed zmiennymi środowiskowymi `LIQUIBASE_COMMAND_*`, więc Gradle po cichu
> użyje lokalnej bazy, nawet jeśli wyeksportujesz ustawienia produkcyjne. Dla każdej bazy innej niż lokalna używaj
> komendy z Dockera z sekcji [Migracja ręcznie](#migracja-ręcznie).

### 4. Start i testy

```bash
./gradlew bootRun         # http://localhost:8080
./gradlew test
```

Health check: `GET /actuator/health`.

### Pierwszy użytkownik

Rejestracja wymaga kodu zaproszenia, a świeża baza żadnego nie ma. Pierwszy utwórz w SQL:

```sql
INSERT INTO invite_codes (code) VALUES ('twoj-pierwszy-kod');
```

Po rejestracji możesz nadać sobie rolę admina (`UPDATE users SET is_admin = true WHERE email = '...';`).
Admini mogą generować i wyświetlać kolejne kody przez API.

## API

Wszystkie endpointy poza oznaczonymi jako *publiczny* wymagają nagłówka `Authorization: Bearer <token dostępu>`.

### Auth (`/api/auth`)

| Metoda | Endpoint | Opis |
|---|---|---|
| POST | `/register` | Rejestracja z kodem zaproszenia (*publiczny*) |
| POST | `/login` | Logowanie, zwraca tokeny dostępu i odświeżania (*publiczny*) |
| POST | `/refresh` | Odświeżenie tokenu dostępu (*publiczny*) |
| GET | `/me` | Zalogowany użytkownik |
| PUT | `/password` | Zmiana hasła |
| POST | `/forgot-password` | Prośba o mail resetujący (*publiczny*) |
| POST | `/reset-password` | Nowe hasło na podstawie tokenu z maila (*publiczny*) |
| POST | `/invite-codes` | Wygenerowanie kodu zaproszenia (admin). Opcjonalne body `{ "email": "...", "language": "pl\|en" }` wysyła kod także mailem; odpowiedź zawiera `emailSent` |
| GET | `/invite-codes` | Lista wszystkich kodów ze statusem i informacją, kto je wykorzystał (admin) |

### Treningi (`/api/workouts`)

| Metoda | Endpoint | Opis |
|---|---|---|
| GET | `/` | Lista treningów (paginacja) |
| POST | `/` | Nowy trening |
| GET | `/{id}` | Szczegóły treningu |
| PUT | `/{id}` | Aktualizacja treningu |
| DELETE | `/{id}` | Usunięcie treningu |
| POST | `/{id}/exercises` | Dodanie ćwiczenia do treningu |
| PUT | `/{id}/exercises/order` | Zmiana kolejności ćwiczeń: body `{"workoutExerciseIds": [...]}` musi zawierać dokładnie wszystkie ćwiczenia treningu |
| DELETE | `/{id}/exercises/{weId}` | Usunięcie ćwiczenia z treningu |
| POST | `/{id}/exercises/{weId}/sets` | Dodanie serii |

### Ćwiczenia, serie, profil, migracja

| Metoda | Endpoint | Opis |
|---|---|---|
| GET | `/api/exercises` | Katalog ćwiczeń (wbudowane + własne) |
| POST | `/api/exercises` | Nowe własne ćwiczenie |
| DELETE | `/api/exercises/{id}` | Usunięcie własnego ćwiczenia |
| PUT | `/api/sets/{id}` | Aktualizacja serii |
| DELETE | `/api/sets/{id}` | Usunięcie serii |
| GET | `/api/profile` | Ustawienia użytkownika |
| PUT | `/api/profile` | Aktualizacja ustawień |
| POST | `/api/migrate` | Import danych ze starej wersji z localStorage |

## Schemat bazy danych

```
users ──< workouts ──< workout_exercises ──< sets
                              │
exercises ────────────────────┘
```

- **users** — konta i preferencje (jednostki, motyw, czas odpoczynku)
- **exercises** — katalog ćwiczeń (ponad 700 wbudowanych + własne per użytkownik)
- **workouts** — sesje treningowe
- **workout_exercises** — ćwiczenia w ramach treningu
- **sets** — serie (powtórzenia, ciężar, czas, dystans)
- **invite_codes** — zaproszenia do rejestracji

Migracje są w `db/scripts/` i wymienione w `db/changelog.yaml`. Nową migrację dodaj jako kolejny numerowany plik SQL
i dopisz go do changelogu.

## CI/CD (GitHub Actions)

`.github/workflows/deploy.yml` uruchamia się po każdym pushu lub merge'u do `main`:

1. **Liquibase update** na Supabase (`db/changelog.yaml`)
2. **`flyctl deploy`** na Fly.io (aplikacja `gymmetry-api`)

Nieudana migracja zatrzymuje deploy, więc nowy kod nigdy nie działa na starym schemacie. Frontend wdraża osobno
Vercel, po każdym merge'u do `main`.

### Tagi w wiadomości commita

Wpisz tag gdziekolwiek w wiadomości commita (przy squash merge: w tytule lub opisie PR). Wielkość liter nie ma znaczenia.

| Tag | Liquibase | Fly deploy |
|---|---|---|
| *(brak)* | tak | tak |
| `[NO-DB]` | pomija | tak |
| `[DB-ONLY]` | tak | pomija |
| `[NO-DEPLOY]` | pomija | pomija |

`[NO-DEPLOY]` ma pierwszeństwo nad pozostałymi. `[NO-DB]` razem z `[DB-ONLY]` się wykluczają, więc nic się nie
uruchomi. Wbudowany `[skip ci]` GitHuba też działa (pomija cały workflow).

### Ręczne uruchomienie

Actions → *Deploy backend* → *Run workflow* → `mode`: `all`, `db-only` albo `deploy-only`.

### Konfiguracja jednorazowa

W repozytorium na GitHubie: **Settings → Secrets and variables → Actions → New repository secret**.

| Secret | Wartość |
|---|---|
| `SUPABASE_DB_URL` | `jdbc:postgresql://<host-session-pooler>:5432/postgres?sslmode=require` |
| `SUPABASE_DB_USER` | `postgres.<project-ref>` |
| `SUPABASE_DB_PASSWORD` | hasło do bazy Supabase |
| `FLY_API_TOKEN` | wynik `flyctl tokens create deploy -a gymmetry-api` |

Używaj *session* poolera Supabase (port 5432), nie transaction poolera (6543). Opcjonalna bramka zatwierdzania:
**Settings → Environments → production → Required reviewers** sprawia, że każda migracja czeka na Twoje zatwierdzenie.

Konfiguracja runtime API jest w sekretach Fly (`flyctl secrets set ...`): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
`JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `FRONTEND_URL`, `PASSWORD_RESET_ENABLED`, `MAIL_PASSWORD`. Zmiana sekretu
restartuje maszynę. `fly.toml` uruchamia jedną, stale włączoną maszynę `shared-cpu-1x` z 512 MB. JVM potrzebuje
ok. 225 MB, a maszyny 256 MB w testach kończyły pamięć pod obciążeniem.

### Migracja ręcznie

Uruchom Liquibase przez Dockera z parametrami podanymi wprost:

```bash
read -s DBPASS
docker run --rm -v "$PWD:/liquibase/changelog" liquibase/liquibase:4.28 \
  --searchPath=/liquibase/changelog --changelog-file=db/changelog.yaml \
  --url='jdbc:postgresql://<host-session-pooler>:5432/postgres?sslmode=require' \
  --username='postgres.<project-ref>' --password="$DBPASS" update
unset DBPASS
```

### Uwagi o bezpieczeństwie

- Nigdy nie commituj `.env`, haseł ani tokenów. W `.env.example` i dokumentacji są tylko placeholdery.
- Supabase udostępnia tabele schematu `public` przez własne REST API. To API łączy się jako rola `postgres`
  i z niego nie korzysta, więc warto włączyć Row Level Security (bez polityk) na wszystkich tabelach, żeby je zamknąć.

## Odzyskiwanie hasła

Frontend udostępnia `/forgot-password` i `/reset-password`. API:

- `POST /api/auth/forgot-password` — `{ "email": "user@example.com", "language": "pl" }`; odpowiedź `202` bez
  treści niezależnie od istnienia konta. Język: `pl` (domyślny) lub `en`.
- `POST /api/auth/reset-password` — `{ "token": "...", "newPassword": "..." }`; sukces `204`, nieaktualny lub
  użyty token: `400` z kodem `INVALID_RESET_TOKEN`.

Mail wysyłany jest przez Gmail SMTP (`smtp.gmail.com:587`, STARTTLS) jako `Gymmetry <gymmetry.app@gmail.com>`.
Własna domena nie jest potrzebna.

1. Na koncie nadawcy włącz weryfikację dwuetapową.
2. Utwórz hasło aplikacji: <https://myaccount.google.com/apppasswords>.
3. 16-znakowe hasło (bez spacji) wpisz w `MAIL_PASSWORD`: lokalnie w prywatnym `.env`, na produkcji jako sekret Fly
   (`flyctl secrets set MAIL_PASSWORD=...`). Użyj *hasła aplikacji* Google, nie hasła do konta, i nigdy nie wpisuj go
   do `application.properties`, `fly.toml` ani `.env.example`.
4. Ustaw `PASSWORD_RESET_ENABLED=true` i `FRONTEND_URL` na prawdziwy adres frontendu (nie backendu). Bez
   `PASSWORD_RESET_ENABLED` funkcja pozostaje wyłączona.

Do testów lokalnych możesz użyć serwera przechwytującego wiadomości, np. Mailpit: `MAIL_HOST=localhost`,
`MAIL_PORT=1025`, `MAIL_SMTP_AUTH=false`, `MAIL_STARTTLS_ENABLED=false`, `MAIL_FROM=noreply@gymmetry.test`.

Jak to działa:

- Link wygasa po 15 minutach, jest jednorazowy i zastępuje poprzedni.
- W bazie jest tylko skrót tokenu. Token jest we fragmencie adresu (`#token=...`), więc nie trafia do logów serwera
  frontendu ani nagłówka `Referer`.
- Adres e-mail musi odpowiadać adresowi zapisanemu na koncie.
- Wysyłka jest asynchroniczna, po zatwierdzeniu transakcji; najwyżej jedna wiadomość na minutę dla konta. Błędy SMTP
  trafiają do logów bez adresów i tokenów. Kolejka jest w pamięci, więc restart procesu może wymagać ponownej prośby o link.
- Reset hasła unieważnia wcześniejsze tokeny dostępu i odświeżania (wersja sesji w bazie). Zwykła zmiana hasła
  unieważnia oczekujące linki resetujące.
- Za publicznym reverse proxy ustaw limit żądań na IP dla `/api/auth/forgot-password` i `/api/auth/reset-password`.
- Awaria SMTP nie oznacza API jako niezdrowego (`management.health.mail.enabled=false`).
