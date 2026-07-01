<template>
  <main class="chat">
    <!-- 顶部栏 -->
    <div class="topbar">
      <span class="session-title">{{ session?.title || '新对话' }}</span>
      <span class="status" :class="busy ? 'running' : 'idle'">
        {{ busy ? '⏳ 思考中…' : '● 就绪' }}
      </span>
    </div>

    <!-- 消息区 -->
    <div class="messages" ref="msgList">
      <div v-if="!session || session.messages.length === 0" class="welcome">
        <div class="welcome-icon">🤖</div>
        <p>你好！我是 PaiCLI，有什么可以帮你？</p>
        <div class="tips">
          <span @click="fillInput('帮我写一段 Python 冒泡排序')">写代码</span>
          <span @click="fillInput('今天 AI 行业有什么新闻？')">查新闻</span>
          <span @click="fillInput('帮我分析一份 CSV 销售数据')">数据分析</span>
        </div>
      </div>

      <MessageBubble
        v-for="(msg, i) in session?.messages"
        :key="i"
        :msg="msg"
      />
    </div>

    <!-- 输入区 -->
    <div class="input-area">
      <textarea
        ref="inputEl"
        v-model="draft"
        :disabled="busy"
        placeholder="输入消息，Enter 发送，Shift+Enter 换行…"
        rows="1"
        @keydown.enter.exact.prevent="doSend"
        @input="autoResize"
      />
      <button :disabled="busy || !draft.trim()" @click="doSend">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
             stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
          <line x1="22" y1="2" x2="11" y2="13"/>
          <polygon points="22 2 15 22 11 13 2 9 22 2"/>
        </svg>
      </button>
    </div>
  </main>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import MessageBubble from './MessageBubble.vue'

const props = defineProps({ session: Object, busy: Boolean })
const emit  = defineEmits(['send'])

const draft   = ref('')
const msgList = ref(null)
const inputEl = ref(null)

// 消息变化时滚到底部
watch(() => props.session?.messages?.length, () => {
  nextTick(() => {
    if (msgList.value) msgList.value.scrollTop = msgList.value.scrollHeight
  })
})
// 流式内容变化时也滚底
watch(() => props.session?.messages?.at(-1)?.content, () => {
  nextTick(() => {
    if (msgList.value) msgList.value.scrollTop = msgList.value.scrollHeight
  })
})

function doSend() {
  const text = draft.value.trim()
  if (!text || props.busy) return
  emit('send', text)
  draft.value = ''
  nextTick(() => {
    if (inputEl.value) { inputEl.value.style.height = 'auto' }
  })
}

function fillInput(text) {
  draft.value = text
  nextTick(() => inputEl.value?.focus())
}

function autoResize(e) {
  e.target.style.height = 'auto'
  e.target.style.height = Math.min(e.target.scrollHeight, 180) + 'px'
}
</script>

<style scoped>
.chat { flex: 1; display: flex; flex-direction: column; min-width: 0; }

.topbar {
  height: 52px; background: #161b22; border-bottom: 1px solid #30363d;
  display: flex; align-items: center; padding: 0 20px;
  justify-content: space-between; flex-shrink: 0;
}
.session-title { font-weight: 600; font-size: .9rem; color: #f0f6fc; }
.status { font-size: .78rem; }
.status.idle    { color: #3fb950; }
.status.running { color: #d29922; }

.messages {
  flex: 1; overflow-y: auto; padding: 20px;
  display: flex; flex-direction: column; gap: 18px;
}

.welcome {
  flex: 1; display: flex; flex-direction: column;
  align-items: center; justify-content: center; gap: 12px; opacity: .5;
  padding-top: 60px;
}
.welcome-icon { font-size: 3.5rem; }
.welcome p { font-size: .95rem; color: #8b949e; }
.tips {
  display: flex; gap: 10px; flex-wrap: wrap; justify-content: center; margin-top: 8px;
}
.tips span {
  padding: 6px 14px; background: #161b22; border: 1px solid #30363d;
  border-radius: 20px; font-size: .82rem; cursor: pointer; color: #8b949e;
  transition: all .15s;
}
.tips span:hover { border-color: #58a6ff; color: #58a6ff; }

.input-area {
  padding: 14px 20px; background: #161b22; border-top: 1px solid #30363d;
  display: flex; gap: 10px; align-items: flex-end; flex-shrink: 0;
}
textarea {
  flex: 1; min-height: 42px; max-height: 180px; resize: none;
  background: #0d1117; border: 1px solid #30363d; border-radius: 8px;
  color: #c9d1d9; font-size: .9rem; padding: 9px 13px;
  font-family: inherit; outline: none; line-height: 1.55;
  transition: border-color .15s;
}
textarea:focus { border-color: #388bfd; }
textarea:disabled { opacity: .45; }
button {
  width: 42px; height: 42px; background: #238636; border: none;
  border-radius: 8px; cursor: pointer; color: #fff;
  display: flex; align-items: center; justify-content: center;
  transition: background .15s; flex-shrink: 0;
}
button:hover:not(:disabled) { background: #2ea043; }
button:disabled { opacity: .35; cursor: not-allowed; }
</style>
