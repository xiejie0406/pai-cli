import type { RuntimeEvent } from '../types/runtime'

type EventTimelineProps = {
  events: RuntimeEvent[]
}

export function EventTimeline({ events }: EventTimelineProps) {
  return (
    <aside className="event-panel">
      <div className="panel-header">
        <p className="eyebrow">Runtime</p>
        <h2>Events</h2>
      </div>

      <div className="event-list">
        {events.length === 0 ? (
          <p className="muted">暂无事件。</p>
        ) : (
          events.map((event) => (
            <details className="event-item" key={`${event.seq}-${event.type}`} open={event.type === 'turn.failed'}>
              <summary>
                <span>#{event.seq}</span>
                <strong>{event.type}</strong>
              </summary>
              <pre>{formatData(event.data)}</pre>
            </details>
          ))
        )}
      </div>
    </aside>
  )
}

function formatData(data: unknown) {
  if (typeof data === 'string') return data
  return JSON.stringify(data, null, 2)
}
