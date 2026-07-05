export type RuntimeStatus = 'disconnected' | 'connecting' | 'idle' | 'running' | 'failed'

export type RuntimeConfig = {
  baseUrl: string
  apiKey: string
}

export type RuntimeThread = {
  id: string
  object?: string
}

export type RuntimeTurn = {
  id: string
  object?: string
  status?: string
}

export type RuntimeEvent = {
  seq: number
  type: string
  data: unknown
}

export type ToolCall = {
  id: string
  name: string
  args: unknown
  status: 'running' | 'completed' | 'failed'
  result?: unknown
}

export type ChatMessage = {
  id: string
  role: 'user' | 'assistant' | 'system'
  content: string
  streaming?: boolean
  error?: string | null
  toolCalls?: ToolCall[]
}

export type ChatSession = {
  id: string
  threadId: string
  title: string
  lastSeq: number
  busy: boolean
  messages: ChatMessage[]
  events: RuntimeEvent[]
}
