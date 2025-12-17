"use client"

import { Header } from "@/components/header"
import { TabsNavigation } from "@/components/tabs-navigation"

export default function Home() {
  return (
    <div className="min-h-screen bg-background">
      <Header />
      <main className="container mx-auto px-4 py-8">
        <TabsNavigation />
      </main>
    </div>
  )
}
