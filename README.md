# Interview Scheduling System

A production-ready automatic interview scheduling system built with **Java Spring Boot** (backend) and **React/Next.js** (frontend), following **Clean Architecture** principles.

## Project Structure

```
├── backend/                          # Spring Boot API
│   ├── src/main/java/com/interview/scheduler/
│   │   ├── domain/                   # Core business logic
│   │   │   ├── entity/              # Domain entities
│   │   │   ├── enums/               # Domain enums
│   │   │   ├── exception/           # Domain exceptions
│   │   │   └── repository/          # Repository interfaces
│   │   ├── application/             # Use cases
│   │   │   ├── dto/                 # Data transfer objects
│   │   │   ├── request/             # Request objects
│   │   │   └── service/             # Application services
│   │   └── infrastructure/          # External concerns
│   │       ├── api/                 # REST controllers
│   │       ├── persistence/         # JPA implementations
│   │       ├── config/              # Configuration
│   │       └── scheduler/           # Scheduled jobs
│   ├── src/main/resources/
│   │   ├── db/migration/            # SQL migrations
│   │   └── application.yml          # Config
│   └── src/test/java/               # JUnit tests
│
├── frontend/                         # React/Next.js UI
│   ├── app/                         # Next.js app router
│   ├── components/                  # React components
│   ├── hooks/                       # Custom hooks (debounce)
│   └── lib/                         # Utilities & mock data
│
└── docs/                            # Documentation
    ├── API_SPECIFICATION.md         # Full API docs
    ├── DATABASE_SCHEMA.md           # ERD & constraints
    ├── FLOW_DIAGRAMS.md             # System flows
    └── REQUIREMENTS_CHECKLIST.md    # Requirements mapping
```

## Features Implemented

### Core Requirements
- **REST APIs** with proper naming (`/api/v1/slots`, `/api/v1/interviewers`)
- **MySQL Database** with proper indexes and constraints
- **Error Handling** with typed exceptions and HTTP status codes
- **Race Condition Prevention** with pessimistic and optimistic locking
- **Clean Architecture** with 4 distinct layers

### Bonus Features
- **Cursor-based Pagination** for efficient slot queries
- **Responsive UI** with React/Next.js
- **Debouncing** for form inputs
- **Trade-off Discussions** in documentation
- **JUnit Tests** with comprehensive coverage
- **Design Documentation** with flow diagrams

## Quick Start

### Backend (Spring Boot)

**Local dev (H2, seeded data, no MySQL required)**
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Production / MySQL**
```bash
cd backend
mysql -u root -p -e "CREATE DATABASE interview_scheduler;"
./mvnw spring-boot:run
```

API: `http://localhost:8080/api/v1`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend (Next.js)

The frontend runs in the preview environment. For local development:

```bash
cd frontend
npm install
npm run dev
```

UI: `http://localhost:3000`

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/slots/available` | Get available slots (cursor pagination) |
| POST | `/slots/{id}/book` | Book slot (pessimistic locking) |
| POST | `/slots/{id}/book-optimistic` | Book slot (optimistic locking) |
| POST | `/slots/{id}/confirm` | Confirm booking |
| POST | `/slots/{id}/cancel` | Cancel booking |
| POST | `/availability/interviewers/{id}` | Set weekly availability |
| POST | `/availability/interviewers/{id}/generate-slots` | Generate 2-week slots |

## Race Condition Handling

### Pessimistic Locking (Default)
```java
@Transactional(isolation = Isolation.SERIALIZABLE)
public InterviewSlotDTO bookSlot(Long slotId, BookSlotRequest request) {
    InterviewSlot slot = slotRepository.findByIdWithLock(slotId); // SELECT FOR UPDATE
    // ... book slot atomically
}
```

### Optimistic Locking
```sql
UPDATE interview_slots 
SET candidate_id = ?, status = 'BOOKED', version = version + 1
WHERE id = ? AND status = 'AVAILABLE' AND version = ?
```

## Database Schema

```
interviewers          candidates           interview_slots
├── id (PK)          ├── id (PK)          ├── id (PK)
├── name             ├── name             ├── interviewer_id (FK)
├── email (UK)       ├── email (UK)       ├── candidate_id (FK)
├── max_per_week     ├── has_booked_slot  ├── start_time
└── active           └── position         ├── status
                                          └── version (OL)
```

## Running Tests

```bash
cd backend
./mvnw test
```

## Documentation

- [API Specification](docs/API_SPECIFICATION.md) - Complete API documentation
- [Database Schema](docs/DATABASE_SCHEMA.md) - ERD and constraints
- [Flow Diagrams](docs/FLOW_DIAGRAMS.md) - System flow visualizations
- [Requirements Checklist](docs/REQUIREMENTS_CHECKLIST.md) - Requirements fulfillment

## Tech Stack

**Backend:**
- Java 21
- Spring Boot 3.2
- Spring Data JPA
- MySQL 8.0
- OpenAPI/Swagger

**Frontend:**
- React 18
- Next.js 14
- TypeScript
- Tailwind CSS
- shadcn/ui

## License

MIT License
