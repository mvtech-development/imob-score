# Imob Score MVP

AI-powered real estate lead qualification platform positioned between traffic acquisition and CRM.

## Architecture

- `backend/`: Java 17 + Spring Boot API + scoring engine + native OCR analyzer (Tess4J)
- `frontend/`: React + Vite mobile-first conversational qualification experience + broker/agency dashboard
- `uploads/`: local file storage for lead attachment uploads

## Core Features Delivered

1. Qualification link retrieval (`GET /public/q/{linkSlug}`)
2. Chat-style lead qualification (progressive conversation)
3. Lead creation (`POST /public/leads`)
4. Attachment upload + OCR extraction with native Java OCR analyzer (`POST /public/leads/{id}/upload`)
5. Lead scoring engine with HIGH/MEDIUM/LOW classes
6. Auto-generated commercial summary for each lead
7. Broker and agency dashboards with ranking + metrics
8. Multi-tenant onboarding with auth (agency + N brokers)

## Backend setup

```bash
cd backend
mvn spring-boot:run
```

Environment variables (see `.env.example`):

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `OCR_TESSDATA_PATH` (optional, path to tessdata for Tesseract language packs)
- `PORT`

### Default seed data

On first boot (fresh database), the app seeds:

- Agency: `Imob Prime`
- Broker: `Carla Vendas`
- Broker login: `carla@imobprime.com` / `123456`
- Qualification Link Slug: `imob-prime-carla`

## Frontend setup

```bash
cd frontend
npm install
npm run dev
```

Open:

- Onboarding/signup/login: `http://localhost:5173/`
- Qualification flow: `http://localhost:5173/q/imob-prime-carla`
- Broker dashboard: `http://localhost:5173/dashboard/broker/1`
- Agency dashboard: `http://localhost:5173/dashboard/agency/1`

## Run full stack with Docker

```bash
docker compose up --build -d
```

Services:

- Frontend (Vite): `http://localhost:5173`
- Backend API: `http://localhost:8080`
- PostgreSQL: `localhost:5432` (`postgres/postgres`, db: `imob_score`)

Useful checks:

```bash
curl http://localhost:8080/public/q/imob-prime-carla
curl -X POST http://localhost:8080/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"carla@imobprime.com","password":"123456"}'
```

Stop everything:

```bash
docker compose down
```

Stop and remove volumes (fresh DB):

```bash
docker compose down -v
```

## API Endpoints

- `GET /public/q/{linkSlug}`
- `POST /public/auth/signup`
- `POST /public/auth/login`
- `GET /public/auth/agencies` (dropdown de imobiliárias para signup de corretor)
- `POST /public/leads`
- `POST /public/leads/{id}/upload`
- `POST /brokers` (authenticated agency user adds broker)
- `GET /brokers/{id}/leads`
- `GET /agencies/{id}/leads`
- `GET /dashboard/broker/{id}`
- `GET /dashboard/agency/{id}`

## Scoring Logic (simplified)

- `estimatedCapacity`:
  - own funds -> `availableOwnFunds`
  - credit letter -> `credit`
  - financing -> `downPayment + credit`
- `financialFitRatio = estimatedCapacity / desiredPropertyValue`
- Classification:
  - `HIGH`: ratio `>= 0.8` (or strong cash, or high credit + good Serasa)
  - `MEDIUM`: ratio `0.5 - 0.79`
  - `LOW`: ratio `< 0.5` or missing data
- boosts:
  - Serasa score boost
  - document upload boost

## Native OCR extraction

`NativeOcrService` uses Java-native OCR (Tess4J/Tesseract bridge) to read text from uploaded screenshots and extract:

- Serasa upload: `serasaScore`
- Financing upload: `creditAmount`, `bank`, `installment`

If OCR runtime/language data is not configured, the API still works and stores the OCR fallback/raw analyzer note.


## Production hardening included

- Security filter requires auth token (`Authorization: Bearer <token>`) for non-public endpoints (`/dashboard/**`, `/brokers/**`, `/agencies/**`).
- `X-API-KEY` can still be used as optional fallback for non-public endpoints when configured.
- CORS is locked to a configurable origin (`CORS_ALLOWED_ORIGIN`).
- Public endpoint rate limiting is enabled via in-memory limiter (`PUBLIC_RATE_LIMIT_RPM`, default 60/min/IP).
- Flyway migrations are enabled and baseline schema is tracked in `db/migration/V1__init_schema.sql`.
- Hibernate is set to `ddl-auto: validate` to avoid schema drift in production.
- Demo seed data is disabled by default (`APP_SEED_ENABLED=false`).
- Upload validation enforces image mime types and 5MB max upload constraints.

### Required env for deployment

- `DASHBOARD_API_KEY` (strong random secret)
- `VITE_DASHBOARD_API_KEY` (optional fallback for internal API key mode)
- `CORS_ALLOWED_ORIGIN` (your deployed frontend origin)
- `APP_SEED_ENABLED=false` in production

## Non-goals intentionally excluded
- CRM integrations
- WhatsApp automation
- Microservices
