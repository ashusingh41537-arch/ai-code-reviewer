# AI Bug Fix & Code Reviewer

A full-stack developer tool that uses AI (OpenAI API) to review Java code:
bug detection, complexity analysis, best practices, security suggestions, and
automatic refactoring — with user accounts (register/login/profile/logout).

## Tech Stack
- **Backend:** Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, MySQL
- **Frontend:** React 18 (Vite), React Router, Axios
- **AI:** OpenAI Chat Completions API (configurable model, defaults to `gpt-4o-mini`)

## Features
- User registration & login (JWT-based auth), profile view/edit, logout
- Paste Java code or upload a `.java` file
- AI-generated review: summary, complexity score, quality score
- Bug detection with severity + line numbers + suggested fixes
- Security suggestions (same structure as bugs)
- Best-practice tips
- Full refactored version of the submitted code
- Review history per user, stored in MySQL

---

## 1. Backend Setup

### Prerequisites
- JDK 21
- Maven 3.9+
- MySQL 8+
- An OpenAI API key

### Configure
Set these environment variables (or edit `backend/src/main/resources/application.yml` directly):

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=some-long-random-secret-string
export OPENAI_API_KEY=sk-...your-key...
export CORS_ORIGINS=http://localhost:5173
```

The app auto-creates the `ai_code_reviewer` database and tables on startup
(`ddl-auto: update`), no manual schema needed.

### Run
```bash
cd backend
mvn spring-boot:run
```
The API will start on `http://localhost:8080`.

### Key Endpoints
| Method | Endpoint              | Auth | Description                     |
|--------|------------------------|------|----------------------------------|
| POST   | /api/auth/register      | No   | Create account, returns JWT      |
| POST   | /api/auth/login         | No   | Login, returns JWT               |
| POST   | /api/auth/logout        | No   | Stateless logout (client discards token) |
| GET    | /api/user/profile        | Yes  | Get current user's profile       |
| PUT    | /api/user/profile        | Yes  | Update name/email/password       |
| POST   | /api/review/analyze      | Yes  | Submit code (JSON) for AI review |
| POST   | /api/review/upload       | Yes  | Upload a `.java` file for review |
| GET    | /api/review/history      | Yes  | List past reviews                |
| GET    | /api/review/{id}         | Yes  | Get a single past review         |

All authenticated endpoints require header: `Authorization: Bearer <token>`.

---

## 2. Frontend Setup

### Prerequisites
- Node.js 18+

### Run
```bash
cd frontend
npm install
npm run dev
```
The app runs on `http://localhost:5173` and proxies `/api` calls to `http://localhost:8080`.

---

## 3. Production Notes
- Set a strong, random `JWT_SECRET` in production.
- Store `OPENAI_API_KEY` as a server-side secret only — never expose it to the frontend.
- Update `CORS_ORIGINS` to your deployed frontend URL.
- For production builds: `npm run build` in `frontend/` produces static assets you can serve via Nginx, Spring static resources, or any CDN.
- Consider adding rate limiting around `/api/review/*` since each call incurs an OpenAI API cost.

## Project Structure
```
ai-code-reviewer/
├── backend/     Spring Boot 3 (Java 21) API
│   └── src/main/java/com/codereviewer/
│       ├── config/        Security & CORS config
│       ├── security/      JWT filter, util, user details
│       ├── entity/        User, CodeReview JPA entities
│       ├── repository/    Spring Data repositories
│       ├── dto/           Request/response payloads
│       ├── service/       Auth, User, CodeReview, OpenAI integration
│       ├── controller/    REST controllers
│       └── exception/     Global exception handler
└── frontend/    React (Vite) SPA
    └── src/
        ├── context/       AuthContext (JWT session state)
        ├── services/      Axios API client
        ├── components/    Navbar, ProtectedRoute
        └── pages/         Login, Register, Dashboard, History, Profile
```
