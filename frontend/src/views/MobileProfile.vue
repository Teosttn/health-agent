<template>
  <div>
  <div class="m-profile">
    <div class="avatar-section">
      <el-avatar :size="64" style="background:var(--accent);font-size:28px">{{ username?.charAt(0)?.toUpperCase() }}</el-avatar>
      <div class="user-name">{{ username }}</div>
      <div class="user-role">{{ isAdmin ? '管理员' : '普通用户' }}</div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid" v-if="userStats">
      <div class="stats-card">
        <div class="stats-icon" style="color:var(--category-exercise)">🏃</div>
        <div class="stats-value">{{ userStats.exerciseDays ?? '-' }}</div>
        <div class="stats-label">近7天运动</div>
        <div class="stats-unit">天</div>
      </div>
      <div class="stats-card">
        <div class="stats-icon" style="color:var(--category-exercise)">⏱</div>
        <div class="stats-value">{{ userStats.totalExerciseMinutes ?? '-' }}</div>
        <div class="stats-label">总运动时长</div>
        <div class="stats-unit">分钟</div>
      </div>
      <div class="stats-card">
        <div class="stats-icon" style="color:#ef4444">🔥</div>
        <div class="stats-value">{{ userStats.totalCaloriesBurned ?? '-' }}</div>
        <div class="stats-label">消耗卡路里</div>
        <div class="stats-unit">kcal</div>
      </div>
      <div class="stats-card">
        <div class="stats-icon" style="color:var(--category-sleep)">🌙</div>
        <div class="stats-value">{{ userStats.avgSleepHours ?? '-' }}</div>
        <div class="stats-label">平均睡眠</div>
        <div class="stats-unit">小时</div>
      </div>
      <div class="stats-card">
        <div class="stats-icon" style="color:#f59e0b">⭐</div>
        <div class="stats-value">{{ userStats.avgSleepQuality ?? '-' }}</div>
        <div class="stats-label">睡眠质量</div>
        <div class="stats-unit">/ 5</div>
      </div>
      <div class="stats-card">
        <div class="stats-icon" style="color:var(--category-diet)">🍽</div>
        <div class="stats-value">{{ userStats.avgDailyCalories ?? '-' }}</div>
        <div class="stats-label">日均热量</div>
        <div class="stats-unit">kcal</div>
      </div>
    </div>

    <!-- Tab Navigation -->
    <div class="tab-nav">
      <div v-for="tab in tabs" :key="tab.key" class="tab-nav-item" :class="{ active: activeTab === tab.key }" @click="activeTab = tab.key">
        <component :is="tab.icon" :size="18" :stroke-width="2" />
        <span>{{ tab.label }}</span>
      </div>
    </div>

    <!-- Tab Content -->
    <div class="tab-content">
      <!-- 个人档案 -->
      <div v-show="activeTab === 'info'" class="tab-pane">
        <!-- Profile Card View (when data exists) -->
        <div v-if="hasProfileData && !editMode" class="profile-card">
          <div class="profile-card-header">
            <div class="profile-card-title">健康档案</div>
            <button class="edit-btn" @click="editMode = true">编辑</button>
          </div>
          <div class="profile-info-grid">
            <div class="info-item">
              <div class="info-label">姓名</div>
              <div class="info-value">{{ profile.name }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">年龄</div>
              <div class="info-value">{{ profile.age }}岁</div>
            </div>
            <div class="info-item">
              <div class="info-label">性别</div>
              <div class="info-value">{{ profile.gender === 1 ? '男' : '女' }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">血型</div>
              <div class="info-value">{{ profile.bloodType }}型</div>
            </div>
            <div class="info-item full-width">
              <div class="info-label">身高</div>
              <div class="info-value">{{ profile.height }} cm</div>
            </div>
            <div class="info-item full-width" v-if="profile.medicalHistory">
              <div class="info-label">既往病史</div>
              <div class="info-value">{{ profile.medicalHistory }}</div>
            </div>
            <div class="info-item full-width" v-if="profile.allergies">
              <div class="info-label">过敏史</div>
              <div class="info-value">{{ profile.allergies }}</div>
            </div>
          </div>
        </div>

        <!-- Profile Form (when editing or no data) -->
        <div v-else class="profile-form-card">
          <div class="profile-form-header">
            <span class="profile-form-title">健康档案</span>
            <button v-if="hasProfileData" class="cancel-btn" @click="cancelEdit">取消</button>
          </div>
          <div class="profile-form-body">
            <div class="form-row">
              <div class="form-field">
                <label class="form-label">姓名</label>
                <input type="text" v-model="profile.name" class="custom-input" placeholder="输入姓名" />
              </div>
              <div class="form-field">
                <label class="form-label">年龄</label>
                <input type="number" v-model.number="profile.age" min="0" max="150" class="custom-input" placeholder="输入年龄" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-field">
                <label class="form-label">性别</label>
                <div class="gender-buttons">
                  <button class="gender-btn" :class="{ active: profile.gender === 1 }" @click="profile.gender = 1">男</button>
                  <button class="gender-btn" :class="{ active: profile.gender === 0 }" @click="profile.gender = 0">女</button>
                </div>
              </div>
              <div class="form-field">
                <label class="form-label">血型</label>
                <select v-model="profile.bloodType" class="custom-select">
                  <option value="">选择血型</option>
                  <option value="A">A型</option>
                  <option value="B">B型</option>
                  <option value="AB">AB型</option>
                  <option value="O">O型</option>
                </select>
              </div>
            </div>
            <div class="form-field">
              <label class="form-label">身高 (cm)</label>
              <input type="number" v-model.number="profile.height" min="0" max="300" step="0.1" class="custom-input" placeholder="输入身高" />
            </div>
            <div class="form-field">
              <label class="form-label">既往病史</label>
              <textarea v-model="profile.medicalHistory" rows="2" class="custom-textarea" placeholder="如无请填写「无」"></textarea>
            </div>
            <div class="form-field">
              <label class="form-label">过敏史</label>
              <textarea v-model="profile.allergies" rows="2" class="custom-textarea" placeholder="输入过敏史"></textarea>
            </div>
            <button class="save-profile-btn" @click="save" :disabled="saving">
              <Check v-if="!saving" :size="20" :stroke-width="2.5" />
              <el-icon v-else class="spin"><Loading /></el-icon>
              <span>{{ saving ? '保存中...' : '保存档案' }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 最近运动 -->
      <div v-show="activeTab === 'exercise'" class="tab-pane">
        <div class="view-toggle">
          <div class="toggle-btn" :class="{ active: exerciseViewMode === 'chart' }" @click="exerciseViewMode = 'chart'">
            <TrendingUp :size="14" :stroke-width="2" /><span>分析</span>
          </div>
          <div class="toggle-btn" :class="{ active: exerciseViewMode === 'calendar' }" @click="exerciseViewMode = 'calendar'">
            <Calendar :size="14" :stroke-width="2" /><span>日历</span>
          </div>
        </div>

        <div v-show="exerciseViewMode === 'chart'">
          <div class="chart-card">
            <div class="chart-title">运动时长（近30天）</div>
            <div v-if="exerciseLoading" class="chart-loading"><el-icon class="spin"><Loading /></el-icon></div>
            <div v-else ref="exerciseChartRef" class="chart-box"></div>
          </div>
          <div class="records-card">
            <div class="records-header-row">
              <span>运动记录</span>
              <span class="rec-count">{{ exerciseRecords.length }}</span>
            </div>
            <div v-if="exerciseRecords.length === 0" class="empty-state">暂无运动记录</div>
            <div v-else class="record-list">
              <div v-for="record in visibleExerciseRecords" :key="record.id" class="record-item clickable" @click="openDetail(record, 'exercise')">
                <Activity :size="16" :stroke-width="2" class="record-icon" />
                <div class="record-info">
                  <div class="record-name">{{ record.exerciseName }}</div>
                  <div class="record-meta">{{ record.recordDate }} · {{ record.duration }}分钟 · {{ record.intensity }}</div>
                </div>
                <ChevronRight :size="14" :stroke-width="2" class="record-arrow" />
              </div>
              <div v-if="visibleExerciseCount < exerciseRecords.length" class="load-more" @click="loadMoreExercise">
                加载更多 ({{ exerciseRecords.length - visibleExerciseCount }} 条)
              </div>
              <div v-else-if="exerciseRecords.length > 0" class="list-end">已显示全部记录</div>
            </div>
          </div>
        </div>

        <div v-show="exerciseViewMode === 'calendar'">
          <div class="cal-header">
            <button class="cal-nav" @click="prevExMonth"><ChevronLeft :size="18" /></button>
            <span class="cal-title">{{ exCalYear }}年{{ exCalMonth + 1 }}月</span>
            <button class="cal-nav" @click="nextExMonth"><ChevronRight :size="18" /></button>
          </div>
          <div class="cal-weekdays">
            <span v-for="d in ['日','一','二','三','四','五','六']" :key="d">{{ d }}</span>
          </div>
          <div class="cal-grid">
            <div v-for="(day, i) in exCalDays" :key="i" class="cal-day"
              :class="{ 'other-month': !day.current, 'has-record': day.hasRecord, 'selected': day.dateStr === exSelectedDate, 'today': day.isToday }"
              @click="day.current && selectExDate(day.dateStr)">
              <span class="cal-day-num">{{ day.day }}</span>
              <span v-if="day.hasRecord" class="cal-dot" style="background:var(--category-exercise)"></span>
            </div>
          </div>
          <div class="records-card" style="margin-top:0">
            <div class="records-header-row">
              <span>{{ exSelectedDate ? exSelectedDate + ' 的记录' : '点击日期查看记录' }}</span>
              <span class="rec-count">{{ exSelectedDayRecords.length }}</span>
            </div>
            <div v-if="exSelectedDayRecords.length === 0" class="empty-state" style="padding:20px">
              <span>{{ exSelectedDate ? '当天无记录' : '请选择日期' }}</span>
            </div>
            <div v-else class="record-list">
              <div v-for="record in exSelectedDayRecords" :key="record.id" class="record-item clickable" @click="openDetail(record, 'exercise')">
                <Activity :size="16" :stroke-width="2" class="record-icon" />
                <div class="record-info">
                  <div class="record-name">{{ record.exerciseName }}</div>
                  <div class="record-meta">{{ record.duration }}分钟 · {{ record.intensity }}</div>
                </div>
                <ChevronRight :size="14" :stroke-width="2" class="record-arrow" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 最近饮食 -->
      <div v-show="activeTab === 'diet'" class="tab-pane">
        <div class="view-toggle">
          <div class="toggle-btn" :class="{ active: dietViewMode === 'chart' }" @click="dietViewMode = 'chart'">
            <TrendingUp :size="14" :stroke-width="2" /><span>分析</span>
          </div>
          <div class="toggle-btn" :class="{ active: dietViewMode === 'calendar' }" @click="dietViewMode = 'calendar'">
            <Calendar :size="14" :stroke-width="2" /><span>日历</span>
          </div>
        </div>

        <div v-show="dietViewMode === 'chart'">
          <div class="chart-card">
            <div class="chart-title">热量摄入（近30天）</div>
            <div v-if="dietLoading" class="chart-loading"><el-icon class="spin"><Loading /></el-icon></div>
            <div v-else ref="dietChartRef" class="chart-box"></div>
          </div>
          <div class="records-card">
            <div class="records-header-row">
              <span>饮食记录</span>
              <span class="rec-count">{{ dietRecords.length }}</span>
            </div>
            <div v-if="dietRecords.length === 0" class="empty-state">暂无饮食记录</div>
            <div v-else class="record-list">
              <div v-for="record in visibleDietRecords" :key="record.id" class="record-item clickable" @click="openDetail(record, 'diet')">
                <Utensils :size="16" :stroke-width="2" class="record-icon" />
                <div class="record-info">
                  <div class="record-name">{{ record.calories }} kcal</div>
                  <div class="record-meta">{{ record.recordDate }} · 饮水 {{ record.waterIntake }}L · {{ record.mealCount }}餐</div>
                </div>
                <ChevronRight :size="14" :stroke-width="2" class="record-arrow" />
              </div>
              <div v-if="visibleDietCount < dietRecords.length" class="load-more" @click="loadMoreDiet">
                加载更多 ({{ dietRecords.length - visibleDietCount }} 条)
              </div>
              <div v-else-if="dietRecords.length > 0" class="list-end">已显示全部记录</div>
            </div>
          </div>
        </div>

        <div v-show="dietViewMode === 'calendar'">
          <div class="cal-header">
            <button class="cal-nav" @click="prevDietMonth"><ChevronLeft :size="18" /></button>
            <span class="cal-title">{{ dietCalYear }}年{{ dietCalMonth + 1 }}月</span>
            <button class="cal-nav" @click="nextDietMonth"><ChevronRight :size="18" /></button>
          </div>
          <div class="cal-weekdays">
            <span v-for="d in ['日','一','二','三','四','五','六']" :key="d">{{ d }}</span>
          </div>
          <div class="cal-grid">
            <div v-for="(day, i) in dietCalDays" :key="i" class="cal-day"
              :class="{ 'other-month': !day.current, 'has-record': day.hasRecord, 'selected': day.dateStr === dietSelectedDate, 'today': day.isToday }"
              @click="day.current && selectDietDate(day.dateStr)">
              <span class="cal-day-num">{{ day.day }}</span>
              <span v-if="day.hasRecord" class="cal-dot" style="background:var(--category-diet)"></span>
            </div>
          </div>
          <div class="records-card" style="margin-top:0">
            <div class="records-header-row">
              <span>{{ dietSelectedDate ? dietSelectedDate + ' 的记录' : '点击日期查看记录' }}</span>
              <span class="rec-count">{{ dietSelectedDayRecords.length }}</span>
            </div>
            <div v-if="dietSelectedDayRecords.length === 0" class="empty-state" style="padding:20px">
              <span>{{ dietSelectedDate ? '当天无记录' : '请选择日期' }}</span>
            </div>
            <div v-else class="record-list">
              <div v-for="record in dietSelectedDayRecords" :key="record.id" class="record-item clickable" @click="openDetail(record, 'diet')">
                <Utensils :size="16" :stroke-width="2" class="record-icon" />
                <div class="record-info">
                  <div class="record-name">{{ record.calories }} kcal</div>
                  <div class="record-meta">饮水 {{ record.waterIntake }}L · {{ record.mealCount }}餐</div>
                </div>
                <ChevronRight :size="14" :stroke-width="2" class="record-arrow" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 健康建议 -->
      <div v-show="activeTab === 'advice'" class="tab-pane">
        <div v-if="loading" class="loading-state">
          <el-icon class="spin"><Loading /></el-icon>
          <span>AI 正在分析您的健康数据...</span>
        </div>
        <div v-else-if="healthAdvice" class="advice-card">
          <div class="advice-header">
            <Sparkles :size="20" :stroke-width="2" />
            <span>AI 健康建议</span>
          </div>
          <div class="advice-content markdown-body" v-html="renderedAdviceMarkdown"></div>
        </div>
        <div v-else class="empty-state">暂无健康建议，请先记录体征数据</div>

        <div class="chart-card" v-if="!loading">
          <div class="chart-title">健康评分趋势</div>
          <div ref="healthScoreChartRef" class="chart-box"></div>
        </div>
      </div>
    </div>

    <!-- Actions -->
    <div class="action-list" v-if="activeTab === 'info'">
      <div class="action-item danger" @click="logout">
        <LogOut :size="18" :stroke-width="2" />
        <span>退出登录</span>
        <ChevronRight :size="18" :stroke-width="2" class="arrow" />
      </div>
    </div>
  </div>

  <!-- 详情抽屉 -->
  <Transition name="drawer">
    <div v-if="detailRecord" class="drawer-overlay" @click.self="detailRecord = null">
      <div class="drawer">
        <div class="drawer-handle"></div>
        <div class="drawer-header">
          <div class="drawer-title">
            <Activity v-if="detailCategory === 'exercise'" :size="18" :stroke-width="2" />
            <Utensils v-else :size="18" :stroke-width="2" />
            <span>{{ detailCategory === 'exercise' ? '运动' : '饮食' }}详情</span>
          </div>
          <button class="drawer-close" @click="detailRecord = null">×</button>
        </div>
        <div class="drawer-body">
          <div class="detail-date">{{ detailRecord.recordDate }}</div>
          <template v-if="detailCategory === 'exercise'">
            <div class="detail-row"><span class="detail-label">运动类型</span><span class="detail-value">{{ detailRecord.exerciseName }}</span></div>
            <div class="detail-row"><span class="detail-label">运动时长</span><span class="detail-value">{{ detailRecord.duration }} <em>分钟</em></span></div>
            <div class="detail-row" v-if="detailRecord.intensity"><span class="detail-label">运动强度</span><span class="detail-value">{{ detailRecord.intensity }}</span></div>
            <div class="detail-row" v-if="detailRecord.caloriesBurned"><span class="detail-label">消耗热量</span><span class="detail-value">{{ detailRecord.caloriesBurned }} <em>kcal</em></span></div>
          </template>
          <template v-else>
            <div class="detail-row" v-if="detailRecord.calories"><span class="detail-label">总热量</span><span class="detail-value">{{ detailRecord.calories }} <em>kcal</em></span></div>
            <div class="detail-row" v-if="detailRecord.waterIntake"><span class="detail-label">饮水量</span><span class="detail-value">{{ detailRecord.waterIntake }} <em>L</em></span></div>
            <div class="detail-row" v-if="detailRecord.mealCount"><span class="detail-label">进餐次数</span><span class="detail-value">{{ detailRecord.mealCount }} <em>餐</em></span></div>
            <div class="detail-row" v-if="detailRecord.protein"><span class="detail-label">蛋白质</span><span class="detail-value">{{ detailRecord.protein }} <em>g</em></span></div>
            <div class="detail-row" v-if="detailRecord.carbs"><span class="detail-label">碳水化合物</span><span class="detail-value">{{ detailRecord.carbs }} <em>g</em></span></div>
            <div class="detail-row" v-if="detailRecord.fat"><span class="detail-label">脂肪</span><span class="detail-value">{{ detailRecord.fat }} <em>g</em></span></div>
          </template>
          <div class="detail-row" v-if="detailRecord.notes"><span class="detail-label">备注</span><span class="detail-value notes-val">{{ detailRecord.notes }}</span></div>
        </div>
      </div>
    </div>
  </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { User, Activity, Utensils, Sparkles, LogOut, ChevronRight, ChevronLeft, Check, Calendar, TrendingUp } from 'lucide-vue-next'
import { healthProfileAPI, vitalSignsAPI, agentAPI } from '../api'
import * as echarts from 'echarts'
import { marked } from 'marked'

const router = useRouter()
const username = ref(localStorage.getItem('username') || '')
const isAdmin = ref(localStorage.getItem('role') === 'admin')
const userId = Number(localStorage.getItem('userId')) || 1
const saving = ref(false)
const loading = ref(false)
const activeTab = ref('info')
const editMode = ref(false)

const profile = ref({
  userId, name: '', gender: 1, age: null, height: null,
  bloodType: '', medicalHistory: '', allergies: ''
})

const hasProfileData = computed(() => {
  return profile.value.name && profile.value.age && profile.value.height
})

const tabs = [
  { key: 'info', label: '个人档案', icon: User },
  { key: 'exercise', label: '最近运动', icon: Activity },
  { key: 'diet', label: '最近饮食', icon: Utensils },
  { key: 'advice', label: '健康建议', icon: Sparkles },
]

const exerciseRecords = ref([])
const dietRecords = ref([])
const healthAdvice = ref('')
const displayedAdvice = ref('')
const isStreamingAdvice = ref(false)
const userStats = ref(null)

// 视图模式
const exerciseViewMode = ref('chart')
const dietViewMode = ref('chart')

// 无限滚动
const visibleExerciseCount = ref(10)
const visibleDietCount = ref(10)
const visibleExerciseRecords = computed(() => exerciseRecords.value.slice(0, visibleExerciseCount.value))
const visibleDietRecords = computed(() => dietRecords.value.slice(0, visibleDietCount.value))
function loadMoreExercise() { visibleExerciseCount.value += 10 }
function loadMoreDiet() { visibleDietCount.value += 10 }

// 详情抽屉
const detailRecord = ref(null)
const detailCategory = ref('')
function openDetail(r, category) { detailRecord.value = r; detailCategory.value = category }

// 日历 - 运动
const now = new Date()
const exCalYear = ref(now.getFullYear())
const exCalMonth = ref(now.getMonth())
const exSelectedDate = ref(null)
const exerciseDateSet = computed(() => new Set(exerciseRecords.value.map(r => r.recordDate?.toString().slice(0, 10))))
const exCalDays = computed(() => buildCalDays(exCalYear.value, exCalMonth.value, exerciseDateSet.value))
const exSelectedDayRecords = computed(() => {
  if (!exSelectedDate.value) return []
  return exerciseRecords.value.filter(r => r.recordDate?.toString().slice(0, 10) === exSelectedDate.value)
})
function prevExMonth() { if (exCalMonth.value === 0) { exCalYear.value--; exCalMonth.value = 11 } else { exCalMonth.value-- } }
function nextExMonth() { if (exCalMonth.value === 11) { exCalYear.value++; exCalMonth.value = 0 } else { exCalMonth.value++ } }
function selectExDate(d) { exSelectedDate.value = exSelectedDate.value === d ? null : d }

// 日历 - 饮食
const dietCalYear = ref(now.getFullYear())
const dietCalMonth = ref(now.getMonth())
const dietSelectedDate = ref(null)
const dietDateSet = computed(() => new Set(dietRecords.value.map(r => r.recordDate?.toString().slice(0, 10))))
const dietCalDays = computed(() => buildCalDays(dietCalYear.value, dietCalMonth.value, dietDateSet.value))
const dietSelectedDayRecords = computed(() => {
  if (!dietSelectedDate.value) return []
  return dietRecords.value.filter(r => r.recordDate?.toString().slice(0, 10) === dietSelectedDate.value)
})
function prevDietMonth() { if (dietCalMonth.value === 0) { dietCalYear.value--; dietCalMonth.value = 11 } else { dietCalMonth.value-- } }
function nextDietMonth() { if (dietCalMonth.value === 11) { dietCalYear.value++; dietCalMonth.value = 0 } else { dietCalMonth.value++ } }
function selectDietDate(d) { dietSelectedDate.value = dietSelectedDate.value === d ? null : d }

function buildCalDays(year, month, dateSet) {
  const firstDay = new Date(year, month, 1).getDay()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const daysInPrev = new Date(year, month, 0).getDate()
  const todayStr = new Date().toISOString().slice(0, 10)
  const days = []
  for (let i = firstDay - 1; i >= 0; i--) {
    days.push({ day: daysInPrev - i, current: false, dateStr: null, hasRecord: false, isToday: false })
  }
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    days.push({ day: d, current: true, dateStr, hasRecord: dateSet.has(dateStr), isToday: dateStr === todayStr })
  }
  const remaining = 42 - days.length
  for (let d = 1; d <= remaining; d++) {
    days.push({ day: d, current: false, dateStr: null, hasRecord: false, isToday: false })
  }
  return days
}

const renderedAdviceMarkdown = computed(() => {
  if (!displayedAdvice.value) return ''
  return marked(displayedAdvice.value, { breaks: true })
})

function streamAdviceText(text) {
  return new Promise((resolve) => {
    displayedAdvice.value = ''
    isStreamingAdvice.value = true
    let index = 0
    const interval = setInterval(() => {
      if (index < text.length) {
        displayedAdvice.value += text[index]
        index++
      } else {
        clearInterval(interval)
        isStreamingAdvice.value = false
        resolve()
      }
    }, 20)
  })
}

const exerciseChartRef = ref(null)
const dietChartRef = ref(null)
const healthScoreChartRef = ref(null)
const exerciseLoading = ref(false)
const dietLoading = ref(false)

let exerciseChartInst = null
let dietChartInst = null
let healthScoreChartInst = null

onMounted(async () => {
  await loadProfile()
  loadUserStats()
  await Promise.all([loadExerciseData(), loadDietData()])
})

watch(activeTab, async (newTab) => {
  await nextTick()
  if (newTab === 'exercise' && exerciseViewMode.value === 'chart') {
    renderExerciseChart()
  } else if (newTab === 'diet' && dietViewMode.value === 'chart') {
    renderDietChart()
  } else if (newTab === 'advice') {
    await loadHealthAdvice()
    await nextTick()
    renderHealthScoreChart()
  }
})

watch(exerciseViewMode, async (val) => {
  if (val === 'chart') { await nextTick(); renderExerciseChart() }
})

watch(dietViewMode, async (val) => {
  if (val === 'chart') { await nextTick(); renderDietChart() }
})

watch(exerciseLoading, async (val) => {
  if (!val && activeTab.value === 'exercise' && exerciseViewMode.value === 'chart') {
    await nextTick(); renderExerciseChart()
  }
})

watch(dietLoading, async (val) => {
  if (!val && activeTab.value === 'diet' && dietViewMode.value === 'chart') {
    await nextTick(); renderDietChart()
  }
})

async function loadProfile() {
  try {
    const res = await healthProfileAPI.getProfile(userId)
    if (res.data) profile.value = res.data
  } catch (e) {
    console.error('Failed to load profile:', e)
  }
}

async function loadUserStats() {
  try {
    const res = await healthProfileAPI.getStats(userId)
    userStats.value = res.data
  } catch (e) {
    console.error('Failed to load stats:', e)
  }
}

async function loadExerciseData() {
  exerciseLoading.value = true
  try {
    const res = await vitalSignsAPI.getVitalSigns(userId, {
      category: 'exercise',
      startDate: new Date(Date.now() - 30 * 86400000).toISOString().slice(0, 10)
    })
    exerciseRecords.value = res.data || []
  } catch (e) {
    console.error('Failed to load exercise data:', e)
  } finally {
    exerciseLoading.value = false
  }
}

async function loadDietData() {
  dietLoading.value = true
  try {
    const res = await vitalSignsAPI.getVitalSigns(userId, {
      category: 'diet',
      startDate: new Date(Date.now() - 30 * 86400000).toISOString().slice(0, 10)
    })
    dietRecords.value = res.data || []
  } catch (e) {
    console.error('Failed to load diet data:', e)
  } finally {
    dietLoading.value = false
  }
}

async function loadHealthAdvice() {
  if (healthAdvice.value) {
    // Already loaded, just display it
    displayedAdvice.value = healthAdvice.value
    return
  }

  loading.value = true
  try {
    const res = await vitalSignsAPI.getVitalSigns(userId, {})
    const recentRecords = (res.data || []).slice(0, 7)

    if (recentRecords.length > 0) {
      const adviceRes = await agentAPI.getHealthAdvice({ userId, recentData: recentRecords })
      if (adviceRes.data?.advice) {
        healthAdvice.value = adviceRes.data.advice
        loading.value = false
        await streamAdviceText(healthAdvice.value)
      }
    }
  } catch (e) {
    console.error('Failed to load health advice:', e)
  } finally {
    loading.value = false
  }
}

function renderExerciseChart() {
  if (!exerciseChartRef.value) return
  if (!exerciseChartInst) {
    exerciseChartInst = echarts.init(exerciseChartRef.value)
  }
  exerciseChartInst.resize()
  const dates = exerciseRecords.value.map(r => r.recordDate).reverse()
  const durations = exerciseRecords.value.map(r => r.duration || 0).reverse()
  exerciseChartInst.setOption({
    grid: { left: 50, right: 20, top: 30, bottom: 50 },
    xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 12, rotate: 0 } },
    yAxis: { type: 'value', name: '分钟', nameTextStyle: { fontSize: 12 } },
    series: [{
      data: durations,
      type: 'bar',
      itemStyle: { color: 'var(--category-exercise)', borderRadius: [4, 4, 0, 0] },
      label: { show: true, position: 'top', fontSize: 11 }
    }]
  }, true)
}

function renderDietChart() {
  if (!dietChartRef.value) return
  if (!dietChartInst) {
    dietChartInst = echarts.init(dietChartRef.value)
  }
  dietChartInst.resize()
  const dates = dietRecords.value.map(r => r.recordDate).reverse()
  const calories = dietRecords.value.map(r => r.calories || 0).reverse()
  dietChartInst.setOption({
    grid: { left: 60, right: 20, top: 30, bottom: 50 },
    xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 12, rotate: 0 } },
    yAxis: { type: 'value', name: 'kcal', nameTextStyle: { fontSize: 12 } },
    series: [{
      data: calories,
      type: 'line',
      smooth: true,
      itemStyle: { color: 'var(--category-diet)' },
      lineStyle: { width: 3 },
      areaStyle: { color: 'rgba(245, 158, 11, 0.1)' }
    }]
  }, true)
}

function renderHealthScoreChart() {
  if (!healthScoreChartRef.value) return
  if (!healthScoreChartInst) {
    healthScoreChartInst = echarts.init(healthScoreChartRef.value)
  }
  healthScoreChartInst.resize()
  const mockDates = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  const mockScores = [75, 78, 80, 77, 82, 85, 88]
  healthScoreChartInst.setOption({
    grid: { left: 50, right: 20, top: 30, bottom: 50 },
    xAxis: { type: 'category', data: mockDates, axisLabel: { fontSize: 12 } },
    yAxis: { type: 'value', min: 0, max: 100, name: '分数', nameTextStyle: { fontSize: 12 } },
    series: [{
      data: mockScores,
      type: 'line',
      smooth: true,
      itemStyle: { color: 'var(--accent)' },
      lineStyle: { width: 3 },
      areaStyle: { color: 'rgba(0, 200, 150, 0.1)' }
    }]
  }, true)
}

async function save() {
  saving.value = true
  try {
    await healthProfileAPI.saveProfile(profile.value)
    ElMessage.success('保存成功')
    editMode.value = false
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

function cancelEdit() {
  editMode.value = false
  loadProfile()
}

function logout() {
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.m-profile { display: flex; flex-direction: column; gap: 16px; padding-bottom: 16px; }
.avatar-section { display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 16px 0 8px; }
.user-name { font-size: 17px; font-weight: 700; color: var(--text-primary); }
.user-role { font-size: 12px; color: var(--text-muted); }

/* 统计卡片 */
.stats-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px;
}
.stats-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 14px; padding: 12px 8px; text-align: center;
  display: flex; flex-direction: column; align-items: center; gap: 2px;
  box-shadow: var(--shadow);
}
.stats-icon { font-size: 20px; margin-bottom: 2px; }
.stats-value { font-size: 20px; font-weight: 800; color: var(--text-primary); line-height: 1.2; }
.stats-label { font-size: 10px; color: var(--text-muted); font-weight: 600; text-transform: uppercase; letter-spacing: 0.3px; }
.stats-unit { font-size: 10px; color: var(--text-muted); }

.tab-nav {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px;
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 14px; padding: 6px; box-shadow: var(--shadow);
}
.tab-nav-item {
  display: flex; flex-direction: column; align-items: center; gap: 4px;
  padding: 10px 4px; border-radius: 10px; cursor: pointer;
  font-size: 11px; font-weight: 600; color: var(--text-muted);
  transition: all 0.15s; -webkit-tap-highlight-color: transparent;
}
.tab-nav-item.active {
  background: var(--accent); color: white;
}

.tab-content { min-height: 300px; }
.tab-pane { display: flex; flex-direction: column; gap: 16px; }

.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }

.chart-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 16px; padding: 16px; box-shadow: var(--shadow);
}
.chart-title {
  font-size: 14px; font-weight: 700; color: var(--text-primary); margin-bottom: 12px;
}
.chart-box { height: 200px; }
.chart-loading {
  height: 200px; display: flex; align-items: center; justify-content: center;
  color: var(--text-muted); font-size: 24px;
}

.records-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 16px; padding: 16px; box-shadow: var(--shadow);
}
.records-header {
  font-size: 14px; font-weight: 700; color: var(--text-primary); margin-bottom: 12px;
}
.record-list { display: flex; flex-direction: column; gap: 10px; }
.record-item {
  display: flex; align-items: center; gap: 10px; padding: 10px;
  background: var(--bg-surface-2); border-radius: 10px;
}
.record-icon { color: var(--accent); flex-shrink: 0; }
.record-info { flex: 1; }
.record-name { font-size: 13px; font-weight: 600; color: var(--text-primary); }
.record-meta { font-size: 11px; color: var(--text-muted); margin-top: 2px; }

.advice-card {
  background: linear-gradient(135deg, color-mix(in srgb, var(--accent) 10%, var(--bg-surface)), var(--bg-surface));
  border: 1px solid var(--accent); border-radius: 16px; padding: 16px; box-shadow: var(--shadow);
}
.advice-header {
  display: flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 700;
  color: var(--accent); margin-bottom: 10px;
}
.advice-content {
  font-size: 13px; color: var(--text-primary); line-height: 1.6;
}

.markdown-body :deep(p) { margin: 0 0 12px 0; }
.markdown-body :deep(p:last-child) { margin: 0; }
.markdown-body :deep(strong) { color: var(--text-primary); font-weight: 700; }
.markdown-body :deep(ul), .markdown-body :deep(ol) { margin: 8px 0; padding-left: 20px; }
.markdown-body :deep(li) { margin: 4px 0; }

.empty-state, .loading-state {
  text-align: center; color: var(--text-muted); font-size: 13px;
  padding: 40px 20px; display: flex; flex-direction: column; align-items: center; gap: 8px;
}
.spin { animation: spin 1s linear infinite; font-size: 24px; }
@keyframes spin { to { transform: rotate(360deg); } }

.action-list { display: flex; flex-direction: column; gap: 8px; }
.action-item {
  display: flex; align-items: center; gap: 12px; padding: 14px 16px;
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 12px;
  cursor: pointer; font-size: 14px; color: var(--text-primary); transition: background 0.15s;
}
.action-item:active { background: var(--menu-hover-bg); }
.action-item.danger { color: #f87171; }
.action-item span { flex: 1; }
.arrow { color: var(--text-muted); }

/* Profile Card */
.profile-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 20px; padding: 20px;
}
.profile-card-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
}
.profile-card-title { font-size: 16px; font-weight: 700; color: var(--text-primary); }
.edit-btn {
  background: var(--bg-surface-2); border: 1px solid var(--border-color);
  border-radius: 8px; padding: 6px 16px; font-size: 13px; font-weight: 600;
  color: var(--text-secondary); cursor: pointer; transition: all 0.2s;
}
.edit-btn:active { transform: scale(0.95); }
.cancel-btn {
  background: transparent; border: none; color: var(--text-muted);
  font-size: 14px; cursor: pointer; padding: 0;
}

.profile-info-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 16px;
}
.info-item {
  display: flex; flex-direction: column; gap: 6px;
  padding: 14px; background: var(--bg-surface-2); border-radius: 12px;
}
.info-item.full-width { grid-column: 1 / -1; }
.info-label {
  font-size: 11px; font-weight: 700; color: var(--text-muted);
  text-transform: uppercase; letter-spacing: 0.5px;
}
.info-value { font-size: 15px; font-weight: 600; color: var(--text-primary); }

/* Profile Form Card */
.profile-form-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 20px; padding: 20px; box-shadow: var(--shadow);
}
.profile-form-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid var(--border-color);
}
.profile-form-title { font-size: 16px; font-weight: 700; color: var(--text-primary); }
.profile-form-body { display: flex; flex-direction: column; gap: 16px; }

.form-field { display: flex; flex-direction: column; gap: 8px; }
.form-label {
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 0.5px;
}

.custom-input, .custom-select {
  width: 100%; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 12px 14px; font-size: 15px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none;
}
.custom-input:focus, .custom-select:focus {
  border-color: var(--accent); background: var(--bg-surface);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
}
.custom-input::placeholder, .custom-select::placeholder {
  color: var(--text-muted); opacity: 0.6;
}

.custom-textarea {
  width: 100%; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 12px 14px; font-size: 14px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none; resize: vertical; min-height: 60px;
}
.custom-textarea:focus {
  border-color: var(--accent); background: var(--bg-surface);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
}
.custom-textarea::placeholder {
  color: var(--text-muted); opacity: 0.6;
}

.gender-buttons {
  display: flex; gap: 10px;
}
.gender-btn {
  flex: 1; padding: 12px; border-radius: 12px; border: 2px solid var(--border-color);
  background: var(--bg-surface-2); color: var(--text-secondary);
  font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.2s;
  font-family: inherit;
}
.gender-btn.active {
  border-color: var(--accent); color: var(--accent);
  background: color-mix(in srgb, var(--accent) 10%, var(--bg-surface));
}
.gender-btn:active { transform: scale(0.98); }

.save-profile-btn {
  width: 100%; height: 52px; border-radius: 16px; border: none;
  background: var(--accent); color: white; font-size: 15px; font-weight: 700;
  display: flex; align-items: center; justify-content: center; gap: 8px;
  cursor: pointer; transition: all 0.2s; box-shadow: 0 2px 8px rgba(0, 200, 150, 0.2);
  margin-top: 8px;
}
.save-profile-btn:active { transform: scale(0.98); }
.save-profile-btn:disabled { opacity: 0.7; cursor: not-allowed; }

/* View Toggle */
.view-toggle {
  display: flex; gap: 8px; background: var(--bg-surface-2);
  border-radius: 12px; padding: 4px;
}
.toggle-btn {
  flex: 1; display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 8px; border-radius: 8px; cursor: pointer; font-size: 12px;
  color: var(--text-muted); transition: all 0.2s; font-weight: 600;
}
.toggle-btn.active {
  background: var(--bg-surface); color: var(--text-primary);
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

/* Records header row */
.records-header-row {
  display: flex; justify-content: space-between; align-items: center;
  font-size: 14px; font-weight: 700; color: var(--text-primary); margin-bottom: 12px;
}
.rec-count {
  background: var(--bg-surface-2); color: var(--text-muted);
  padding: 2px 8px; border-radius: 8px; font-size: 12px;
}

/* Clickable record */
.record-item.clickable { cursor: pointer; }
.record-item.clickable:active { background: var(--bg-surface); }
.record-arrow { color: var(--text-muted); flex-shrink: 0; }

/* Infinite scroll */
.load-more {
  text-align: center; padding: 12px; font-size: 13px; color: var(--accent);
  font-weight: 600; cursor: pointer; border-top: 1px solid var(--border-color); margin-top: 4px;
}
.list-end {
  text-align: center; padding: 10px; font-size: 12px; color: var(--text-muted);
  border-top: 1px solid var(--border-color); margin-top: 4px;
}

/* Calendar */
.cal-header {
  display: flex; align-items: center; justify-content: space-between;
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 16px; padding: 12px 16px;
}
.cal-title { font-size: 15px; font-weight: 700; color: var(--text-primary); }
.cal-nav {
  width: 32px; height: 32px; border-radius: 50%; border: none;
  background: var(--bg-surface-2); color: var(--text-secondary);
  display: flex; align-items: center; justify-content: center; cursor: pointer;
  transition: all 0.2s;
}
.cal-nav:active { transform: scale(0.9); }
.cal-weekdays {
  display: grid; grid-template-columns: repeat(7, 1fr);
  text-align: center; font-size: 11px; font-weight: 700;
  color: var(--text-muted); padding: 0 4px;
}
.cal-grid {
  display: grid; grid-template-columns: repeat(7, 1fr); gap: 4px;
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 16px; padding: 12px;
}
.cal-day {
  aspect-ratio: 1; display: flex; flex-direction: column; align-items: center;
  justify-content: center; border-radius: 10px; cursor: pointer;
  position: relative; transition: all 0.15s; gap: 2px;
}
.cal-day:active { transform: scale(0.9); }
.cal-day.other-month { opacity: 0.25; cursor: default; }
.cal-day.today .cal-day-num { color: var(--accent); font-weight: 800; }
.cal-day.selected { background: var(--accent); }
.cal-day.selected .cal-day-num { color: white; }
.cal-day.selected .cal-dot { background: white !important; }
.cal-day-num { font-size: 13px; font-weight: 600; color: var(--text-primary); }
.cal-dot { width: 5px; height: 5px; border-radius: 50%; }

/* Detail Drawer */
.drawer-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.5);
  z-index: 1000; display: flex; align-items: flex-end;
}
.drawer {
  width: 100%; background: var(--bg-surface);
  border-radius: 24px 24px 0 0; padding: 0 0 env(safe-area-inset-bottom, 16px);
  max-height: 80vh; display: flex; flex-direction: column;
}
.drawer-handle {
  width: 40px; height: 4px; background: var(--border-color);
  border-radius: 2px; margin: 12px auto 0;
}
.drawer-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 20px 12px; border-bottom: 1px solid var(--border-color);
}
.drawer-title {
  display: flex; align-items: center; gap: 8px;
  font-size: 16px; font-weight: 700; color: var(--text-primary);
}
.drawer-close {
  width: 28px; height: 28px; border-radius: 50%; border: none;
  background: var(--bg-surface-2); color: var(--text-muted);
  font-size: 18px; cursor: pointer; display: flex; align-items: center; justify-content: center;
}
.drawer-body {
  flex: 1; overflow-y: auto; padding: 16px 20px; display: flex; flex-direction: column; gap: 12px;
}
.detail-date {
  font-size: 13px; color: var(--text-muted); font-weight: 600;
  padding-bottom: 12px; border-bottom: 1px solid var(--border-color);
}
.detail-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 0; border-bottom: 1px solid var(--border-color);
}
.detail-row:last-child { border-bottom: none; }
.detail-label { font-size: 13px; color: var(--text-muted); font-weight: 600; }
.detail-value { font-size: 15px; font-weight: 700; color: var(--text-primary); }
.detail-value em { font-style: normal; font-size: 12px; color: var(--text-muted); font-weight: 400; margin-left: 2px; }
.notes-val { font-size: 13px; font-weight: 400; max-width: 60%; text-align: right; }

/* Drawer animation */
.drawer-enter-active, .drawer-leave-active { transition: opacity 0.25s; }
.drawer-enter-active .drawer, .drawer-leave-active .drawer { transition: transform 0.25s cubic-bezier(0.4, 0, 0.2, 1); }
.drawer-enter-from, .drawer-leave-to { opacity: 0; }
.drawer-enter-from .drawer, .drawer-leave-to .drawer { transform: translateY(100%); }
</style>
