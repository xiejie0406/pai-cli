<template>
  <aside class="sidebar">
    <div class="header">
      <span class="title">{PaiCLI}</span>
      <button class="new-btn" @click="$emit('new')" title="新对话">＋</button>
    </div>

    <div class="list">
      <div
        v-for="s in sessions" :key="s.id"
        class="item" :class="{ active: s.id === activeId }"
        @click="$emit('select', s.id)"
      >
        <span class="icon">💬</span>
        <span class="label truncate">{{ s.title }}</span>
      </div>

      <div v-if="sessions.length === 0" class="empty">暂无对话</div>
    </div>
  </aside>
</template>

<script setup>
defineProps({ sessions: Array, activeId: String })
defineEmits(['select', 'new'])
</script>

<style scoped>
.sidebar {
  width: 220px; flex-shrink: 0;
  background: #161b22; border-right: 1px solid #30363d;
  display: flex; flex-direction: column;
}
.header {
  padding: 16px 14px; display: flex;
  align-items: center; justify-content: space-between;
  border-bottom: 1px solid #30363d; flex-shrink: 0;
}
.title { font-weight: 700; font-size: .95rem; color: #58a6ff; }
.new-btn {
  width: 28px; height: 28px; background: #238636; border: none;
  border-radius: 6px; color: #fff; font-size: 1.1rem;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
}
.new-btn:hover { background: #2ea043; }
.list { flex: 1; overflow-y: auto; padding: 8px 6px; }
.item {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 10px; border-radius: 6px; cursor: pointer;
  font-size: .85rem; color: #8b949e; transition: background .12s;
}
.item:hover { background: #1f2937; color: #c9d1d9; }
.item.active { background: #1f6feb22; color: #58a6ff; }
.icon { flex-shrink: 0; font-size: .85rem; }
.label { flex: 1; min-width: 0; }
.empty { text-align: center; color: #484f58; font-size: .8rem; padding: 20px 0; }
</style>
