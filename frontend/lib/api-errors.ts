export function formatApiError(error: unknown, fallback: string): string {
  if (!error) return fallback

  const asError = error as Error
  const raw = asError?.message ?? ""

  // Try to parse API error payloads we wrapped in handleResponse
  try {
    const parsed = JSON.parse(raw)
    if (parsed?.message) {
      return parsed.message as string
    }
    if (parsed?.errors && typeof parsed.errors === "object") {
      const first = Object.values(parsed.errors)[0]
      if (typeof first === "string") return first
    }
    if (parsed?.errorCode === "DUPLICATE_EMAIL") {
      return "An account with this email already exists. Please use a different email."
    }
  } catch {
    // ignore parsing failures
  }

  // Fallback to raw text if present
  if (raw && raw !== "[object Object]") return raw
  return fallback
}

