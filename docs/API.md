# REST API (base: `http://localhost:8080/api`)

Auth: `Authorization: Bearer <jwt>` unless marked **public**.

## Auth
- POST `/auth/register` (public) · POST `/auth/login` (public) · GET `/auth/me`

## Cases
- GET `/cases` (public; filters: search, category, difficulty, page, size) · GET `/cases/featured` (public) · GET `/cases/{id}` (public)
- PUT/DELETE `/cases/{id}` (owner/admin)

## Investigation (authenticated)
- POST `/cases/{caseId}/start` · GET `/progress/my-cases` · GET `/progress/{caseId}` · GET `/progress/{caseId}/result`
- GET `/cases/{caseId}/suspects` · GET `/suspects/{id}`
- GET `/cases/{caseId}/evidence` · GET `/evidence/{id}` (unlocked only)
- GET `/cases/{caseId}/puzzles` · POST `/puzzles/{id}/submit` · POST `/puzzles/{id}/hint`
- POST `/cases/{caseId}/accuse`

## Social
- GET/POST/DELETE `/favorites[/{caseId}]` · GET/POST `/notes/{caseId}` · PUT/DELETE `/notes/{noteId}`
- GET `/profile` · GET `/leaderboard` (public) · GET `/stats` (public)

## Admin (role ADMIN)
- GET `/admin/stats`, `/admin/users` · PUT `/admin/users/{id}/role` · DELETE `/admin/users/{id}`
- GET `/admin/cases[/{id}]` · PATCH `/admin/cases/{id}/status` · PUT `/admin/cases/{id}/solution`
- POST `/admin/cases/{caseId}/suspects|evidence|puzzles` · PUT/DELETE `/admin/suspects|evidence|puzzles/{id}`
- POST `/admin/puzzles/{id}/hints` · PUT/DELETE `/admin/hints/{id}`
- Case create: POST `/cases` (authenticated; created as DRAFT)
