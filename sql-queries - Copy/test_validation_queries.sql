-- ============================================================
-- QA SQL Validation Queries
-- Author  : Mukesh R — QA Analyst
-- Purpose : Backend data integrity validation for QA testing
-- DB      : MySQL
-- ============================================================


-- ── 1. BASIC DATA VALIDATION ─────────────────────────────────────────────────

-- Check total number of users registered in the system
SELECT COUNT(*) AS total_users
FROM users;

-- Fetch all active users
SELECT user_id, username, email, status, created_at
FROM users
WHERE status = 'active'
ORDER BY created_at DESC;

-- Find duplicate email entries (data integrity check)
SELECT email, COUNT(*) AS duplicate_count
FROM users
GROUP BY email
HAVING COUNT(*) > 1;

-- Verify no NULL values in critical fields
SELECT *
FROM users
WHERE username IS NULL
   OR email IS NULL
   OR status IS NULL;


-- ── 2. LMS / E-LEARNING VALIDATION ──────────────────────────────────────────

-- Verify course completion status for all users
SELECT
    u.username,
    c.course_name,
    e.completion_status,
    e.score,
    e.completed_at
FROM enrollments e
JOIN users u ON e.user_id = u.user_id
JOIN courses c ON e.course_id = c.course_id
ORDER BY e.completed_at DESC;

-- Find users who enrolled but never launched the course
SELECT
    u.username,
    u.email,
    c.course_name,
    e.enrolled_at
FROM enrollments e
JOIN users u ON e.user_id = u.user_id
JOIN courses c ON e.course_id = c.course_id
WHERE e.completion_status = 'not_started'
  AND e.enrolled_at < DATE_SUB(NOW(), INTERVAL 7 DAY);

-- Validate SCORM score is within valid range (0-100)
SELECT
    username,
    course_name,
    score
FROM enrollments e
JOIN users u ON e.user_id = u.user_id
JOIN courses c ON e.course_id = c.course_id
WHERE e.score < 0 OR e.score > 100;

-- Count completions per course (used for release validation)
SELECT
    c.course_name,
    COUNT(CASE WHEN e.completion_status = 'completed' THEN 1 END) AS completed,
    COUNT(CASE WHEN e.completion_status = 'in_progress' THEN 1 END) AS in_progress,
    COUNT(CASE WHEN e.completion_status = 'not_started' THEN 1 END) AS not_started,
    COUNT(*) AS total_enrolled
FROM enrollments e
JOIN courses c ON e.course_id = c.course_id
GROUP BY c.course_name
ORDER BY total_enrolled DESC;


-- ── 3. HEALTHCARE APPLICATION VALIDATION ────────────────────────────────────

-- Verify patient registration data completeness
SELECT
    patient_id,
    first_name,
    last_name,
    date_of_birth,
    contact_number,
    registration_date
FROM patients
WHERE first_name IS NULL
   OR last_name IS NULL
   OR date_of_birth IS NULL
   OR contact_number IS NULL;

-- Check appointment scheduling — find double-booked slots
SELECT
    doctor_id,
    appointment_date,
    appointment_time,
    COUNT(*) AS booking_count
FROM appointments
WHERE status = 'confirmed'
GROUP BY doctor_id, appointment_date, appointment_time
HAVING COUNT(*) > 1;

-- Validate billing amounts are not negative or zero
SELECT
    bill_id,
    patient_id,
    amount,
    billing_date
FROM billing
WHERE amount <= 0;

-- PHI data masking validation — ensure SSN is masked
-- Expected format: ***-**-XXXX (only last 4 digits visible)
SELECT
    patient_id,
    ssn
FROM patients
WHERE ssn NOT REGEXP '^\\*{3}-\\*{2}-[0-9]{4}$';


-- ── 4. DEFECT ANALYSIS QUERIES ───────────────────────────────────────────────

-- Count defects by severity for sprint report
SELECT
    severity,
    COUNT(*) AS defect_count,
    ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER(), 2) AS percentage
FROM defects
WHERE sprint_id = 10
GROUP BY severity
ORDER BY FIELD(severity, 'Critical', 'High', 'Medium', 'Low');

-- Find defects that exceeded SLA closure time (> 5 days for High severity)
SELECT
    defect_id,
    title,
    severity,
    reported_date,
    closed_date,
    DATEDIFF(closed_date, reported_date) AS days_to_close
FROM defects
WHERE severity = 'High'
  AND closed_date IS NOT NULL
  AND DATEDIFF(closed_date, reported_date) > 5
ORDER BY days_to_close DESC;

-- Defect closure rate per sprint
SELECT
    sprint_id,
    COUNT(*) AS total_defects,
    COUNT(CASE WHEN status = 'closed' THEN 1 END) AS closed_defects,
    ROUND(
        COUNT(CASE WHEN status = 'closed' THEN 1 END) * 100.0 / COUNT(*), 2
    ) AS closure_rate_percent
FROM defects
GROUP BY sprint_id
ORDER BY sprint_id;


-- ── 5. REGRESSION VALIDATION ─────────────────────────────────────────────────

-- Compare record counts before and after release (snapshot comparison)
-- Run before release → save results → run after release → compare
SELECT
    'users' AS table_name, COUNT(*) AS record_count FROM users
UNION ALL
SELECT 'courses', COUNT(*) FROM courses
UNION ALL
SELECT 'enrollments', COUNT(*) FROM enrollments
UNION ALL
SELECT 'appointments', COUNT(*) FROM appointments
UNION ALL
SELECT 'billing', COUNT(*) FROM billing;

-- Find recently modified records post-deployment (audit check)
SELECT *
FROM users
WHERE updated_at >= '2025-05-01 00:00:00'
ORDER BY updated_at DESC
LIMIT 50;
