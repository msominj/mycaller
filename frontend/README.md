# Mycaller Frontend

This is a minimal React + Vite frontend to interact with the Mycaller backend.

Quick start:

```bash
cd frontend
npm install
npm run dev
```

The frontend expects the backend running on `http://localhost:8080` and will call:
- `GET /api/callers/lookup?phoneNumber=...`
- `POST /api/reports` (JSON)

Pages available in this demo:
- Lookup: lookup numbers and submit reports
- Login: request OTP and verify (dev OTP returned by backend in test/dev mode)
- Consent: grant contact contribution consent (PUT /api/contacts/consent)
- Subscription: unsubscribe/resubscribe (POST /api/auth/unsubscribe, /api/auth/resubscribe)

Additional pages:
- History: shows recent lookups stored locally
- Blocklist: manage a local demo blocklist

Important: Vite dev server proxies `/api` to `http://localhost:8080` so API calls from the frontend route to the backend.

Notes:
- This is a lightweight demo UI for local development against the backend. Authentication token (from `/api/auth/verify`) is stored in `localStorage` as `token` for demo purposes only.
- For production, use secure cookie storage and HTTPS.

If you prefer yarn:

```bash
cd frontend
yarn
yarn dev
```
