
USE online_examination_system;

-- =========================================
-- 1. USERS TABLE
-- Member 1: Database and Authentication
-- =========================================

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    full_name VARCHAR(100) NOT NULL,

    display_name VARCHAR(60),

    email VARCHAR(150) NOT NULL UNIQUE,

    password_hash VARCHAR(255) NOT NULL,

    role ENUM('ADMIN', 'STUDENT') NOT NULL DEFAULT 'STUDENT',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);


-- =========================================
-- 2. EXAMS TABLE
-- Member 2: Admin Backend
-- =========================================

CREATE TABLE IF NOT EXISTS exams (
    exam_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    exam_name VARCHAR(150) NOT NULL,

    description TEXT,

    total_questions INT NOT NULL,

    total_marks DECIMAL(8,2) NOT NULL,

    duration_minutes INT NOT NULL,

    created_by BIGINT,

    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_exam_creator
        FOREIGN KEY (created_by)
        REFERENCES users(user_id)
        ON DELETE SET NULL,

    CONSTRAINT chk_exam_questions
        CHECK (total_questions > 0),

    CONSTRAINT chk_exam_marks
        CHECK (total_marks > 0),

    CONSTRAINT chk_exam_duration
        CHECK (duration_minutes > 0)
);


-- =========================================
-- 3. QUESTIONS TABLE
-- Member 2: Question Bank
-- =========================================

CREATE TABLE IF NOT EXISTS questions (
    question_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    question_text TEXT NOT NULL,

    option_a VARCHAR(500) NOT NULL,

    option_b VARCHAR(500) NOT NULL,

    option_c VARCHAR(500) NOT NULL,

    option_d VARCHAR(500) NOT NULL,

    correct_option ENUM('A', 'B', 'C', 'D') NOT NULL,

    created_by BIGINT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_question_creator
        FOREIGN KEY (created_by)
        REFERENCES users(user_id)
        ON DELETE SET NULL
);


-- =========================================
-- 4. EXAM_QUESTIONS TABLE
-- Links exams with reusable questions
-- =========================================

CREATE TABLE IF NOT EXISTS exam_questions (
    exam_id BIGINT NOT NULL,

    question_id BIGINT NOT NULL,

    marks DECIMAL(6,2) NOT NULL DEFAULT 1.00,

    PRIMARY KEY (exam_id, question_id),

    CONSTRAINT fk_eq_exam
        FOREIGN KEY (exam_id)
        REFERENCES exams(exam_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_eq_question
        FOREIGN KEY (question_id)
        REFERENCES questions(question_id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_question_marks
        CHECK (marks > 0)
);


-- =========================================
-- 5. ATTEMPTS TABLE
-- Member 4: Examination Engine
-- =========================================

CREATE TABLE IF NOT EXISTS attempts (
    attempt_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT NOT NULL,

    exam_id BIGINT NOT NULL,

    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    submitted_at TIMESTAMP NULL,

    status ENUM(
        'IN_PROGRESS',
        'SUBMITTED'
    ) NOT NULL DEFAULT 'IN_PROGRESS',

    submission_type ENUM(
        'MANUAL',
        'AUTO'
    ) NULL,

    CONSTRAINT fk_attempt_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_attempt_exam
        FOREIGN KEY (exam_id)
        REFERENCES exams(exam_id)
        ON DELETE RESTRICT
);


-- =========================================
-- 6. ATTEMPT_ANSWERS TABLE
-- Stores selected answers
-- =========================================

CREATE TABLE IF NOT EXISTS attempt_answers (
    answer_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    attempt_id BIGINT NOT NULL,

    question_id BIGINT NOT NULL,

    selected_option ENUM('A', 'B', 'C', 'D') NULL,

    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_attempt_question
        UNIQUE (attempt_id, question_id),

    CONSTRAINT fk_answer_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES attempts(attempt_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_answer_question
        FOREIGN KEY (question_id)
        REFERENCES questions(question_id)
        ON DELETE RESTRICT
);


-- =========================================
-- 7. RESULTS TABLE
-- Stores calculated examination results
-- =========================================

CREATE TABLE IF NOT EXISTS results (
    result_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    attempt_id BIGINT NOT NULL UNIQUE,

    score DECIMAL(8,2) NOT NULL DEFAULT 0,

    total_marks DECIMAL(8,2) NOT NULL,

    percentage DECIMAL(5,2) NOT NULL DEFAULT 0,

    correct_answers INT NOT NULL DEFAULT 0,

    incorrect_answers INT NOT NULL DEFAULT 0,

    unanswered_questions INT NOT NULL DEFAULT 0,

    evaluated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_result_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES attempts(attempt_id)
        ON DELETE CASCADE
);


-- =========================================
-- INDEXES FOR BETTER PERFORMANCE
-- =========================================

CREATE INDEX idx_users_role
ON users(role);

CREATE INDEX idx_exams_active
ON exams(is_active);

CREATE INDEX idx_attempt_user
ON attempts(user_id);

CREATE INDEX idx_attempt_exam
ON attempts(exam_id);


-- =========================================
-- VERIFY TABLE CREATION
-- =========================================

SHOW TABLES;
DESCRIBE users;
DESCRIBE exams;
SHOW TABLES;
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'online_examination_system'
AND REFERENCED_TABLE_NAME IS NOT NULL;
