// Mock data for frontend demo
// In production, this would be fetched from the Spring Boot backend

export interface Interviewer {
  id: number
  name: string
  email: string
  department: string | null
  maxInterviewsPerWeek: number
  active: boolean
  createdAt: string
}

export interface Candidate {
  id: number
  name: string
  email: string
  phone: string | null
  position: string | null
  hasBookedSlot: boolean
  createdAt: string
}

export interface InterviewSlot {
  id: number
  interviewerId: number
  interviewerName?: string
  candidateId: number | null
  candidateName?: string
  startTime: string
  endTime: string
  status: "AVAILABLE" | "BOOKED" | "CONFIRMED" | "COMPLETED" | "CANCELLED"
  meetingLink?: string
  notes?: string
  version: number
}

export interface WeeklyAvailability {
  id: number
  interviewerId: number
  dayOfWeek: string
  startTime: string
  endTime: string
  slotDurationMinutes: number
  active: boolean
}

// Generate dates for the next 2 weeks
function generateFutureDates() {
  const dates: string[] = []
  const now = new Date()

  for (let i = 1; i <= 14; i++) {
    const date = new Date(now)
    date.setDate(date.getDate() + i)
    // Skip weekends for this demo
    if (date.getDay() !== 0 && date.getDay() !== 6) {
      dates.push(date.toISOString().split("T")[0])
    }
  }
  return dates
}

const futureDates = generateFutureDates()

export const mockInterviewers: Interviewer[] = [
  {
    id: 1,
    name: "Alice Johnson",
    email: "alice.johnson@company.com",
    department: "Engineering",
    maxInterviewsPerWeek: 15,
    active: true,
    createdAt: "2024-01-15T10:00:00Z",
  },
  {
    id: 2,
    name: "Bob Smith",
    email: "bob.smith@company.com",
    department: "Engineering",
    maxInterviewsPerWeek: 10,
    active: true,
    createdAt: "2024-01-16T09:00:00Z",
  },
  {
    id: 3,
    name: "Carol Williams",
    email: "carol.williams@company.com",
    department: "Product",
    maxInterviewsPerWeek: 12,
    active: true,
    createdAt: "2024-01-17T11:00:00Z",
  },
  {
    id: 4,
    name: "David Brown",
    email: "david.brown@company.com",
    department: "Design",
    maxInterviewsPerWeek: 8,
    active: true,
    createdAt: "2024-01-18T14:00:00Z",
  },
  {
    id: 5,
    name: "Emma Davis",
    email: "emma.davis@company.com",
    department: "Engineering",
    maxInterviewsPerWeek: 10,
    active: false,
    createdAt: "2024-01-19T08:00:00Z",
  },
]

export const mockCandidates: Candidate[] = [
  {
    id: 1,
    name: "John Doe",
    email: "john.doe@email.com",
    phone: "+1-555-0101",
    position: "Senior Software Engineer",
    hasBookedSlot: false,
    createdAt: "2024-12-01T10:00:00Z",
  },
  {
    id: 2,
    name: "Jane Smith",
    email: "jane.smith@email.com",
    phone: "+1-555-0102",
    position: "Product Manager",
    hasBookedSlot: false,
    createdAt: "2024-12-02T11:00:00Z",
  },
  {
    id: 3,
    name: "Mike Johnson",
    email: "mike.johnson@email.com",
    phone: "+1-555-0103",
    position: "Frontend Developer",
    hasBookedSlot: true,
    createdAt: "2024-12-03T09:00:00Z",
  },
  {
    id: 4,
    name: "Sarah Wilson",
    email: "sarah.wilson@email.com",
    phone: "+1-555-0104",
    position: "UX Designer",
    hasBookedSlot: false,
    createdAt: "2024-12-04T14:00:00Z",
  },
  {
    id: 5,
    name: "Tom Anderson",
    email: "tom.anderson@email.com",
    phone: "+1-555-0105",
    position: "Backend Developer",
    hasBookedSlot: false,
    createdAt: "2024-12-05T08:00:00Z",
  },
  {
    id: 6,
    name: "Lisa Chen",
    email: "lisa.chen@email.com",
    phone: "+1-555-0106",
    position: "Data Engineer",
    hasBookedSlot: false,
    createdAt: "2024-12-06T13:00:00Z",
  },
]

// Generate available slots for the next 2 weeks
export const mockSlots: InterviewSlot[] = (() => {
  const slots: InterviewSlot[] = []
  let id = 1

  const timeSlots = [
    { start: "09:00", end: "10:00" },
    { start: "10:00", end: "11:00" },
    { start: "11:00", end: "12:00" },
    { start: "14:00", end: "15:00" },
    { start: "15:00", end: "16:00" },
    { start: "16:00", end: "17:00" },
  ]

  futureDates.forEach((date) => {
    // Generate slots for active interviewers
    mockInterviewers
      .filter((i) => i.active)
      .forEach((interviewer) => {
        // Each interviewer has 2-4 random slots per day
        const slotsForDay = timeSlots.slice(0, Math.floor(Math.random() * 3) + 2)

        slotsForDay.forEach((time) => {
          slots.push({
            id: id++,
            interviewerId: interviewer.id,
            interviewerName: interviewer.name,
            candidateId: null,
            startTime: `${date}T${time.start}:00`,
            endTime: `${date}T${time.end}:00`,
            status: "AVAILABLE",
            version: 0,
          })
        })
      })
  })

  return slots
})()

export const mockAvailability: WeeklyAvailability[] = [
  {
    id: 1,
    interviewerId: 1,
    dayOfWeek: "MONDAY",
    startTime: "09:00",
    endTime: "17:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 2,
    interviewerId: 1,
    dayOfWeek: "TUESDAY",
    startTime: "09:00",
    endTime: "17:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 3,
    interviewerId: 1,
    dayOfWeek: "WEDNESDAY",
    startTime: "09:00",
    endTime: "17:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 4,
    interviewerId: 1,
    dayOfWeek: "THURSDAY",
    startTime: "09:00",
    endTime: "17:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 5,
    interviewerId: 1,
    dayOfWeek: "FRIDAY",
    startTime: "09:00",
    endTime: "17:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 6,
    interviewerId: 2,
    dayOfWeek: "MONDAY",
    startTime: "10:00",
    endTime: "16:00",
    slotDurationMinutes: 45,
    active: true,
  },
  {
    id: 7,
    interviewerId: 2,
    dayOfWeek: "WEDNESDAY",
    startTime: "10:00",
    endTime: "16:00",
    slotDurationMinutes: 45,
    active: true,
  },
  {
    id: 8,
    interviewerId: 2,
    dayOfWeek: "FRIDAY",
    startTime: "10:00",
    endTime: "16:00",
    slotDurationMinutes: 45,
    active: true,
  },
  {
    id: 9,
    interviewerId: 3,
    dayOfWeek: "TUESDAY",
    startTime: "11:00",
    endTime: "18:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 10,
    interviewerId: 3,
    dayOfWeek: "THURSDAY",
    startTime: "11:00",
    endTime: "18:00",
    slotDurationMinutes: 60,
    active: true,
  },
  {
    id: 11,
    interviewerId: 4,
    dayOfWeek: "MONDAY",
    startTime: "14:00",
    endTime: "18:00",
    slotDurationMinutes: 30,
    active: true,
  },
  {
    id: 12,
    interviewerId: 4,
    dayOfWeek: "TUESDAY",
    startTime: "14:00",
    endTime: "18:00",
    slotDurationMinutes: 30,
    active: true,
  },
  {
    id: 13,
    interviewerId: 4,
    dayOfWeek: "WEDNESDAY",
    startTime: "14:00",
    endTime: "18:00",
    slotDurationMinutes: 30,
    active: true,
  },
  {
    id: 14,
    interviewerId: 4,
    dayOfWeek: "THURSDAY",
    startTime: "14:00",
    endTime: "18:00",
    slotDurationMinutes: 30,
    active: true,
  },
]
