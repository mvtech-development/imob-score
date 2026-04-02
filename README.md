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

On first boot, the app seeds:

- Agency: `Imob Prime`
- Broker: `Carla Vendas`
- Qualification Link Slug: `imob-prime-carla`

## Frontend setup

```bash
cd frontend
npm install
npm run dev
```

Open:

- Qualification flow: `http://localhost:5173/q/imob-prime-carla`
- Broker dashboard: `http://localhost:5173/dashboard/broker/1`
- Agency dashboard: `http://localhost:5173/dashboard/agency/1`

## API Endpoints

- `GET /public/q/{linkSlug}`
- `POST /public/leads`
- `POST /public/leads/{id}/upload`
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

- Security filter requires `X-API-KEY` for non-public endpoints (`/dashboard/**`, `/brokers/**`, `/agencies/**`).
- CORS is locked to a configurable origin (`CORS_ALLOWED_ORIGIN`).
- Public endpoint rate limiting is enabled via in-memory limiter (`PUBLIC_RATE_LIMIT_RPM`, default 60/min/IP).
- Flyway migrations are enabled and baseline schema is tracked in `db/migration/V1__init_schema.sql`.
- Hibernate is set to `ddl-auto: validate` to avoid schema drift in production.
- Demo seed data is disabled by default (`APP_SEED_ENABLED=false`).
- Upload validation enforces image mime types and 5MB max upload constraints.

### Required env for deployment

- `DASHBOARD_API_KEY` (strong random secret)
- `VITE_DASHBOARD_API_KEY` (must match backend API key for dashboard calls)
- `CORS_ALLOWED_ORIGIN` (your deployed frontend origin)
- `APP_SEED_ENABLED=false` in production

## Non-goals intentionally excluded

- Full user/account authentication system (RBAC + user lifecycle)
- CRM integrations
- WhatsApp automation
- Microservices
