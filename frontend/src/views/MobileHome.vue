<template>
  <div class="m-home">
    <div class="hero-card">
      <div class="hero-greeting">{{ username }}</div>
      <div class="hero-date">{{ today }}</div>
      <div class="hero-stats">
        <div class="hero-stat">
          <div class="hero-stat-val">{{ stats.records || 0 }}</div>
          <div class="hero-stat-lbl">记录</div>
        </div>
        <div class="hero-stat">
          <div class="hero-stat-val">{{ stats.days || 0 }}</div>
          <div class="hero-stat-lbl">天数</div>
        </div>
        <div class="hero-stat">
          <div class="hero-stat-val">{{ stats.consultations || 0 }}</div>
          <div class="hero-stat-lbl">咨询</div>
        </div>
      </div>
    </div>

    <!-- 快速录入 -->
    <div class="section-label">快速录入</div>
    <div class="quick-grid">
      <div v-for="action in quickActions" :key="action.path" class="quick-card" :style="{ '--category-color': action.color }" @click="router.push(action.path)">
        <component :is="action.icon" :size="24" :stroke-width="2.5" class="quick-icon" />
        <span class="quick-text">{{ action.label }}</span>
      </div>
    </div>

    <!-- AI 健康洞察 -->
    <div v-if="aiSummary || loadingAI" class="section-label">
      <span>健康分析</span>
      <button v-if="aiSummary && !loadingAI" class="refresh-btn" @click="refreshAI">
        <TrendingUp :size="14" :stroke-width="2.5" />
      </button>
    </div>
    <div v-if="loadingAI" class="ai-summary-card loading">
      <div class="ai-header">
        <TrendingUp :size="20" :stroke-width="2" />
        <span>AI 正在分析您的健康数据</span>
      </div>
      <div class="loading-dots">
        <span></span><span></span><span></span>
      </div>
    </div>
    <div v-else-if="aiSummary" class="ai-summary-card">
      <div class="ai-header">
        <Sparkles :size="20" :stroke-width="2" />
        <span>健康洞察</span>
      </div>
      <div class="ai-content markdown-body" v-html="renderedMarkdown"></div>
    </div>

    <!-- 健康建议 -->
    <div class="section-label">{{ aiSummary ? '每日提醒' : '健康提示' }}</div>
    <div class="tips-list">
      <div class="tip-item" v-for="tip in recommendations" :key="tip.title">
        <component :is="tip.icon" :size="20" :stroke-width="2" class="tip-icon" />
        <div class="tip-body">
          <div class="tip-title">{{ tip.title }}</div>
          <div class="tip-desc">{{ tip.content }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Heart, Moon, Utensils, Activity, TrendingUp, Droplets, Footprints, Bed, Sparkles } from 'lucide-vue-next'
import { vitalSignsAPI, agentAPI } from '../api'
import { marked } from 'marked'

const router = useRouter()
const username = ref(localStorage.getItem('username') || '用户')
const userId = Number(localStorage.getItem('userId')) || 1
const today = new Date().toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })
const stats = ref({ records: 0, days: 0, consultations: 0 })
const aiSummary = ref('')
const recommendations = ref([])
const loadingAI = ref(false)
const displayedText = ref('')
const isStreaming = ref(false)

const quickActions = [
  { path: '/m/vitals?tab=basic', icon: Heart, label: '体征', color: 'var(--category-basic)' },
  { path: '/m/vitals?tab=sleep', icon: Moon, label: '睡眠', color: 'var(--category-sleep)' },
  { path: '/m/vitals?tab=diet', icon: Utensils, label: '饮食', color: 'var(--category-diet)' },
  { path: '/m/vitals?tab=exercise', icon: Activity, label: '运动', color: 'var(--category-exercise)' },
]

const renderedMarkdown = computed(() => {
  if (!displayedText.value) return ''
  return marked(displayedText.value, { breaks: true })
})

function streamText(text) {
  return new Promise((resolve) => {
    displayedText.value = ''
    isStreaming.value = true
    let index = 0
    const interval = setInterval(() => {
      if (index < text.length) {
        displayedText.value += text[index]
        index++
      } else {
        clearInterval(interval)
        isStreaming.value = false
        resolve()
      }
    }, 20)
  })
}

onMounted(async () => {
  await loadStats()
  await loadAIInsights()
})

async function loadStats() {
  try {
    const res = await vitalSignsAPI.getVitalSigns(userId, {})
    const records = res.data || []
    stats.value.records = records.length
    const uniqueDays = new Set(records.map(r => r.recordDate))
    stats.value.days = uniqueDays.size
  } catch (e) {
    console.error('Failed to load stats:', e)
  }
}

async function loadAIInsights() {
  // Check cache first
  const cacheKey = `ai_summary_${userId}_${new Date().toDateString()}`
  const cached = localStorage.getItem(cacheKey)

  if (cached) {
    const data = JSON.parse(cached)
    aiSummary.value = data.summary
    recommendations.value = data.recommendations
    displayedText.value = data.summary
    return
  }

  loadingAI.value = true
  try {
    const res = await vitalSignsAPI.getVitalSigns(userId, {})
    const recentRecords = (res.data || []).slice(0, 7)

    if (recentRecords.length > 0) {
      const adviceRes = await agentAPI.getHealthAdvice({
        userId,
        recentData: recentRecords
      })

      if (adviceRes.data?.advice) {
        aiSummary.value = adviceRes.data.advice

        // Generate recommendations
        recommendations.value = [
          { icon: Droplets, title: '保持水分', content: '每天饮水 1.5-2L', type: 'hydration' },
          { icon: Footprints, title: '规律运动', content: '每周至少 150 分钟中等强度运动', type: 'exercise' },
          { icon: Bed, title: '充足睡眠', content: '保持 7-8 小时优质睡眠', type: 'sleep' },
        ]

        // Cache the result
        localStorage.setItem(cacheKey, JSON.stringify({
          summary: aiSummary.value,
          recommendations: recommendations.value,
          timestamp: Date.now()
        }))

        // Stream the text
        loadingAI.value = false
        await streamText(aiSummary.value)
      }
    } else {
      recommendations.value = [
        { icon: Droplets, title: '保持水分', content: '每天饮水 1.5-2L', type: 'hydration' },
        { icon: Footprints, title: '规律运动', content: '每周至少 150 分钟中等强度运动', type: 'exercise' },
        { icon: Bed, title: '充足睡眠', content: '保持 7-8 小时优质睡眠', type: 'sleep' },
      ]
    }
  } catch (e) {
    console.error('Failed to load AI insights:', e)
    recommendations.value = [
      { icon: Droplets, title: '保持水分', content: '每天饮水 1.5-2L', type: 'hydration' },
      { icon: Footprints, title: '规律运动', content: '每周至少 150 分钟中等强度运动', type: 'exercise' },
      { icon: Bed, title: '充足睡眠', content: '保持 7-8 小时优质睡眠', type: 'sleep' },
    ]
  } finally {
    loadingAI.value = false
  }
}

async function refreshAI() {
  const cacheKey = `ai_summary_${userId}_${new Date().toDateString()}`
  localStorage.removeItem(cacheKey)
  aiSummary.value = ''
  displayedText.value = ''
  await loadAIInsights()
}
</script>

<style scoped>
.m-home { display: flex; flex-direction: column; gap: 20px; }

.hero-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  padding: 24px;
  box-shadow: var(--shadow);
}
.hero-greeting { font-size: 24px; font-weight: 700; color: var(--text-primary); letter-spacing: -0.5px; }
.hero-date { font-size: 13px; color: var(--text-muted); margin-top: 4px; margin-bottom: 20px; }
.hero-stats { display: flex; gap: 16px; }
.hero-stat { flex: 1; text-align: center; padding: 12px; background: var(--bg-surface-2); border-radius: 12px; }
.hero-stat-val { font-size: 28px; font-weight: 800; color: var(--accent); }
.hero-stat-lbl { font-size: 11px; color: var(--text-muted); margin-top: 4px; text-transform: uppercase; letter-spacing: 0.5px; }

.section-label { font-size: 12px; font-weight: 700; color: var(--text-secondary); padding: 0 4px; text-transform: uppercase; letter-spacing: 1px; display: flex; justify-content: space-between; align-items: center; }

.refresh-btn {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 8px; padding: 6px; display: flex; align-items: center; justify-content: center;
  color: var(--accent); cursor: pointer; transition: all 0.2s;
}
.refresh-btn:active { transform: scale(0.9); background: var(--bg-surface-2); }

.quick-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.quick-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 20px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow);
  -webkit-tap-highlight-color: transparent;
}
.quick-card:active {
  transform: scale(0.95);
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.quick-icon { color: var(--category-color); }
.quick-text { font-size: 12px; color: var(--text-secondary); font-weight: 600; }

.ai-summary-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  padding: 20px;
  box-shadow: var(--shadow);
}
.ai-summary-card.loading {
  background: linear-gradient(135deg, var(--bg-surface), var(--bg-surface-2));
}
.ai-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
}
.ai-content {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.7;
}

.loading-dots {
  display: flex;
  gap: 6px;
  justify-content: center;
  padding: 20px 0;
}
.loading-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent);
  animation: bounce 1.4s infinite ease-in-out both;
}
.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }
@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.markdown-body :deep(p) { margin: 0 0 12px 0; }
.markdown-body :deep(p:last-child) { margin: 0; }
.markdown-body :deep(strong) { color: var(--text-primary); font-weight: 700; }
.markdown-body :deep(ul), .markdown-body :deep(ol) { margin: 8px 0; padding-left: 20px; }
.markdown-body :deep(li) { margin: 4px 0; }

.tips-list { display: flex; flex-direction: column; gap: 12px; }
.tip-item {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: var(--shadow);
}
.tip-icon { flex-shrink: 0; color: var(--accent); }
.tip-body { flex: 1; }
.tip-title { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.tip-desc { font-size: 13px; color: var(--text-muted); margin-top: 2px; }
</style>
