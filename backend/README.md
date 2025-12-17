# Interview Scheduling System - Backend

A production-ready automatic interview scheduling system built with Spring Boot 3.x, MySQL, and Clean Architecture principles.

## Table of Contents
- [Architecture Overview](#architecture-overview)
- [Features](#features)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Concurrency Handling](#concurrency-handling)
- [Getting Started](#getting-started)
- [Trade-off Discussions](#trade-off-discussions)

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        Presentation Layer                        │
│                    (REST Controllers, DTOs)                      │
├─────────────────────────────────────────────────────────────────┤
│                        Application Layer                         │
│              (Services, Use Cases, Request/Response)             │
├─────────────────────────────────────────────────────────────────┤
│                          Domain Layer                            │
│           (Entities, Repository Interfaces, Exceptions)          │
├─────────────────────────────────────────────────────────────────┤
│                       Infrastructure Layer                       │
│          (JPA Repositories, Entity Mappers, Config)              │
└─────────────────────────────────────────────────────────────────┘
```

### Clean Architecture Principles Applied

1. **Dependency Rule**: Dependencies point inward. Domain layer has no external dependencies.
2. **Entity Independence**: Domain entities are POJO classes with business logic.
3. **Repository Abstraction**: Domain defines interfaces, infrastructure implements them.
4. **DTO Separation**: Clear separation between domain entities and API data transfer objects.

## Features

- **Interviewer Management**: CRUD operations with weekly interview limits
- **Weekly Availability**: Define recurring availability patterns per day of week
- **Automatic Slot Generation**: Generate slots for next 2 weeks based on availability
- **Concurrency-Safe Booking**: Both pessimistic and optimistic locking strategies
- **Single-Booking Constraint**: Candidates can book exactly one slot
- **Cursor-Based Pagination**: Efficient pagination for large datasets
- **Comprehensive Error Handling**: Typed exceptions with proper HTTP status codes
- **Audit Trail**: Booking history tracking via database triggers

## API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Swagger UI
After starting the server, visit: `http://localhost:8080/swagger-ui.html`

### Endpoints Overview

#### Interviewers
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/interviewers` | Create new interviewer |
| GET | `/interviewers` | List all interviewers |
| GET | `/interviewers/{id}` | Get interviewer by ID |
| PATCH | `/interviewers/{id}/max-interviews` | Update weekly limit |
| POST | `/interviewers/{id}/activate` | Activate interviewer |
| POST | `/interviewers/{id}/deactivate` | Deactivate interviewer |
| DELETE | `/interviewers/{id}` | Delete interviewer |

#### Candidates
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/candidates` | Create new candidate |
| GET | `/candidates` | List all candidates |
| GET | `/candidates/{id}` | Get candidate by ID |
| GET | `/candidates/email/{email}` | Get candidate by email |
| DELETE | `/candidates/{id}` | Delete candidate |

#### Availability
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/availability/interviewers/{id}` | Set availability for day |
| GET | `/availability/interviewers/{id}` | Get interviewer availability |
| DELETE | `/availability/{id}` | Delete availability |
| POST | `/availability/interviewers/{id}/generate-slots` | Generate slots for interviewer |
| POST | `/availability/generate-all-slots` | Generate slots for all interviewers |

#### Interview Slots
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/slots/available` | Get available slots (paginated) |
| GET | `/slots/{id}` | Get slot by ID |
| GET | `/slots/interviewer/{id}` | Get slots by interviewer |
| GET | `/slots/candidate/{id}` | Get slots by candidate |
| POST | `/slots/{id}/book` | Book slot (pessimistic lock) |
| POST | `/slots/{id}/book-optimistic` | Book slot (optimistic lock) |
| POST | `/slots/{id}/confirm` | Confirm booking |
| POST | `/slots/{id}/cancel` | Cancel slot |
| POST | `/slots/{id}/complete` | Mark as completed |
| PATCH | `/slots/{id}` | Update slot details |

### Request/Response Examples

#### Book a Slot
```http
POST /api/v1/slots/1/book
Content-Type: application/json

{
  "candidateId": 5,
  "expectedVersion": 0
}
```

**Success Response (200):**
```json
{
  "id": 1,
  "interviewerId": 2,
  "interviewerName": "Alice Johnson",
  "candidateId": 5,
  "candidateName": "John Doe",
  "startTime": "2024-12-20T10:00:00",
  "endTime": "2024-12-20T11:00:00",
  "status": "BOOKED",
  "version": 1
}
```

**Concurrent Modification Error (409):**
```json
{
  "errorCode": "CONCURRENT_MODIFICATION",
  "message": "Slot with ID 1 was modified by another request",
  "timestamp": "2024-12-17T15:30:00"
}
```

#### Cursor-Based Pagination
```http
GET /api/v1/slots/available?cursor=50&pageSize=20&from=2024-12-17T00:00:00
```

**Response:**
```json
{
  "items": [...],
  "nextCursor": 70,
  "hasMore": true,
  "pageSize": 20
}
```

## Database Schema

### Entity Relationship Diagram

```
┌─────────────────┐     ┌──────────────────────┐     ┌─────────────────┐
│   interviewers  │     │  weekly_availability │     │   candidates    │
├─────────────────┤     ├──────────────────────┤     ├─────────────────┤
│ PK id           │────<│ FK interviewer_id    │     │ PK id           │
│    name         │     │ PK id                │     │    name         │
│    email (UK)   │     │    day_of_week       │     │    email (UK)   │
│    department   │     │    start_time        │     │    phone        │
│    max_per_week │     │    end_time          │     │    position     │
│    active       │     │    slot_duration     │     │    has_booked   │
│    created_at   │     │    active            │     │    created_at   │
│    updated_at   │     │    created_at        │     │    updated_at   │
└─────────────────┘     │    updated_at        │     └─────────────────┘
         │              └──────────────────────┘              │
         │                                                    │
         │              ┌──────────────────────┐              │
         │              │   interview_slots    │              │
         │              ├──────────────────────┤              │
         └─────────────>│ FK interviewer_id    │<─────────────┘
                        │ FK candidate_id      │
                        │ PK id                │
                        │    start_time        │
                        │    end_time          │
                        │    status            │
                        │    meeting_link      │
                        │    notes             │
                        │    version (OL)      │
                        │    created_at        │
                        │    updated_at        │
                        └──────────────────────┘
                                   │
                                   │
                        ┌──────────────────────┐
                        │   booking_history    │
                        ├──────────────────────┤
                        │ FK slot_id           │
                        │ FK candidate_id      │
                        │ PK id                │
                        │    action            │
                        │    performed_at      │
                        │    performed_by      │
                        │    notes             │
                        └──────────────────────┘
```

### Key Constraints

1. **Unique Constraints:**
   - `interviewers.email` - One account per email
   - `candidates.email` - One account per email
   - `(interviewer_id, day_of_week)` - One availability per day per interviewer
   - `(interviewer_id, start_time)` - Prevents overlapping slots

2. **Check Constraints:**
   - `max_interviews_per_week BETWEEN 1 AND 50`
   - `start_time < end_time` for all time ranges
   - `slot_duration_minutes BETWEEN 15 AND 240`

3. **Foreign Keys:**
   - Cascade delete on availability when interviewer deleted
   - SET NULL on slots when candidate deleted

## Concurrency Handling

### Strategy 1: Pessimistic Locking (Default)

Used in `/slots/{id}/book` endpoint:

```java
@Transactional(isolation = Isolation.SERIALIZABLE)
public InterviewSlotDTO bookSlot(Long slotId, BookSlotRequest request) {
    // 1. Lock the slot row using SELECT ... FOR UPDATE
    InterviewSlot slot = slotRepository.findByIdWithLock(slotId);
    
    // 2. Validate business rules
    // 3. Perform booking atomically
    // 4. Transaction commits or rolls back entirely
}
```

**Trade-offs:**
- ✅ Guarantees no race conditions
- ✅ Simple to reason about
- ❌ Lower throughput under high concurrency
- ❌ Potential for deadlocks (mitigated with lock ordering)

### Strategy 2: Optimistic Locking

Used in `/slots/{id}/book-optimistic` endpoint:

```java
@Modifying
@Query("""
    UPDATE InterviewSlotJpaEntity s
    SET s.candidateId = :candidateId,
        s.status = 'BOOKED',
        s.version = s.version + 1
    WHERE s.id = :slotId
    AND s.status = 'AVAILABLE'
    AND s.version = :expectedVersion
    """)
int bookSlotAtomically(Long slotId, Long candidateId, int expectedVersion);
```

**Trade-offs:**
- ✅ Better throughput, no blocking
- ✅ Scales well under read-heavy workloads
- ❌ Requires retry logic on conflict
- ❌ Client must track version numbers

### Recommendation

- **Low-medium traffic**: Use pessimistic locking (simpler, safer)
- **High traffic**: Use optimistic locking with client-side retry
- **Critical bookings**: Consider a distributed lock (Redis) for multi-instance deployments

## Getting Started

### Prerequisites
- Java 21+
- MySQL 8.0+
- Maven 3.8+

### Setup

1. **Create Database:**
```sql
CREATE DATABASE interview_scheduler;
```

2. **Configure Connection:**
Edit `application.properties` or set environment variables:
```properties
DB_USERNAME=your_username
DB_PASSWORD=your_password
