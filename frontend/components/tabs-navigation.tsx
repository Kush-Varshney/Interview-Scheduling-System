"use client"

import { useState } from "react"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { InterviewerManagement } from "@/components/interviewer-management"
import { CandidateManagement } from "@/components/candidate-management"
import { SlotBooking } from "@/components/slot-booking"
import { AvailabilityCalendar } from "@/components/availability-calendar"
import { Users, UserCheck, Calendar, Clock } from "lucide-react"

export function TabsNavigation() {
  const [activeTab, setActiveTab] = useState("slots")

  return (
    <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
      <TabsList className="grid w-full grid-cols-4 lg:w-auto lg:inline-flex">
        <TabsTrigger value="slots" className="flex items-center gap-2">
          <Calendar className="h-4 w-4" />
          <span className="hidden sm:inline">Available Slots</span>
          <span className="sm:hidden">Slots</span>
        </TabsTrigger>
        <TabsTrigger value="availability" className="flex items-center gap-2">
          <Clock className="h-4 w-4" />
          <span className="hidden sm:inline">Availability</span>
          <span className="sm:hidden">Schedule</span>
        </TabsTrigger>
        <TabsTrigger value="interviewers" className="flex items-center gap-2">
          <Users className="h-4 w-4" />
          <span className="hidden sm:inline">Interviewers</span>
          <span className="sm:hidden">Team</span>
        </TabsTrigger>
        <TabsTrigger value="candidates" className="flex items-center gap-2">
          <UserCheck className="h-4 w-4" />
          <span className="hidden sm:inline">Candidates</span>
          <span className="sm:hidden">Candidates</span>
        </TabsTrigger>
      </TabsList>

      <TabsContent value="slots">
        <SlotBooking />
      </TabsContent>

      <TabsContent value="availability">
        <AvailabilityCalendar />
      </TabsContent>

      <TabsContent value="interviewers">
        <InterviewerManagement />
      </TabsContent>

      <TabsContent value="candidates">
        <CandidateManagement />
      </TabsContent>
    </Tabs>
  )
}
