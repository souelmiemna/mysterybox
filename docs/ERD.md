# ERD

```mermaid
erDiagram
  users ||--o{ cases : creates
  users ||--o{ case_progress : plays
  users ||--o{ favorites : has
  users ||--o{ investigation_notes : writes
  users ||--o{ puzzle_attempts : submits
  users ||--o{ unlocked_evidence : unlocks
  cases ||--o{ suspects : has
  cases ||--o{ evidence : has
  cases ||--o{ puzzles : has
  cases ||--|| case_solutions : "secret solution"
  cases ||--o{ case_progress : tracked_by
  cases ||--o{ favorites : in
  cases ||--o{ investigation_notes : about
  puzzles ||--o{ hints : has
  puzzles ||--o{ puzzle_attempts : receives
  puzzles }o--o| evidence : unlocks
  evidence }o--o| suspects : concerns
  case_solutions }o--o| suspects : culprit
  case_progress ||--o{ puzzle_attempts : logs
  case_progress ||--o{ unlocked_evidence : grants
  case_progress ||--o{ hint_usages : records
  hints ||--o{ hint_usages : used_in
  case_progress ||--o| accusations : ends_with
  suspects ||--o{ accusations : accused_in
```

14 tables: users, cases, suspects, evidence, puzzles, hints, case_solutions, case_progress, puzzle_attempts, unlocked_evidence, hint_usages, accusations, favorites, investigation_notes.
