# Production Deployment Guide

## 1. Managed MySQL 8 Database (Aiven)

1. Create a MySQL 8 service on **Aiven** (or PlanetScale/AWS RDS MySQL 8).
2. Connect using MySQL Workbench or `mysql` CLI and execute:
   - `database/schema.sql`
   - `database/seed.sql` (optional initial categories, roles, and sample catalog)
3. Note your host, port (often `1xxxx` or `3306`), database name, username, password, and SSL requirement (`DB_SSL_MODE=REQUIRED`).

## 2. Backend Deployment (Render)

1. Push the repository to GitHub (verify `.env` is ignored by `.gitignore`).
2. Create a new **Web Service** on Render using `render.yaml` or Root Directory `backend/` with Docker runtime.
3. Configure Environment Variables on Render:
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DB_HOST=<your-aiven-host>`
   - `DB_PORT=<your-aiven-port>`
   - `DB_NAME=mahila_shg_portal`
   - `DB_USERNAME=<your-db-user>`
   - `DB_PASSWORD=<your-db-password>`
   - `DB_SSL_MODE=REQUIRED`
   - `JWT_SECRET=<generate-64-char-random-secret>`
   - `CORS_ALLOWED_ORIGINS=https://your-vercel-app.vercel.app`
   - (Optional for online payments) `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`
4. Verify `/api/health` returns `200 OK`.

## 3. Frontend Deployment (Vercel)

1. Import the GitHub repository into **Vercel**.
2. Set **Root Directory** to `frontend`.
3. Build Command: `npm run build`, Output Directory: `dist`.
4. Add Environment Variables:
   - `VITE_API_BASE_URL=https://your-render-service.onrender.com/api`
   - `VITE_ASSET_BASE_URL=https://your-render-service.onrender.com`
5. `frontend/vercel.json` handles SPA client-side routing rewrites automatically.
