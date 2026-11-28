-- ============================================================
-- CampusERP - Mini College ERP System
-- PostgreSQL Database Setup Script
-- Database Name: campus_erp
-- ============================================================

-- 1. Drop tables if re-running setup from scratch (in reverse dependency order)
DROP TABLE IF EXISTS fees;
DROP TABLE IF EXISTS results;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS students;

-- 2. Students Table
CREATE TABLE students (
    student_id SERIAL PRIMARY KEY,
    roll_number VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    semester INTEGER NOT NULL CHECK (semester >= 1 AND semester <= 8)
);

-- 3. Attendance Table
CREATE TABLE attendance (
    attendance_id SERIAL PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES students(student_id) ON DELETE RESTRICT,
    attendance_date DATE NOT NULL,
    status VARCHAR(10) NOT NULL CHECK (status IN ('Present', 'Absent')),
    UNIQUE (student_id, attendance_date)
);

-- 4. Results Table
CREATE TABLE results (
    result_id SERIAL PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES students(student_id) ON DELETE RESTRICT,
    semester INTEGER NOT NULL CHECK (semester >= 1 AND semester <= 8),
    subject VARCHAR(80) NOT NULL,
    marks INTEGER NOT NULL CHECK (marks >= 0 AND marks <= 100),
    UNIQUE (student_id, semester, subject)
);

-- 5. Fees Table
CREATE TABLE fees (
    fee_id SERIAL PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES students(student_id) ON DELETE RESTRICT,
    semester INTEGER NOT NULL CHECK (semester >= 1 AND semester <= 8),
    total_fee INTEGER NOT NULL CHECK (total_fee >= 0),
    paid_amount INTEGER NOT NULL DEFAULT 0 CHECK (paid_amount >= 0 AND paid_amount <= total_fee),
    UNIQUE (student_id, semester)
);

-- ============================================================
-- Synthetic Sample Data (for testing and demonstration)
-- ============================================================

INSERT INTO students (roll_number, name, department, semester) VALUES
    ('CSE2026001', 'Aarav Sharma', 'CSE', 3),
    ('CSE2026002', 'Priya Nair', 'CSE', 3),
    ('ECE2026003', 'Rohan Verma', 'ECE', 3),
    ('CSE2026004', 'Sneha Patel', 'CSE', 5),
    ('EEE2026005', 'Vikram Das', 'EEE', 1);

-- Sample Attendance (student_id 1..3)
INSERT INTO attendance (student_id, attendance_date, status) VALUES
    (1, '2026-10-01', 'Present'),
    (1, '2026-10-02', 'Present'),
    (1, '2026-10-03', 'Absent'),
    (2, '2026-10-01', 'Present'),
    (2, '2026-10-02', 'Present'),
    (3, '2026-10-01', 'Absent');

-- Sample Results
INSERT INTO results (student_id, semester, subject, marks) VALUES
    (1, 3, 'OOPS using Java', 84),
    (1, 3, 'Data Structures', 78),
    (2, 3, 'OOPS using Java', 92),
    (2, 3, 'Data Structures', 88),
    (3, 3, 'Digital Electronics', 65);

-- Sample Fees (amounts in whole rupees)
INSERT INTO fees (student_id, semester, total_fee, paid_amount) VALUES
    (1, 3, 50000, 30000),
    (2, 3, 50000, 50000),
    (3, 3, 45000, 15000),
    (4, 5, 55000, 25000);
