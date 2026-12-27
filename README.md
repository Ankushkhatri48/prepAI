# PrepAI — AI-Powered Adaptive Placement Prep & Timetable Manager

PrepAI is a full-stack Spring Boot 3.4+ (Java 21) + PostgreSQL (Neon) + Gemini API (`gemini-2.5-flash`) web application for adaptive placement preparation, priority-based daily timetable generation, sequential topic-to-practice progression, and admin analytics.

## Tech Stack
- **Backend:** Java 21, Spring Boot 3.4.1, Spring Web, Spring Data JPA, Spring Security (Stateless JWT), Lombok, Validation
- **Database:** PostgreSQL (Neon)
- **AI:** Google Gemini API (`gemini-2.5-flash`) via Spring `RestClient`
- **Frontend:** Responsive HTML/CSS/JS + Tailwind CSS CDN served from `src/main/resources/static/`
- **Deployment:** Multi-stage Docker build for Render

## Environment Variables
| Variable | Description | Example / Default |
|---|---|---|
| `DB_URL` | Neon PostgreSQL JDBC URL with SSL | `jdbc:postgresql://<host>/<db>?sslmode=require` |
| `DB_USERNAME` | Neon PostgreSQL username | `neondb_owner` |
| `DB_PASSWORD` | Neon PostgreSQL password | `<your-password>` |
| `JWT_SECRET` | 256-bit hex/base64 secret for JWT | Dev fallback provided |
| `GEMINI_API_KEY` | Google Gemini API key | `<your-gemini-api-key>` |
| `ADMIN_EMAIL` | Seeded admin email | `admin@prepai.dev` |
| `ADMIN_PASSWORD` | Seeded admin password | `Admin@123` |
| `PORT` | HTTP server port | `8080` |

## Neon PostgreSQL Setup
1. Create or open your Neon project (`jolly-silence-42952991` in org `org-fancy-butterfly-81726088`).
2. Copy the PostgreSQL connection string and convert it to JDBC format:
   ```
   jdbc:postgresql://<endpoint-host>/<dbname>?sslmode=require
   ```
3. Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in your environment or Render dashboard.

## Render Deployment
1. Push this repository to GitHub (`https://github.com/Ankushkhatri48`).
2. On Render, create a new **Web Service** connected to your repository.
3. Select **Docker** as the runtime (uses `Dockerfile`).
4. Add the environment variables listed above (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `GEMINI_API_KEY`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`).
5. Deploy — Render automatically binds `PORT` and health-checks the service.

## Local Run
```bash
mvn spring-boot:run
```
Open `http://localhost:8080` in your browser.
