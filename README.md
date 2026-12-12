# dear stranger. 🎄

> *You write a little kindness into the universe. Somewhere, someone receives it.*

**dear stranger.** is a minimal anonymous Christmas letter exchange — not a gift exchange, just a small experiment in human kindness. Visitors write a 100–1,000 character letter to a complete stranger, submit their email once, and on **December 25** receive a letter written by someone else.

---

## Architecture

- **Frontend (`frontend/`)**: Next.js 15 + React 19 + TypeScript + Tailwind CSS (deployable to **Vercel**)
- **Backend (`backend/`)**: Java 21 + Spring Boot 3.5 + Spring Data JPA + Spring Scheduler (deployable to **Railway**)
- **Database**: PostgreSQL
- **Email Delivery**: Resend or Brevo REST API (plus a `console` dev provider)
- **Matching Algorithm**: Sattolo's single-cycle derangement (`MatchingService.sattoloDerangement`), guaranteeing every participant sends once, receives once, and never receives their own letter (with a curated community fallback if `< 2` people participate).

---

## Key Features Implemented

1. **Three-Step Flow**
   - **Step 1**: Deep pine-green & cream stationery letter composer (`100–1,000` characters), optional private *"note to yourself"*, email input, live countdown to December 25, and anonymous kindness counter.
   - **Step 2**: Confirmation card (*"Your letter is going somewhere. A stranger will read your words this Christmas. Now, all you have to do is wait for yours."*) + optional one-way keepsake receipt link (`/receipt/[token]`).
   - **Step 3**: December 25 email (*"Someone left a little Christmas magic for you. 🎄"*) + digital stationery reader (`/letter/[token]`) with anonymous reactions (*"Made my Christmas a little better"*).
2. **Privacy & Safety**
   - Zero sender or recipient info exposed in APIs, emails, or UI.
   - Salted SHA-256 `email_hash` uniqueness check prevents duplicate submissions.
   - Server-side `ModerationService` blocks URLs, embedded emails/phone numbers, spam repetition, and abusive language.
   - IP rate-limiting on `POST /api/letters`.
   - `DataRetentionService` automatically purges all emails, letters, and assignments after `RETENTION_DELETE_AT` (default `2027-01-15T00:00:00Z`).

---

## Local Development

### 1. Start PostgreSQL
Create a dedicated local database named `dear_stranger` (already separate from your other databases):
```bash
createdb dear_stranger
```

### 2. Run the Spring Boot Backend (`backend/`)
`application.yml` defaults to `jdbc:postgresql://localhost:5432/dear_stranger` with your local `dishasaini` role (override via `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` if needed):
```bash
cd backend
mvn spring-boot:run
```
By default `EMAIL_PROVIDER=console` logs simulated deliveries without calling external APIs.

Run backend tests:
```bash
cd backend
mvn test
```

### 3. Run the Next.js Frontend (`frontend/`)
*(Requires Node.js 20+)*
```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```
Open `http://localhost:3000`.

---

## Testing Email Delivery Before December 25

Configure `EMAIL_PROVIDER=resend` (with `RESEND_API_KEY`) or `EMAIL_PROVIDER=brevo` (with `BREVO_API_KEY`), set `ADMIN_API_KEY`, and trigger a test email before Christmas:

```bash
curl -X POST http://localhost:8080/api/admin/send-test-email \
  -H "Content-Type: application/json" \
  -H "X-Admin-Key: $ADMIN_API_KEY" \
  -d '{"recipientEmail":"you@example.com"}'
```

---

## Deployment (Vercel + Railway)

1. **Railway (Backend + Postgres)**
   - Provision a PostgreSQL service and a service built from `backend/Dockerfile`.
   - Set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `APP_PUBLIC_URL` (your Vercel URL), `EMAIL_PROVIDER`, `RESEND_API_KEY` or `BREVO_API_KEY`, `EMAIL_HASH_SALT`, and `ADMIN_API_KEY`.
2. **Vercel (Frontend)**
   - Import the repo with Root Directory set to `frontend`.
   - Set `NEXT_PUBLIC_API_URL` to your Railway backend URL.
