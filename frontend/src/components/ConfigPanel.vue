<template>
  <div class="overlay">
    <div class="box">
      <div class="logo">{PaiCLI}</div>
      <p class="sub">连接到你的 PaiCLI 实例</p>

      <label>服务器地址</label>
      <input v-model="form.url" placeholder="http://服务器IP:8080" />

      <label>Runtime API Key</label>
      <input v-model="form.key" type="password" placeholder="PAICLI_RUNTIME_API_KEY 的值"
             @keyup.enter="submit" />

      <button :disabled="loading" @click="submit">
        {{ loading ? '连接中…' : '连接' }}
      </button>

      <p v-if="error" class="err">{{ error }}</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'

const emit = defineEmits(['connect'])
const form    = reactive({ url: 'http://localhost:8080', key: '' })
const loading = ref(false)
const error   = ref('')

onMounted(() => {
  form.url = localStorage.getItem('paicli_url') || form.url
  form.key = localStorage.getItem('paicli_key') || ''
})

async function submit() {
  if (!form.key.trim()) { error.value = '请填写 API Key'; return }
  loading.value = true
  error.value   = ''
  try {
    emit('connect', { baseUrl: form.url.trim(), apiKey: form.key.trim() })
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.overlay {
  position: fixed; inset: 0; background: #0d1117;
  display: flex; align-items: center; justify-content: center;
}
.box {
  width: 400px; max-width: 92vw;
  background: #161b22; border: 1px solid #30363d;
  border-radius: 12px; padding: 36px;
  display: flex; flex-direction: column; gap: 6px;
}
.logo { font-size: 1.5rem; font-weight: 800; color: #58a6ff; letter-spacing: 1px; text-align: center; }
.sub  { font-size: .8rem; color: #484f58; text-align: center; margin-bottom: 12px; }
label { font-size: .8rem; color: #8b949e; margin-top: 10px; }
input {
  width: 100%; padding: 9px 12px;
  background: #0d1117; border: 1px solid #30363d; border-radius: 6px;
  color: #c9d1d9; font-size: .9rem; outline: none;
  transition: border-color .15s;
}
input:focus { border-color: #388bfd; }
button {
  margin-top: 20px; padding: 10px;
  background: #238636; border: none; border-radius: 6px;
  color: #fff; font-size: .95rem; font-weight: 600; cursor: pointer;
  transition: background .15s;
}
button:hover:not(:disabled) { background: #2ea043; }
button:disabled { opacity: .5; cursor: not-allowed; }
.err { color: #f85149; font-size: .82rem; text-align: center; margin-top: 6px; }
</style>
