<template>
  <div class="consultation-page">
    <div class="chat-layout">
      <!-- 聊天区域 -->
      <div class="chat-main">
        <div class="chat-card">
          <div class="chat-header">
            <div class="ai-info">
              <div class="ai-avatar">🤖</div>
              <div>
                <div class="ai-name">AI 健康顾问</div>
                <div class="ai-status"><span class="status-dot"></span>在线</div>
              </div>
            </div>
            <el-button size="small" @click="clearChat">清空对话</el-button>
          </div>

          <div class="messages" ref="messagesRef">
            <div v-if="messages.length === 0" class="welcome-msg">
              <div class="welcome-icon">💬</div>
              <p>你好！我是你的 AI 健康顾问</p>
              <p class="welcome-sub">可以向我咨询任何健康问题</p>
              <div class="quick-questions">
                <el-tag v-for="q in quickQuestions" :key="q" class="quick-tag" @click="sendQuick(q)">{{ q }}</el-tag>
              </div>
            </div>

            <div v-for="(msg, i) in messages" :key="i" class="message" :class="msg.role">
              <div class="msg-avatar">{{ msg.role === 'user' ? '👤' : '🤖' }}</div>
              <div class="msg-bubble">
                <div v-if="msg.isMarkdown" class="msg-text markdown-body" v-html="marked(msg.content)"></div>
                <pre v-else class="msg-text">{{ msg.content }}</pre>
                <div class="msg-time">{{ msg.time }}</div>
              </div>
            </div>

            <div v-if="loading" class="message assistant">
              <div class="msg-avatar">🤖</div>
              <div class="msg-bubble typing">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>

          <div class="input-area">
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="3"
              placeholder="输入您的健康问题... (Ctrl+Enter 发送)"
              @keydown.ctrl.enter="sendMessage"
              resize="none"
            />
            <div class="input-actions">
              <span class="hint">Ctrl+Enter 发送</span>
              <el-button type="primary" @click="sendMessage" :loading="loading" :disabled="!inputText.trim()">发送</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧面板 -->
      <div class="side-panel">
        <el-card>
          <template #header><span>快捷功能</span></template>
          <div class="quick-actions">
            <div class="quick-action" @click="getHealthAdvice">
              <span class="qa-icon">💡</span>
              <div>
                <div class="qa-title">健康建议</div>
                <div class="qa-desc">获取个性化健康建议</div>
              </div>
            </div>
            <div class="quick-action" @click="analyzeRisk">
              <span class="qa-icon">⚠️</span>
              <div>
                <div class="qa-title">风险评估</div>
                <div class="qa-desc">评估当前健康风险</div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top:16px">
          <template #header><span>历史问题</span></template>
          <div class="history-list">
            <div v-if="userMessages.length === 0" class="empty-history">暂无咨询记录</div>
            <div v-for="(msg, i) in userMessages" :key="i" class="history-item">
              <span>💬</span>
              <span class="history-text">{{ msg.content.slice(0, 24) }}{{ msg.content.length > 24 ? '...' : '' }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { agentAPI } from '../api'
import { marked } from 'marked'

// 配置 marked
marked.setOptions({
  breaks: true,
  gfm: true
})

const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const messagesRef = ref(null)

const userMessages = computed(() => messages.value.filter(m => m.role === 'user').slice(-5))

const quickQuestions = ['血压偏高怎么办？', '如何改善睡眠质��？', '糖尿病的早期症状？', '每天运动多少合适？']

const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) messagesRef.value.scrollTop = messagesRef.value.scrollHeight
}

const addMessage = (role, content, isMarkdown = false) => {
  messages.value.push({
    role,
    content,
    isMarkdown,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  })
  scrollToBottom()
}

const updateLastMessage = (content) => {
  if (messages.value.length > 0) {
    const lastMsg = messages.value[messages.value.length - 1]
    lastMsg.content = content
    scrollToBottom()
  }
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  addMessage('user', text)
  inputText.value = ''
  loading.value = true

  // 添加空的 assistant 消息用于流式更新
  addMessage('assistant', '', true)

  try {
    const eventSource = new EventSource(
      `http://localhost:8080/api/agent/stream-query?query=${encodeURIComponent(text)}`
    )

    let fullContent = ''

    eventSource.onmessage = (event) => {
      fullContent += event.data
      updateLastMessage(fullContent)
    }

    eventSource.onerror = () => {
      eventSource.close()
      loading.value = false
      if (!fullContent) {
        updateLastMessage('抱歉，AI 服务暂时不可用，请配置 API Key 后重试。')
      }
    }

    eventSource.addEventListener('error', () => {
      eventSource.close()
      loading.value = false
    })

    // 监听完成
    const checkComplete = setInterval(() => {
      if (eventSource.readyState === EventSource.CLOSED) {
        clearInterval(checkComplete)
        loading.value = false
      }
    }, 100)

  } catch (error) {
    updateLastMessage('抱歉，AI 服务暂时不可用，请配置 API Key 后重试。')
    loading.value = false
  }
}

const sendQuick = (q) => { inputText.value = q; sendMessage() }
const clearChat = () => { messages.value = [] }

const getHealthAdvice = async () => {
  addMessage('user', '根据我的健康状况，给我一些生活建议')
  loading.value = true
  try {
    const res = await agentAPI.getHealthAdvice({ userId: Number(localStorage.getItem('userId')) || 1 })
    addMessage('assistant', res.data.advice || '请先录入体征数据以获取个性化建议。', true)
  } catch {
    addMessage('assistant', '暂时无法获取建议，请稍后再试。', true)
  } finally {
    loading.value = false
  }
}

const analyzeRisk = async () => {
  addMessage('user', '请评估我目前的健康风险')
  loading.value = true
  try {
    const res = await agentAPI.analyzeProfile({ userId: Number(localStorage.getItem('userId')) || 1 })
    addMessage('assistant', res.data.analysis || '请先完善健康档案以进行风险评估。', true)
  } catch {
    addMessage('assistant', '请先完善您的健康档案，以便进行风险评估。', true)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.consultation-page { max-width: 1100px; margin: 0 auto; }

.chat-layout {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 20px;
  height: calc(100vh - 108px);
}

.chat-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 14px;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: var(--shadow);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--bg-surface) 0%, color-mix(in srgb, var(--accent) 5%, var(--bg-surface)) 100%);
  backdrop-filter: blur(10px);
}

.ai-info { display: flex; align-items: center; gap: 10px; }
.ai-avatar { font-size: 28px; }
.ai-name { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.ai-status { font-size: 12px; color: #3fb950; display: flex; align-items: center; gap: 4px; }
.status-dot { width: 6px; height: 6px; background: #3fb950; border-radius: 50%; display: inline-block; }

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--bg-base);
}

.welcome-msg { text-align: center; padding: 40px 20px; color: var(--text-muted); margin: auto; }
.welcome-icon { font-size: 48px; margin-bottom: 12px; }
.welcome-msg p { font-size: 15px; color: var(--text-primary); }
.welcome-sub { font-size: 13px; color: var(--text-muted); margin-top: 6px; }
.quick-questions { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; margin-top: 20px; }
.quick-tag { cursor: pointer; background: var(--bg-surface-2) !important; border-color: var(--border-color) !important; color: var(--text-secondary) !important; }
.quick-tag:hover { border-color: var(--accent) !important; color: var(--accent) !important; }

.message { display: flex; gap: 10px; align-items: flex-start; }
.message.user { flex-direction: row-reverse; }
.msg-avatar { font-size: 24px; flex-shrink: 0; }

.msg-bubble {
  max-width: 70%;
  background: var(--bg-surface);
  border-radius: 12px;
  padding: 12px 16px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow);
  transition: all 0.2s ease;
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message.user .msg-bubble {
  background: linear-gradient(135deg, color-mix(in srgb, var(--accent) 15%, var(--bg-surface)) 0%, color-mix(in srgb, var(--accent) 8%, var(--bg-surface)) 100%);
  border-color: color-mix(in srgb, var(--accent) 30%, var(--border-color));
}

.msg-text { white-space: pre-wrap; font-family: inherit; font-size: 14px; line-height: 1.6; color: var(--text-primary); margin: 0; }
.markdown-body { white-space: normal; }
.markdown-body h1, .markdown-body h2, .markdown-body h3 { margin-top: 16px; margin-bottom: 8px; font-weight: 600; }
.markdown-body h1 { font-size: 18px; }
.markdown-body h2 { font-size: 16px; }
.markdown-body h3 { font-size: 15px; }
.markdown-body p { margin: 8px 0; }
.markdown-body ul, .markdown-body ol { margin: 8px 0; padding-left: 24px; }
.markdown-body li { margin: 4px 0; }
.markdown-body code { background: var(--bg-surface-2); padding: 2px 6px; border-radius: 4px; font-size: 13px; font-family: 'Consolas', 'Monaco', monospace; }
.markdown-body pre { background: var(--bg-surface-2); padding: 12px; border-radius: 6px; overflow-x: auto; margin: 8px 0; }
.markdown-body pre code { background: none; padding: 0; }
.markdown-body strong { font-weight: 600; color: var(--text-primary); }
.markdown-body em { font-style: italic; }
.markdown-body blockquote { border-left: 3px solid var(--accent); padding-left: 12px; margin: 8px 0; color: var(--text-secondary); }
.markdown-body a { color: var(--accent); text-decoration: none; }
.markdown-body a:hover { text-decoration: underline; }
.msg-time { font-size: 11px; color: var(--text-muted); margin-top: 6px; text-align: right; }

.typing { display: flex; align-items: center; gap: 4px; padding: 14px 16px; }
.typing span { width: 6px; height: 6px; background: var(--text-muted); border-radius: 50%; animation: bounce 1.2s infinite; }
.typing span:nth-child(2) { animation-delay: 0.2s; }
.typing span:nth-child(3) { animation-delay: 0.4s; }
@keyframes bounce { 0%, 60%, 100% { transform: translateY(0); } 30% { transform: translateY(-6px); } }

.input-area { padding: 16px; border-top: 1px solid var(--border-color); flex-shrink: 0; background: var(--bg-surface); }
.input-actions { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.hint { font-size: 12px; color: var(--text-muted); }

.side-panel { display: flex; flex-direction: column; overflow-y: auto; }
.quick-actions { display: flex; flex-direction: column; gap: 8px; }
.quick-action {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
  background: var(--bg-surface);
  position: relative;
  overflow: hidden;
}
.quick-action::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, color-mix(in srgb, var(--accent) 10%, transparent), transparent);
  transition: left 0.5s ease;
}
.quick-action:hover::before {
  left: 100%;
}
.quick-action:hover {
  border-color: var(--accent);
  background: var(--menu-hover-bg);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.qa-icon { font-size: 22px; }
.qa-title { font-size: 13px; font-weight: 600; color: var(--text-primary); }
.qa-desc { font-size: 12px; color: var(--text-secondary); margin-top: 2px; }

.history-list { display: flex; flex-direction: column; gap: 8px; }
.empty-history { font-size: 13px; color: var(--text-muted); text-align: center; padding: 20px; }
.history-item { display: flex; align-items: center; gap: 8px; padding: 8px; border-radius: 6px; background: var(--bg-surface-2); font-size: 12px; color: var(--text-secondary); }
.history-text { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
