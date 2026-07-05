import type { RuntimeConfig, RuntimeEvent, RuntimeThread, RuntimeTurn } from '../types/runtime'

const CONFIG_KEY = 'paicli_runtime_config'

let config: RuntimeConfig = loadRuntimeConfig()

export function loadRuntimeConfig(): RuntimeConfig {
  try {
    const raw = localStorage.getItem(CONFIG_KEY)
    if (!raw) return { baseUrl: '', apiKey: '' }
    const parsed = JSON.parse(raw) as RuntimeConfig
    return {
      baseUrl: parsed.baseUrl || '',
      apiKey: parsed.apiKey || ''
    }
  } catch {
    return { baseUrl: '', apiKey: '' }
  }
}

export function setRuntimeConfig(next: RuntimeConfig) {
  config = {
    baseUrl: normalizeBaseUrl(next.baseUrl),
    apiKey: next.apiKey.trim()
  }
  localStorage.setItem(CONFIG_KEY, JSON.stringify(config))
}

export function getRuntimeConfig(): RuntimeConfig {
  return { ...config }
}

export async function createThread(): Promise<RuntimeThread> {
  return requestJson<RuntimeThread>('POST', '/v1/threads')
}

export async function sendTurn(threadId: string, input: string): Promise<RuntimeTurn> {
  return requestJson<RuntimeTurn>('POST', `/v1/threads/${encodeURIComponent(threadId)}/turns`, { input })
}

export async function fetchEvents(threadId: string, after: number): Promise<RuntimeEvent[]> {
  const text = await requestText('GET', `/v1/threads/${encodeURIComponent(threadId)}/events?after=${after}`)
  return parseSse(text)
}

async function requestJson<T>(method: string, path: string, body?: unknown): Promise<T> {
  const text = await requestText(method, path, body)
  return JSON.parse(text) as T
}

async function requestText(method: string, path: string, body?: unknown): Promise<string> {
  const response = await fetch(config.baseUrl + path, {
    method,
    headers: {
      'Content-Type': 'application/json',
      'X-PaiCLI-API-Key': config.apiKey
    },
    body: body === undefined ? undefined : JSON.stringify(body)
  })

  const text = await response.text()
  if (!response.ok) {
    throw new Error(errorMessageFromResponse(response.status, text))
  }
  return text
}

function parseSse(text: string): RuntimeEvent[] {
  const events: RuntimeEvent[] = []
  let seq = 0
  let type = ''
  let dataLines: string[] = []

  const flush = () => {
    if (!type) return
    const rawData = dataLines.join('\n')
    events.push({
      seq,
      type,
      data: parseEventData(rawData)
    })
    seq = 0
    type = ''
    dataLines = []
  }

  for (const rawLine of text.split(/\r?\n/)) {
    const line = rawLine.trimEnd()
    if (line === '') {
      flush()
      continue
    }
    if (line.startsWith('id:')) seq = Number.parseInt(line.slice(3).trim(), 10) || 0
    else if (line.startsWith('event:')) type = line.slice(6).trim()
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).trimStart())
  }
  flush()
  return events
}

function parseEventData(raw: string): unknown {
  if (!raw) return {}
  try {
    return JSON.parse(raw)
  } catch {
    return raw
  }
}

function errorMessageFromResponse(status: number, text: string) {
  try {
    const parsed = JSON.parse(text) as { error?: string }
    if (parsed.error) return `HTTP ${status}: ${parsed.error}`
  } catch {
    // Fall through to the raw response text.
  }
  return text ? `HTTP ${status}: ${text}` : `HTTP ${status}`
}

function normalizeBaseUrl(value: string) {
  const trimmed = value.trim()
  if (!trimmed || trimmed === '/') return ''
  return trimmed.replace(/\/$/, '')
}
