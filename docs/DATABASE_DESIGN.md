# Oakridge City Database Design

## Overview

MariaDB database `oakridge_city` with 7 tables, 7 stored procedures, 5 triggers, and 4 views supporting the city management system.

## Entity-Relationship Diagram (Text)

```
┌─────────────┐       ┌──────────────────┐       ┌────────────────────┐
│   users     │       │ city_submissions │       │ restaurant_feedback│
├─────────────┤       ├──────────────────┤       ├────────────────────┤
│ id (PK)     │◄──────│ user_id (FK)     │       │ user_id (FK)       │
│ username    │       │ source           │       │ restaurant_name    │
│ password_h  │       │ type             │       │ rating (1-5)       │
│ role        │       │ text             │       │ review_text        │
│ is_active   │       │ status           │       │ is_complaint       │
│ created_at  │       │ submitted_at     │       │ created_at         │
└─────────────┘       └──────────────────┘       └────────────────────┘
         │                     │                          │
         │                     │                          │
         ▼                     ▼                          ▼
┌──────────────────┐  ┌──────────────────┐       ┌────────────────────┐
│ health_appoint-  │  │  activity_log    │       │    city_state      │
│   ments          │  ├──────────────────┤       ├────────────────────┤
├──────────────────┤  │ id (PK)          │       │ id (PK) = 1        │
│ id (PK)          │  │ user_id (FK)     │       │ panic_active       │
│ user_id (FK)     │  │ action           │       │ updated_at         │
│ appointment_type │  │ details          │       │ updated_by (FK)    │
│ appointment_date │  │ created_at       │       └────────────────────┘
│ status           │  └──────────────────┘
│ notes            │
│ created_at       │
└──────────────────┘
```

## Tables

### 1. users
Core user accounts with role-based access.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PK, AUTO_INCREMENT | Primary key |
| username | VARCHAR(50) | UNIQUE, NOT NULL | Login username |
| password_hash | VARCHAR(64) | NOT NULL | SHA-256 hash with salt |
| role | ENUM | NOT NULL | MAYOR, POLICE, RESTAURANT, CITIZEN |
| is_active | BOOLEAN | DEFAULT TRUE | Account status |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation time |

**Initial Data:**
- mayor / WorldwidePersonality1 / MAYOR
- police / WorldwidePersonality1 / POLICE
- restaurant / WorldwidePersonality1 / RESTAURANT
- citizen / WorldwidePersonality1 / CITIZEN

### 2. city_submissions
Citizen submissions/complaints with multiple types.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| user_id | INT | FK → users(id), NOT NULL | Submitter |
| source | ENUM | NOT NULL | FIR Report, Anti-Bribery Report, Food Complaint, Security, Health, Education, Other |
| type | VARCHAR(100) | | Specific type within source |
| text | TEXT | NOT NULL | Description |
| status | ENUM | DEFAULT 'PENDING' | PENDING, IN_PROGRESS, RESOLVED, REJECTED |
| submitted_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Submission time |

### 3. restaurant_feedback
Restaurant reviews and complaints.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| user_id | INT | FK → users(id), NOT NULL | Reviewer |
| restaurant_name | VARCHAR(100) | NOT NULL | Restaurant name |
| rating | INT | CHECK 1-5 | Star rating |
| review_text | TEXT | | Optional review |
| is_complaint | BOOLEAN | DEFAULT FALSE | Complaint flag |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation time |

### 4. health_appointments
Health service appointments.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| user_id | INT | FK → users(id), NOT NULL | Patient |
| appointment_type | VARCHAR(50) | NOT NULL | Checkup, Vaccination, Consultation, Emergency |
| appointment_date | DATE | NOT NULL | Scheduled date |
| status | ENUM | DEFAULT 'BOOKED' | BOOKED, CONFIRMED, COMPLETED, CANCELLED |
| notes | TEXT | | Additional notes |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation time |

### 5. activity_log
Audit trail for all user actions.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| user_id | INT | FK → users(id), NOT NULL | Actor |
| action | VARCHAR(50) | NOT NULL | Action type (LOGIN, CREATE_SUBMISSION, etc.) |
| details | TEXT | | Action details |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Timestamp |

### 6. city_state
Singleton table for city-wide state (panic mode).

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PK | Always 1 |
| panic_active | BOOLEAN | DEFAULT FALSE | Panic mode status |
| updated_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last change |
| updated_by | INT | FK → users(id) | User who toggled |

## Stored Procedures

### 1. sp_login_user
```sql
sp_login_user(IN p_username VARCHAR(50), IN p_password VARCHAR(100), 
              OUT p_user_id INT, OUT p_role VARCHAR(20), OUT p_success BOOLEAN)
```
Authenticates user, returns user_id, role, and success flag.

### 2. sp_create_submission
```sql
sp_create_submission(IN p_user_id INT, IN p_source VARCHAR(50), 
                     IN p_type VARCHAR(100), IN p_text TEXT, OUT p_submission_id BIGINT)
```
Creates submission, logs activity.

### 3. sp_get_submissions_by_role
```sql
sp_get_submissions_by_role(IN p_role VARCHAR(20), IN p_user_id INT)
```
Returns submissions filtered by role (MAYOR=all, POLICE=security, RESTAURANT=food, CITIZEN=own).

### 4. sp_create_feedback
```sql
sp_create_feedback(IN p_user_id INT, IN p_restaurant_name VARCHAR(100), 
                   IN p_rating INT, IN p_review_text TEXT, IN p_is_complaint BOOLEAN, 
                   OUT p_feedback_id BIGINT)
```
Creates feedback, logs activity.

### 5. sp_create_appointment
```sql
sp_create_appointment(IN p_user_id INT, IN p_appointment_type VARCHAR(50), 
                      IN p_appointment_date DATE, IN p_notes TEXT, 
                      OUT p_appointment_id BIGINT)
```
Creates appointment, logs activity.

### 6. sp_toggle_panic
```sql
sp_toggle_panic(IN p_user_id INT, IN p_role VARCHAR(20), IN p_activate BOOLEAN, 
                OUT p_success BOOLEAN, OUT p_message VARCHAR(255))
```
Toggles panic mode (MAYOR/POLICE only), logs activity.

### 7. sp_get_dashboard_stats
```sql
sp_get_dashboard_stats()
```
Returns aggregated statistics from views.

## Triggers

### 1. trg_log_user_login
**AFTER INSERT on users** - Logs user creation (not used for login)

### 2. trg_log_submission_create
**AFTER INSERT on city_submissions** - Inserts into activity_log

### 3. trg_log_feedback_create
**AFTER INSERT on restaurant_feedback** - Inserts into activity_log

### 4. trg_log_appointment_create
**AFTER INSERT on health_appointments** - Inserts into activity_log

### 5. trg_log_panic_toggle
**AFTER UPDATE on city_state** - Logs panic mode changes

## Views

### 1. v_dashboard_stats
Aggregated statistics for mayor dashboard:
```sql
SELECT 
    (SELECT COUNT(*) FROM users WHERE is_active = TRUE) AS total_users,
    (SELECT COUNT(*) FROM city_submissions WHERE status = 'PENDING') AS pending_complaints,
    (SELECT COUNT(*) FROM city_submissions WHERE source = 'FIR Report') AS fir_count,
    (SELECT COUNT(*) FROM city_submissions WHERE source = 'Anti-Bribery Report') AS bribery_count,
    (SELECT COUNT(*) FROM city_submissions WHERE source = 'Food Complaint') AS food_complaints,
    (SELECT panic_active FROM city_state WHERE id = 1) AS panic_active,
    (SELECT COUNT(*) FROM restaurant_feedback) AS total_reviews,
    (SELECT COUNT(*) FROM health_appointments WHERE status = 'BOOKED' AND appointment_date >= CURDATE()) AS upcoming_appointments
```

### 2. v_safety_index
Calculated safety score:
```sql
SELECT 
    100 AS base_score,
    CASE WHEN panic_active THEN -20 ELSE 0 END AS panic_penalty,
    (SELECT COUNT(*) FROM city_submissions 
     WHERE source IN ('FIR Report', 'Anti-Bribery Report', 'Security') 
     AND submitted_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)) AS recent_incidents,
    (100 + CASE WHEN panic_active THEN -20 ELSE 0 END - 
     (SELECT COUNT(*) FROM city_submissions 
      WHERE source IN ('FIR Report', 'Anti-Bribery Report', 'Security') 
      AND submitted_at >= DATE_SUB(NOW(), INTERVAL 30 DAY))) AS safety_score
FROM city_state WHERE id = 1
```

### 3. v_user_submissions
User's own submissions with username:
```sql
SELECT cs.*, u.username 
FROM city_submissions cs 
JOIN users u ON cs.user_id = u.id
```

### 4. v_restaurant_ratings
Average rating per restaurant:
```sql
SELECT restaurant_name, AVG(rating) AS avg_rating, COUNT(*) AS review_count
FROM restaurant_feedback
GROUP BY restaurant_name
```

## Indexes

```sql
-- Users
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);

-- Submissions
CREATE INDEX idx_submissions_user_id ON city_submissions(user_id);
CREATE INDEX idx_submissions_source ON city_submissions(source);
CREATE INDEX idx_submissions_status ON city_submissions(status);
CREATE INDEX idx_submissions_submitted_at ON city_submissions(submitted_at);

-- Feedback
CREATE INDEX idx_feedback_user_id ON restaurant_feedback(user_id);
CREATE INDEX idx_feedback_restaurant ON restaurant_feedback(restaurant_name);

-- Appointments
CREATE INDEX idx_appointments_user_id ON health_appointments(user_id);
CREATE INDEX idx_appointments_date ON health_appointments(appointment_date);
CREATE INDEX idx_appointments_status ON health_appointments(status);

-- Activity Log
CREATE INDEX idx_activity_user_id ON activity_log(user_id);
CREATE INDEX idx_activity_created_at ON activity_log(created_at);
```

## Password Hashing

Schema uses: `SHA2(CONCAT(password, 'salt'), 256)`

Java backend matches with: `MessageDigest.getInstance("SHA-256").digest((password + "salt").getBytes())`

## Connection Details

- **Host**: localhost
- **Port**: 3306
- **Database**: oakridge_city
- **User**: oakridge_user
- **Password**: secure_password
- **Driver**: org.mariadb.jdbc.Driver
- **JAR**: mariadb-java-client-3.4.2.jar

## Sample Queries

### Get all submissions for MAYOR
```sql
SELECT cs.*, u.username FROM city_submissions cs 
JOIN users u ON cs.user_id = u.id ORDER BY cs.submitted_at DESC;
```

### Get security-related submissions for POLICE
```sql
SELECT cs.*, u.username FROM city_submissions cs 
JOIN users u ON cs.user_id = u.id 
WHERE cs.source IN ('FIR Report','Anti-Bribery Report','Security') 
ORDER BY cs.submitted_at DESC;
```

### Get food complaints for RESTAURANT
```sql
SELECT cs.*, u.username FROM city_submissions cs 
JOIN users u ON cs.user_id = u.id 
WHERE cs.source = 'Food Complaint' 
ORDER BY cs.submitted_at DESC;
```

### Get citizen's own submissions
```sql
SELECT cs.*, u.username FROM city_submissions cs 
JOIN users u ON cs.user_id = u.id 
WHERE cs.user_id = ? ORDER BY cs.submitted_at DESC;
```