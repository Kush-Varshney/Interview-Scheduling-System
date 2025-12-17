"use client"

import type React from "react"

import { useState, useEffect, useCallback, useMemo } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Calendar, Clock, User, CheckCircle, Loader2, ChevronRight, AlertCircle } from "lucide-react"
import { useToast } from "@/hooks/use-toast"
import { useDebounce } from "@/hooks/use-debounce"
import { getAvailableSlots, bookSlot, getCandidates } from "@/lib/api"
import { formatApiError } from "@/lib/api-errors"
import type { InterviewSlot, Candidate } from "@/lib/mock-data"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { Alert, AlertDescription } from "@/components/ui/alert"

export function SlotBooking() {
  const [slots, setSlots] = useState<InterviewSlot[]>([])
  const [candidates, setCandidates] = useState<Candidate[]>([])
  const [selectedCandidate, setSelectedCandidate] = useState<string>("")
  const [selectedSlot, setSelectedSlot] = useState<InterviewSlot | null>(null)
  const [loading, setLoading] = useState(true)
  const [booking, setBooking] = useState(false)
  const [pendingSlotId, setPendingSlotId] = useState<number | null>(null)
  const [lastBookedAt, setLastBookedAt] = useState<string | null>(null)
  const [cursor, setCursor] = useState<number | null>(null)
  const [hasMore, setHasMore] = useState(true)
  const [confirmDialog, setConfirmDialog] = useState(false)
  const { toast } = useToast()

  // Debounced candidate selection to prevent rapid API calls
  const debouncedCandidate = useDebounce(selectedCandidate, 300)

  // Group slots by date
  const groupedSlots = useMemo(() => {
    const groups: Record<string, InterviewSlot[]> = {}
    slots.forEach((slot) => {
      const date = new Date(slot.startTime).toLocaleDateString("en-US", {
        weekday: "long",
        month: "long",
        day: "numeric",
      })
      if (!groups[date]) groups[date] = []
      groups[date].push(slot)
    })
    return groups
  }, [slots])

  const loadSlots = useCallback(
    async (reset = false) => {
      setLoading(true)
      try {
        const nextCursor = reset ? undefined : (cursor || undefined)
        const page = await getAvailableSlots(nextCursor)

        if (reset) {
          setSlots(page.items)
        } else {
          setSlots((prev) => [...prev, ...page.items])
        }

        setHasMore(page.hasMore)
        setCursor(page.nextCursor)
      } catch (error) {
        toast({
          title: "Error",
          description: "Failed to load available slots",
          variant: "destructive",
        })
      } finally {
        setLoading(false)
      }
    },
    [cursor, toast],
  )

  const loadCandidates = useCallback(async () => {
    try {
      const data = await getCandidates(true)
      setCandidates(data)
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load candidates",
        variant: "destructive",
      })
    }
  }, [toast])

  useEffect(() => {
    loadSlots(true)
    loadCandidates()
  }, [])

  const handleBookSlot = async () => {
    if (!selectedSlot || !debouncedCandidate) return

    setBooking(true)
    setPendingSlotId(selectedSlot.id)
    try {
      await bookSlot(selectedSlot.id, Number.parseInt(debouncedCandidate))

      // Update local state
      setSlots((prev) => prev.filter((s) => s.id !== selectedSlot.id))
      setCandidates((prev) =>
        prev.map((c: Candidate) => (c.id === Number.parseInt(debouncedCandidate) ? { ...c, hasBookedSlot: true } : c)),
      )
      setLastBookedAt(new Date().toISOString())

      toast({
        title: "Slot Booked Successfully",
        description: `Booked for ${getSelectedCandidateName()} with ${selectedSlot.interviewerName || "Interviewer"} on ${new Date(selectedSlot.startTime).toLocaleString()}`,
      })

      setConfirmDialog(false)
      setSelectedSlot(null)
      setSelectedCandidate("")
    } catch (error: any) {
      let description = "The slot could not be booked. Please try another."
      try {
        const parsed = JSON.parse(error.message)
        if (parsed?.errorCode === "SLOT_NOT_AVAILABLE" || parsed?.errorCode === "CONCURRENT_MODIFICATION") {
          description = "That slot was just taken by someone else. Please pick another available slot."
        } else if (parsed?.errorCode === "CANDIDATE_ALREADY_BOOKED") {
          description = "This candidate already has a booking. Choose a different candidate or cancel the existing booking."
        } else if (parsed?.errorCode === "INTERVIEWER_LIMIT_EXCEEDED") {
          description = "This interviewer reached their weekly limit. Please choose a different slot."
        } else if (parsed?.message) {
          description = parsed.message
        }
      } catch {
        description = formatApiError(error, description)
      }

      toast({
        title: "Booking Failed",
        description,
        variant: "destructive",
      })
    } finally {
      setBooking(false)
      setPendingSlotId(null)
    }
  }

  const formatTime = (dateString: string) => {
    return new Date(dateString).toLocaleTimeString("en-US", {
      hour: "2-digit",
      minute: "2-digit",
    })
  }

  const getSelectedCandidateName = () => {
    const candidate = candidates.find((c) => c.id === Number.parseInt(selectedCandidate))
    return candidate?.name || ""
  }

  const getSelectedCandidateEmail = () => {
    const candidate = candidates.find((c) => c.id === Number.parseInt(selectedCandidate))
    return candidate?.email || ""
  }

  const statusBadge = (label: string, intent: "available" | "locking" | "unavailable") => {
    const styles =
      intent === "available"
        ? "bg-emerald-100 text-emerald-800 border-emerald-200"
        : intent === "locking"
          ? "bg-amber-100 text-amber-800 border-amber-200"
          : "bg-muted text-muted-foreground border-border"
    return (
      <Badge variant="secondary" className={`mt-1 text-xs border ${styles}`}>
        {label}
      </Badge>
    )
  }

  if (loading && slots.length === 0) {
    return (
      <Card className="bg-card border-border">
        <CardContent className="flex items-center justify-center py-12">
          <Loader2 className="h-8 w-8 animate-spin text-primary" />
        </CardContent>
      </Card>
    )
  }

  return (
    <div className="space-y-6">
      {/* Candidate Selection */}
      <Card className="bg-card border-border">
        <CardHeader>
          <CardTitle className="text-lg">Book Interview Slot</CardTitle>
          <CardDescription>Select a candidate and choose an available time slot</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-1">
              <label className="text-sm font-medium text-foreground mb-2 block">Select Candidate</label>
              <Select value={selectedCandidate} onValueChange={setSelectedCandidate}>
                <SelectTrigger className="bg-muted border-border">
                  <SelectValue placeholder="Choose a candidate..." />
                </SelectTrigger>
                <SelectContent>
                  {candidates.map((candidate) => (
                    <SelectItem key={candidate.id} value={candidate.id.toString()}>
                      <div className="flex items-center gap-2">
                        <User className="h-4 w-4" />
                        <span>{candidate.name}</span>
                        <Badge variant="outline" className="ml-2 text-xs">
                          {candidate.position}
                        </Badge>
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>

          {!selectedCandidate && (
            <Alert className="mt-4 bg-muted border-border">
              <AlertCircle className="h-4 w-4" />
              <AlertDescription>Please select a candidate to view and book available interview slots.</AlertDescription>
            </Alert>
          )}
        </CardContent>
      </Card>

      {/* Available Slots */}
      {selectedCandidate && (
        <div className="space-y-6">
          {Object.entries(groupedSlots).map(([date, dateSlots]) => (
            <Card key={date} className="bg-card border-border">
              <CardHeader className="pb-3">
                <CardTitle className="text-base flex items-center gap-2">
                  <Calendar className="h-4 w-4 text-primary" />
                  {date}
                </CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
                  {dateSlots.map((slot) => {
                    const isLocking = pendingSlotId === slot.id && booking
                    const intent = isLocking ? "locking" : "available"
                    return (
                      <button
                        key={slot.id}
                        onClick={() => {
                          setSelectedSlot(slot)
                          setConfirmDialog(true)
                        }}
                        disabled={isLocking}
                        className={`group relative flex flex-col items-start gap-2 rounded-lg border p-4 text-left transition-all focus:outline-none focus:ring-2 ${
                          isLocking
                            ? "border-amber-300 bg-amber-50 opacity-80"
                            : "border-emerald-200 bg-emerald-50 hover:border-emerald-300 hover:bg-emerald-100"
                        }`}
                      >
                        <div className="flex items-center gap-2 text-sm font-medium">
                          <Clock className="h-4 w-4 text-primary" />
                          {formatTime(slot.startTime)} - {formatTime(slot.endTime)}
                        </div>
                        <div className="flex items-center gap-2 text-xs text-muted-foreground">
                          <User className="h-3 w-3" />
                          {slot.interviewerName || "Interviewer"}
                        </div>
                        {statusBadge(isLocking ? "Locking..." : "Available", intent)}
                        <div className="absolute right-2 top-2 opacity-0 transition-opacity group-hover:opacity-100">
                          <CheckCircle className="h-5 w-5 text-primary" />
                        </div>
                      </button>
                    )
                  })}
                </div>
              </CardContent>
            </Card>
          ))}

          {/* Load More */}
          {hasMore && (
            <div className="flex justify-center">
              <Button variant="outline" onClick={() => loadSlots(false)} disabled={loading} className="gap-2">
                {loading ? <Loader2 className="h-4 w-4 animate-spin" /> : <ChevronRight className="h-4 w-4" />}
                Load More Slots
              </Button>
            </div>
          )}

          {slots.length === 0 && !loading && (
            <Card className="bg-card border-border">
              <CardContent className="flex flex-col items-center justify-center py-12 text-center">
                <Calendar className="h-12 w-12 text-muted-foreground mb-4" />
                <h3 className="text-lg font-medium">No Available Slots</h3>
                <p className="text-sm text-muted-foreground mt-1">
                  There are no interview slots available at the moment. Please check back later.
                </p>
              </CardContent>
            </Card>
          )}
        </div>
      )}

      {/* Confirmation Dialog */}
      <Dialog open={confirmDialog} onOpenChange={setConfirmDialog}>
        <DialogContent className="bg-card border-border">
          <DialogHeader>
            <DialogTitle>Confirm Booking</DialogTitle>
            <DialogDescription>
              You are about to book an interview slot. This action cannot be undone.
            </DialogDescription>
          </DialogHeader>

          {selectedSlot && (
            <div className="space-y-4 py-4">
              <div className="rounded-lg bg-muted p-4 space-y-3">
                <div className="flex items-center gap-3">
                  <User className="h-5 w-5 text-primary" />
                  <div>
                    <p className="text-sm text-muted-foreground">Candidate</p>
                    <p className="font-medium">{getSelectedCandidateName()}</p>
                    <p className="text-xs text-muted-foreground">{getSelectedCandidateEmail()}</p>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <Calendar className="h-5 w-5 text-primary" />
                  <div>
                    <p className="text-sm text-muted-foreground">Date & Time</p>
                    <p className="font-medium">
                      {new Date(selectedSlot.startTime).toLocaleDateString("en-US", {
                        weekday: "long",
                        month: "long",
                        day: "numeric",
                      })}
                    </p>
                    <p className="text-sm">
                      {formatTime(selectedSlot.startTime)} - {formatTime(selectedSlot.endTime)}
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <Users className="h-5 w-5 text-primary" />
                  <div>
                    <p className="text-sm text-muted-foreground">Interviewer</p>
                    <p className="font-medium">{selectedSlot.interviewerName || "TBD"}</p>
                  </div>
                </div>
              </div>
            </div>
          )}

          <DialogFooter>
            <Button variant="outline" onClick={() => setConfirmDialog(false)}>
              Cancel
            </Button>
            <Button onClick={handleBookSlot} disabled={booking}>
              {booking ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin mr-2" />
                  Booking...
                </>
              ) : (
                <>
                  <CheckCircle className="h-4 w-4 mr-2" />
                  Confirm Booking
                </>
              )}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}

function Users(props: React.SVGProps<SVGSVGElement>) {
  return (
    <svg
      {...props}
      xmlns="http://www.w3.org/2000/svg"
      width="24"
      height="24"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
      <path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  )
}
