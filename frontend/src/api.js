/**
 * PaiCLI Runtime API 客户端
 * 封装三个接口：建线程、发消息、轮询事件
 */

// 从 localStorage 读取配置，初始默认值
let config = {
  baseUrl: localStorage.getItem('paicli_url') || 'http://localhost:8080',
  apiKey:  localStorage.getItem('paicli_key') || ''
}

export function setConfig(baseUrl, apiKey) {
  config.baseUrl = baseUrl.replace(/\/$/, '')
  config.apiKey  = apiKey
  localStorage.setItem('paicli_url', config.baseUrl)
  localStorage.setItem('paicli_key', config.apiKey)
}

export function getConfig() {
  return { ...config }
}

/** 通用请求，带认证头 */
async function request(method, path, body) {
  const res = await fetch(config.baseUrl + path, {
    method,
    headers: {
      'Content-Type': 'application/json',
      'X-PaiCLI-API-Key': config.apiKey
    },
    body: body ? JSON.stringify(body) : undefined
  })
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: res.statusText }))
    throw new Error(err.error || `HTTP ${res.status}`)
  }
  return res
}

/** 创建新会话线程，返回 threadId */
export async function createThread() {
  const res = await request('POST', '/v1/threads')
  const data = await res.json()
  return data.id
}

/** 发送一条用户消息，返回 turnId */
export async function sendTurn(threadId, input) {
  const res = await request('POST', `/v1/threads/${threadId}/turns`, { input })
  const data = await res.json()
  return data.id
}

/**
 * 拉取线程事件列表（轮询模式）
 * @param {string} threadId
 * @param {number} after  只拉 seq > after 的事件
 * @returns {Promise<Array<{id, type, data}>>}
 */
export async function fetchEvents(threadId, after = 0) {
  const res = await request('GET', `/v1/threads/${threadId}/events?after=${after}`)
  const text = await res.text()
  return parseSse(text)
}

/** 解析 text/event-stream 格式 */
function parseSse(text) {
  const events = []
  let cur = {}
  for (const line of text.split('\n')) {
    if (line.startsWith('id:'))    cur.seq  = parseInt(line.slice(3).trim(), 10)
    else if (line.startsWith('event:')) cur.type = line.slice(6).trim()
    else if (line.startsWith('data:'))  cur.data = line.slice(5).trim()
    else if (line === '' && cur.type) { events.push({ ...cur }); cur = {} }
  }
  return events
}
