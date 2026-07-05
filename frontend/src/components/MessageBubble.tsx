import { useEffect, useRef } from 'react'
import { marked } from 'marked'
import hljs from 'highlight.js'
import type { ChatMessage } from '../types/runtime'

type MessageBubbleProps = {
  message: ChatMessage
}

export function MessageBubble({ message }: MessageBubbleProps) {
  const contentRef = useRef<HTMLDivElement>(null)
  const html =
    message.role === 'assistant'
      ? marked.parse(message.content || (message.streaming ? 'Thinking...' : '')) as string
      : escapeHtml(message.content)

  useEffect(() => {
    contentRef.current?.querySelectorAll('pre code').forEach((block) => {
      hljs.highlightElement(block as HTMLElement)
    })
  }, [html])

  return (
    <article className={`message ${message.role}`}>
      <div className="message-meta">
        <span>{message.role}</span>
        {message.streaming && <small>streaming</small>}
        {message.error && <small className="error-text">{message.error}</small>}
      </div>
      <div className="message-content" dangerouslySetInnerHTML={{ __html: html }} ref={contentRef} />
    </article>
  )
}

function escapeHtml(value: string) {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
    .replace(/\n/g, '<br />')
}
