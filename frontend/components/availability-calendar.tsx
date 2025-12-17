"use client"

import { useState, useCallback, useEffect } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Calendar, Clock, Plus, Trash2, Loader2, RefreshCw } from "lucide-react"
import { useToast } from "@/hooks/use-toast"
import {
  getInterviewers,
  getAvailability,
  setAvailability as apiSetAvailability,
  generateSlots,
  deleteAvailability as apiDeleteAvailability,
  getInterviewerWeekCount,
} from "@/lib/api"
import { formatApiError } from "@/lib/api-errors"
import type { Interviewer, WeeklyAvailability } from "@/lib/mock-data"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog"

const DAYS_OF_WEEK = [
  { value: "MONDAY", label: "Monday" },
  { value: "TUESDAY", label: "Tuesday" },
  { value: "WEDNESDAY", label: "Wednesday" },
  { value: "THURSDAY", label: "Thursday" },
  { value: "FRIDAY", label: "Friday" },
  { value: "SATURDAY", label: "Saturday" },
  { value: "SUNDAY", label: "Sunday" },
]

export function AvailabilityCalendar() {
  const [interviewers, setInterviewers] = useState<Interviewer[]>([])
  const [selectedInterviewer, setSelectedInterviewer] = useState<string>("")
  const [availability, setAvailability] = useState<WeeklyAvailability[]>([])
  const [loading, setLoading] = useState(false)
  const [generating, setGenerating] = useState(false)
  const [addDialog, setAddDialog] = useState(false)
  const [confirmDeleteId, setConfirmDeleteId] = useState<number | null>(null)
  const [interviewCounts, setInterviewCounts] = useState<Record<number, number>>({})
  const [newAvailability, setNewAvailability] = useState({
    dayOfWeek: "",
    startTime: "09:00",
    endTime: "17:00",
    slotDurationMinutes: "60",
  })
  const { toast } = useToast()

  useEffect(() => {
    async function loadInterviewersWithCounts() {
      try {
        const list = await getInterviewers(true)
        setInterviewers(list)

        // Fetch weekly counts for each interviewer to enforce limits in UI
        const entries = await Promise.all(
          list.map(async (i) => {
            try {
              const count = await getInterviewerWeekCount(i.id)
              return [i.id, count] as const
            } catch {
              return [i.id, 0] as const
            }
          }),
        )
        const map: Record<number, number> = {}
        entries.forEach(([id, count]) => {
          map[id] = count
        })
        setInterviewCounts(map)
      } catch (error) {
        console.error(error)
      }
    }

    loadInterviewersWithCounts()
  }, [])

  const loadAvailability = useCallback(async (interviewerId: string) => {
    setLoading(true)
    try {
      const data = await getAvailability(Number.parseInt(interviewerId))
      setAvailability(data)
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load availability",
        variant: "destructive",
      })
    } finally {
      setLoading(false)
    }
  }, [toast])

  const handleInterviewerChange = (value: string) => {
    setSelectedInterviewer(value)
    if (value) {
      loadAvailability(value)
    } else {
      setAvailability([])
    }
  }

  const handleAddAvailability = async () => {
    if (!selectedInterviewer || !newAvailability.dayOfWeek) return

    setLoading(true)
    try {
      const newEntry = await apiSetAvailability(Number.parseInt(selectedInterviewer), {
        dayOfWeek: newAvailability.dayOfWeek,
        startTime: newAvailability.startTime,
        endTime: newAvailability.endTime,
        slotDurationMinutes: Number.parseInt(newAvailability.slotDurationMinutes),
      })

      if (newEntry) {
        setAvailability((prev) => [...prev, newEntry])
      }
      setAddDialog(false)
      setNewAvailability({
        dayOfWeek: "",
        startTime: "09:00",
        endTime: "17:00",
        slotDurationMinutes: "60",
      })

      toast({
        title: "Availability Added",
        description: `${DAYS_OF_WEEK.find((d) => d.value === newAvailability.dayOfWeek)?.label} availability has been set.`,
      })
    } catch (error) {
      toast({
        title: "Error",
        description: formatApiError(error, "Failed to add availability"),
        variant: "destructive",
      })
    } finally {
      setLoading(false)
    }
  }

  const handleDeleteAvailability = async (id: number) => {
    setLoading(true)
    try {
      await apiDeleteAvailability(id)
      setAvailability((prev) => prev.filter((a) => a.id !== id))
      toast({
        title: "Availability Removed",
        description: "The availability slot has been deleted.",
      })
    } catch (error) {
      toast({
        title: "Error",
        description: formatApiError(error, "Failed to delete availability"),
        variant: "destructive",
      })
    } finally {
      setLoading(false)
      setConfirmDeleteId(null)
    }
  }

  const handleGenerateSlots = async () => {
    if (!selectedInterviewer) return

    setGenerating(true)
    try {
      await generateSlots(Number.parseInt(selectedInterviewer))
      toast({
        title: "Slots Generated",
        description: "Interview slots for the next 2 weeks have been created.",
      })
    } catch (error) {
      toast({
        title: "Error",
        description: formatApiError(error, "Failed to generate slots"),
        variant: "destructive",
      })
    } finally {
      setGenerating(false)
    }
  }

  const getInterviewerName = () => {
    return interviewers.find((i: Interviewer) => i.id === Number.parseInt(selectedInterviewer))?.name || ""
  }

  const hasCapacity = (i: Interviewer) => {
    if (!i) return false
    const used = interviewCounts[i.id] ?? 0
    return used < i.maxInterviewsPerWeek
  }

  return (
    <div className="space-y-6">
      {/* Interviewer Selection */}
      <Card className="bg-card border-border">
        <CardHeader>
          <CardTitle className="text-lg">Manage Weekly Availability</CardTitle>
          <CardDescription>Set recurring availability patterns and generate interview slots</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-1">
              <Label className="mb-2 block">Select Interviewer</Label>
              <Select value={selectedInterviewer} onValueChange={handleInterviewerChange}>
                <SelectTrigger className="bg-muted border-border">
                  <SelectValue placeholder="Choose an interviewer..." />
                </SelectTrigger>
                <SelectContent>
                  {interviewers
                    .filter((i: Interviewer) => i.active)
                    .map((interviewer: Interviewer) => {
                      const capacity = hasCapacity(interviewer)
                      return (
                        <SelectItem
                          key={interviewer.id}
                          value={interviewer.id.toString()}
                          disabled={!capacity}
                          className={!capacity ? "opacity-50 cursor-not-allowed" : ""}
                        >
                          <div className="flex items-center justify-between gap-2 w-full">
                            <div className="flex items-center gap-2">
                              <span>{interviewer.name}</span>
                              <Badge variant="outline" className="text-xs">
                                {interviewer.department}
                              </Badge>
                            </div>
                            <Badge variant={capacity ? "secondary" : "destructive"} className="text-xs">
                              {capacity ? "Available" : "Limit reached"}
                            </Badge>
                          </div>
                        </SelectItem>
                      )
                    })}
                  {interviewers.filter((i) => i.active && hasCapacity(i)).length === 0 && (
                    <div className="px-3 py-2 text-sm text-muted-foreground">No interviewers available (weekly limit reached).</div>
                  )}
                </SelectContent>
              </Select>
            </div>

            {selectedInterviewer && (
              <div className="flex gap-2 sm:items-end">
                <Dialog open={addDialog} onOpenChange={setAddDialog}>
                  <DialogTrigger asChild>
                    <Button className="gap-2" disabled={!hasCapacity(interviewers.find((i) => i.id === Number.parseInt(selectedInterviewer)) as Interviewer)}>
                      <Plus className="h-4 w-4" />
                      Add Availability
                    </Button>
                  </DialogTrigger>
                  <DialogContent className="bg-card border-border">
                    <DialogHeader>
                      <DialogTitle>Add Availability</DialogTitle>
                      <DialogDescription>
                        Set a weekly recurring availability slot for {getInterviewerName()}
                      </DialogDescription>
                    </DialogHeader>

                    <div className="space-y-4 py-4">
                      <div className="space-y-2">
                        <Label>Day of Week</Label>
                        <Select
                          value={newAvailability.dayOfWeek}
                          onValueChange={(v) => setNewAvailability((prev) => ({ ...prev, dayOfWeek: v }))}
                        >
                          <SelectTrigger className="bg-muted border-border">
                            <SelectValue placeholder="Select day..." />
                          </SelectTrigger>
                          <SelectContent>
                            {DAYS_OF_WEEK.map((day) => (
                              <SelectItem key={day.value} value={day.value}>
                                {day.label}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </div>

                      <div className="grid grid-cols-2 gap-4">
                        <div className="space-y-2">
                          <Label>Start Time</Label>
                          <Input
                            type="time"
                            value={newAvailability.startTime}
                            onChange={(e) => setNewAvailability((prev) => ({ ...prev, startTime: e.target.value }))}
                            className="bg-muted border-border"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>End Time</Label>
                          <Input
                            type="time"
                            value={newAvailability.endTime}
                            onChange={(e) => setNewAvailability((prev) => ({ ...prev, endTime: e.target.value }))}
                            className="bg-muted border-border"
                          />
                        </div>
                      </div>

                      <div className="space-y-2">
                        <Label>Slot Duration (minutes)</Label>
                        <Select
                          value={newAvailability.slotDurationMinutes}
                          onValueChange={(v) => setNewAvailability((prev) => ({ ...prev, slotDurationMinutes: v }))}
                        >
                          <SelectTrigger className="bg-muted border-border">
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="30">30 minutes</SelectItem>
                            <SelectItem value="45">45 minutes</SelectItem>
                            <SelectItem value="60">60 minutes</SelectItem>
                            <SelectItem value="90">90 minutes</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>
                    </div>

                    <DialogFooter>
                      <Button variant="outline" onClick={() => setAddDialog(false)}>
                        Cancel
                      </Button>
                      <Button onClick={handleAddAvailability} disabled={!newAvailability.dayOfWeek || loading}>
                        {loading ? <Loader2 className="h-4 w-4 animate-spin mr-2" /> : null}
                        Add Availability
                      </Button>
                    </DialogFooter>
                  </DialogContent>
                </Dialog>

                <Button
                  variant="outline"
                  onClick={handleGenerateSlots}
                  disabled={
                    generating ||
                    availability.length === 0 ||
                    !hasCapacity(interviewers.find((i) => i.id === Number.parseInt(selectedInterviewer)) as Interviewer)
                  }
                  className="gap-2 bg-transparent"
                >
                  {generating ? <Loader2 className="h-4 w-4 animate-spin" /> : <RefreshCw className="h-4 w-4" />}
                  Generate Slots
                </Button>
              </div>
            )}
          </div>
        </CardContent>
      </Card>

      {/* Availability Schedule */}
      {selectedInterviewer && (
        <Card className="bg-card border-border">
          <CardHeader>
            <CardTitle className="text-base flex items-center gap-2">
              <Calendar className="h-4 w-4 text-primary" />
              Weekly Schedule for {getInterviewerName()}
            </CardTitle>
          </CardHeader>
          <CardContent>
            {loading && availability.length === 0 ? (
              <div className="flex items-center justify-center py-8">
                <Loader2 className="h-6 w-6 animate-spin text-primary" />
              </div>
            ) : availability.length === 0 ? (
              <div className="text-center py-8 text-muted-foreground">
                <Clock className="h-12 w-12 mx-auto mb-4 opacity-50" />
                <p>No availability configured yet.</p>
                <p className="text-sm">Click &quot;Add Availability&quot; to set up interview times.</p>
              </div>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                {DAYS_OF_WEEK.map((day) => {
                  const dayAvailability = availability.find((a) => a.dayOfWeek === day.value && a.active)

                  return (
                    <div
                      key={day.value}
                      className={`rounded-lg border p-4 ${
                        dayAvailability ? "border-primary/30 bg-primary/5" : "border-border bg-muted/30"
                      }`}
                    >
                      <div className="flex items-center justify-between mb-2">
                        <span className="font-medium">{day.label}</span>
                        {dayAvailability && (
                          <Button
                            variant="ghost"
                            size="icon"
                            className="h-6 w-6 text-muted-foreground hover:text-destructive"
                            onClick={() => setConfirmDeleteId(dayAvailability.id)}
                          >
                            <Trash2 className="h-3 w-3" />
                          </Button>
                        )}
                      </div>

                      {dayAvailability ? (
                        <div className="space-y-1 text-sm">
                          <div className="flex items-center gap-2 text-muted-foreground">
                            <Clock className="h-3 w-3" />
                            {dayAvailability.startTime} - {dayAvailability.endTime}
                          </div>
                          <Badge variant="secondary" className="text-xs">
                            {dayAvailability.slotDurationMinutes} min slots
                          </Badge>
                        </div>
                      ) : (
                        <p className="text-sm text-muted-foreground">Not available</p>
                      )}
                    </div>
                  )
                })}
              </div>
            )}
          </CardContent>
        </Card>
      )}

      <Dialog open={confirmDeleteId !== null} onOpenChange={(open) => !open && setConfirmDeleteId(null)}>
        <DialogContent className="bg-card border-border">
          <DialogHeader>
            <DialogTitle>Remove availability?</DialogTitle>
            <DialogDescription>
              Removing this weekly availability may impact existing or future interview slots. Do you want to continue?
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" onClick={() => setConfirmDeleteId(null)}>
              Cancel
            </Button>
            <Button
              variant="destructive"
              onClick={() => confirmDeleteId && handleDeleteAvailability(confirmDeleteId)}
              disabled={loading}
            >
              {loading ? <Loader2 className="h-4 w-4 animate-spin mr-2" /> : null}
              Remove
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
