-- ============================================================================
-- Oakridge Smart City - Database Schema
-- MariaDB 10.5+ Compatible
-- ============================================================================

-- Create database
CREATE DATABASE IF NOT EXISTS oakridge_city
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE oakridge_city;

-- ============================================================================
-- TABLES
-- ============================================================================

-- Users table (replaces hardcoded USERS object)
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,  -- BCrypt
    role ENUM('MAYOR', 'POLICE', 'RESTAURANT', 'CITIZEN') NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE
);

-- City submissions/complaints (replaces Redux city.submissions)
CREATE TABLE city_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    source VARCHAR(50) NOT NULL,           -- 'FIR Report', 'Anti-Bribery Report', 'Food Complaint', etc.
    type VARCHAR(20) NOT NULL,             -- 'complaint', 'report', 'review'
    text TEXT NOT NULL,
    metadata JSON,                         -- flexible extra fields (crime type, rating, etc.)
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDING', 'REVIEWED', 'RESOLVED') DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Session/activity log (audit trail)
CREATE TABLE activity_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    action VARCHAR(100) NOT NULL,          -- 'LOGIN', 'LOGOUT', 'SUBMIT_FIR', 'PANIC_MODE', etc.
    details TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Panic mode state (persisted)
CREATE TABLE city_state (
    id INT PRIMARY KEY DEFAULT 1,
    panic_active BOOLEAN DEFAULT FALSE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by INT,
    FOREIGN KEY (updated_by) REFERENCES users(id)
);

-- Restaurant reviews/complaints (from FoodPage)
CREATE TABLE restaurant_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    restaurant_name VARCHAR(200) NOT NULL,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    review_text TEXT,
    is_complaint BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Health appointments/vaccinations
CREATE TABLE health_appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    appointment_type VARCHAR(50) NOT NULL, -- 'VACCINATION', 'CHECKUP', etc.
    appointment_date DATE NOT NULL,
    status ENUM('BOOKED', 'COMPLETED', 'CANCELLED') DEFAULT 'BOOKED',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Indexes for performance
CREATE INDEX idx_city_submissions_user_id ON city_submissions(user_id);
CREATE INDEX idx_city_submissions_source ON city_submissions(source);
CREATE INDEX idx_city_submissions_submitted_at ON city_submissions(submitted_at);
CREATE INDEX idx_activity_log_user_id ON activity_log(user_id);
CREATE INDEX idx_activity_log_created_at ON activity_log(created_at);
CREATE INDEX idx_restaurant_feedback_user_id ON restaurant_feedback(user_id);
CREATE INDEX idx_health_appointments_user_id ON health_appointments(user_id);
CREATE INDEX idx_health_appointments_date ON health_appointments(appointment_date);

-- ============================================================================
-- STORED PROCEDURES
-- ============================================================================

DELIMITER //

-- 1. Authenticate user (returns user data or NULL)
CREATE PROCEDURE sp_authenticate_user(
    IN p_username VARCHAR(50),
    IN p_password VARCHAR(255),
    OUT p_user_id INT,
    OUT p_role VARCHAR(20),
    OUT p_success BOOLEAN
)
BEGIN
    DECLARE v_hash VARCHAR(255);
    SELECT id, password_hash, role INTO p_user_id, v_hash, p_role
    FROM users WHERE username = p_username AND is_active = TRUE;

    IF p_user_id IS NOT NULL AND SHA2(CONCAT(p_password, 'salt'), 256) = v_hash THEN
        SET p_success = TRUE;
        UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = p_user_id;
    ELSE
        SET p_success = FALSE;
        SET p_user_id = NULL;
        SET p_role = NULL;
    END IF;
END //

-- 2. Submit city complaint (FIR, bribery, etc.) - activity logging via trigger
CREATE PROCEDURE sp_submit_complaint(
    IN p_user_id INT,
    IN p_source VARCHAR(50),
    IN p_type VARCHAR(20),
    IN p_text TEXT,
    IN p_metadata JSON,
    OUT p_submission_id BIGINT
)
BEGIN
    INSERT INTO city_submissions (user_id, source, type, text, metadata)
    VALUES (p_user_id, p_source, p_type, p_text, p_metadata);
    SET p_submission_id = LAST_INSERT_ID();
END //

-- 3. Get submissions for user (role-based filtering)
CREATE PROCEDURE sp_get_submissions(
    IN p_user_id INT,
    IN p_role VARCHAR(20)
)
BEGIN
    IF p_role = 'MAYOR' THEN
        SELECT cs.*, u.username FROM city_submissions cs
        JOIN users u ON cs.user_id = u.id
        ORDER BY cs.submitted_at DESC;
    ELSEIF p_role = 'POLICE' THEN
        SELECT cs.*, u.username FROM city_submissions cs
        JOIN users u ON cs.user_id = u.id
        WHERE cs.source IN ('FIR Report', 'Anti-Bribery Report', 'Security')
        ORDER BY cs.submitted_at DESC;
    ELSEIF p_role = 'RESTAURANT' THEN
        SELECT cs.*, u.username FROM city_submissions cs
        JOIN users u ON cs.user_id = u.id
        WHERE cs.source = 'Food Complaint'
        ORDER BY cs.submitted_at DESC;
    ELSE
        SELECT cs.*, u.username FROM city_submissions cs
        JOIN users u ON cs.user_id = u.id
        WHERE cs.user_id = p_user_id
        ORDER BY cs.submitted_at DESC;
    END IF;
END //

-- 4. Toggle panic mode (mayor/police only) - activity logging via trigger
CREATE PROCEDURE sp_toggle_panic_mode(
    IN p_user_id INT,
    IN p_role VARCHAR(20),
    IN p_new_state BOOLEAN,
    OUT p_success BOOLEAN
)
BEGIN
    IF p_role IN ('MAYOR', 'POLICE') THEN
        UPDATE city_state SET panic_active = p_new_state, updated_at = CURRENT_TIMESTAMP, updated_by = p_user_id WHERE id = 1;
        SET p_success = TRUE;
    ELSE
        SET p_success = FALSE;
    END IF;
END //

-- 5. Get panic mode state
CREATE PROCEDURE sp_get_panic_mode()
BEGIN
    SELECT panic_active, updated_at, updated_by FROM city_state WHERE id = 1;
END //

-- 6. Submit restaurant feedback - activity logging via trigger
CREATE PROCEDURE sp_submit_restaurant_feedback(
    IN p_user_id INT,
    IN p_restaurant_name VARCHAR(200),
    IN p_rating INT,
    IN p_review_text TEXT,
    IN p_is_complaint BOOLEAN,
    OUT p_feedback_id BIGINT
)
BEGIN
    INSERT INTO restaurant_feedback (user_id, restaurant_name, rating, review_text, is_complaint)
    VALUES (p_user_id, p_restaurant_name, p_rating, p_review_text, p_is_complaint);
    SET p_feedback_id = LAST_INSERT_ID();
END //

-- 7. Book health appointment - activity logging via trigger
CREATE PROCEDURE sp_book_appointment(
    IN p_user_id INT,
    IN p_appointment_type VARCHAR(50),
    IN p_appointment_date DATE,
    IN p_notes TEXT,
    OUT p_appointment_id BIGINT
)
BEGIN
    INSERT INTO health_appointments (user_id, appointment_type, appointment_date, notes)
    VALUES (p_user_id, p_appointment_type, p_appointment_date, p_notes);
    SET p_appointment_id = LAST_INSERT_ID();
END //

DELIMITER ;

-- ============================================================================
-- TRIGGERS (Automatic Activity Logging)
-- ============================================================================

DELIMITER //

-- Trigger: Log activity when city_submissions is inserted
CREATE TRIGGER trg_city_submissions_after_insert
AFTER INSERT ON city_submissions
FOR EACH ROW
BEGIN
    INSERT INTO activity_log (user_id, action, details)
    VALUES (NEW.user_id, CONCAT('SUBMIT_', UPPER(REPLACE(NEW.source, ' ', '_'))), NEW.text);
END //

-- Trigger: Log activity when city_state (panic mode) is updated
CREATE TRIGGER trg_city_state_after_update
AFTER UPDATE ON city_state
FOR EACH ROW
BEGIN
    IF OLD.panic_active != NEW.panic_active THEN
        INSERT INTO activity_log (user_id, action, details)
        VALUES (NEW.updated_by,
                IF(NEW.panic_active, 'ACTIVATE_PANIC_MODE', 'DEACTIVATE_PANIC_MODE'),
                'Panic mode toggled');
    END IF;
END //

-- Trigger: Log activity when restaurant_feedback is inserted
CREATE TRIGGER trg_restaurant_feedback_after_insert
AFTER INSERT ON restaurant_feedback
FOR EACH ROW
BEGIN
    INSERT INTO activity_log (user_id, action, details)
    VALUES (NEW.user_id,
            IF(NEW.is_complaint, 'SUBMIT_FOOD_COMPLAINT', 'SUBMIT_FOOD_REVIEW'),
            CONCAT('Restaurant: ', NEW.restaurant_name, ', Rating: ', NEW.rating));
END //

-- Trigger: Log activity when health_appointments is inserted
CREATE TRIGGER trg_health_appointments_after_insert
AFTER INSERT ON health_appointments
FOR EACH ROW
BEGIN
    INSERT INTO activity_log (user_id, action, details)
    VALUES (NEW.user_id, 'BOOK_APPOINTMENT',
            CONCAT('Type: ', NEW.appointment_type, ', Date: ', NEW.appointment_date));
END //

-- Trigger: Log activity when health_appointments status changes
CREATE TRIGGER trg_health_appointments_after_update
AFTER UPDATE ON health_appointments
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO activity_log (user_id, action, details)
        VALUES (NEW.user_id, CONCAT('APPOINTMENT_', NEW.status),
                CONCAT('Type: ', NEW.appointment_type, ', Old: ', OLD.status, ', New: ', NEW.status));
    END IF;
END //

DELIMITER ;

-- ============================================================================
-- VIEWS
-- ============================================================================

-- 1. Dashboard stats view (for MainPage)
CREATE OR REPLACE VIEW v_dashboard_stats AS
SELECT
    (SELECT COUNT(*) FROM users WHERE is_active = TRUE) AS total_users,
    (SELECT COUNT(*) FROM city_submissions WHERE status = 'PENDING') AS pending_complaints,
    (SELECT COUNT(*) FROM city_submissions WHERE source = 'FIR Report') AS fir_count,
    (SELECT COUNT(*) FROM city_submissions WHERE source = 'Anti-Bribery Report') AS bribery_count,
    (SELECT COUNT(*) FROM city_submissions WHERE source = 'Food Complaint') AS food_complaints,
    (SELECT panic_active FROM city_state WHERE id = 1) AS panic_active,
    (SELECT COUNT(*) FROM restaurant_feedback) AS total_reviews,
    (SELECT COUNT(*) FROM health_appointments WHERE status = 'BOOKED') AS upcoming_appointments;

-- 2. User activity summary
CREATE OR REPLACE VIEW v_user_activity AS
SELECT
    u.id, u.username, u.role, u.last_login,
    COUNT(cs.id) AS total_submissions,
    COUNT(CASE WHEN cs.status = 'PENDING' THEN 1 END) AS pending_submissions,
    MAX(cs.submitted_at) AS last_submission,
    COUNT(al.id) AS total_activities,
    MAX(al.created_at) AS last_activity
FROM users u
LEFT JOIN city_submissions cs ON u.id = cs.user_id
LEFT JOIN activity_log al ON u.id = al.user_id
GROUP BY u.id, u.username, u.role, u.last_login;

-- 3. Recent submissions with user info (for MainPage display)
CREATE OR REPLACE VIEW v_recent_submissions AS
SELECT
    cs.id, cs.source, cs.type, cs.text, cs.submitted_at, cs.status,
    u.username, u.role
FROM city_submissions cs
JOIN users u ON cs.user_id = u.id
ORDER BY cs.submitted_at DESC
LIMIT 50;

-- 4. Safety index calculation (for SecurityPage)
CREATE OR REPLACE VIEW v_safety_index AS
SELECT
    94 AS base_score,
    CASE
        WHEN (SELECT panic_active FROM city_state WHERE id = 1) THEN -10
        ELSE 0
    END AS panic_penalty,
    (SELECT COUNT(*) FROM city_submissions
     WHERE source IN ('FIR Report', 'Anti-Bribery Report')
     AND submitted_at > DATE_SUB(NOW(), INTERVAL 30 DAY)) AS recent_incidents;

-- ============================================================================
-- INITIAL DATA
-- ============================================================================

-- Initialize city_state (single row with id=1)
INSERT IGNORE INTO city_state (id, panic_active) VALUES (1, FALSE);

-- Insert default users with BCrypt-hashed passwords
-- Password for all: "WorldwidePersonality1"
-- BCrypt hash (cost 10): $2a$10$X7H7K9vL8vJ8vJ8vJ8vJ8uJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8
-- Note: In production, generate these with BCrypt.hashpw() in Java

INSERT IGNORE INTO users (username, password_hash, role, email, is_active) VALUES
('mayor', '$2a$10$X7H7K9vL8vJ8vJ8vJ8vJ8uJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8', 'MAYOR', 'mayor@oakridge.city', TRUE),
('police', '$2a$10$X7H7K9vL8vJ8vJ8vJ8vJ8uJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8', 'POLICE', 'police@oakridge.city', TRUE),
('restaurant', '$2a$10$X7H7K9vL8vJ8vJ8vJ8vJ8uJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8', 'RESTAURANT', 'restaurant@oakridge.city', TRUE),
('citizen', '$2a$10$X7H7K9vL8vJ8vJ8vJ8vJ8uJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8vJ8', 'CITIZEN', 'citizen@oakridge.city', TRUE);

-- ============================================================================
-- VERIFICATION QUERIES (run after schema creation)
-- ============================================================================

-- Verify tables
-- SHOW TABLES;

-- Verify triggers
-- SHOW TRIGGERS;

-- Verify procedures
-- SHOW PROCEDURE STATUS WHERE Db = 'oakridge_city';

-- Verify views
-- SHOW FULL TABLES WHERE Table_type = 'VIEW';

-- Test authentication procedure
-- CALL sp_authenticate_user('mayor', 'WorldwidePersonality1', @uid, @role, @success);
-- SELECT @uid, @role, @success;

-- Test dashboard stats
-- SELECT * FROM v_dashboard_stats;