import type { Interviewer, Candidate, InterviewSlot, WeeklyAvailability } from "./mock-data"

const API_BASE_URL = "http://localhost:8080/api/v1"

// Helper to handle API errors
async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    try {
      const errorJson = await response.json()
      throw new Error(JSON.stringify(errorJson))
    } catch {
      const errorText = await response.text()
      throw new Error(errorText || `API Error: ${response.statusText}`)
    }
  }
  // Handle empty responses (e.g. 204 No Content)
  if (response.status === 204) {
    return {} as T
  }
  return response.json()
}

// --- Interviewers ---

export async function getInterviewers(activeOnly = false): Promise<Interviewer[]> {
  const response = await fetch(`${API_BASE_URL}/interviewers?activeOnly=${activeOnly}`)
  return handleResponse<Interviewer[]>(response)
}

export async function createInterviewer(data: Partial<Interviewer>): Promise<Interviewer> {
  const response = await fetch(`${API_BASE_URL}/interviewers`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  })
  return handleResponse<Interviewer>(response)
}

export async function updateInterviewerStatus(id: number, active: boolean): Promise<Interviewer> {
  const path = active ? "activate" : "deactivate"
  const response = await fetch(`${API_BASE_URL}/interviewers/${id}/${path}`, {
    method: "POST",
  })
  return handleResponse<Interviewer>(response)
}

export async function deleteInterviewer(id: number): Promise<void> {
  const response = await fetch(`${API_BASE_URL}/interviewers/${id}`, {
    method: "DELETE",
  })
  await handleResponse<void>(response)
}

export async function getInterviewerWeekCount(id: number): Promise<number> {
  const response = await fetch(`${API_BASE_URL}/interviewers/${id}/interview-count`)
  return handleResponse<number>(response)
}

export async function updateMaxInterviews(id: number, maxInterviews: number): Promise<Interviewer> {
  const response = await fetch(`${API_BASE_URL}/interviewers/${id}/max-interviews?maxInterviews=${maxInterviews}`, {
    method: "PATCH",
  })
  return handleResponse<Interviewer>(response)
}

// --- Candidates ---

export async function getCandidates(withoutBooking = false): Promise<Candidate[]> {
  const response = await fetch(`${API_BASE_URL}/candidates?withoutBooking=${withoutBooking}`)
  return handleResponse<Candidate[]>(response)
}

export async function createCandidate(data: Partial<Candidate>): Promise<Candidate> {
  const response = await fetch(`${API_BASE_URL}/candidates`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  })
  return handleResponse<Candidate>(response)
}

export async function deleteCandidate(id: number): Promise<void> {
  const response = await fetch(`${API_BASE_URL}/candidates/${id}`, {
    method: "DELETE",
  })
  await handleResponse<void>(response)
}

// --- Availability ---

export async function getAvailability(interviewerId: number): Promise<WeeklyAvailability[]> {
  const response = await fetch(`${API_BASE_URL}/availability/interviewers/${interviewerId}`)
  return handleResponse<WeeklyAvailability[]>(response)
}

export async function setAvailability(interviewerId: number, data: Partial<WeeklyAvailability>): Promise<WeeklyAvailability> {
  const response = await fetch(`${API_BASE_URL}/availability/interviewers/${interviewerId}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  })
  return handleResponse<WeeklyAvailability>(response)
}

export async function deleteAvailability(availabilityId: number): Promise<void> {
  const response = await fetch(`${API_BASE_URL}/availability/${availabilityId}`, {
    method: "DELETE",
  })
  await handleResponse<void>(response)
}

export async function generateSlots(interviewerId: number): Promise<InterviewSlot[]> {
  const response = await fetch(`${API_BASE_URL}/availability/interviewers/${interviewerId}/generate-slots`, {
    method: "POST",
  })
  return handleResponse<InterviewSlot[]>(response)
}

// --- Slots ---

export interface Page<T> {
  items: T[]
  nextCursor: number | null
  hasMore: boolean
  pageSize: number
}

export async function getAvailableSlots(cursor?: number, pageSize = 20): Promise<Page<InterviewSlot>> {
  const params = new URLSearchParams()
  if (cursor) params.append("cursor", cursor.toString())
  params.append("pageSize", pageSize.toString())
  
  const response = await fetch(`${API_BASE_URL}/slots/available?${params.toString()}`)
  return handleResponse<Page<InterviewSlot>>(response)
}

export async function bookSlot(slotId: number, candidateId: number): Promise<InterviewSlot> {
  const response = await fetch(`${API_BASE_URL}/slots/${slotId}/book`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ candidateId }),
  })
  return handleResponse<InterviewSlot>(response)
}
