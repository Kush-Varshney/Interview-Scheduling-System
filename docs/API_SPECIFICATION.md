# Interview Scheduling System - API Specification

Version: 1.0.0  
Base URL: `http://localhost:8080/api/v1`

## Authentication

Currently no authentication required. For production, add:
- JWT Bearer tokens
- API key authentication
- OAuth 2.0

## Rate Limiting

Recommended limits for production:
- Booking endpoints: 10 requests/minute per IP
- Read endpoints: 100 requests/minute per IP
- Admin endpoints: 50 requests/minute per user

---

## Interviewers API

### Create Interviewer

```http
POST /interviewers
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Alice Johnson",
  "email": "alice@company.com",
  "department": "Engineering",
  "maxInterviewsPerWeek": 15
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "name": "Alice Johnson",
  "email": "alice@company.com",
  "department": "Engineering",
  "maxInterviewsPerWeek": 15,
  "active": true,
  "createdAt": "2024-12-17T10:00:00",
  "updatedAt": "2024-12-17T10:00:00"
}
```

**Errors:**
- `400 Bad Request` - Validation failed
- `409 Conflict` - Email already exists

### List Interviewers

```http
GET /interviewers?activeOnly=false
```

**Query Parameters:**
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| activeOnly | boolean | false | Filter to active only |

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "name": "Alice Johnson",
    "email": "alice@company.com",
    "department": "Engineering",
    "maxInterviewsPerWeek": 15,
    "active": true,
    "createdAt": "2024-12-17T10:00:00",
    "updatedAt": "2024-12-17T10:00:00"
  }
]
```

---

## Candidates API

### Create Candidate

```http
POST /candidates
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@email.com",
  "phone": "+1-555-0101",
  "position": "Senior Software Engineer"
}
```

**Response:** `201 Created`

---

## Availability API

### Set Weekly Availability

```http
POST /availability/interviewers/{interviewerId}
Content-Type: application/json
```

**Request Body:**
```json
{
  "dayOfWeek": "MONDAY",
  "startTime": "09:00",
  "endTime": "17:00",
  "slotDurationMinutes": 60
}
```

**Day of Week Values:**
- MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY

**Response:** `201 Created`
```json
{
  "id": 1,
  "interviewerId": 1,
  "dayOfWeek": "MONDAY",
  "startTime": "09:00:00",
  "endTime": "17:00:00",
  "slotDurationMinutes": 60,
  "active": true,
  "createdAt": "2024-12-17T10:00:00",
  "updatedAt": "2024-12-17T10:00:00"
}
```

### Generate Slots

```http
POST /availability/interviewers/{interviewerId}/generate-slots
```

**Response:** `201 Created`
```json
[
  {
    "id": 1,
    "interviewerId": 1,
    "startTime": "2024-12-18T09:00:00",
    "endTime": "2024-12-18T10:00:00",
    "status": "AVAILABLE",
    "version": 0
  }
]
```

---

## Interview Slots API

### Get Available Slots (Cursor-Based Pagination)

```http
GET /slots/available?cursor=50&pageSize=20&from=2024-12-17T00:00:00&to=2024-12-31T23:59:59
```

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| cursor | long | No | Last slot ID from previous page |
| pageSize | int | No | Items per page (default: 20, max: 100) |
| from | datetime | No | Start date filter (default: now) |
| to | datetime | No | End date filter (default: now + 2 weeks) |

**Response:** `200 OK`
```json
{
  "items": [
    {
      "id": 51,
      "interviewerId": 1,
      "interviewerName": "Alice Johnson",
      "candidateId": null,
      "candidateName": null,
      "startTime": "2024-12-18T09:00:00",
      "endTime": "2024-12-18T10:00:00",
      "status": "AVAILABLE",
      "version": 0,
      "createdAt": "2024-12-17T10:00:00",
      "updatedAt": "2024-12-17T10:00:00"
    }
  ],
  "nextCursor": 70,
  "hasMore": true,
  "pageSize": 20
}
```

### Book Slot (Pessimistic Locking)

```http
POST /slots/{id}/book
Content-Type: application/json
```

**Request Body:**
```json
{
  "candidateId": 5,
  "expectedVersion": 0
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "interviewerId": 1,
  "interviewerName": "Alice Johnson",
  "candidateId": 5,
  "candidateName": "John Doe",
  "startTime": "2024-12-18T09:00:00",
  "endTime": "2024-12-18T10:00:00",
  "status": "BOOKED",
  "version": 1,
  "createdAt": "2024-12-17T10:00:00",
  "updatedAt": "2024-12-17T15:30:00"
}
```

**Errors:**
| Code | Error Code | Description |
|------|------------|-------------|
| 404 | ENTITY_NOT_FOUND | Slot or candidate not found |
| 409 | SLOT_NOT_AVAILABLE | Slot already booked or cancelled |
| 409 | CANDIDATE_ALREADY_BOOKED | Candidate has existing booking |
| 409 | CONCURRENT_MODIFICATION | Version mismatch (optimistic) |
| 409 | INTERVIEWER_LIMIT_EXCEEDED | Interviewer weekly limit reached |

### Book Slot (Optimistic Locking)

```http
POST /slots/{id}/book-optimistic
Content-Type: application/json
```

Same request/response as pessimistic, but uses optimistic locking.

**Recommended Client Retry Pattern:**
```javascript
async function bookWithRetry(slotId, candidateId, maxRetries = 3) {
  for (let i = 0; i < maxRetries; i++) {
    try {
      const slot = await getSlot(slotId);
      return await bookSlotOptimistic(slotId, candidateId, slot.version);
    } catch (error) {
      if (error.code === 'CONCURRENT_MODIFICATION' && i < maxRetries - 1) {
        await sleep(100 * (i + 1)); // Exponential backoff
        continue;
      }
      throw error;
    }
  }
}
```

### Confirm Slot

```http
POST /slots/{id}/confirm
```

**Response:** `200 OK` - Slot with status "CONFIRMED"

### Cancel Slot

```http
POST /slots/{id}/cancel
```

**Response:** `200 OK` - Slot with status "CANCELLED"  
**Note:** Releases candidate's booking, allowing them to book another slot.

### Complete Slot

```http
POST /slots/{id}/complete
```

**Response:** `200 OK` - Slot with status "COMPLETED"

### Update Slot Details

```http
PATCH /slots/{id}
Content-Type: application/json
```

**Request Body:**
```json
{
  "meetingLink": "https://meet.google.com/abc-xyz",
  "notes": "Candidate requested video call",
  "expectedVersion": 1
}
```

---

## Error Response Format

All errors follow this format:

```json
{
  "errorCode": "ERROR_CODE",
  "message": "Human readable message",
  "timestamp": "2024-12-17T15:30:00"
}
```

### Validation Error Format

```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Validation failed",
  "errors": {
    "email": "Invalid email format",
    "name": "Name is required"
  },
  "timestamp": "2024-12-17T15:30:00"
}
```

### Error Codes

| Code | HTTP Status | Description |
|------|-------------|-------------|
| ENTITY_NOT_FOUND | 404 | Resource not found |
| SLOT_NOT_AVAILABLE | 409 | Slot booking conflict |
| CANDIDATE_ALREADY_BOOKED | 409 | Candidate has existing booking |
| CONCURRENT_MODIFICATION | 409 | Optimistic lock failure |
| INTERVIEWER_LIMIT_EXCEEDED | 409 | Weekly limit reached |
| DUPLICATE_EMAIL | 400 | Email already exists |
| INVALID_ARGUMENT | 400 | Invalid request parameter |
| INVALID_STATE | 409 | Invalid state transition |
| VALIDATION_ERROR | 400 | Request validation failed |
| INTERNAL_ERROR | 500 | Unexpected server error |
