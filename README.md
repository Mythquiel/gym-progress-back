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
