import type { ChatSession } from '../types/runtime'

type SidebarProps = {
  sessions: ChatSession[]
  activeSessionId: string | null
  onNewSession: () => void
  onSelectSession: (id: string) => void
}

export function Sidebar({ sessions, activeSessionId, onNewSession, onSelectSession }: SidebarProps) {
  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <div>
          <p className="eyebrow">Workspace</p>
          <h2>Sessions</h2>
        </div>
        <button className="icon-button" onClick={onNewSession} title="New session" type="button">
          +
        </button>
      </div>

      <div className="session-list">
        {sessions.map((session) => (
          <button
            className={`session-item ${session.id === activeSessionId ? 'active' : ''}`}
            key={session.id}
            onClick={() => onSelectSession(session.id)}
            type="button"
          >
            <span>{session.title}</span>
            <small>{session.busy ? 'running' : `${session.events.length} events`}</small>
          </button>
        ))}
      </div>
    </aside>
  )
}
