<template>
  <div class="m-consultation">
    <div class="chat-wrap">
      <div class="messages" ref="messagesRef">
        <div v-if="messages.length === 0" class="welcome">
          <div class="welcome-icon">🤖</div>
          <div class="welcome-text">你好！我是 AI 健康顾问</div>
          <div class="welcome-sub">可以向我咨询任何健康问题</div>
          <div class="quick-tags">
            <el-tag v-for="q in quickQ" :key="q" class="qtag" @click="sendQuick(q)">{{ q }}</el-tag>
          </div>
        </div>
        <div v-for="(m, i) in messages" :key="i" class="msg" :class="m.role">
          <div class="bubble">
            <div v-if="m.isMarkdown" class="msg-text markdown-body" v-html="marked(m.content)"></div>
            <pre v-else class="msg-text">{{ m.content }}</pre>
            <div class="msg-time">{{ m.time }}</div>
          </div>
        </div>
        <div v-if="loading" class="msg assistant">
          <div class="bubble typing"><span/><span/><span/></div>
        </div>
      </div>

      <div class="input-bar">
        <el-input v-model="text" placeholder="输入健康问题..." @keyup.enter="send" :disabled="loading" />
        <el-button type="primary" circle @click="send" :loading="loading" :disabled="!text.trim()">
          <el-icon><Promotion /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { Promotion } from '@element-plus/icons-vue'
import { agentAPI } from '../api'
import { marked } from 'marked'

marked.setOptions({ breaks: true, gfm: true })

const messages = ref([])
const text = ref('')
const loading = ref(false)
const messagesRef = ref(null)
const quickQ = ['血压偏高怎么办？', '如何改善睡眠？', '糖尿病早期症状？']

const scroll = async () => { await nextTick(); if (messagesRef.value) messagesRef.value.scrollTop = messagesRef.value.scrollHeight }
const addMsg = (role, content, isMarkdown = false) => {
  messages.value.push({ role, content, isMarkdown, time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }) })
  scroll()
}
const updateLastMsg = (content) => {
  if (messages.value.length > 0) {
    messages.value[messages.value.length - 1].content = content
    scroll()
  }
}

const send = async () => {
  const t = text.value.trim()
  if (!t || loading.value) return

  addMsg('user', t)
  text.value = ''
  loading.value = true
  addMsg('assistant', '', true)

  try {
    const eventSource = new EventSource(
      `http://localhost:8080/api/agent/stream-query?query=${encodeURIComponent(t)}`
    )

    let fullContent = ''

    eventSource.onmessage = (event) => {
      fullContent += event.data
      updateLastMsg(fullContent)
    }

    eventSource.onerror = () => {
      eventSource.close()
      loading.value = false
      if (!fullContent) {
        updateLastMsg('抱歉，AI 服务暂时不可用，请稍后重试。')
      }
    }

    const checkComplete = setInterval(() => {
      if (eventSource.readyState === EventSource.CLOSED) {
        clearInterval(checkComplete)
        loading.value = false
      }
    }, 100)

  } catch (error) {
    updateLastMsg('抱歉，AI 服务暂时不可用，请稍后重试。')
    loading.value = false
  }
}

const sendQuick = (q) => { text.value = q; send() }
</script>

<style scoped>
.m-consultation {
  height: calc(100dvh - 52px - 60px - 32px);
  display: flex;
  flex-direction: column;
}
.chat-wrap {
  display: flex; flex-direction: column; height: 100%;
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 18px; overflow: hidden; box-shadow: var(--shadow);
  transition: background 0.25s, border-color 0.25s;
}

.messages {
  flex: 1; overflow-y: auto; padding: 16px;
  display: flex; flex-direction: column; gap: 12px;
  background: var(--bg-base); -webkit-overflow-scrolling: touch;
  transition: background 0.25s;
}

.welcome { text-align: center; margin: auto; padding: 24px 16px; }
.welcome-icon { font-size: 48px; margin-bottom: 10px; }
.welcome-text { font-size: 16px; font-weight: 700; color: var(--text-primary); }
.welcome-sub { font-size: 12px; color: var(--text-muted); margin-top: 6px; margin-bottom: 18px; }
.quick-tags { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; }
.qtag {
  cursor: pointer;
  background: var(--bg-surface) !important;
  border-color: var(--border-color) !important;
  color: var(--text-secondary) !important;
  border-radius: 20px !important;
  -webkit-tap-highlight-color: transparent;
}

.msg { display: flex; animation: slideIn 0.3s ease; }
.msg.user { justify-content: flex-end; }

@keyframes slideIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.bubble {
  max-width: 82%; background: var(--bg-surface);
  border: 1px solid var(--border-color); border-radius: 16px;
  padding: 10px 14px; box-shadow: var(--shadow);
  transition: background 0.25s, border-color 0.25s;
}
.msg.user .bubble {
  background: linear-gradient(135deg, color-mix(in srgb, var(--accent) 15%, var(--bg-surface)) 0%, color-mix(in srgb, var(--accent) 8%, var(--bg-surface)) 100%);
  border-color: color-mix(in srgb, var(--accent) 30%, var(--border-color));
}
.msg-text {
  white-space: pre-wrap; font-family: inherit;
  font-size: 14px; line-height: 1.65; color: var(--text-primary); margin: 0;
}
.markdown-body { white-space: normal; }
.markdown-body h1, .markdown-body h2, .markdown-body h3 { margin-top: 12px; margin-bottom: 6px; font-weight: 600; }
.markdown-body h1 { font-size: 17px; }
.markdown-body h2 { font-size: 15px; }
.markdown-body h3 { font-size: 14px; }
.markdown-body p { margin: 6px 0; }
.markdown-body ul, .markdown-body ol { margin: 6px 0; padding-left: 20px; }
.markdown-body li { margin: 3px 0; }
.markdown-body code { background: var(--bg-surface-2); padding: 2px 5px; border-radius: 3px; font-size: 12px; font-family: 'Consolas', 'Monaco', monospace; }
.markdown-body pre { background: var(--bg-surface-2); padding: 10px; border-radius: 6px; overflow-x: auto; margin: 6px 0; }
.markdown-body pre code { background: none; padding: 0; }
.markdown-body strong { font-weight: 600; }
.markdown-body blockquote { border-left: 3px solid var(--accent); padding-left: 10px; margin: 6px 0; color: var(--text-secondary); }
.markdown-body a { color: var(--accent); text-decoration: none; }
.msg-time { font-size: 10px; color: var(--text-muted); margin-top: 5px; text-align: right; }

.typing { display: flex; align-items: center; gap: 5px; padding: 14px; }
.typing span { width: 7px; height: 7px; background: var(--text-muted); border-radius: 50%; animation: bounce 1.2s infinite; }
.typing span:nth-child(2) { animation-delay: 0.2s; }
.typing span:nth-child(3) { animation-delay: 0.4s; }
@keyframes bounce { 0%,60%,100% { transform: translateY(0); } 30% { transform: translateY(-6px); } }

.input-bar {
  display: flex; gap: 8px; padding: 10px 12px;
  border-top: 1px solid var(--border-color);
  background: var(--bg-surface); align-items: center;
  transition: background 0.25s, border-color 0.25s;
}
.input-bar .el-input { flex: 1; }
</style>
