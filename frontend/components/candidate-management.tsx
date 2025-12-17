"use client"

import { useState, useEffect, useCallback } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu"
import { Plus, MoreHorizontal, Trash2, Loader2, UserCheck, Search, Calendar } from "lucide-react"
import { useToast } from "@/hooks/use-toast"
import { useDebounce } from "@/hooks/use-debounce"
import type { Candidate } from "@/lib/mock-data"
import { getCandidates, createCandidate, deleteCandidate } from "@/lib/api"
import { formatApiError } from "@/lib/api-errors"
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

export function CandidateManagement() {
  const [candidates, setCandidates] = useState<Candidate[]>([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [searchTerm, setSearchTerm] = useState("")
  const [addDialog, setAddDialog] = useState(false)
  const [newCandidate, setNewCandidate] = useState({
    name: "",
    email: "",
    phone: "",
    position: "",
  })
  const { toast } = useToast()

  const debouncedSearch = useDebounce(searchTerm, 300)

  const loadCandidates = useCallback(async () => {
    setLoading(true)
    try {
      const data = await getCandidates()
      setCandidates(data)
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load candidates",
        variant: "destructive",
      })
    } finally {
      setLoading(false)
    }
  }, [toast])

  useEffect(() => {
    loadCandidates()

    // Listen for updates from other components/tabs
    const unsubscribe = subscribe("candidates", () => {
      loadCandidates()
    })

    return () => {
      unsubscribe()
    }
  }, [loadCandidates])

  const filteredCandidates = candidates.filter(
    (candidate) =>
      candidate.name.toLowerCase().includes(debouncedSearch.toLowerCase()) ||
      candidate.email.toLowerCase().includes(debouncedSearch.toLowerCase()) ||
      candidate.position?.toLowerCase().includes(debouncedSearch.toLowerCase()),
  )

  const handleAddCandidate = async () => {
    if (!newCandidate.name || !newCandidate.email) {
      toast({
        title: "Missing information",
        description: "Name and email are required to add a candidate.",
        variant: "destructive",
      })
      return
    }

    setSaving(true)
    try {
      const created = await createCandidate({
        name: newCandidate.name,
        email: newCandidate.email,
        phone: newCandidate.phone || null,
        position: newCandidate.position || null,
      })

      setCandidates((prev) => [...prev, created])
      setAddDialog(false)
      setNewCandidate({ name: "", email: "", phone: "", position: "" })

      toast({
        title: "Candidate Added",
        description: `${created.name} has been added to the system.`,
      })
      // Notify other views/tabs that candidates changed
      broadcast("candidates")
    } catch (error: any) {
      const description = formatApiError(error, "Failed to create candidate")
      toast({
        title: "Error",
        description,
        variant: "destructive",
      })
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (id: number) => {
    const candidate = candidates.find((c) => c.id === id)
    if (!candidate) return

    // Optimistic update
    setCandidates((prev) => prev.filter((c) => c.id !== id))
    try {
      await deleteCandidate(id)
      toast({
        title: "Candidate Deleted",
        description: `${candidate.name} has been removed from the system.`,
      })
      broadcast("candidates")
    } catch (error) {
      // Revert on failure
      setCandidates((prev) => [...prev, candidate].sort((a, b) => a.id - b.id))
      toast({
        title: "Error",
        description: formatApiError(error, "Failed to delete candidate. Please try again."),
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
                <UserCheck className="h-5 w-5" />
                Candidate Management
              </CardTitle>
              <CardDescription>Manage candidates and their interview bookings</CardDescription>
            </div>

            <Dialog open={addDialog} onOpenChange={setAddDialog}>
              <DialogTrigger asChild>
                <Button className="gap-2">
                  <Plus className="h-4 w-4" />
                  Add Candidate
                </Button>
              </DialogTrigger>
              <DialogContent className="bg-card border-border">
                <DialogHeader>
                  <DialogTitle>Add New Candidate</DialogTitle>
                  <DialogDescription>Add a new candidate for interview scheduling</DialogDescription>
                </DialogHeader>

                <div className="space-y-4 py-4">
                  <div className="space-y-2">
                    <Label>Full Name *</Label>
                    <Input
                      placeholder="Jane Doe"
                      value={newCandidate.name}
                      onChange={(e) => setNewCandidate((prev) => ({ ...prev, name: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Email Address *</Label>
                    <Input
                      type="email"
                      placeholder="jane@email.com"
                      value={newCandidate.email}
                      onChange={(e) => setNewCandidate((prev) => ({ ...prev, email: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Phone Number</Label>
                    <Input
                      type="tel"
                      placeholder="+1-555-0123"
                      value={newCandidate.phone}
                      onChange={(e) => setNewCandidate((prev) => ({ ...prev, phone: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Position</Label>
                    <Input
                      placeholder="Software Engineer"
                      value={newCandidate.position}
                      onChange={(e) => setNewCandidate((prev) => ({ ...prev, position: e.target.value }))}
                      className="bg-muted border-border"
                    />
                  </div>
                </div>

                <DialogFooter>
                  <Button variant="outline" onClick={() => setAddDialog(false)}>
                    Cancel
                  </Button>
                  <Button onClick={handleAddCandidate} disabled={!newCandidate.name || !newCandidate.email || saving}>
                    {saving ? <Loader2 className="h-4 w-4 animate-spin mr-2" /> : null}
                    Add Candidate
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
              placeholder="Search by name, email, or position..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-10 bg-muted border-border"
            />
          </div>
        </CardContent>
      </Card>

      {/* Stats */}
      <div className="grid gap-4 sm:grid-cols-3">
        <Card className="bg-card border-border">
          <CardContent className="pt-6">
            <div className="flex items-center gap-4">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10">
                <UserCheck className="h-5 w-5 text-primary" />
              </div>
              <div>
                <p className="text-2xl font-bold">{candidates.length}</p>
                <p className="text-sm text-muted-foreground">Total Candidates</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="bg-card border-border">
          <CardContent className="pt-6">
            <div className="flex items-center gap-4">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-accent/10">
                <Calendar className="h-5 w-5 text-accent" />
              </div>
              <div>
                <p className="text-2xl font-bold">{candidates.filter((c) => c.hasBookedSlot).length}</p>
                <p className="text-sm text-muted-foreground">Booked Interviews</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="bg-card border-border">
          <CardContent className="pt-6">
            <div className="flex items-center gap-4">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-muted">
                <UserCheck className="h-5 w-5 text-muted-foreground" />
              </div>
              <div>
                <p className="text-2xl font-bold">{candidates.filter((c) => !c.hasBookedSlot).length}</p>
                <p className="text-sm text-muted-foreground">Awaiting Booking</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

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
                    <TableHead className="hidden md:table-cell">Position</TableHead>
                    <TableHead className="hidden lg:table-cell">Phone</TableHead>
                    <TableHead className="text-center">Booking Status</TableHead>
                    <TableHead className="text-right">Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredCandidates.map((candidate) => (
                    <TableRow key={candidate.id} className="border-border">
                      <TableCell>
                        <div>
                          <p className="font-medium">{candidate.name}</p>
                          <p className="text-sm text-muted-foreground sm:hidden">{candidate.email}</p>
                        </div>
                      </TableCell>
                      <TableCell className="hidden sm:table-cell text-muted-foreground">{candidate.email}</TableCell>
                      <TableCell className="hidden md:table-cell">
                        {candidate.position && <Badge variant="outline">{candidate.position}</Badge>}
                      </TableCell>
                      <TableCell className="hidden lg:table-cell text-muted-foreground">
                        {candidate.phone || "-"}
                      </TableCell>
                      <TableCell className="text-center">
                        <Badge
                          variant={candidate.hasBookedSlot ? "default" : "secondary"}
                          className={candidate.hasBookedSlot ? "bg-accent" : ""}
                        >
                          {candidate.hasBookedSlot ? "Booked" : "Not Booked"}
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
                            <DropdownMenuItem onClick={() => handleDelete(candidate.id)} className="text-destructive">
                              <Trash2 className="h-4 w-4 mr-2" />
                              Delete
                            </DropdownMenuItem>
                          </DropdownMenuContent>
                        </DropdownMenu>
                      </TableCell>
                    </TableRow>
                  ))}

                  {filteredCandidates.length === 0 && (
                    <TableRow>
                      <TableCell colSpan={6} className="text-center py-8 text-muted-foreground">
                        {searchTerm ? "No candidates found matching your search." : "No candidates added yet."}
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
