# SportLink — LinkedIn for Sports Careers

SportLink is a full-stack sports-career network. It combines professional profiles, multiple roles/sports, achievements, media-backed posts, gamification, a context-aware recommendation engine, and an explainable career roadmap.

## What changed in this version

- **One unified dashboard** for every user. The UI changes sections based on the roles selected in the profile; there are no separate Player/Coach/Club/League dashboards.
- **Multi-role profiles**: start with Player, Coach, Club, or Manager and add/remove roles later from Edit profile.
- **Multi-sport profiles**: users can select multiple sports.
- **Location-aware recommendations**: nearby coaches and clubs are scored higher, including common local aliases such as Mangalore/Mangaluru.
- **Role-aware recommendations**: players see coaches/clubs; coaches see clubs; clubs see coaches; managers see competition opportunities.
- **Achievement evidence**: achievements can include multiple image/video files.
- **Social posts**: posts can include multiple image/video files.
- **Gamification**: points and badge tiers update as achievements are recorded.
- **Explainable AI career tips**: the roadmap engine uses level, points, achievement count, sport, and current progression. It is intentionally rule-based and transparent so it can later be replaced by a hosted ML/LLM service without changing the frontend contract.
- **Safer API contracts**: the backend returns DTOs instead of raw JPA entity graphs, preventing recursive JSON responses.
- **Native Windows-first development**: Docker is optional. The primary development path is PostgreSQL + Spring Boot + React/Vite directly in VS Code.

## Tech stack

**Frontend:** React 18, Vite, TailwindCSS, Framer Motion, Axios, Lucide React

**Backend:** Java 17+ (Java 21 works), Spring Boot 3.3, Spring Security, JWT, Spring Data JPA, Flyway

**Database:** PostgreSQL 16+ (PostgreSQL 18 works; the current Flyway dependency may warn that 18 is newer than its tested range)

**Media:** local filesystem storage for development, with a clean seam for S3/Cloud Storage later

**Deployment:** Dockerfiles, optional docker-compose, GitHub Actions

## 1. Run locally on Windows in VS Code — recommended

### Prerequisites

- JDK 17+ (your Java 21 installation is fine)
- Maven 3.9+
- Node.js 20+
- PostgreSQL installed directly on Windows
- VS Code

Docker is **not required**.

### Step A — Create the PostgreSQL database

Create a database named:

```sql
CREATE DATABASE sportlink;
```

### Step B — Configure backend credentials

From `backend/.env.example`, create:

```text
backend/.env
```

Set your real PostgreSQL password:

```text
DB_HOST=localhost
DB_PORT=5432
DB_NAME=sportlink
DB_USER=postgres
DB_PASSWORD=YOUR_POSTGRES_PASSWORD
JWT_SECRET=replace-with-a-random-32-plus-character-secret
JWT_EXPIRATION_MS=86400000
SPORTLINK_UPLOAD_DIR=./uploads
```

Spring Boot imports this file automatically through `application.yml`.

### Step C — Start the backend

VS Code terminal 1:

```powershell
cd backend
mvn clean package
mvn spring-boot:run
```

Backend:

```text
http://localhost:8080
```

Flyway automatically applies the schema and seed migrations the first time the application connects to the database.

### Step D — Start the frontend

VS Code terminal 2:

```powershell
cd frontend
npm install
npm run dev
```

Frontend:

```text
http://localhost:5173
```

### Step E — Login

Seeded development account:

```text
player@sportlink.dev
Password123
```

The app opens the same `/dashboard` regardless of role.

## 2. Project structure

```text
sportlink/
├── backend/
│   ├── src/main/java/com/sportlink/
│   │   ├── ai/                    # Explainable career roadmap engine
│   │   ├── controller/            # REST API
│   │   ├── dto/                   # Stable API response/request contracts
│   │   ├── model/                 # JPA entities
│   │   ├── repository/            # Spring Data repositories
│   │   ├── security/              # JWT authentication
│   │   ├── service/               # Business logic
│   │   └── storage/               # Reserved extension point
│   ├── src/main/resources/db/migration/
│   └── uploads/                   # Created automatically at runtime
├── frontend/
│   └── src/
│       ├── components/
│       ├── context/
│       └── pages/
├── database/
├── .github/workflows/
├── docker-compose.yml             # Optional containerized path
└── README.md
```

## 3. API overview

### Authentication

- `POST /api/auth/register`
- `POST /api/auth/login`

### Unified profile

- `GET /api/profile/me`
- `PUT /api/profile/me`
- `POST /api/profile/me/photo`

### Achievements

- `POST /api/achievements`
- `POST /api/achievements/with-media`
- `GET /api/achievements/user/{id}`
- `GET /api/achievements/feed`
- `GET /api/achievements/leaderboard`

### Posts

- `GET /api/posts/feed`
- `POST /api/posts`
- `POST /api/posts/with-media`

### Recommendations

- `GET /api/recommendations/me`
- `GET /api/recommendations/me/saved`

### Roadmap

- `GET /api/roadmap/me`
- `GET /api/roadmap/{userId}`

### Notifications

- `GET /api/notifications/me`
- `GET /api/notifications/me/unread-count`
- `PATCH /api/notifications/{id}/read`

## 4. Media storage

Development uploads are stored in:

```text
backend/uploads/
```

Supported uploads:

- images
- videos

Maximum file size per upload: 50 MB.

The API returns paths such as:

```text
/api/uploads/achievements/<generated-file>
```

For production, replace `MediaStorageService` with an object-storage implementation such as S3/Cloud Storage and keep the DTO/API contract unchanged.

## 5. Optional Docker path

Docker remains available when you want an isolated environment or simple deployment, but it is not the recommended Windows development path.

```bash
docker compose up --build
```

The compose stack uses PostgreSQL, Spring Boot and Nginx/Vite and is intended for staging/demo deployments.

## 6. CI/CD

GitHub Actions runs:

- backend Maven build/verification against PostgreSQL
- frontend production build
- optional Docker image publishing to GHCR on `main`

For production deployment, use a managed PostgreSQL service and object storage for media.

## 7. Production hardening

Before exposing the app publicly:

1. Replace the development JWT secret.
2. Move uploads from local disk to object storage.
3. Add refresh tokens and token revocation.
4. Add rate limiting and account lockout controls.
5. Add pagination and search to feeds/recommendations.
6. Add role verification/approval for privileged roles such as Manager.
7. Add automated integration tests for the main profile/achievement/recommendation flows.
