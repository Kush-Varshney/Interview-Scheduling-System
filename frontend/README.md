# Interview Scheduling System - Frontend

A responsive React/Next.js frontend for the Interview Scheduling System with debounced interactions and real-time updates.

## Features

- **Responsive Design**: Mobile-first approach, works on all screen sizes
- **Debounced Interactions**: Prevents rapid API calls during typing/selection
- **Slot Booking**: Calendar-based interface for viewing and booking slots
- **Availability Management**: Visual weekly schedule editor
- **Interviewer Management**: CRUD interface with search and filtering
- **Candidate Management**: Track candidates and their booking status

## Tech Stack

- **Framework**: Next.js 15 with App Router
- **Styling**: Tailwind CSS 4 + shadcn/ui components
- **State Management**: React hooks + SWR (for production)
- **Forms**: React Hook Form (can be added)
- **Icons**: Lucide React

## Project Structure

```
frontend/
├── app/
│   ├── globals.css      # Tailwind + theme tokens
│   ├── layout.tsx       # Root layout with metadata
│   └── page.tsx         # Main page
├── components/
│   ├── header.tsx                  # App header
│   ├── tabs-navigation.tsx         # Main navigation tabs
│   ├── slot-booking.tsx            # Slot booking interface
│   ├── availability-calendar.tsx   # Weekly availability editor
│   ├── interviewer-management.tsx  # Interviewer CRUD
│   ├── candidate-management.tsx    # Candidate CRUD
│   └── ui/                         # shadcn/ui components
├── hooks/
│   └── use-debounce.ts  # Debounce hook
└── lib/
    └── mock-data.ts     # Demo data (replace with API)
```

## Key Components

### Slot Booking (`slot-booking.tsx`)
- Candidate selection with dropdown
- Available slots grouped by date
- Confirmation dialog with booking details
- Cursor-based pagination ("Load More")
- Optimistic UI updates

### Availability Calendar (`availability-calendar.tsx`)
- Weekly schedule visualization
- Add/remove availability slots
- Slot duration configuration
- Generate slots button

### Debounce Hook (`use-debounce.ts`)
```typescript
const debouncedSearch = useDebounce(searchTerm, 300)
```
- Prevents API calls on every keystroke
- 300ms default delay (configurable)
- Used in search inputs and selection changes

## API Integration

The frontend currently uses mock data in `lib/mock-data.ts`. To connect to the backend:

1. Create API client in `lib/api.ts`:
```typescript
const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1'

export async function getAvailableSlots(cursor?: number, pageSize = 20) {
  const params = new URLSearchParams({ pageSize: String(pageSize) })
  if (cursor) params.append('cursor', String(cursor))
  
  const res = await fetch(`${API_BASE}/slots/available?${params}`)
  return res.json()
}

export async function bookSlot(slotId: number, candidateId: number, version?: number) {
  return fetch(`${API_BASE}/slots/${slotId}/book`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ candidateId, expectedVersion: version })
  }).then(res => res.json())
}
```

2. Replace mock data calls with API calls
3. Add SWR for caching and real-time updates

## Styling

Uses a dark theme with CSS custom properties:

```css
:root {
  --background: oklch(0.145 0 0);
  --foreground: oklch(0.985 0 0);
  --primary: oklch(0.985 0 0);
  --accent: oklch(0.696 0.17 162.48);  /* Green for success states */
  --destructive: oklch(0.577 0.245 27.325);  /* Red for errors */
}
```

## Running Locally

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:3000
