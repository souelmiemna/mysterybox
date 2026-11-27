-- =====================================================================
--  MysteryBox - MySQL schema (MySQL 8+)
--  Run it in MySQL Workbench:  File > Open SQL Script... > Execute (lightning icon)
--
--  This script is OPTIONAL. If you skip it, the Spring Boot backend creates the same
--  tables automatically at first start (spring.jpa.hibernate.ddl-auto=update).
--  The sample data (3 cases, admin and demo accounts) is inserted by the backend
--  at first start, because passwords must be hashed with BCrypt.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS mysterybox CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mysterybox;

-- ---------------------------------------------------------------- users
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL,
    email       VARCHAR(120) NOT NULL,
    password    VARCHAR(255) NOT NULL,                  -- BCrypt hash, never plain text
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER',   -- USER | ADMIN
    total_score INT          NOT NULL DEFAULT 0,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email    UNIQUE (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- cases
CREATE TABLE IF NOT EXISTS cases (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    creator_id         BIGINT       NULL,
    title              VARCHAR(150) NOT NULL,
    description        VARCHAR(600) NOT NULL,
    story              TEXT,
    background         TEXT,
    objectives         TEXT,
    category           VARCHAR(30)  NOT NULL,   -- MURDER, THEFT, DISAPPEARANCE, FRAUD, HISTORICAL, PSYCHOLOGICAL
    difficulty         VARCHAR(20)  NOT NULL,   -- EASY, MEDIUM, HARD, EXPERT
    estimated_duration INT          NOT NULL,   -- minutes
    location           VARCHAR(255),
    incident_date      VARCHAR(100),
    cover_image        VARCHAR(255),
    status             VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',  -- DRAFT, PENDING, PUBLISHED, ARCHIVED
    created_at         DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_cases_status (status),
    INDEX idx_cases_category (category),
    INDEX idx_cases_difficulty (difficulty),
    CONSTRAINT fk_cases_creator FOREIGN KEY (creator_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- suspects
CREATE TABLE IF NOT EXISTS suspects (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    case_id      BIGINT       NOT NULL,
    name         VARCHAR(120) NOT NULL,
    age          INT,
    occupation   VARCHAR(120),
    description  TEXT,
    motive       TEXT,
    alibi        TEXT,
    relationship VARCHAR(255),
    image_url    VARCHAR(255),
    PRIMARY KEY (id),
    INDEX idx_suspects_case (case_id),
    CONSTRAINT fk_suspects_case FOREIGN KEY (case_id) REFERENCES cases (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- evidence
CREATE TABLE IF NOT EXISTS evidence (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    case_id    BIGINT       NOT NULL,
    suspect_id BIGINT       NULL,
    title      VARCHAR(150) NOT NULL,
    content    TEXT,
    type       VARCHAR(30)  NOT NULL,   -- DOCUMENT, PHOTO, MESSAGE, AUDIO_TRANSCRIPT, OBJECT, REPORT, WITNESS_STATEMENT
    file_path  VARCHAR(255),
    is_initial BIT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_evidence_case (case_id),
    CONSTRAINT fk_evidence_case    FOREIGN KEY (case_id)    REFERENCES cases (id)    ON DELETE CASCADE,
    CONSTRAINT fk_evidence_suspect FOREIGN KEY (suspect_id) REFERENCES suspects (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- puzzles
CREATE TABLE IF NOT EXISTS puzzles (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    case_id              BIGINT       NOT NULL,
    title                VARCHAR(150) NOT NULL,
    description          TEXT,
    instructions         TEXT,
    puzzle_type          VARCHAR(30)  NOT NULL,   -- CIPHER, LOGIC, QUESTION, CODE, TIMELINE, COMBINATION
    puzzle_data          TEXT,                    -- public JSON for the interface (never the answer)
    correct_answer       VARCHAR(255) NOT NULL,   -- PRIVATE: never returned by the API
    points               INT          NOT NULL DEFAULT 100,
    order_number         INT          NOT NULL,
    unlocked_evidence_id BIGINT       NULL,
    is_final             BIT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_puzzle_order UNIQUE (case_id, order_number),
    CONSTRAINT fk_puzzles_case     FOREIGN KEY (case_id)              REFERENCES cases (id)    ON DELETE CASCADE,
    CONSTRAINT fk_puzzles_evidence FOREIGN KEY (unlocked_evidence_id) REFERENCES evidence (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- hints
CREATE TABLE IF NOT EXISTS hints (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    puzzle_id    BIGINT NOT NULL,
    hint_level   INT    NOT NULL,
    hint_content TEXT   NOT NULL,
    points_cost  INT    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_hint_level UNIQUE (puzzle_id, hint_level),
    CONSTRAINT fk_hints_puzzle FOREIGN KEY (puzzle_id) REFERENCES puzzles (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- case_solutions (secret, 1 per case)
CREATE TABLE IF NOT EXISTS case_solutions (
    id               BIGINT NOT NULL AUTO_INCREMENT,
    case_id          BIGINT NOT NULL,
    culprit_suspect_id BIGINT NULL,
    true_motive      TEXT,
    full_explanation TEXT,
    PRIMARY KEY (id),
    CONSTRAINT uk_solution_case UNIQUE (case_id),
    CONSTRAINT fk_solution_case    FOREIGN KEY (case_id)            REFERENCES cases (id)    ON DELETE CASCADE,
    CONSTRAINT fk_solution_suspect FOREIGN KEY (culprit_suspect_id) REFERENCES suspects (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- case_progress (one investigation = one user + one case)
CREATE TABLE IF NOT EXISTS case_progress (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    user_id      BIGINT      NOT NULL,
    case_id      BIGINT      NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',   -- IN_PROGRESS | COMPLETED
    score        INT         NOT NULL DEFAULT 0,
    hints_used   INT         NOT NULL DEFAULT 0,
    started_at   DATETIME(6) NOT NULL,
    completed_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_progress_user_case UNIQUE (user_id, case_id),
    CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_case FOREIGN KEY (case_id) REFERENCES cases (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- puzzle_attempts
CREATE TABLE IF NOT EXISTS puzzle_attempts (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    user_id           BIGINT       NOT NULL,
    puzzle_id         BIGINT       NOT NULL,
    case_progress_id  BIGINT       NOT NULL,
    submitted_answer  VARCHAR(500),
    is_correct        BIT          NOT NULL,
    attempt_number    INT          NOT NULL,
    attempted_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_attempt_progress_puzzle (case_progress_id, puzzle_id),
    CONSTRAINT fk_attempt_user     FOREIGN KEY (user_id)          REFERENCES users (id)          ON DELETE CASCADE,
    CONSTRAINT fk_attempt_puzzle   FOREIGN KEY (puzzle_id)        REFERENCES puzzles (id)        ON DELETE CASCADE,
    CONSTRAINT fk_attempt_progress FOREIGN KEY (case_progress_id) REFERENCES case_progress (id)  ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- unlocked_evidence
CREATE TABLE IF NOT EXISTS unlocked_evidence (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    user_id          BIGINT      NOT NULL,
    evidence_id      BIGINT      NOT NULL,
    case_progress_id BIGINT      NOT NULL,
    unlocked_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_unlocked UNIQUE (user_id, evidence_id),
    CONSTRAINT fk_unlocked_user     FOREIGN KEY (user_id)          REFERENCES users (id)         ON DELETE CASCADE,
    CONSTRAINT fk_unlocked_evidence FOREIGN KEY (evidence_id)      REFERENCES evidence (id)      ON DELETE CASCADE,
    CONSTRAINT fk_unlocked_progress FOREIGN KEY (case_progress_id) REFERENCES case_progress (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- hint_usages (a hint is paid only once)
CREATE TABLE IF NOT EXISTS hint_usages (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    case_progress_id BIGINT      NOT NULL,
    hint_id          BIGINT      NOT NULL,
    used_at          DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_hint_usage UNIQUE (case_progress_id, hint_id),
    CONSTRAINT fk_usage_progress FOREIGN KEY (case_progress_id) REFERENCES case_progress (id) ON DELETE CASCADE,
    CONSTRAINT fk_usage_hint     FOREIGN KEY (hint_id)          REFERENCES hints (id)         ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- accusations (final accusation, one per investigation)
CREATE TABLE IF NOT EXISTS accusations (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    case_progress_id   BIGINT      NOT NULL,
    accused_suspect_id BIGINT      NULL,
    motive             TEXT,
    explanation        TEXT,
    is_correct         BIT         NOT NULL,
    submitted_at       DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_accusation_progress UNIQUE (case_progress_id),
    CONSTRAINT fk_accusation_progress FOREIGN KEY (case_progress_id)   REFERENCES case_progress (id) ON DELETE CASCADE,
    CONSTRAINT fk_accusation_suspect  FOREIGN KEY (accused_suspect_id) REFERENCES suspects (id)      ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- favorites
CREATE TABLE IF NOT EXISTS favorites (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    case_id    BIGINT      NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_favorite UNIQUE (user_id, case_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_favorite_case FOREIGN KEY (case_id) REFERENCES cases (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- investigation_notes (private)
CREATE TABLE IF NOT EXISTS investigation_notes (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    user_id      BIGINT      NOT NULL,
    case_id      BIGINT      NOT NULL,
    note_content TEXT        NOT NULL,
    created_at   DATETIME(6) NOT NULL,
    updated_at   DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_notes_user_case (user_id, case_id),
    CONSTRAINT fk_notes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notes_case FOREIGN KEY (case_id) REFERENCES cases (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- Check:  SHOW TABLES;   (14 tables)
