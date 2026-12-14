PRAGMA foreign_keys = ON;

-- =========================================
-- Member 1: Students, Contests, Registrations
-- =========================================

CREATE TABLE IF NOT EXISTS students (
    student_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE COLLATE NOCASE
);

CREATE TABLE IF NOT EXISTS contests (
    contest_id INTEGER PRIMARY KEY AUTOINCREMENT,
    contest_name TEXT NOT NULL,
    description TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS registrations (
    registration_id INTEGER PRIMARY KEY AUTOINCREMENT,
    contest_id INTEGER NOT NULL,
    student_id INTEGER NOT NULL,
    registration_date TEXT NOT NULL,
    registration_status TEXT NOT NULL CHECK (registration_status IN ('Registered', 'Cancelled')),
    FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Prevent duplicate active registrations for the same student and contest
CREATE UNIQUE INDEX IF NOT EXISTS idx_unique_active_registration
ON registrations(contest_id, student_id)
WHERE registration_status = 'Registered';

-- =========================================
-- Member 2: Problems, Test Cases, Submissions
-- =========================================

CREATE TABLE IF NOT EXISTS problems (
    problem_id INTEGER PRIMARY KEY AUTOINCREMENT,
    contest_id INTEGER NOT NULL,
    problem_title TEXT NOT NULL,
    description TEXT NOT NULL,
    difficulty TEXT NOT NULL CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    max_score INTEGER NOT NULL CHECK (max_score > 0),
    sample_input TEXT,
    sample_output TEXT,
    FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS test_cases (
    test_case_id INTEGER PRIMARY KEY AUTOINCREMENT,
    problem_id INTEGER NOT NULL,
    input TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    marks REAL NOT NULL CHECK (marks >= 0),
    FOREIGN KEY (problem_id) REFERENCES problems(problem_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS submissions (
    submission_id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    contest_id INTEGER NOT NULL,
    problem_id INTEGER NOT NULL,
    source_code TEXT NOT NULL,
    submission_time TEXT NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (contest_id) REFERENCES contests(contest_id) ON DELETE CASCADE,
    FOREIGN KEY (problem_id) REFERENCES problems(problem_id) ON DELETE CASCADE
);

-- =========================================
-- Member 3: Evaluation Results
-- =========================================

CREATE TABLE IF NOT EXISTS evaluation_results (
    submission_id INTEGER PRIMARY KEY,
    total_test_cases INTEGER NOT NULL,
    passed_test_cases INTEGER NOT NULL,
    failed_test_cases INTEGER NOT NULL,
    score REAL NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('Accepted', 'Partial', 'Failed')),
    evaluation_time INTEGER NOT NULL,
    FOREIGN KEY (submission_id) REFERENCES submissions(submission_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reports (
    submission_id_a INTEGER NOT NULL,
    submission_id_b INTEGER NOT NULL,
    similarity_percent REAL NOT NULL,
    PRIMARY KEY (submission_id_a, submission_id_b),
    FOREIGN KEY (submission_id_a) REFERENCES submissions(submission_id) ON DELETE CASCADE,
    FOREIGN KEY (submission_id_b) REFERENCES submissions(submission_id) ON DELETE CASCADE
);
