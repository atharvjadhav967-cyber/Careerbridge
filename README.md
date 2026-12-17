# CareerBridge – Placement & Internship Management Platform

Students build a profile and apply to jobs, companies post jobs and manage applicants, admins oversee everything.

**Architecture:** `User → Vercel (React) → Render (Spring Boot, Docker) → Supabase PostgreSQL`, with resumes in **Supabase Storage** (private bucket, signed URLs).

```
Browser ──HTTPS──> React (Vercel) ──REST + JWT──> Spring Boot (Render)
                                                    ├─ JDBC ──> Supabase PostgreSQL
                                                    └─ REST ──> Supabase Storage (resumes)
```

## Tech
Java 17, Spring Boot 3.3, Spring Security + JWT, JPA/Hibernate, PostgreSQL, springdoc (Swagger), JUnit 5 + Mockito, React 18 + Vite, Docker, GitHub Actions.

## Folder layout
```
backend/   Spring Boot API (controller → service → repository → entity, DTOs, security, exception handler)
frontend/  React app (pages: Login, Register, Student, Company, Admin)
.github/workflows/ci.yml   CI/CD pipeline
docker-compose.yml         local Postgres + backend
```

## Run locally
Option A – Docker (needs Docker Desktop):
```bash
docker compose up --build        # API on http://localhost:8080, Swagger at /swagger-ui.html
cd frontend && cp .env.example .env && npm install && npm run dev   # http://localhost:5173
```
Option B – without Docker: install Java 17 + Maven + PostgreSQL, create DB `careerbridge`, then `cd backend && mvn spring-boot:run`.

Default admin (change in production!): `admin@careerbridge.com` / `Admin@12345`

## Backend environment variables
| Variable | Purpose |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>:<port>/postgres?sslmode=require` (Supabase **Session pooler** string, converted to JDBC) |
| `DB_USER`, `DB_PASSWORD` | Supabase DB credentials (pooler user looks like `postgres.<project-ref>`) |
| `JWT_SECRET` | random string, **32+ chars** |
| `CORS_ORIGINS` | your Vercel URL, e.g. `https://careerbridge.vercel.app` (comma separated, no trailing slash) |
| `SUPABASE_URL` | `https://<project-ref>.supabase.co` |
| `SUPABASE_SERVICE_KEY` | service_role key (**backend only, never in frontend**) |
| `SUPABASE_BUCKET` | `resumes` |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | seeded admin account |

## Deploy
1. **Supabase**: create project → Storage → new **private** bucket `resumes`. Settings → Database → copy *Session pooler* connection details (Render is IPv4-only; the direct host is IPv6). Tables are auto-created by Hibernate on first start (`DDL_AUTO=update`).
2. **Render**: New → Web Service → connect GitHub repo → Runtime **Docker**, Root Directory `backend`. Add env vars above. Health check path: `/actuator/health`. Free tier sleeps after inactivity → first request is slow.
3. **Vercel**: Import repo, Root Directory `frontend`, Framework Vite, env `VITE_API_URL=https://<your-render-service>.onrender.com`. Then put the Vercel URL into Render's `CORS_ORIGINS` and redeploy.
4. **CI/CD**: on push to `main`, GitHub Actions runs backend tests, frontend build, Docker build, then calls the Render deploy hook (add repo secret `RENDER_DEPLOY_HOOK_URL`). Vercel auto-deploys via its GitHub integration.

## API summary (full docs at `/swagger-ui.html`)
| Method | Path | Role | Notes |
|---|---|---|---|
| POST | `/api/auth/register` | public | 201, 400 validation, 409 duplicate email |
| POST | `/api/auth/login` | public | 200, 401 wrong creds, 403 disabled |
| GET/PUT | `/api/student/profile` | STUDENT | |
| POST | `/api/student/resume` | STUDENT | multipart PDF ≤5MB |
| GET | `/api/jobs?q=` | any user | search active jobs |
| POST | `/api/student/jobs/{id}/apply` | STUDENT | 409 if already applied |
| GET | `/api/student/applications` | STUDENT | status + interview |
| GET/PUT | `/api/company/profile` | COMPANY | |
| POST/GET | `/api/company/jobs` | COMPANY | |
| PATCH | `/api/company/jobs/{id}/close` | COMPANY | owner only |
| GET | `/api/company/jobs/{id}/applications` | COMPANY | owner only |
| PATCH | `/api/company/applications/{id}/status` | COMPANY | SHORTLISTED / REJECTED |
| POST | `/api/company/applications/{id}/interview` | COMPANY | must be shortlisted |
| GET | `/api/admin/stats`, `/users`, `/jobs`, `/applications` | ADMIN | |
| PATCH | `/api/admin/users/{id}/enabled?value=` | ADMIN | |
| DELETE | `/api/admin/jobs/{id}` | ADMIN | 204 |

## Database design
`users (id, email UNIQUE, password_hash, role, enabled)` 1—1 `student_profiles` / `company_profiles`;
`company_profiles` 1—N `jobs`; `student_profiles` N—M `jobs` through `applications (job_id, student_id, status, interview_*)` with **UNIQUE(job_id, student_id)**;
`student_skills` and `job_skills` are element-collection tables. Indexes on FKs and `jobs.active`.

## Security
BCrypt password hashing → login returns a signed JWT (HS256, 24h) → `JwtAuthFilter` validates it on every request → URL rules + role checks (authentication = who you are, authorization = what you may do). Companies can only touch their own jobs/applicants (ownership checks in the service layer). Stateless sessions, CORS allow-list, resumes in a private bucket served with 1-hour signed URLs.

## Testing
`cd backend && mvn test` (JUnit 5 + Mockito: JWT valid/tampered/expired, register success/duplicate/admin-blocked). Use Swagger UI or Postman for API tests.
