<template>
  <!-- 配置面板（首次打开显示） -->
  <ConfigPanel v-if="!connected" @connect="onConnect" />

  <!-- 主界面 -->
  <div v-else class="layout">
    <!-- 左侧会话列表 -->
    <Sidebar
      :sessions="sessions"
      :active-id="activeId"
      @select="switchSession"
      @new="newSession"
    />

    <!-- 右侧聊天区 -->
    <ChatView
      :session="activeSession"
      :busy="busy"
      @send="handleSend"
    />
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import ConfigPanel from './components/ConfigPanel.vue'
import Sidebar from './components/Sidebar.vue'
import ChatView from './components/ChatView.vue'
import { setConfig, createThread, sendTurn, fetchEvents } from './api.js'

// ──────────────────────────────────────
// 状态
// ──────────────────────────────────────
const connected  = ref(false)
const sessions   = ref([])   // [{ id, threadId, title, messages }]
const activeId   = ref(null)
const busy       = ref(false)
let   pollTimer  = null
let   lastSeq    = 0

const activeSession = computed(() =>
  sessions.value.find(s => s.id === activeId.value)
)

// ──────────────────────────────────────
// 连接
// ──────────────────────────────────────
async function onConnect({ baseUrl, apiKey }) {
  setConfig(baseUrl, apiKey)
  try {
    await newSession()
    connected.value = true
  } catch (e) {
    alert('连接失败：' + e.message + '\n\n请确认 PaiCLI 已启动且 API Key 正确。')
  }
}

// ──────────────────────────────────────
// 会话管理
// ──────────────────────────────────────
async function newSession() {
  const threadId = await createThread()
  const session  = {
    id:       'sess_' + Date.now(),
    threadId,
    title:    '新对话 ' + (sessions.value.length + 1),
    messages: []
  }
  sessions.value.unshift(session)
  activeId.value  = session.id
  lastSeq         = 0
}

function switchSession(id) {
  if (busy.value) return
  activeId.value = id
  stopPoll()
}

// ──────────────────────────────────────
// 发送消息
// ──────────────────────────────────────
async function handleSend(text) {
  if (busy.value || !text.trim()) return
  const session = activeSession.value
  if (!session) return

  // 如果是第一条消息，用它做会话标题
  if (session.messages.length === 0) {
    session.title = text.length > 20 ? text.slice(0, 20) + '…' : text
  }

  // 追加用户消息
  session.messages.push({ role: 'user', content: text })

  // 追加 AI 占位气泡（流式填充）
  const aiMsg = { role: 'assistant', content: '', streaming: true }
  session.messages.push(aiMsg)

  busy.value = true
  lastSeq    = 0

  try {
    await sendTurn(session.threadId, text)
    startPoll(session, aiMsg)
  } catch (e) {
    aiMsg.content   = '❌ 发送失败：' + e.message
    aiMsg.streaming = false
    busy.value      = false
  }
}

// ──────────────────────────────────────
// 轮询事件
// ──────────────────────────────────────
function startPoll(session, aiMsg) {
  stopPoll()
  pollTimer = setInterval(async () => {
    try {
      const events = await fetchEvents(session.threadId, lastSeq)
      for (const evt of events) {
        if (evt.seq) lastSeq = Math.max(lastSeq, evt.seq)

        if (evt.type === 'message.delta') {
          try {
            const d = JSON.parse(evt.data || '{}')
            aiMsg.content += d.content || ''
          } catch {}
        }
        if (evt.type === 'tool.call') {
          try {
            const d = JSON.parse(evt.data || '{}')
            // 在 AI 消息中插入工具调用记录
            if (!aiMsg.toolCalls) aiMsg.toolCalls = []
            aiMsg.toolCalls.push({ name: d.name, args: d.args, result: null, done: false })
          } catch {}
        }
        if (evt.type === 'tool.result') {
          try {
            const d = JSON.parse(evt.data || '{}')
            const tc = aiMsg.toolCalls?.find(t => t.name === d.name && !t.done)
            if (tc) { tc.result = d.result; tc.done = true }
          } catch {}
        }
        if (evt.type === 'turn.completed') {
          aiMsg.streaming = false
          stopPoll()
          busy.value = false
        }
        if (evt.type === 'turn.failed') {
          try {
            const d = JSON.parse(evt.data || '{}')
            aiMsg.content   = aiMsg.content || ('❌ ' + (d.error || '执行失败'))
          } catch {}
          aiMsg.streaming = false
          stopPoll()
          busy.value = false
        }
      }
    } catch (e) {
      aiMsg.content   += '\n❌ 轮询错误：' + e.message
      aiMsg.streaming  = false
      stopPoll()
      busy.value       = false
    }
  }, 600)
}

function stopPoll() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
</style>
