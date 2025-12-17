# Interview Scheduling System - Flow Diagrams

## 1. Slot Booking Flow (Pessimistic Locking)

```
┌──────────┐     ┌──────────────┐     ┌─────────────┐     ┌──────────┐
│  Client  │     │  Controller  │     │   Service   │     │ Database │
└────┬─────┘     └──────┬───────┘     └──────┬──────┘     └────┬─────┘
     │                  │                    │                  │
     │ POST /slots/1/book                    │                  │
     │ {candidateId: 5} │                    │                  │
     ├─────────────────>│                    │                  │
     │                  │                    │                  │
     │                  │ bookSlot(1, req)   │                  │
     │                  ├───────────────────>│                  │
     │                  │                    │                  │
     │                  │                    │ BEGIN TRANSACTION│
     │                  │                    │ (SERIALIZABLE)   │
     │                  │                    ├─────────────────>│
     │                  │                    │                  │
     │                  │                    │ SELECT candidate │
     │                  │                    │ WHERE id = 5     │
     │                  │                    ├─────────────────>│
     │                  │                    │<─────────────────┤
     │                  │                    │                  │
     │                  │                    │ Validate: not    │
     │                  │                    │ already booked   │
     │                  │                    │                  │
     │                  │                    │ SELECT slot      │
     │                  │                    │ WHERE id = 1     │
     │                  │                    │ FOR UPDATE       │
     │                  │                    ├─────────────────>│
     │                  │                    │<─────────────────┤
     │                  │                    │                  │
     │                  │                    │ Validate: status │
     │                  │                    │ = AVAILABLE      │
     │                  │                    │                  │
     │                  │                    │ UPDATE slot SET  │
     │                  │                    │ candidate_id = 5,│
     │                  │                    │ status = BOOKED  │
     │                  │                    ├─────────────────>│
     │                  │                    │<─────────────────┤
     │                  │                    │                  │
     │                  │                    │ UPDATE candidate │
     │                  │                    │ has_booked = true│
     │                  │                    ├─────────────────>│
     │                  │                    │<─────────────────┤
     │                  │                    │                  │
     │                  │                    │ COMMIT           │
     │                  │                    ├─────────────────>│
     │                  │                    │<─────────────────┤
     │                  │                    │                  │
     │                  │<───────────────────┤                  │
     │                  │ InterviewSlotDTO   │                  │
     │<─────────────────┤                    │                  │
     │ 200 OK           │                    │                  │
```

## 2. Concurrent Booking Scenario (Race Condition Prevented)

```
┌───────────┐  ┌───────────┐  ┌─────────────┐  ┌──────────┐
│ Client A  │  │ Client B  │  │   Service   │  │ Database │
└─────┬─────┘  └─────┬─────┘  └──────┬──────┘  └────┬─────┘
      │              │               │              │
      │ Book slot 1  │               │              │
      ├──────────────┼──────────────>│              │
      │              │               │              │
      │              │ Book slot 1   │              │
      │              ├──────────────>│              │
      │              │               │              │
      │              │               │ SELECT ... FOR UPDATE (A)
      │              │               ├─────────────>│
      │              │               │<─────────────┤ [LOCKED]
      │              │               │              │
      │              │               │ SELECT ... FOR UPDATE (B)
      │              │               ├─────────────>│
      │              │               │              │ [WAIT - lock held]
      │              │               │              │
      │              │               │ UPDATE slot (A)
      │              │               ├─────────────>│
      │              │               │<─────────────┤
      │              │               │              │
      │              │               │ COMMIT (A)   │
      │              │               ├─────────────>│
      │<─────────────┼───────────────┤<─────────────┤
      │ 200 OK       │               │              │
      │              │               │              │ [B gets lock]
      │              │               │<─────────────┤
      │              │               │              │
      │              │               │ Check: BOOKED│
      │              │               │              │
      │              │               │ ROLLBACK (B) │
      │              │<──────────────┤              │
      │              │ 409 CONFLICT  │              │
```

## 3. Slot Generation Flow

```
┌──────────────┐     ┌────────────────────┐     ┌──────────────────┐
│   Trigger    │     │ SlotGenerationSvc  │     │    Database      │
└──────┬───────┘     └─────────┬──────────┘     └────────┬─────────┘
       │                       │                         │
       │ generateSlots(1)      │                         │
       ├──────────────────────>│                         │
       │                       │                         │
       │                       │ Get interviewer         │
       │                       ├────────────────────────>│
       │                       │<────────────────────────┤
       │                       │                         │
       │                       │ Get availability rules  │
       │                       ├────────────────────────>│
       │                       │<────────────────────────┤
       │                       │                         │
       │                       │ Get existing slots      │
       │                       ├────────────────────────>│
       │                       │<────────────────────────┤
       │                       │                         │
       │                       │ Generate new slots      │
       │                       │ (skip duplicates)       │
       │                       │                         │
       │                       │ Batch INSERT            │
       │                       ├────────────────────────>│
       │                       │<────────────────────────┤
       │                       │                         │
       │<──────────────────────┤ Return count            │
```

## 4. Availability Configuration Flow

```
┌──────────────┐     ┌────────────────────┐     ┌──────────────────┐
│ Interviewer  │     │  AvailabilitySvc   │     │    Database      │
└──────┬───────┘     └─────────┬──────────┘     └────────┬─────────┘
       │                       │                         │
       │ Set Mon 9AM-5PM       │                         │
       ├──────────────────────>│                         │
       │                       │                         │
       │                       │ Validate time range     │
       │                       │ (start < end)           │
       │                       │                         │
       │                       │ Check existing rule     │
       │                       ├────────────────────────>│
       │                       │<────────────────────────┤
       │                       │                         │
       │                       │ If exists: UPDATE       │
       │                       │ Else: INSERT            │
       │                       ├────────────────────────>│
       │                       │<────────────────────────┤
       │                       │                         │
       │<──────────────────────┤ Success                 │
```

## 5. Clean Architecture Layer Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                            │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐     │
│  │ SlotController  │  │InterviewerCtrl  │  │ CandidateCtrl   │     │
│  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘     │
│           │                    │                    │               │
│           │    DTOs & Request/Response Objects      │               │
└───────────┼────────────────────┼────────────────────┼───────────────┘
            │                    │                    │
            ▼                    ▼                    ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        APPLICATION LAYER                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐     │
│  │ BookingService  │  │ SlotGenService  │  │ AvailabilitySvc │     │
│  └────────┬────────┘  └────────┬────────┘  └────────┬────────┘     │
│           │                    │                    │               │
│           │    Use Cases & Business Logic           │               │
└───────────┼────────────────────┼────────────────────┼───────────────┘
            │                    │                    │
            ▼                    ▼                    ▼
┌─────────────────────────────────────────────────────────────────────┐
│                          DOMAIN LAYER                                │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐     │
│  │ InterviewSlot   │  │   Interviewer   │  │   Candidate     │     │
│  │  (Entity)       │  │    (Entity)     │  │    (Entity)     │     │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘     │
│                                                                      │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │              Repository Interfaces (Ports)                   │   │
│  │  InterviewSlotRepository | InterviewerRepository | ...       │   │
│  └─────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
            │                    │                    │
            ▼                    ▼                    ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      INFRASTRUCTURE LAYER                            │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │              JPA Repository Implementations                  │   │
│  │  InterviewSlotRepoImpl | InterviewerRepoImpl | ...           │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                      │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐     │
│  │  JPA Entities   │  │    Mappers      │  │  Config/Utils   │     │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘     │
│                                                                      │
│                           MySQL Database                             │
└─────────────────────────────────────────────────────────────────────┘
```

## 6. Optimistic Locking Flow

```
Client                    Service                   Database
   │                         │                         │
   │ Book slot (version=1)   │                         │
   ├────────────────────────>│                         │
   │                         │                         │
   │                         │ SELECT slot             │
   │                         │ WHERE id=1              │
   │                         ├────────────────────────>│
   │                         │<────────────────────────┤
   │                         │ (version=1)             │
   │                         │                         │
   │                         │ UPDATE slot             │
   │                         │ SET status='BOOKED',    │
   │                         │     version=version+1   │
   │                         │ WHERE id=1              │
   │                         │   AND version=1         │
   │                         ├────────────────────────>│
   │                         │<────────────────────────┤
   │                         │ rows_affected=1         │
   │                         │                         │
   │<────────────────────────┤ Success                 │
   │                         │                         │
   │                         │ If rows_affected=0:     │
   │                         │ Throw OptimisticLock    │
   │                         │ Exception → 409         │
```

## 7. Database Entity Relationship

```
┌────────────────────┐       ┌────────────────────┐
│    interviewers    │       │    candidates      │
├────────────────────┤       ├────────────────────┤
│ id (PK)            │       │ id (PK)            │
│ name               │       │ name               │
│ email (UNIQUE)     │       │ email (UNIQUE)     │
│ max_interviews_/wk │       │ has_booked_slot    │
│ created_at         │       │ created_at         │
│ updated_at         │       │ updated_at         │
└─────────┬──────────┘       └──────────┬─────────┘
          │                             │
          │ 1:N                         │ 1:1
          ▼                             │
┌────────────────────┐                  │
│weekly_availability │                  │
├────────────────────┤                  │
│ id (PK)            │                  │
│ interviewer_id(FK) │                  │
│ day_of_week        │                  │
│ start_time         │                  │
│ end_time           │                  │
│ is_active          │                  │
│ UNIQUE(int_id,day) │                  │
└─────────┬──────────┘                  │
          │                             │
          │ generates                   │
          ▼                             │
┌────────────────────┐                  │
│  interview_slots   │<─────────────────┘
├────────────────────┤
│ id (PK)            │
│ interviewer_id(FK) │
│ candidate_id (FK)  │ ─── nullable until booked
│ slot_date          │
│ start_time         │
│ end_time           │
│ status             │ ─── AVAILABLE/BOOKED/CONFIRMED/CANCELLED
│ version            │ ─── for optimistic locking
│ created_at         │
│ updated_at         │
│ UNIQUE(int_id,     │
│   date,start_time) │
└────────────────────┘
          │
          │ triggers audit
          ▼
┌────────────────────┐
│   audit_logs       │
├────────────────────┤
│ id (PK)            │
│ table_name         │
│ record_id          │
│ action             │
│ old_values (JSON)  │
│ new_values (JSON)  │
│ created_at         │
└────────────────────┘
