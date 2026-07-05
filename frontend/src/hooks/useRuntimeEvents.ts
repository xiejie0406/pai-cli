import { useEffect } from 'react'
import { fetchEvents } from '../api/runtime'
import type { RuntimeEvent } from '../types/runtime'

type UseRuntimeEventsOptions = {
  enabled: boolean
  threadId: string | null
  after: number
  onEvents: (events: RuntimeEvent[]) => void
  onError: (error: Error) => void
}

export function useRuntimeEvents({ enabled, threadId, after, onEvents, onError }: UseRuntimeEventsOptions) {
  useEffect(() => {
    if (!enabled || !threadId) return

    let canceled = false
    let timer: number | undefined

    const poll = async () => {
      try {
        const events = await fetchEvents(threadId, after)
        if (!canceled && events.length > 0) onEvents(events)
      } catch (error) {
        if (!canceled) onError(error instanceof Error ? error : new Error(String(error)))
      } finally {
        if (!canceled) timer = window.setTimeout(poll, 650)
      }
    }

    timer = window.setTimeout(poll, 0)
    return () => {
      canceled = true
      if (timer !== undefined) window.clearTimeout(timer)
    }
  }, [after, enabled, onError, onEvents, threadId])
}
