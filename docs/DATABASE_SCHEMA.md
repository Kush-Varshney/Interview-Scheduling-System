# Database Schema Documentation

## Overview

The Interview Scheduling System uses MySQL 8.0+ with the following key tables:
- `interviewers` - Stores interviewer information
- `candidates` - Stores candidate information
- `weekly_availability` - Defines interviewer availability rules
- `interview_slots` - Individual bookable time slots
- `audit_logs` - Tracks all changes for compliance

## Entity Relationship Diagram

```
┌─────────────────────┐
│    interviewers     │
├─────────────────────┤
│ PK id               │
│    name             │
│ UK email            │
│    max_interviews   │
│    created_at       │
│    updated_at       │
└─────────┬───────────┘
          │
          │ 1:N
          ▼
┌─────────────────────┐      ┌─────────────────────┐
│ weekly_availability │      │     candidates      │
├─────────────────────┤      ├─────────────────────┤
│ PK id               │      │ PK id               │
│ FK interviewer_id   │      │    name             │
│    day_of_week      │      │ UK email            │
│    start_time       │      │    has_booked_slot  │
│    end_time         │      │    created_at       │
│    is_active        │      │    updated_at       │
│ UK (int_id, day)    │      └──────────┬──────────┘
└─────────────────────┘                 │
          │                             │ 1:1 (optional)
          │ generates                   │
          ▼                             ▼
┌───────────────────────────────────────────────────┐
│                 interview_slots                    │
├───────────────────────────────────────────────────┤
│ PK id                                             │
│ FK interviewer_id                                 │
│ FK candidate_id (nullable)                        │
│    slot_date                                      │
│    start_time                                     │
│    end_time                                       │
│    status (AVAILABLE/BOOKED/CONFIRMED/CANCELLED)  │
│    version (optimistic locking)                   │
│    created_at                                     │
│    updated_at                                     │
│ UK (interviewer_id, slot_date, start_time)        │
│ IDX (status, slot_date)                           │
│ IDX (candidate_id)                                │
└───────────────────────────────────────────────────┘
          │
          │ triggers
          ▼
┌─────────────────────┐
│     audit_logs      │
├─────────────────────┤
│ PK id               │
│    table_name       │
│    record_id        │
│    action           │
│    old_values       │
│    new_values       │
│    created_at       │
│ IDX (table, record) │
└─────────────────────┘
```

## Tables

### interviewers
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| name | VARCHAR(255) | NOT NULL | Full name |
| email | VARCHAR(255) | NOT NULL, UNIQUE | Email address |
| max_interviews_per_week | INT | NOT NULL, DEFAULT 20 | Weekly interview limit |
| created_at | TIMESTAMP | NOT NULL, DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | ON UPDATE NOW() | Last update timestamp |

### candidates
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| name | VARCHAR(255) | NOT NULL | Full name |
| email | VARCHAR(255) | NOT NULL, UNIQUE | Email address |
| has_booked_slot | BOOLEAN | NOT NULL, DEFAULT FALSE | Single booking constraint |
| created_at | TIMESTAMP | NOT NULL, DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | ON UPDATE NOW() | Last update timestamp |

### weekly_availability
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| interviewer_id | BIGINT | FK, NOT NULL | Reference to interviewer |
| day_of_week | TINYINT | NOT NULL, CHECK (0-6) | 0=Sunday, 6=Saturday |
| start_time | TIME | NOT NULL | Day start time |
| end_time | TIME | NOT NULL | Day end time |
| is_active | BOOLEAN | NOT NULL, DEFAULT TRUE | Rule status |
| created_at | TIMESTAMP | NOT NULL, DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | ON UPDATE NOW() | Last update timestamp |

**Constraints:**
- UNIQUE (interviewer_id, day_of_week)
- CHECK (start_time < end_time)

### interview_slots
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| interviewer_id | BIGINT | FK, NOT NULL | Reference to interviewer |
| candidate_id | BIGINT | FK, NULL | Reference to candidate |
| slot_date | DATE | NOT NULL | Interview date |
| start_time | TIME | NOT NULL | Slot start time |
| end_time | TIME | NOT NULL | Slot end time |
| status | ENUM | NOT NULL, DEFAULT 'AVAILABLE' | Booking status |
| version | INT | NOT NULL, DEFAULT 0 | Optimistic lock version |
| created_at | TIMESTAMP | NOT NULL, DEFAULT NOW() | Creation timestamp |
| updated_at | TIMESTAMP | ON UPDATE NOW() | Last update timestamp |

**Indexes:**
- PRIMARY KEY (id)
- UNIQUE (interviewer_id, slot_date, start_time) - Prevents duplicate slots
- INDEX (status, slot_date) - Efficient available slot queries
- INDEX (candidate_id) - Efficient candidate lookup

## Concurrency Control

### Pessimistic Locking
```sql
SELECT * FROM interview_slots 
WHERE id = ? 
FOR UPDATE;
```

### Optimistic Locking
```sql
UPDATE interview_slots 
SET status = 'BOOKED', 
    candidate_id = ?, 
    version = version + 1 
WHERE id = ? 
AND version = ?;
```

### Single Booking Constraint
Application-level check combined with database flag:
```sql
-- Check before booking
SELECT has_booked_slot FROM candidates WHERE id = ?;

-- Update after booking
UPDATE candidates SET has_booked_slot = TRUE WHERE id = ?;
```

## Stored Procedures

### sp_book_slot
Atomic slot booking with all validations:
```sql
CALL sp_book_slot(slot_id, candidate_id, @result, @message);
```

## Triggers

### After Update on interview_slots
Logs all status changes for audit compliance:
```sql
INSERT INTO audit_logs (table_name, record_id, action, old_values, new_values)
VALUES ('interview_slots', OLD.id, 'UPDATE', 
        JSON_OBJECT('status', OLD.status), 
        JSON_OBJECT('status', NEW.status));
