import { FormEvent, useEffect, useRef, useState } from 'react'
import type { ChatSession } from '../types/runtime'
import { MessageBubble } from './MessageBubble'

type ChatViewProps = {
  session: ChatSession | null
  onSend: (message: string) => void
}

export function ChatView({ session, onSend }: ChatViewProps) {
  const [draft, setDraft] = useState('')
  const scrollRef = useRef<HTMLDivElement>(null)
  const messageScrollKey = session?.messages
    .map((message) => `${message.id}:${message.content.length}:${message.streaming ? '1' : '0'}`)
    .join('|')

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => {
      if (scrollRef.current) scrollRef.current.scrollTop = scrollRef.current.scrollHeight
    })
    return () => window.cancelAnimationFrame(frame)
  }, [messageScrollKey])

  const submit = (event: FormEvent) => {
    event.preventDefault()
    const text = draft.trim()
    if (!text || session?.busy) return
    onSend(text)
    setDraft('')
  }

  return (
    <main className="chat-panel">
      <header className="chat-header">
        <div>
          <p className="eyebrow">Chat</p>
          <h1>{session?.title || 'New session'}</h1>
        </div>
        <span className={`pill ${session?.busy ? 'running' : 'idle'}`}>
          {session?.busy ? 'Running' : 'Ready'}
        </span>
      </header>

      <div className="messages" ref={scrollRef}>
        {!session || session.messages.length === 0 ? (
          <div className="empty-state">
            <h2>开始一个 PaiCLI Web 会话</h2>
            <p>输入任务后，前端会提交 turn，并从 Runtime API 轮询事件回放。</p>
          </div>
        ) : (
          session.messages.map((message) => <MessageBubble key={message.id} message={message} />)
        )}
      </div>

      <form className="composer" onSubmit={submit}>
        <textarea
          disabled={!session || session.busy}
          onChange={(event) => setDraft(event.target.value)}
          onKeyDown={(event) => {
            if (event.key === 'Enter' && !event.shiftKey) {
              event.preventDefault()
              event.currentTarget.form?.requestSubmit()
            }
          }}
          placeholder="输入消息，Enter 发送，Shift+Enter 换行"
          rows={1}
          value={draft}
        />
        <button disabled={!session || session.busy || !draft.trim()} type="submit">
          Send
        </button>
      </form>
    </main>
  )
}
