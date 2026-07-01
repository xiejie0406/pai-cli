<template>
  <div class="msg" :class="msg.role">
    <div class="avatar">{{ msg.role === 'user' ? 'U' : 'AI' }}</div>
    <div class="body">
      <!-- 工具调用卡片 -->
      <div v-if="msg.toolCalls?.length" class="tool-calls">
        <div v-for="(tc, i) in msg.toolCalls" :key="i" class="tool-card">
          <div class="tool-header">
            <span class="tool-icon">🔧</span>
            <span class="tool-name">{{ tc.name }}</span>
            <span class="tool-status" :class="tc.done ? 'done' : 'running'">
              {{ tc.done ? '✓ 完成' : '⏳ 执行中' }}
            </span>
          </div>
          <pre v-if="tc.args" class="tool-args">{{ fmtArgs(tc.args) }}</pre>
          <div v-if="tc.done && tc.result" class="tool-result">
            <span class="result-label">结果：</span>
            <span class="result-text">{{ truncate(tc.result, 200) }}</span>
          </div>
        </div>
      </div>

      <!-- 消息正文 -->
      <div
        class="bubble"
        :class="{ streaming: msg.streaming }"
        v-html="rendered"
      />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import hljs from 'highlight.js'

const props = defineProps({ msg: Object })

// 配置 marked 使用 highlight.js
marked.setOptions({
  highlight(code, lang) {
    const language = hljs.getLanguage(lang) ? lang : 'plaintext'
    return hljs.highlight(code, { language }).value
  },
  breaks: true,
  gfm: true
})

const rendered = computed(() => {
  if (!props.msg.content) return props.msg.streaming ? '<span class="cursor">▋</span>' : ''
  let html = marked.parse(props.msg.content)
  if (props.msg.streaming) html += '<span class="cursor">▋</span>'
  return html
})

function fmtArgs(args) {
  try { return JSON.stringify(typeof args === 'string' ? JSON.parse(args) : args, null, 2) }
  catch { return String(args) }
}

function truncate(s, n) {
  return s && s.length > n ? s.slice(0, n) + '…' : s
}
</script>

<style scoped>
.msg { display: flex; gap: 10px; max-width: 860px; width: 100%; }
.msg.user      { flex-direction: row-reverse; align-self: flex-end; }
.msg.assistant { align-self: flex-start; }

.avatar {
  width: 32px; height: 32px; border-radius: 50%; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  font-size: .8rem; font-weight: 700;
}
.msg.user .avatar      { background: #1f6feb; color: #fff; }
.msg.assistant .avatar { background: #238636; color: #fff; }

.body { display: flex; flex-direction: column; gap: 8px; max-width: calc(100% - 42px); }

/* ── 工具调用卡片 ── */
.tool-calls { display: flex; flex-direction: column; gap: 6px; }
.tool-card {
  background: #0d1117; border: 1px solid #30363d; border-radius: 8px;
  padding: 10px 12px; font-size: .82rem;
}
.tool-header { display: flex; align-items: center; gap: 6px; margin-bottom: 6px; }
.tool-icon   { font-size: .85rem; }
.tool-name   { font-weight: 600; color: #58a6ff; font-family: monospace; }
.tool-status { margin-left: auto; font-size: .75rem; padding: 1px 7px; border-radius: 10px; }
.tool-status.running { background: #2b1f00; color: #d29922; border: 1px solid #9a6700; }
.tool-status.done    { background: #1a2b1a; color: #3fb950; border: 1px solid #238636; }
.tool-args {
  background: #161b22; border-radius: 5px; padding: 7px 10px;
  color: #8b949e; font-size: .78rem; overflow-x: auto; white-space: pre-wrap;
  word-break: break-all; margin-bottom: 4px;
}
.result-label { color: #484f58; }
.result-text  { color: #c9d1d9; }

/* ── 消息气泡 ── */
.bubble {
  padding: 11px 15px; border-radius: 10px;
  font-size: .9rem; line-height: 1.65; word-break: break-word;
}
.msg.user .bubble {
  background: #1f6feb22; border: 1px solid #1f6feb44;
  border-radius: 10px 3px 10px 10px;
}
.msg.assistant .bubble {
  background: #161b22; border: 1px solid #30363d;
  border-radius: 3px 10px 10px 10px;
}

/* ── Markdown 内容样式 ── */
.bubble :deep(p)           { margin-bottom: 8px; }
.bubble :deep(p:last-child){ margin-bottom: 0; }
.bubble :deep(ul), .bubble :deep(ol) { padding-left: 20px; margin-bottom: 8px; }
.bubble :deep(li)          { margin-bottom: 3px; }
.bubble :deep(h1),.bubble :deep(h2),.bubble :deep(h3) {
  color: #f0f6fc; margin: 14px 0 6px; font-size: 1rem;
}
.bubble :deep(blockquote) {
  border-left: 3px solid #388bfd; padding-left: 12px;
  color: #8b949e; margin: 8px 0;
}
.bubble :deep(code) {
  background: #0d1117; padding: 1px 5px; border-radius: 4px;
  font-family: 'Consolas','JetBrains Mono',monospace; font-size: .84em; color: #e6edf3;
}
.bubble :deep(pre) {
  background: #0d1117; border: 1px solid #30363d; border-radius: 8px;
  padding: 14px; margin: 10px 0; overflow-x: auto;
}
.bubble :deep(pre code) { background: none; padding: 0; font-size: .84rem; }
.bubble :deep(table)     { border-collapse: collapse; width: 100%; margin: 8px 0; font-size: .85rem; }
.bubble :deep(th),.bubble :deep(td) { border: 1px solid #30363d; padding: 6px 10px; }
.bubble :deep(th) { background: #0d1117; color: #f0f6fc; }
.bubble :deep(hr) { border: none; border-top: 1px solid #30363d; margin: 12px 0; }

/* 打字光标 */
.bubble :deep(.cursor) { animation: blink .8s step-end infinite; color: #58a6ff; }
@keyframes blink { 0%,100%{opacity:1} 50%{opacity:0} }
</style>
