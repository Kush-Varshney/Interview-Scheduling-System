"use client"

import { useState, useEffect, useCallback } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu"
import { Plus, MoreHorizontal, Trash2, Power, Loader2, Users, Search } from "lucide-react"
import { useToast } from "@/hooks/use-toast"
import { useDebounce } from "@/hooks/use-debounce"
import { getInterviewers, createInterviewer, updateInterviewerStatus, updateMaxInterviews, deleteInterviewer } from "@/lib/api"
import { formatApiError } from "@/lib/api-errors"
import type { Interviewer } from "@/lib/mock-data"
import { subscribe, broadcast } from "@/lib/state-sync"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog"

export function InterviewerManagement() {
  const [interviewers, setInterviewers] = useState<Interviewer[]>([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [searchTerm, setSearchTerm] = useState("")
  const [addDialog, setAddDialog] = useState(false)
  const [newInterviewer, setNewInterviewer] = useState({
    name: "",
    email: "",
    department: "",
    maxInterviewsPerWeek: "10",
  })
  const { toast } = useToast()

  const debouncedSearch = useDebounce(searchTerm, 300)

  const loadInterviewers = useCallback(async () => {
    setLoading(true)
    try {
      const data = await getInterviewers()
      setInterviewers(data)
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load interviewers",
        variant: "destructive",
      })
    } finally {
      setLoading(false)
    }
  }, [toast])

  useEffect(() => {
    loadInterviewers()

    const unsubscribe = subscribe("interviewers", () => {
      loadInterviewers()
    })

    return () => {
      unsubscribe()
    }
  }, [loadInterviewers])

  const filteredInterviewers = interviewers.filter(
    (interviewer) =>
      interviewer.name.toLowerCase().includes(debouncedSearch.toLowerCase()) ||
      interviewer.email.toLowerCase().includes(debouncedSearch.toLowerCase()) ||
      interviewer.department?.toLowerCase().includes(debouncedSearch.toLowerCase()),
  )

  const handleAddInterviewer = async () => {
    if (!newInterviewer.name || !newInterviewer.email) return

    setSaving(true)
    try {
      const newEntry = await createInterviewer({
        name: newInterviewer.name,
        email: newInterviewer.email,
        department: newInterviewer.department || null,
        maxInterviewsPerWeek: Number.parseInt(newInterviewer.maxInterviewsPerWeek),
      })

      setInterviewers((prev) => [...prev, newEntry])
      setAddDialog(false)
      setNewInterviewer({ name: "", email: "", department: "", maxInterviewsPerWeek: "10" })

      toast({
        title: "Interviewer Added",
        description: `${newEntry.name} has been added to the system.`,
      })
      broadcast("interviewers")
    } catch (error) {
      toast({
        title: "Error",
        description: formatApiError(error, "Failed to create interviewer"),
        variant: "destructive",
      })
    } finally {
      setSaving(false)
    }
  }

  const handleToggleActive = async (id: number) => {
    const current = interviewers.find((i) => i.id === id)
    if (!current) return

    const nextActive = !current.active

    // Optimistic UI update
    setInterviewers((prev) => prev.map((i) => (i.id === id ? { ...i, active: nextActive } : i)))

    try {
      const updated = await updateInterviewerStatus(id, nextActive)
      setInterviewers((prev) => prev.map((i) => (i.id === id ? updated : i)))

      toast({
        title: updated.active ? "Interviewer Activated" : "Interviewer Deactivated",
        description: `${updated.name} has been ${updated.active ? "activated" : "deactivated"}.`,
      })
      broadcast("interviewers")
    } catch (error) {
      // Revert on failure
      setInterviewers((prev) => prev.map((i) => (i.id === id ? current : i)))
      toast({
        title: "Error",
        description: "Failed to update interviewer status",
        variant: "destructive",
      })
    }
  }

  const handleDelete = async (id: number) => {
    const interviewer = interviewers.find((i) => i.id === id)
    if (!interviewer) return

    // Optimistic removal
    setInterviewers((prev) => prev.filter((i) => i.id !== id))
    try {
      await deleteInterviewer(id)
      toast({
        title: "Interviewer Deleted",
        description: `${interviewer.name} has been removed from the system.`,
      })
      broadcast("interviewers")
    } catch (error) {
      setInterviewers((prev) => [...prev, interviewer].sort((a, b) => a.id - b.id))
      toast({
        title: "Error",
        description: "Failed to delete interviewer. Please try again.",
        variant: "destructive",
      })
    }
  }

  const handleUpdateMaxInterviews = async (id: number) => {
    const interviewer = interviewers.find((i) => i.id === id)
    if (!interviewer) return

    const current = interviewer.maxInterviewsPerWeek
    const input = window.prompt("Set maximum interviews per week", String(current))
    if (!input) return

    const next = Number.parseInt(input)
    if (!Number.isFinite(next) || next <= 0) {
      toast({
        title: "Invalid value",
        description: "Please enter a positive number.",
        variant: "destructive",
      })
      return
    }

    // Optimistic update
    setInterviewers((prev) => prev.map((i) => (i.id === id ? { ...i, maxInterviewsPerWeek: next } : i)))
    try {
      const updated = await updateMaxInterviews(id, next)
      setInterviewers((prev) => prev.map((i) => (i.id === id ? updated : i)))
      toast({
        title: "Limit Updated",
        description: `${updated.name}'s weekly interview limit is now ${updated.maxInterviewsPerWeek}.`,
      })
      broadcast("interviewers")
    } catch (error) {
      // Revert on error
      setInterviewers((prev) => prev.map((i) => (i.id === id ? interviewer : i)))
      toast({
        title: "Error",
        description: "Failed to update maximum interviews.",
        variant: "destructive",
      })
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <Card className="bg-card border-border">
        <CardHeader>
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div>
              <CardTitle className="text-lg flex items-center gap-2">
                <Users className="h-5 w-5" />
                Interviewer Management
              </CardTitle>
              <CardDescription>Manage interviewers and their weekly limits</CardDescription>
            </div>

            <Dialog open={addDialog} onOpenChange={setAddDialog}>
              <DialogTrigger asChild>
                <Button className="gap-2">
                  <Plus className="h-4 w-4" />
                  Add Interviewer
                </Button>
              </DialogTrigger>
              <DialogContent className="bg-card border-border">
                <DialogHeader>
                  <DialogTitle>Add New Interviewer</DialogTitle>
                  <DialogDescription>Add a new interviewer to the scheduling system</DialogDescription>
                </DialogHeader>

                <div className="space-y-4 py-4">
                  <div className="space-y-2">
                    <Label>Full Name *</Label>
                    <Input
                      placeholder="John Smith"
                      value={newInterviewer.name}
                      onChange={(e) => setNewInterviewer((prev) => ({ ...prev, name: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Email Address *</Label>
                    <Input
                      type="email"
                      placeholder="john@company.com"
                      value={newInterviewer.email}
                      onChange={(e) => setNewInterviewer((prev) => ({ ...prev, email: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Department</Label>
                    <Input
                      placeholder="Engineering"
                      value={newInterviewer.department}
                      onChange={(e) => setNewInterviewer((prev) => ({ ...prev, department: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Max Interviews Per Week</Label>
                    <Input
                      type="number"
                      min="1"
                      max="50"
                      value={newInterviewer.maxInterviewsPerWeek}
                      onChange={(e) => setNewInterviewer((prev) => ({ ...prev, maxInterviewsPerWeek: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>
                </div>

                <DialogFooter>
                  <Button variant="outline" onClick={() => setAddDialog(false)}>
                    Cancel
                  </Button>
                  <Button
                    onClick={handleAddInterviewer}
                    disabled={!newInterviewer.name || !newInterviewer.email || saving}
                  >
                    {saving ? <Loader2 className="h-4 w-4 animate-spin mr-2" /> : null}
                    Add Interviewer
                  </Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>
          </div>
        </CardHeader>
        <CardContent>
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Search by name, email, or department..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-10 bg-muted border-border"
            />
          </div>
        </CardContent>
      </Card>

      {/* Table */}
      <Card className="bg-card border-border">
        <CardContent className="p-0">
          {loading ? (
            <div className="flex items-center justify-center py-12">
              <Loader2 className="h-8 w-8 animate-spin text-primary" />
            </div>
          ) : (
            <div className="overflow-x-auto">
              <Table>
                <TableHeader>
                  <TableRow className="border-border hover:bg-transparent">
                    <TableHead>Name</TableHead>
                    <TableHead className="hidden sm:table-cell">Email</TableHead>
                    <TableHead className="hidden md:table-cell">Department</TableHead>
                    <TableHead className="text-center">Max/Week</TableHead>
                    <TableHead className="text-center">Status</TableHead>
                    <TableHead className="text-right">Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredInterviewers.map((interviewer) => (
                    <TableRow key={interviewer.id} className="border-border">
                      <TableCell>
                        <div>
                          <p className="font-medium">{interviewer.name}</p>
                          <p className="text-sm text-muted-foreground sm:hidden">{interviewer.email}</p>
                        </div>
                      </TableCell>
                      <TableCell className="hidden sm:table-cell text-muted-foreground">{interviewer.email}</TableCell>
                      <TableCell className="hidden md:table-cell">
                        {interviewer.department && <Badge variant="outline">{interviewer.department}</Badge>}
                      </TableCell>
                      <TableCell className="text-center">
                        <Badge variant="secondary">{interviewer.maxInterviewsPerWeek}</Badge>
                      </TableCell>
                      <TableCell className="text-center">
                        <Badge
                          variant={interviewer.active ? "default" : "destructive"}
                          className={interviewer.active ? "bg-accent" : ""}
                        >
                          {interviewer.active ? "Active" : "Inactive"}
                        </Badge>
                      </TableCell>
                      <TableCell className="text-right">
                        <DropdownMenu>
                          <DropdownMenuTrigger asChild>
                            <Button variant="ghost" size="icon">
                              <MoreHorizontal className="h-4 w-4" />
                            </Button>
                          </DropdownMenuTrigger>
                          <DropdownMenuContent align="end">
                            <DropdownMenuItem onClick={() => handleToggleActive(interviewer.id)}>
                              <Power className="h-4 w-4 mr-2" />
                              {interviewer.active ? "Deactivate" : "Activate"}
                            </DropdownMenuItem>
                            <DropdownMenuItem onClick={() => handleUpdateMaxInterviews(interviewer.id)}>
                              Max/Week...
                            </DropdownMenuItem>
                            <DropdownMenuItem onClick={() => handleDelete(interviewer.id)} className="text-destructive">
                              <Trash2 className="h-4 w-4 mr-2" />
                              Delete
                            </DropdownMenuItem>
                          </DropdownMenuContent>
                        </DropdownMenu>
                      </TableCell>
                    </TableRow>
                  ))}

                  {filteredInterviewers.length === 0 && (
                    <TableRow>
                      <TableCell colSpan={6} className="text-center py-8 text-muted-foreground">
                        {searchTerm ? "No interviewers found matching your search." : "No interviewers added yet."}
                      </TableCell>
                    </TableRow>
                  )}
                </TableBody>
              </Table>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
