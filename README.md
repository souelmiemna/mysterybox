# 🕵️ MysteryBox — Detective Game Web Application

Full-stack detective game (Dark Academia / Detective Noir): read a case file, question suspects, unlock evidence by solving puzzles, then make your final accusation. Scores are computed **only on the server**.

| Layer | Tech |
|---|---|
| Frontend | React 18, Vite, JavaScript, Axios, React Router 6 |
| Backend | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, Maven |
| Database | MySQL 8 |

```
mysterybox/
├── backend/      Spring Boot API (port 8080)
├── frontend/     React app (port 5173)
├── database/     schema.sql (optional – tables are also auto-created)
└── docs/         ERD + API reference
```

## 1. Prerequisites
JDK 21, Maven 3.9+, Node 18+, MySQL 8 (+ MySQL Workbench, optional).

## 2. Database
The backend creates the `mysterybox` database and the 14 tables itself. Just make sure MySQL runs and set your credentials:

```bash
# Linux / macOS
export DB_USER=root DB_PASSWORD=your_password
# Windows PowerShell
$env:DB_USER="root"; $env:DB_PASSWORD="your_password"
```
(Defaults: `root` / `root`; or edit `backend/src/main/resources/application.properties`.)

Optional: open `database/schema.sql` in Workbench and run it first.

## 3. Backend
```bash
cd backend
mvn spring-boot:run
```
At first start (empty DB) it seeds **3 cases** (The Midnight Room, The Missing Painting, The Last Message) and two accounts:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin123!` |
| Player | `detective` | `Detective123!` |

## 4. Frontend
```bash
cd frontend
npm install
npm run dev        # http://localhost:5173
```
API URL can be changed via `frontend/.env` (see `.env.example`).

## 5. Features
Landing page · register/login (JWT, BCrypt) · case explorer with search/filters/pagination · case details · investigation room (case file, suspects, evidence, 6 puzzle types: cipher, logic, question, code, timeline, combination; hints; private notes) · final accusation with solution reveal · profile + achievements · leaderboard · favorites · admin dashboard (users, full case/suspect/evidence/puzzle/hint CRUD, publish workflow).

## 6. Security design
- Passwords hashed with BCrypt; stateless JWT (`Authorization: Bearer`); role checks on `/api/admin/**`.
- Puzzle answers and the case solution never appear in any player DTO; the solution is stored in a separate table and returned only after the accusation.
- Evidence is returned only if unlocked for that user; puzzles must be solved in order; hints are charged once.
- Score changes happen only in `ScoringService` (configurable in `application.properties`: `scoring.*`).
- Bean Validation on all inputs; CORS limited to `http://localhost:5173`.

## 7. Scoring
Puzzle points (+25 first-attempt bonus) · −5 per wrong attempt · hints cost their price · +100 case completion · +300 correct accusation. Score never goes below 0.

## 8. Test checklist
1. Register → login → profile shows 0 points.
2. Explore cases, filter by difficulty, add a favorite.
3. Start *The Midnight Room* → only initial evidence is visible; try `GET /api/cases/1/evidence` without token → 401.
4. Submit a wrong answer (score −5), use a hint (cost shown), solve the puzzle → new evidence unlocks.
5. Solve all puzzles → accuse a suspect → result page + solution; score and leaderboard update.
6. Log in as `admin` → create a case (DRAFT), add suspects/puzzles/solution, publish.
7. As a normal user, `GET /api/admin/users` → 403.

## 9. API summary
See `docs/API.md`. ERD in `docs/ERD.md`.
