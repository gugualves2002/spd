# AI Agent Instructions for Sistema de Turismo

## Project Overview
Full-stack tourism/travel points system with **Spring Boot 3.2** backend (Java 17) and **React 18** frontend. Supports user authentication (JWT), CRUD for tourist points, photo management (MongoDB), comments/ratings, accommodations, favorites, and data export/import (JSON/CSV/XML).

## Architecture

### Backend (Java/Spring Boot)
**Technology Stack:**
- PostgreSQL (relational data: users, points, ratings, accommodations)
- MongoDB (NoSQL for photos and comments: `turismo_mongo` database)
- Redis (caching for tourist points queries)
- Spring Security with JWT tokens (24h expiration)
- Spring Data JPA + Hibernate with entity auditing

**Key Layers:**
- **Controllers** (`controller/`): REST endpoints with `@RestController`, CORS enabled for all origins
- **Services** (`service/`): Business logic with caching (`@Cacheable`, `@CacheEvict`)
- **Repositories** (`repository/`, `mongodb/repository/`): JPA repos for SQL, MongoDB for documents
- **Models** (`model/`, `mongodb/model/`): JPA entities + MongoDB documents
- **Security** (`security/`): JWT filter, BCrypt password encoding, role-based access (ADMIN for imports)
- **DTOs** (`dto/`): Data transfer objects for request/response validation

**Database Constraints:**
- PontoTuristico: Unique constraint on (nome, cidade) pair
- File uploads: Max 10MB per file, stored in `./uploads` directory
- MongoDB photo limit: 10 per tourist point

### Frontend (React)
**Key Patterns:**
- **Context API** for auth state (`AuthContext`): `useAuth()` hook for auth access
- **Route Protection**: `PrivateRoute` wrapper for authenticated pages
- **API Integration**: Axios instance with JWT interceptor in `services/api.js`
  - Auto-adds Bearer token from localStorage
  - Redirects to /login on 401 unauthorized
  - Base URL configurable via `REACT_APP_API_URL` env var
- **Service Layer**: Separate service files for each domain (pontoTuristicoService, fotoService, etc.)
- **Component Structure**: Organized by feature (auth, avaliacoes, comentarios, fotos, hospedagens, pontos)

**Build Configuration:**
- Windows build script: `npm run start:win` (sets env var via `set` command)
- Cross-platform: `npm start` with `cross-env` package

## Critical Workflows

### Backend Build & Run
```bash
# Maven compile (Java 17 required)
mvn clean compile

# Run Spring Boot app (starts on http://localhost:8081)
mvn spring-boot:run

# Build JAR
mvn clean package

# Prerequisites: PostgreSQL, MongoDB, Redis running
# - PostgreSQL: localhost:5432/turismo_db (credentials: postgres/gugualves)
# - MongoDB Atlas: URI in application.yml (Cluster0 database)
# - Redis: localhost:6379
```

### Frontend Build & Run
```bash
# Install dependencies
npm install

# Start dev server (http://localhost:3000)
npm start
# Windows: npm run start:win

# Build for production
npm build

# Run tests
npm test
```

### Database Setup
- **PostgreSQL**: Database auto-created via DDL (check `application.yml`)
- **MongoDB**: Collection auto-created; uses MongoDB Atlas (configured in `application.yml`)
- **Seed Data**: `data.sql` loaded automatically on startup

## Important Patterns & Conventions

### Service Layer Caching
- `@Cacheable(value = "pontos")` on read operations (e.g., `findAll()`)
- `@CacheEvict(value = "pontos", allEntries = true)` on mutations (create, update, delete)
- Invalidates entire cache to ensure consistency

### DTO Transformation
- Use separate DTOs for creation (`*CreateDTO`) vs response (`*DTO`)
- Example: `PontoTuristico` → `PontoTuristicoDTO` via service methods
- Validation annotations on DTO fields (e.g., `@NotBlank`, `@DecimalMin`)

### Multi-Database Strategy
- **Relational data** (users, authentication, ratings): PostgreSQL + JPA
- **Document data** (photos, comments): MongoDB
- Example: `PontoTuristico` in PostgreSQL, `Foto` and `Comentario` in MongoDB

### JWT Security Flow
1. Login endpoint (`/api/auth/login`) returns JWT token + user object
2. Token stored in localStorage; attached via axios interceptor
3. Spring Security validates via `JwtAuthenticationFilter`
4. 401 response triggers auto-logout and redirect to /login

### Export/Import Endpoints
- **Export** (`/api/pontos/export/{formato}`): Formats = JSON, CSV, XML
- **Import** (`/api/pontos/import`): Requires ADMIN role; multipart file upload
- Handles pagination internally (max 1000 records per page)

## File Organization Tips

### Backend
- Add new features: Create service in `service/`, controller in `controller/`, model in `model/`
- MongoDB entities go in `mongodb/model/`, repos in `mongodb/repository/`
- Use existing DTO pattern: separate `*CreateDTO` and response DTO

### Frontend
- New pages go in `pages/` with corresponding `.css` file
- Reusable components in `components/{feature}/`
- Create service file in `services/` following existing pattern (axios calls + error handling)
- Use `useAuth()` hook for authentication checks

## Known External Dependencies
- **Jackson** (JSON/XML serialization): `spring-boot-starter-web`, `jackson-dataformat-xml`
- **CSV Handling**: Apache Commons CSV library
- **JWT**: JJWT 0.12.3
- **React Router**: DOM v6.20.1
- **Axios**: HTTP client for frontend

## Environment Configuration
- Backend: `src/main/resources/application.yml` (dev profile via `application-dev.yml`)
- Frontend: `REACT_APP_API_URL` env var (defaults to `http://localhost:8081/api`)
- Public assets: `frontend/public/index.html`
- Backend static files: `src/main/resources/static/` (for fallback serving)

## Testing Notes
- Frontend tests use Jest + React Testing Library (in package.json)
- Backend: No dedicated test files visible; add to `src/test/java/`
- Integration testing: Use dev environment with real databases
