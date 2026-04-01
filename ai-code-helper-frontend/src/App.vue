<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { streamChat } from './api/chatStream.js'

/** 生成会话 memoryId（Java int 范围内正整数） */
function createMemoryId() {
  return Math.floor(Math.random() * (2 ** 31 - 1)) + 1
}

const memoryId = ref(0)
const input = ref('')
const messages = ref([])
const listRef = ref(null)
const streaming = ref(false)
const errorText = ref('')

let abortController = null

const canSend = computed(
  () => input.value.trim().length > 0 && !streaming.value,
)

function scrollToBottom() {
  nextTick(() => {
    const el = listRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

watch(
  messages,
  () => {
    scrollToBottom()
  },
  { deep: true },
)

onMounted(() => {
  memoryId.value = createMemoryId()
})

function stopStream() {
  abortController?.abort()
  abortController = null
  streaming.value = false
  const last = messages.value[messages.value.length - 1]
  if (last?.streaming) delete last.streaming
}

function send() {
  const text = input.value.trim()
  if (!text || streaming.value) return

  errorText.value = ''
  messages.value.push({ role: 'user', content: text })
  messages.value.push({ role: 'assistant', content: '', streaming: true })
  input.value = ''
  streaming.value = true
  scrollToBottom()

  const assistantIndex = messages.value.length - 1
  abortController = new AbortController()

  streamChat(
    memoryId.value,
    text,
    {
      onChunk(chunk) {
        const msg = messages.value[assistantIndex]
        if (msg) msg.content += chunk
      },
      onComplete() {
        const msg = messages.value[assistantIndex]
        if (msg) delete msg.streaming
        streaming.value = false
        abortController = null
        scrollToBottom()
      },
      onError(err) {
        errorText.value = err.message || '流式请求出错'
        const msg = messages.value[assistantIndex]
        if (msg) {
          if (!msg.content) msg.content = '（回复加载失败）'
          delete msg.streaming
        }
        streaming.value = false
        abortController = null
      },
    },
    abortController.signal,
  )
}

function newSession() {
  stopStream()
  memoryId.value = createMemoryId()
  messages.value = []
  errorText.value = ''
}
</script>

<template>
  <div class="app">
    <header class="header">
      <div class="brand">
        <span class="logo">◆</span>
        <div>
          <h1 class="title">AI 编程小助手</h1>
          <p class="subtitle">编程学习 · 面试准备 · 建议与解答</p>
        </div>
      </div>
      <div class="session-bar">
        <span class="session-label">会话 ID</span>
        <code class="session-id">{{ memoryId || '—' }}</code>
        <button type="button" class="btn-ghost" @click="newSession">新会话</button>
      </div>
    </header>

    <main class="chat" ref="listRef">
      <div v-if="messages.length === 0" class="empty">
        <p>你好，我是 AI 编程小助手。</p>
        <p>可以问我语言基础、算法、项目经验或面试题思路，我会尽量给出清晰建议。</p>
      </div>

      <div
        v-for="(m, i) in messages"
        :key="i"
        class="row"
        :class="m.role === 'user' ? 'row-user' : 'row-ai'"
      >
        <div class="bubble" :class="m.role === 'user' ? 'bubble-user' : 'bubble-ai'">
          <span v-if="m.role === 'assistant'" class="role-tag">助手</span>
          <span v-else class="role-tag">我</span>
          <div class="content">{{ m.content }}</div>
          <span v-if="m.streaming" class="cursor" aria-hidden="true">▍</span>
        </div>
      </div>
    </main>

    <p v-if="errorText" class="error-banner">{{ errorText }}</p>

    <footer class="composer">
      <textarea
        v-model="input"
        class="input"
        rows="2"
        placeholder="输入你的问题…（Enter 发送，Shift+Enter 换行）"
        :disabled="streaming"
        @keydown.enter.exact.prevent="send"
      />
      <div class="actions">
        <button
          v-if="streaming"
          type="button"
          class="btn-stop"
          @click="stopStream"
        >
          停止
        </button>
        <button
          type="button"
          class="btn-send"
          :disabled="!canSend"
          @click="send"
        >
          发送
        </button>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.app {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-width: 900px;
  margin: 0 auto;
  padding: 0 16px 16px;
}

.header {
  flex-shrink: 0;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 0 12px;
  border-bottom: 1px solid #2f3336;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  font-size: 28px;
  color: #1d9bf0;
}

.title {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
}

.subtitle {
  margin: 2px 0 0;
  font-size: 0.8rem;
  color: #71767b;
}

.session-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.session-label {
  font-size: 0.75rem;
  color: #71767b;
}

.session-id {
  font-size: 0.8rem;
  padding: 4px 8px;
  background: #16181c;
  border-radius: 6px;
  color: #1d9bf0;
}

.btn-ghost {
  border: 1px solid #536471;
  background: transparent;
  color: #e7e9ea;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 0.8rem;
  cursor: pointer;
}

.btn-ghost:hover {
  background: #181818;
}

.chat {
  flex: 1;
  overflow-y: auto;
  padding: 16px 4px;
  min-height: 0;
}

.empty {
  text-align: center;
  color: #71767b;
  font-size: 0.95rem;
  line-height: 1.6;
  padding: 48px 16px;
}

.row {
  display: flex;
  margin-bottom: 14px;
}

.row-ai {
  justify-content: flex-start;
}

.row-user {
  justify-content: flex-end;
}

.bubble {
  max-width: min(85%, 640px);
  padding: 10px 14px;
  border-radius: 14px;
  line-height: 1.55;
  font-size: 0.95rem;
  white-space: pre-wrap;
  word-break: break-word;
}

.bubble-ai {
  background: #1a1f26;
  border: 1px solid #2f3336;
  border-bottom-left-radius: 4px;
}

.bubble-user {
  background: #1d3a52;
  border: 1px solid #1d9bf055;
  border-bottom-right-radius: 4px;
}

.role-tag {
  display: block;
  font-size: 0.7rem;
  color: #71767b;
  margin-bottom: 4px;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.content {
  color: #e7e9ea;
}

.cursor {
  display: inline-block;
  margin-left: 2px;
  color: #1d9bf0;
  animation: blink 1s step-end infinite;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

.error-banner {
  margin: 0 0 8px;
  padding: 8px 12px;
  background: #3d1515;
  border: 1px solid #6b1c1c;
  border-radius: 8px;
  color: #f9a8a8;
  font-size: 0.85rem;
}

.composer {
  flex-shrink: 0;
  display: flex;
  gap: 10px;
  align-items: flex-end;
  padding-top: 8px;
  border-top: 1px solid #2f3336;
}

.input {
  flex: 1;
  resize: none;
  border-radius: 12px;
  border: 1px solid #2f3336;
  background: #16181c;
  color: #e7e9ea;
  padding: 10px 12px;
  font-family: inherit;
  font-size: 0.95rem;
  line-height: 1.45;
}

.input:focus {
  outline: none;
  border-color: #1d9bf0;
}

.input:disabled {
  opacity: 0.6;
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.btn-send,
.btn-stop {
  border: none;
  border-radius: 999px;
  padding: 10px 20px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
}

.btn-send {
  background: #1d9bf0;
  color: #fff;
}

.btn-send:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.btn-stop {
  background: #2f3336;
  color: #e7e9ea;
}

.btn-stop:hover {
  background: #3d4144;
}
</style>
