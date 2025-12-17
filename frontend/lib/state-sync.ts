type ResourceType = "candidates" | "interviewers" | "availability" | "slots"

type Listener = () => void

// Simple in-memory event bus for intra-tab communication
const listeners: Partial<Record<ResourceType, Set<Listener>>> = {}

const STORAGE_KEY_PREFIX = "interview-scheduler:update:"

export function subscribe(resource: ResourceType, listener: Listener) {
  if (!listeners[resource]) {
    listeners[resource] = new Set()
  }
  listeners[resource]!.add(listener)

  return () => {
    listeners[resource]!.delete(listener)
  }
}

export function broadcast(resource: ResourceType) {
  // Notify in the current tab
  listeners[resource]?.forEach((listener) => {
    try {
      listener()
    } catch (e) {
      console.error("State sync listener failed", e)
    }
  })

  // Notify other tabs via localStorage
  try {
    const key = `${STORAGE_KEY_PREFIX}${resource}`
    const payload = {
      resource,
      ts: Date.now(),
    }
    window.localStorage.setItem(key, JSON.stringify(payload))
  } catch (e) {
    // localStorage might be unavailable; fail silently
    console.warn("State sync broadcast failed", e)
  }
}

// Global storage listener so all subscribers in this tab react to updates from other tabs
if (typeof window !== "undefined") {
  window.addEventListener("storage", (event) => {
    if (!event.key || !event.key.startsWith(STORAGE_KEY_PREFIX)) return

    const resource = event.key.replace(STORAGE_KEY_PREFIX, "") as ResourceType
    listeners[resource]?.forEach((listener) => {
      try {
        listener()
      } catch (e) {
        console.error("State sync listener failed", e)
      }
    })
  })
}


