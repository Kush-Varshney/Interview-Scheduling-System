-- Interview Scheduling System Database Schema
-- Version 1.0.0
-- MySQL 8.0+

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS interview_scheduler
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE interview_scheduler;

-- ============================================
-- INTERVIEWERS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS interviewers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    max_interviews_per_week INT NOT NULL DEFAULT 10,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_interviewer_email UNIQUE (email),
    CONSTRAINT chk_max_interviews CHECK (max_interviews_per_week >= 1 AND max_interviews_per_week <= 50),
    
    -- Indexes
    INDEX idx_interviewer_department (department),
    INDEX idx_interviewer_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- CANDIDATES TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS candidates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    resume_url VARCHAR(500),
    position VARCHAR(100),
    has_booked_slot BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_candidate_email UNIQUE (email),
    
    -- Indexes
    INDEX idx_candidate_position (position),
    INDEX idx_candidate_has_booked (has_booked_slot)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- WEEKLY AVAILABILITY TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS weekly_availability (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    interviewer_id BIGINT NOT NULL,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    slot_duration_minutes INT NOT NULL DEFAULT 60,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_availability_interviewer_day UNIQUE (interviewer_id, day_of_week),
    CONSTRAINT fk_availability_interviewer FOREIGN KEY (interviewer_id) 
        REFERENCES interviewers(id) ON DELETE CASCADE,
    CONSTRAINT chk_time_range CHECK (start_time < end_time),
    CONSTRAINT chk_slot_duration CHECK (slot_duration_minutes >= 15 AND slot_duration_minutes <= 240),
    
    -- Indexes
    INDEX idx_availability_interviewer (interviewer_id),
    INDEX idx_availability_day (day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INTERVIEW SLOTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS interview_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    interviewer_id BIGINT NOT NULL,
    candidate_id BIGINT,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status ENUM('AVAILABLE', 'BOOKED', 'CONFIRMED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'AVAILABLE',
    meeting_link VARCHAR(500),
    notes TEXT,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_slot_interviewer_time UNIQUE (interviewer_id, start_time),
    CONSTRAINT fk_slot_interviewer FOREIGN KEY (interviewer_id) 
        REFERENCES interviewers(id) ON DELETE CASCADE,
    CONSTRAINT fk_slot_candidate FOREIGN KEY (candidate_id) 
        REFERENCES candidates(id) ON DELETE SET NULL,
    CONSTRAINT chk_slot_time_range CHECK (start_time < end_time),
    
    -- Indexes for efficient querying
    INDEX idx_slot_interviewer (interviewer_id),
    INDEX idx_slot_candidate (candidate_id),
    INDEX idx_slot_status (status),
    INDEX idx_slot_start_time (start_time),
    INDEX idx_slot_available (status, start_time),
    INDEX idx_slot_booking_query (status, start_time, interviewer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- BOOKING HISTORY TABLE (Audit Trail)
-- ============================================
CREATE TABLE IF NOT EXISTS booking_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_id BIGINT NOT NULL,
    candidate_id BIGINT,
    action ENUM('BOOKED', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'RELEASED') NOT NULL,
    performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    performed_by VARCHAR(255),
    notes TEXT,
    
    -- Foreign keys
    CONSTRAINT fk_history_slot FOREIGN KEY (slot_id) 
        REFERENCES interview_slots(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_candidate FOREIGN KEY (candidate_id) 
        REFERENCES candidates(id) ON DELETE SET NULL,
    
    -- Indexes
    INDEX idx_history_slot (slot_id),
    INDEX idx_history_candidate (candidate_id),
    INDEX idx_history_action (action),
    INDEX idx_history_performed_at (performed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
