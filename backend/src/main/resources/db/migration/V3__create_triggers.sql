-- Triggers for Interview Scheduling System
-- Automatic booking history tracking

USE interview_scheduler;

-- Drop existing triggers if they exist
DROP TRIGGER IF EXISTS trg_slot_booking_history;
DROP TRIGGER IF EXISTS trg_slot_status_change;

-- ============================================
-- TRIGGER: Track booking history on INSERT
-- ============================================
DELIMITER //

CREATE TRIGGER trg_slot_booking_history
AFTER UPDATE ON interview_slots
FOR EACH ROW
BEGIN
    -- Only log when status changes
    IF OLD.status != NEW.status THEN
        INSERT INTO booking_history (slot_id, candidate_id, action, performed_by, notes)
        VALUES (
            NEW.id,
            NEW.candidate_id,
            NEW.status,
            'SYSTEM',
            CONCAT('Status changed from ', OLD.status, ' to ', NEW.status)
        );
    END IF;
    
    -- Log when candidate is assigned
    IF OLD.candidate_id IS NULL AND NEW.candidate_id IS NOT NULL THEN
        INSERT INTO booking_history (slot_id, candidate_id, action, performed_by, notes)
        VALUES (
            NEW.id,
            NEW.candidate_id,
            'BOOKED',
            'SYSTEM',
            CONCAT('Slot booked by candidate ID: ', NEW.candidate_id)
        );
    END IF;
    
    -- Log when candidate is removed (released)
    IF OLD.candidate_id IS NOT NULL AND NEW.candidate_id IS NULL THEN
        INSERT INTO booking_history (slot_id, candidate_id, action, performed_by, notes)
        VALUES (
            NEW.id,
            OLD.candidate_id,
            'RELEASED',
            'SYSTEM',
            CONCAT('Slot released by candidate ID: ', OLD.candidate_id)
        );
    END IF;
END//

DELIMITER ;

-- ============================================
-- STORED PROCEDURE: Get available slots count by interviewer
-- ============================================
DELIMITER //

CREATE PROCEDURE IF NOT EXISTS sp_get_interviewer_slot_stats(
    IN p_interviewer_id BIGINT,
    IN p_start_date DATE,
    IN p_end_date DATE
)
BEGIN
    SELECT 
        i.id AS interviewer_id,
        i.name AS interviewer_name,
        COUNT(CASE WHEN s.status = 'AVAILABLE' THEN 1 END) AS available_slots,
        COUNT(CASE WHEN s.status = 'BOOKED' THEN 1 END) AS booked_slots,
        COUNT(CASE WHEN s.status = 'CONFIRMED' THEN 1 END) AS confirmed_slots,
        COUNT(CASE WHEN s.status = 'COMPLETED' THEN 1 END) AS completed_slots,
        COUNT(CASE WHEN s.status = 'CANCELLED' THEN 1 END) AS cancelled_slots,
        COUNT(*) AS total_slots
    FROM interviewers i
    LEFT JOIN interview_slots s ON i.id = s.interviewer_id
        AND DATE(s.start_time) BETWEEN p_start_date AND p_end_date
    WHERE (p_interviewer_id IS NULL OR i.id = p_interviewer_id)
    GROUP BY i.id, i.name
    ORDER BY i.name;
END//

DELIMITER ;

-- ============================================
-- STORED PROCEDURE: Atomic slot booking with locking
-- ============================================
DELIMITER //

CREATE PROCEDURE IF NOT EXISTS sp_book_slot(
    IN p_slot_id BIGINT,
    IN p_candidate_id BIGINT,
    IN p_expected_version INT,
    OUT p_success BOOLEAN,
    OUT p_message VARCHAR(255)
)
BEGIN
    DECLARE v_current_status VARCHAR(20);
    DECLARE v_current_version INT;
    DECLARE v_current_candidate BIGINT;
    DECLARE v_candidate_has_booked BOOLEAN;
    
    -- Start transaction
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_success = FALSE;
        SET p_message = 'Database error occurred';
    END;
    
    START TRANSACTION;
    
    -- Lock the slot row
    SELECT status, version, candidate_id 
    INTO v_current_status, v_current_version, v_current_candidate
    FROM interview_slots 
    WHERE id = p_slot_id 
    FOR UPDATE;
    
    -- Check if slot exists
    IF v_current_status IS NULL THEN
        SET p_success = FALSE;
        SET p_message = 'Slot not found';
        ROLLBACK;
    -- Check version for optimistic locking
    ELSEIF v_current_version != p_expected_version THEN
        SET p_success = FALSE;
        SET p_message = 'Slot was modified by another user';
        ROLLBACK;
    -- Check if slot is available
    ELSEIF v_current_status != 'AVAILABLE' THEN
        SET p_success = FALSE;
        SET p_message = 'Slot is not available';
        ROLLBACK;
    -- Check if already has a candidate
    ELSEIF v_current_candidate IS NOT NULL THEN
        SET p_success = FALSE;
        SET p_message = 'Slot already has a candidate';
        ROLLBACK;
    ELSE
        -- Check if candidate already has a booking
        SELECT has_booked_slot INTO v_candidate_has_booked
        FROM candidates WHERE id = p_candidate_id FOR UPDATE;
        
        IF v_candidate_has_booked THEN
            SET p_success = FALSE;
            SET p_message = 'Candidate already has a booked slot';
            ROLLBACK;
        ELSE
            -- Perform the booking
            UPDATE interview_slots 
            SET candidate_id = p_candidate_id,
                status = 'BOOKED',
                version = version + 1,
                updated_at = NOW()
            WHERE id = p_slot_id;
            
            UPDATE candidates 
            SET has_booked_slot = TRUE,
                updated_at = NOW()
            WHERE id = p_candidate_id;
            
            COMMIT;
            SET p_success = TRUE;
            SET p_message = 'Slot booked successfully';
        END IF;
    END IF;
END//

DELIMITER ;
