import type { ChatSession, RuntimeStatus } from '../types/runtime'

type StatusBarProps = {
  status: RuntimeStatus
  session: ChatSession | null
}

export function StatusBar({ status, session }: StatusBarProps) {
  return (
    <div className="status-bar">
      <span className={`status-dot ${status}`} />
      <span>{status}</span>
      {session && (
        <>
          <span className="divider" />
          <span>thread: {session.threadId}</span>
          <span className="divider" />
          <span>last seq: {session.lastSeq}</span>
        </>
      )}
    </div>
  )
}
