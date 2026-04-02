# Imob Score MVP

AI-powered real estate lead qualification platform positioned between traffic acquisition and CRM.

## Architecture

- `backend/`: Java 17 + Spring Boot API + scoring engine + OCR integration hooks (OpenAI)
- `frontend/`: React + Vite mobile-first conversational qualification experience + broker/agency dashboard
- `uploads/`: local file storage for lead attachment uploads

## Core Features Delivered

1. Qualification link retrieval (`GET /public/q/{linkSlug}`)
2. Chat-style lead qualification (progressive conversation)
3. Lead creation (`POST /public/leads`)
4. Attachment upload + OCR extraction example with OpenAI Vision (`POST /public/leads/{id}/upload`)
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
- `OPENAI_API_KEY`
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

## OpenAI Vision extraction

`OpenAiVisionService` calls `/v1/responses` with `input_image` and expects JSON fields:

- Serasa upload: `serasaScore`
- Financing upload: `creditAmount`, `bank`, `installment`

If `OPENAI_API_KEY` is not configured, the API still works and stores a fallback OCR note.

## Non-goals intentionally excluded

- Authentication/authorization
- CRM integrations
- WhatsApp automation
- Microservices
