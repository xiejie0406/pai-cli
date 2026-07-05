import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { createThread, getRuntimeConfig, sendTurn, setRuntimeConfig } from './api/runtime'
import { ChatView } from './components/ChatView'
import { ConnectPanel } from './components/ConnectPanel'
import { EventTimeline } from './components/EventTimeline'
import { Sidebar } from './components/Sidebar'
import { StatusBar } from './components/StatusBar'
import { useRuntimeEvents } from './hooks/useRuntimeEvents'
import { useUiStore } from './store/ui'
import type { ChatMessage, ChatSession, RuntimeConfig, RuntimeEvent } from './types/runtime'

function App() {
  const initialRuntimeConfig = getRuntimeConfig()
  if (isProviderApiUrl(initialRuntimeConfig.baseUrl)) initialRuntimeConfig.baseUrl = ''
  if (!initialRuntimeConfig.apiKey) initialRuntimeConfig.apiKey = 'test'

  const [connected, setConnected] = useState(false)
  const [connectError, setConnectError] = useState<string | null>(null)
  const [sessions, setSessions] = useState<ChatSession[]>([])
  const streamQueuesRef = useRef<Record<string, string[]>>({})
  const streamTimersRef = useRef<Record<string, number>>({})
  const pendingCompletionRef = useRef<Record<string, boolean>>({})
  const activeSessionId = useUiStore((state) => state.activeSessionId)
  const setActiveSessionId = useUiStore((state) => state.setActiveSessionId)
  const runtimeStatus = useUiStore((state) => state.runtimeStatus)
  const setRuntimeStatus = useUiStore((state) => state.setRuntimeStatus)

  const activeSession = useMemo(
    () => sessions.find((session) => session.id === activeSessionId) || null,
    [activeSessionId, sessions]
  )

  const addSession = useCallback(async () => {
    const thread = await createThread()
    const session: ChatSession = {
      id: `session_${Date.now()}_${Math.random().toString(16).slice(2)}`,
      threadId: thread.id,
      title: `新会话 ${sessions.length + 1}`,
      lastSeq: 0,
      busy: false,
      messages: [],
      events: []
    }
    setSessions((current) => [session, ...current])
    setActiveSessionId(session.id)
    return session
  }, [sessions.length, setActiveSessionId])

  const connect = useCallback(
    async (config: RuntimeConfig) => {
      setConnectError(null)
      setRuntimeStatus('connecting')
      try {
        const validationError = validateRuntimeConfig(config)
        if (validationError) {
          throw new Error(validationError)
        }
        setRuntimeConfig(config)
        await addSession()
        setConnected(true)
        setRuntimeStatus('idle')
      } catch (error) {
        setRuntimeStatus('failed')
        setConnectError(error instanceof Error ? error.message : String(error))
      }
    },
    [addSession, setRuntimeStatus]
  )

  const newSession = useCallback(async () => {
    setRuntimeStatus('connecting')
    try {
      await addSession()
      setRuntimeStatus('idle')
    } catch (error) {
      setRuntimeStatus('failed')
      setConnectError(error instanceof Error ? error.message : String(error))
    }
  }, [addSession, setRuntimeStatus])

  const sendMessage = useCallback(
    async (text: string) => {
      if (!activeSession || activeSession.busy) return

      const userMessage: ChatMessage = {
        id: `msg_${Date.now()}_user`,
        role: 'user',
        content: text
      }
      const assistantMessage: ChatMessage = {
        id: `msg_${Date.now()}_assistant`,
        role: 'assistant',
        content: '',
        streaming: true
      }

      setRuntimeStatus('running')
      setSessions((current) =>
        current.map((session) => {
          if (session.id !== activeSession.id) return session
          return {
            ...session,
            title: session.messages.length === 0 ? titleFrom(text) : session.title,
            busy: true,
            messages: [...session.messages, userMessage, assistantMessage]
          }
        })
      )

      try {
        await sendTurn(activeSession.threadId, text)
      } catch (error) {
        const message = error instanceof Error ? error.message : String(error)
        setRuntimeStatus('failed')
        setSessions((current) =>
          current.map((session) => {
            if (session.id !== activeSession.id) return session
            return {
              ...session,
              busy: false,
              messages: session.messages.map((item) =>
                item.id === assistantMessage.id
                  ? { ...item, content: `发送失败：${message}`, streaming: false, error: message }
                  : item
              )
            }
          })
        )
      }
    },
    [activeSession, setRuntimeStatus]
  )

  const handleEvents = useCallback(
    (events: RuntimeEvent[]) => {
      if (!activeSessionId) return

      setSessions((current) =>
        current.map((session) => {
          if (session.id !== activeSessionId) return session
          return applyEventsToSession(session, events)
        })
      )

      if (events.some((event) => event.type === 'turn.failed')) setRuntimeStatus('failed')
      else if (events.some((event) => event.type === 'turn.completed')) {
        const sessionId = activeSessionId
        if (streamQueuesRef.current[sessionId]?.length || streamTimersRef.current[sessionId] !== undefined) {
          pendingCompletionRef.current[sessionId] = true
        } else {
          setSessions((current) =>
            current.map((session) =>
              session.id === sessionId
                ? { ...session, busy: false, messages: stopStreaming(session.messages) }
                : session
            )
          )
          setRuntimeStatus('idle')
        }
      }
    },
    [activeSessionId, setRuntimeStatus]
  )

  const enqueueAssistantContent = useCallback(
    (sessionId: string, content: string) => {
      const visibleContent = stripThinking(content)
      if (!visibleContent) return
      const chunks = chunkText(visibleContent)
      streamQueuesRef.current[sessionId] = [...(streamQueuesRef.current[sessionId] || []), ...chunks]

      if (streamTimersRef.current[sessionId] !== undefined) return

      const tick = () => {
        const nextChunk = streamQueuesRef.current[sessionId]?.shift()
        if (nextChunk) {
          setSessions((current) =>
            current.map((session) =>
              session.id === sessionId
                ? { ...session, messages: appendAssistantContent(session.messages, nextChunk) }
                : session
            )
          )
          streamTimersRef.current[sessionId] = window.setTimeout(tick, 18)
          return
        }

        window.clearTimeout(streamTimersRef.current[sessionId])
        delete streamTimersRef.current[sessionId]

        if (pendingCompletionRef.current[sessionId]) {
          delete pendingCompletionRef.current[sessionId]
          setSessions((current) =>
            current.map((session) =>
              session.id === sessionId
                ? { ...session, busy: false, messages: stopStreaming(session.messages) }
                : session
            )
          )
          setRuntimeStatus('idle')
        }
      }

      streamTimersRef.current[sessionId] = window.setTimeout(tick, 0)
    },
    [setRuntimeStatus]
  )

  const handlePollingError = useCallback(
    (error: Error) => {
      if (!activeSessionId) return
      setRuntimeStatus('failed')
      setSessions((current) =>
        current.map((session) => {
          if (session.id !== activeSessionId) return session
          return {
            ...session,
            busy: false,
            messages: stopStreamingWithError(session.messages, `轮询失败：${error.message}`)
          }
        })
      )
    },
    [activeSessionId, setRuntimeStatus]
  )

  useRuntimeEvents({
    enabled: Boolean(activeSession?.busy),
    threadId: activeSession?.threadId || null,
    after: activeSession?.lastSeq || 0,
    onEvents: (events) => {
      if (activeSessionId) {
        for (const event of events) {
          if (event.type === 'message.delta') enqueueAssistantContent(activeSessionId, contentFromEvent(event))
        }
      }
      handleEvents(events)
    },
    onError: handlePollingError
  })

  useEffect(() => {
    return () => {
      Object.values(streamTimersRef.current).forEach((timer) => window.clearTimeout(timer))
    }
  }, [])

  if (!connected) {
    return (
      <ConnectPanel
        connecting={runtimeStatus === 'connecting'}
        error={connectError}
        initialConfig={initialRuntimeConfig}
        onConnect={connect}
      />
    )
  }

  return (
    <div className="app-shell">
      <Sidebar
        activeSessionId={activeSessionId}
        onNewSession={newSession}
        onSelectSession={setActiveSessionId}
        sessions={sessions}
      />
      <section className="workspace">
        <ChatView onSend={sendMessage} session={activeSession} />
        <StatusBar session={activeSession} status={runtimeStatus} />
      </section>
      <EventTimeline events={activeSession?.events || []} />
    </div>
  )
}

function applyEventsToSession(session: ChatSession, events: RuntimeEvent[]): ChatSession {
  let next = {
    ...session,
    events: [...session.events, ...events],
    lastSeq: Math.max(session.lastSeq, ...events.map((event) => event.seq))
  }

  for (const event of events) {
    if (event.type === 'message.delta') {
      next = { ...next }
    }
    if (event.type === 'turn.completed') {
      next = { ...next }
    }
    if (event.type === 'turn.failed') {
      const error = errorFromEvent(event)
      next = {
        ...next,
        busy: false,
        messages: stopStreamingWithError(next.messages, error)
      }
    }
  }

  return next
}

function appendAssistantContent(messages: ChatMessage[], content: string) {
  if (!content) return messages
  const index = lastAssistantIndex(messages)
  if (index === -1) return messages
  return messages.map((message, currentIndex) =>
    currentIndex === index ? { ...message, content: message.content + content } : message
  )
}

function stopStreaming(messages: ChatMessage[]) {
  const index = lastAssistantIndex(messages)
  if (index === -1) return messages
  return messages.map((message, currentIndex) =>
    currentIndex === index
      ? {
          ...message,
          content: message.content || '本轮执行已完成，但 Runtime API 没有返回可展示的正文。',
          streaming: false
        }
      : message
  )
}

function stopStreamingWithError(messages: ChatMessage[], error: string) {
  const index = lastAssistantIndex(messages)
  if (index === -1) return messages
  return messages.map((message, currentIndex) =>
    currentIndex === index
      ? {
          ...message,
          content: message.content || error,
          streaming: false,
          error
        }
      : message
  )
}

function lastAssistantIndex(messages: ChatMessage[]) {
  for (let i = messages.length - 1; i >= 0; i--) {
    if (messages[i].role === 'assistant') return i
  }
  return -1
}

function contentFromEvent(event: RuntimeEvent) {
  if (isRecord(event.data) && typeof event.data.content === 'string') return event.data.content
  return ''
}

function errorFromEvent(event: RuntimeEvent) {
  if (isRecord(event.data) && typeof event.data.error === 'string') return event.data.error
  return '执行失败'
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}

function titleFrom(text: string) {
  return text.length > 24 ? `${text.slice(0, 24)}...` : text
}

function stripThinking(content: string) {
  return content.replace(/<think>[\s\S]*?<\/think>/gi, '').trimStart()
}

function chunkText(content: string) {
  const chunks: string[] = []
  let index = 0
  while (index < content.length) {
    const nextPunctuation = content.slice(index).search(/[\n。！？.!?]/)
    const naturalSize = nextPunctuation >= 0 && nextPunctuation <= 18 ? nextPunctuation + 1 : 18
    chunks.push(content.slice(index, index + naturalSize))
    index += naturalSize
  }
  return chunks
}

function validateRuntimeConfig(config: RuntimeConfig) {
  const value = config.baseUrl.trim().toLowerCase()
  if (!value) return null

  const providerHosts = ['api.minimaxi.com', 'api.openai.com', 'api.anthropic.com', 'api.deepseek.com']
  if (isProviderApiUrl(value)) {
    return 'Runtime API URL 应填写 PaiCLI 本地地址，例如留空使用代理，或填写 http://localhost:8080。这里不能填写模型厂商 API 地址。'
  }

  return null
}

function isProviderApiUrl(value: string) {
  const normalized = value.trim().toLowerCase()
  const providerHosts = ['api.minimaxi.com', 'api.openai.com', 'api.anthropic.com', 'api.deepseek.com']
  return providerHosts.some((host) => normalized.includes(host))
}

export default App
