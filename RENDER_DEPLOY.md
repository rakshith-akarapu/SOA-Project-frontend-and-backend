# Deploying PrecisionAuto Care to Render

All 7 Spring Boot services are configured with `server.port=${PORT:<default>}` and a root [render.yaml](render.yaml) Blueprint.

## Important Notes for Render
- **Memory & Sleep on Free Tier:** Render Free web services have 512 MB RAM and spin down after 15 minutes of inactivity. For a smooth live demo, wake `eureka-server` first, then the 5 services, then `api-gateway` (or upgrade to Starter plan).
- **Databases:** Render Free PostgreSQL allows 1 free database (or you can create 5 databases inside one PostgreSQL instance — `auth_db`, `booking_db`, `record_db`, `billing_db`, `service_center_db` — or use Neon/Supabase free PostgreSQL).
- **Eureka on Render:** Since Render routes external HTTPS traffic on `443` to each service's `$PORT`, set `EUREKA_URL` on every client service to:
  `https://<your-eureka-service>.onrender.com/eureka/`

## Step-by-Step Deployment
1. **Push your code to GitHub** (both `SOA-BACKEND` and root repository, making sure `.env` is NOT committed).
2. In **Render Dashboard**, click **New + → Blueprint**, connect your GitHub repository, and select `render.yaml`.
3. Provide the prompted environment variables (`sync: false`):
   - `DB_USERNAME`, `DB_PASSWORD`, and each `*_DB_URL` (`jdbc:postgresql://<host>:5432/<db_name>?sslmode=require`)
   - `JWT_SECRET` (same 32+ character secret across all 5 services)
   - `EUREKA_URL` (`https://<your-eureka-service>.onrender.com/eureka/`)
   - `FRONTEND_ORIGIN` (your deployed frontend URL)
   - `ADMIN_USERNAME` and `ADMIN_PASSWORD` (on `auth-service`)
4. **Deploy Frontend (Optional):** Create a **Static Site** in Render:
   - **Root Directory:** `precision-auto-frontend`
   - **Build Command:** `npm install && npm run build`
   - **Publish Directory:** `dist`
   - **Environment Variable:** `VITE_API_BASE_URL=https://<your-api-gateway>.onrender.com`
