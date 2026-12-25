# Gym Progress API

Backend REST API dla aplikacji do śledzenia treningów. Spring Boot + PostgreSQL.

## Tech stack

- Java 25, Spring Boot 3.5.7
- Spring Data JPA + PostgreSQL
- Spring Security + JWT (JJWT 0.12.5)
- Liquibase (migracje bazy danych)
- MapStruct + Lombok
- Gradle

## Struktura projektu

```
src/main/java/com/gymprogress/
├── api/            # Kontrolery REST + DTO + Mappery
├── app/            # Serwisy + Repozytoria
├── domain/         # Encje JPA + Enumy
└── security/       # JWT + SecurityConfig
```

## Uruchomienie lokalne

### 1. Baza danych

```bash
docker compose up -d
```

### 2. Konfiguracja `.env`

```env
DB_URL=jdbc:postgresql://localhost:5432/gym_progress
DB_USERNAME=postgres
DB_PASSWORD=password
JWT_SECRET=your-secret-key-min-32-characters-long
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

### 3. Migracje

```bash
./gradlew liquibaseUpdate
```

### 4. Start

```bash
./gradlew bootRun
```

API dostępne pod `http://localhost:8080`.

## API Endpoints

### Auth

| Metoda | Endpoint | Opis |
|--------|----------|------|
| POST | `/api/auth/register` | Rejestracja |
| POST | `/api/auth/login` | Logowanie |
| POST | `/api/auth/refresh` | Odświeżenie tokenu |
| GET | `/api/auth/me` | Dane zalogowanego użytkownika |

### Treningi

| Metoda | Endpoint | Opis |
|--------|----------|------|
| GET | `/api/workouts` | Lista treningów (paginacja) |
| POST | `/api/workouts` | Nowy trening |
| GET | `/api/workouts/{id}` | Szczegóły treningu |
| PUT | `/api/workouts/{id}` | Aktualizacja treningu |
| DELETE | `/api/workouts/{id}` | Usunięcie treningu |
| POST | `/api/workouts/{id}/exercises` | Dodaj ćwiczenie do treningu |
| DELETE | `/api/workouts/{id}/exercises/{weId}` | Usuń ćwiczenie z treningu |
| POST | `/api/workouts/{id}/exercises/{weId}/sets` | Dodaj serię |

### Ćwiczenia

| Metoda | Endpoint | Opis |
|--------|----------|------|
| GET | `/api/exercises` | Lista ćwiczeń (domyślne + własne) |
| POST | `/api/exercises` | Nowe własne ćwiczenie |
| DELETE | `/api/exercises/{id}` | Usunięcie własnego ćwiczenia |

### Serie

| Metoda | Endpoint | Opis |
|--------|----------|------|
| PUT | `/api/sets/{id}` | Aktualizacja serii |
| DELETE | `/api/sets/{id}` | Usunięcie serii |

### Profil

| Metoda | Endpoint | Opis |
|--------|----------|------|
| GET | `/api/profile` | Ustawienia użytkownika |
| PUT | `/api/profile` | Aktualizacja ustawień |

### Migracja

| Metoda | Endpoint | Opis |
|--------|----------|------|
| POST | `/api/migrate` | Migracja danych z localStorage |

## Schemat bazy danych

```
users ──< workouts ──< workout_exercises ──< sets
                              │
exercises ────────────────────┘
```

**users** — konta użytkowników + ustawienia (jednostki, motyw, czas odpoczynku)

**exercises** — katalog ćwiczeń (46 domyślnych + własne per użytkownik)

**workouts** — sesje treningowe

**workout_exercises** — ćwiczenia w ramach treningu

**sets** — serie (powtórzenia, ciężar, czas, dystans)

## Odzyskiwanie hasła (Gymmetry)

Frontend udostępnia `/forgot-password` i `/reset-password`. API:

- `POST /api/auth/forgot-password` — `{ "email": "user@example.com", "language": "pl" }`;
  odpowiedź `202` bez treści niezależnie od istnienia konta. Język: `pl` (domyślny) lub `en`.
- `POST /api/auth/reset-password` — `{ "token": "...", "newPassword": "..." }`;
  sukces `204`, nieaktualny/użyty token: `400` z kodem `INVALID_RESET_TOKEN`.

Przed uruchomieniem nowego backendu wykonaj migrację `./gradlew liquibaseUpdate`
(dodaje kolumny z `008_password_reset.sql`).

### Gmail: gymmetry.app@gmail.com

Wysyłka jest skonfigurowana dla konta `gymmetry.app@gmail.com`, przez
`smtp.gmail.com:587`, z uwierzytelnianiem i wymaganym STARTTLS. Nadawca to
`Gymmetry <gymmetry.app@gmail.com>`. Własna domena nie jest potrzebna.

1. Na koncie `gymmetry.app@gmail.com` włącz weryfikację dwuetapową.
2. Otwórz https://myaccount.google.com/apppasswords i utwórz hasło aplikacji „Gymmetry”.
3. W prywatnym pliku **`.env` w katalogu backendu** uzupełnij istniejący wpis:

   ```env
   MAIL_PASSWORD=tu_wpisz_16_znakowe_haslo_aplikacji_bez_spacji
   ```

   Użyj hasła aplikacji Google, a nie zwykłego hasła konta. Nie dodawaj go do
   `application.properties`, `fly.toml` ani `.env.example`. Plik `.env` jest ignorowany przez Git.
4. Uruchom ponownie backend, aby wczytał hasło. Uruchamiaj go z katalogu repozytorium backendu.

Lokalny `.env` ma ustawione `PASSWORD_RESET_ENABLED=true` i
`FRONTEND_URL=http://localhost:5173`. Szablon pozostałych ustawień jest w `.env.example`.
Po wypełnieniu hasła można użyć formularza `/forgot-password` dla istniejącego konta.

Na Fly.io lokalny `.env` nie jest kopiowany do obrazu. Hasło wpisz w panelu aplikacji
**gym-progress-api → Secrets**, jako **`MAIL_PASSWORD`**. Ustaw także
`PASSWORD_RESET_ENABLED=true` oraz `FRONTEND_URL` na rzeczywisty adres frontendu online
(nie adres backendu). Pozostałe domyślne ustawienia Gmaila są już w `application.properties`.
Przed wdrożeniem kodu na Fly.io wykonaj migrację również na bazie używanej przez tę aplikację.
Konfiguracja plików lokalnych sama w sobie nie wdraża zmian na Fly.io.

Bez ustawienia `PASSWORD_RESET_ENABLED` odzyskiwanie pozostaje wyłączone.
Do testów lokalnych można użyć serwera przechwytującego wiadomości (np. Mailpit):
`MAIL_HOST=localhost`, `MAIL_PORT=1025`, `MAIL_SMTP_AUTH=false`,
`MAIL_STARTTLS_ENABLED=false`, `MAIL_FROM=noreply@gymmetry.test`,
`FRONTEND_URL=http://localhost:5173` i `PASSWORD_RESET_ENABLED=true`.

Link wygasa po 15 minutach, jest jednorazowy i zastępuje poprzedni link.
W bazie przechowywany jest wyłącznie skrót tokenu. Token w linku jest we fragmencie
`#token=...`, więc nie trafia do logów serwera frontendu ani nagłówka Referer.
Adres e-mail musi odpowiadać adresowi zapisanemu na koncie (jak przy logowaniu).
Wysyłka jest asynchroniczna po zatwierdzeniu transakcji; kolejne wiadomości dla tego
samego konta są ograniczone do jednej na minutę. Błędy SMTP są raportowane w logach
bez adresów i tokenów; po awarii wysyłki użytkownik może ponowić próbę po minucie.
Kolejka wysyłki jest w pamięci, więc przerwanie procesu może wymagać ponownego żądania linku.
Na publicznym reverse proxy ustaw również limit żądań dla `/api/auth/forgot-password`
i `/api/auth/reset-password` na adres IP.
Reset hasła unieważnia poprzednie tokeny dostępu i odświeżania (wersja sesji w bazie).
Standardowa zmiana hasła w ustawieniach unieważnia oczekujące linki resetujące.
