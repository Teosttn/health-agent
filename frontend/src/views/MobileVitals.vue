<template>
  <div>
  <div class="m-vitals">
    <!-- Category Tabs -->
    <div class="tab-row">
      <div v-for="t in tabs" :key="t.key"
        class="tab-btn"
        :class="{ active: activeTab === t.key }"
        :style="{ '--tab-color': t.color }"
        @click="switchTab(t.key)">
        <component :is="t.icon" :size="20" :stroke-width="2.5" />
        <span>{{ t.label }}</span>
      </div>
    </div>

    <!-- View Mode Toggle -->
    <div class="view-toggle">
      <div class="toggle-btn" :class="{ active: viewMode === 'chart' }" @click="viewMode = 'chart'">
        <TrendingUp :size="16" :stroke-width="2" />
        <span>分析</span>
      </div>
      <div class="toggle-btn" :class="{ active: viewMode === 'calendar' }" @click="viewMode = 'calendar'">
        <Calendar :size="16" :stroke-width="2" />
        <span>日历</span>
      </div>
      <div class="toggle-btn" :class="{ active: viewMode === 'entry' }" @click="viewMode = 'entry'">
        <Plus :size="16" :stroke-width="2" />
        <span>录入</span>
      </div>
    </div>

    <!-- Chart View -->
    <div v-if="viewMode === 'chart'" class="chart-view">
      <div class="chart-card" :style="{ '--category-color': currentTab.color }">
        <div class="chart-header">
          <div class="chart-title">{{ currentTab.label }}趋势</div>
          <div class="chart-period">近30天</div>
        </div>
        <div ref="chartRef" class="chart-container"></div>
      </div>

      <!-- Stats Cards -->
      <div class="stats-grid">
        <div class="stat-card" v-for="stat in currentStats" :key="stat.label">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-change" :class="stat.trend">{{ stat.change }}</div>
        </div>
      </div>

      <!-- Records with infinite scroll -->
      <div class="records-section">
        <div class="section-header">
          <span>全部记录</span>
          <span class="record-count">{{ records.length }}</span>
        </div>
        <div v-if="loading" class="loading-state">
          <el-icon class="spin"><Loading /></el-icon>
        </div>
        <div v-else-if="records.length === 0" class="empty-state">
          <component :is="currentTab.icon" :size="48" :stroke-width="1.5" class="empty-icon" />
          <div class="empty-text">暂无{{ currentTab.label }}记录</div>
          <div class="empty-hint">点击上方"录入"开始记录</div>
        </div>
        <div v-else class="record-list" ref="recordListRef">
          <div v-for="r in visibleRecords" :key="r.id"
            class="record-item"
            @click="openDetail(r)"
            @touchstart="onTouchStart($event, r.id)"
            @touchmove="onTouchMove"
            @touchend="onTouchEnd(r.id)">
            <div class="record-date">{{ formatDate(r.recordDate) }}</div>
            <div class="record-content">
              <template v-if="activeTab === 'basic'">
                <span v-if="r.heartRate">心率 {{ r.heartRate }}</span>
                <span v-if="r.weight">{{ r.weight }}kg</span>
                <span v-if="r.systolicPressure">{{ r.systolicPressure }}/{{ r.diastolicPressure }}</span>
              </template>
              <template v-if="activeTab === 'sleep'">
                <span>{{ r.sleepHours }}h</span>
                <span>{{ '★'.repeat(r.sleepQuality || 0) }}</span>
              </template>
              <template v-if="activeTab === 'diet'">
                <span>{{ r.calories }} kcal</span>
                <span v-if="r.waterIntake">{{ r.waterIntake }}L</span>
              </template>
              <template v-if="activeTab === 'exercise'">
                <span>{{ r.exerciseName }}</span>
                <span>{{ r.duration }}min</span>
              </template>
            </div>
            <ChevronRight :size="14" :stroke-width="2" class="record-arrow" />
            <div class="delete-action" v-if="longPressId === r.id" @click.stop="confirmDelete(r.id)">
              删除
            </div>
          </div>
          <div v-if="visibleCount < records.length" class="load-more" @click="loadMore">
            <span>加载更多 ({{ records.length - visibleCount }} 条)</span>
          </div>
          <div v-else-if="records.length > 0" class="list-end">已显示全部记录</div>
        </div>
      </div>
    </div>

    <!-- Calendar View -->
    <div v-else-if="viewMode === 'calendar'" class="calendar-view">
      <div class="cal-header">
        <button class="cal-nav" @click="prevMonth"><ChevronLeft :size="18" /></button>
        <span class="cal-title">{{ calYear }}年{{ calMonth + 1 }}月</span>
        <button class="cal-nav" @click="nextMonth"><ChevronRight :size="18" /></button>
      </div>
      <div class="cal-weekdays">
        <span v-for="d in ['日','一','二','三','四','五','六']" :key="d">{{ d }}</span>
      </div>
      <div class="cal-grid">
        <div v-for="(day, i) in calDays" :key="i"
          class="cal-day"
          :class="{
            'other-month': !day.current,
            'has-record': day.hasRecord,
            'selected': day.dateStr === selectedDate,
            'today': day.isToday
          }"
          @click="day.current && selectDate(day.dateStr)">
          <span class="cal-day-num">{{ day.day }}</span>
          <span v-if="day.hasRecord" class="cal-dot" :style="{ background: currentTab.color }"></span>
        </div>
      </div>

      <!-- Selected day records -->
      <div class="cal-records">
        <div class="section-header">
          <span>{{ selectedDate ? selectedDate + ' 的记录' : '点击日期查看记录' }}</span>
          <span class="record-count">{{ selectedDayRecords.length }}</span>
        </div>
        <div v-if="selectedDayRecords.length === 0" class="empty-state" style="padding:24px">
          <div class="empty-text">{{ selectedDate ? '当天无记录' : '请选择日期' }}</div>
        </div>
        <div v-else class="record-list">
          <div v-for="r in selectedDayRecords" :key="r.id" class="record-item" @click="openDetail(r)">
            <div class="record-date">{{ formatDate(r.recordDate) }}</div>
            <div class="record-content">
              <template v-if="activeTab === 'basic'">
                <span v-if="r.heartRate">心率 {{ r.heartRate }}</span>
                <span v-if="r.weight">{{ r.weight }}kg</span>
                <span v-if="r.systolicPressure">{{ r.systolicPressure }}/{{ r.diastolicPressure }}</span>
              </template>
              <template v-if="activeTab === 'sleep'">
                <span>{{ r.sleepHours }}h</span>
                <span>{{ '★'.repeat(r.sleepQuality || 0) }}</span>
              </template>
              <template v-if="activeTab === 'diet'">
                <span>{{ r.calories }} kcal</span>
                <span v-if="r.waterIntake">{{ r.waterIntake }}L</span>
              </template>
              <template v-if="activeTab === 'exercise'">
                <span>{{ r.exerciseName }}</span>
                <span>{{ r.duration }}min</span>
              </template>
            </div>
            <ChevronRight :size="14" :stroke-width="2" class="record-arrow" />
          </div>
        </div>
      </div>
    </div>

    <!-- Entry Form View -->
    <div v-else class="entry-view">
      <!-- Basic Vitals Form -->
      <div v-if="activeTab === 'basic'" class="form-card">
        <div class="form-section">
          <div class="field-group">
            <label class="field-label">心率 <span class="unit">bpm</span></label>
            <input type="number" v-model.number="form.heartRate" min="30" max="200" class="custom-input" placeholder="60-100" />
            <div class="field-hint" :class="form.heartRate && (form.heartRate < 60 || form.heartRate > 100) ? 'warn' : 'ok'">
              {{ form.heartRate ? (form.heartRate < 60 || form.heartRate > 100 ? '异常范围' : '正常范围') : '正常 60-100' }}
            </div>
          </div>
          <div class="field-group">
            <label class="field-label">体重 <span class="unit">kg</span></label>
            <input type="number" v-model.number="form.weight" min="0" step="0.1" class="custom-input" placeholder="输入体重" />
          </div>
        </div>
        <div class="form-section">
          <div class="field-group">
            <label class="field-label">收缩压 <span class="unit">mmHg</span></label>
            <input type="number" v-model.number="form.systolicPressure" min="60" max="250" class="custom-input" placeholder="收缩压" />
          </div>
          <div class="field-group">
            <label class="field-label">舒张压 <span class="unit">mmHg</span></label>
            <input type="number" v-model.number="form.diastolicPressure" min="40" max="150" class="custom-input" placeholder="舒张压" />
          </div>
        </div>
        <div class="form-section">
          <div class="field-group">
            <label class="field-label">血糖 <span class="unit">mmol/L</span></label>
            <input type="number" v-model.number="form.bloodSugar" min="0" step="0.1" class="custom-input" placeholder="血糖值" />
          </div>
          <div class="field-group">
            <label class="field-label">体温 <span class="unit">℃</span></label>
            <input type="number" v-model.number="form.temperature" min="35" max="42" step="0.1" class="custom-input" placeholder="36.5" />
          </div>
        </div>
      </div>

      <!-- Sleep Form -->
      <div v-if="activeTab === 'sleep'" class="form-card">
        <div class="sleep-duration-section">
          <label class="field-label">睡眠时长</label>
          <div class="duration-display">{{ form.sleepHours || 0 }}<span class="unit-lg">小时</span></div>
          <el-slider v-model="form.sleepHours" :min="0" :max="12" :step="0.5" show-stops />
        </div>
        <div class="quality-section">
          <label class="field-label">睡眠质量</label>
          <div class="quality-stars">
            <span v-for="q in 5" :key="q" class="quality-star" :class="{ active: form.sleepQuality >= q }" @click="form.sleepQuality = q">★</span>
          </div>
          <div class="quality-label">{{ sleepQualityLabel }}</div>
        </div>
        <div class="form-section">
          <div class="field-group">
            <label class="field-label">夜醒次数</label>
            <div class="stepper">
              <button class="stepper-btn" @click="form.wakeCount = Math.max(0, (form.wakeCount||0) - 1)">-</button>
              <span class="stepper-val">{{ form.wakeCount || 0 }}</span>
              <button class="stepper-btn" @click="form.wakeCount = (form.wakeCount||0) + 1">+</button>
            </div>
          </div>
        </div>
      </div>

      <!-- Diet Form -->
      <div v-if="activeTab === 'diet'" class="form-card">
        <div class="water-section">
          <label class="field-label">饮水量 <span class="unit">{{ form.waterIntake || 0 }}L / 2L</span></label>
          <div class="water-track">
            <div v-for="n in 8" :key="n" class="water-cup" :class="{ filled: (form.waterIntake || 0) >= n * 0.25 }" @click="form.waterIntake = n * 0.25">
              <Droplet :size="20" :stroke-width="2" />
            </div>
          </div>
        </div>
        <div class="form-section">
          <div class="field-group">
            <label class="field-label">总热量 <span class="unit">kcal</span></label>
            <input type="number" v-model.number="form.calories" min="0" class="custom-input" placeholder="输入热量" />
          </div>
          <div class="field-group">
            <label class="field-label">进餐次数</label>
            <div class="stepper">
              <button class="stepper-btn" @click="form.mealCount = Math.max(0, (form.mealCount||0) - 1)">-</button>
              <span class="stepper-val">{{ form.mealCount || 0 }}</span>
              <button class="stepper-btn" @click="form.mealCount = (form.mealCount||0) + 1">+</button>
            </div>
          </div>
        </div>
        <div class="nutrition-section">
          <label class="field-label">三大营养素 <span class="unit">克</span></label>
          <div class="nutrition-grid">
            <div class="nutrition-item">
              <div class="nutrition-label">蛋白质</div>
              <input type="number" v-model.number="form.protein" min="0" step="0.1" class="custom-input-small" placeholder="0" />
            </div>
            <div class="nutrition-item">
              <div class="nutrition-label">碳水</div>
              <input type="number" v-model.number="form.carbs" min="0" step="0.1" class="custom-input-small" placeholder="0" />
            </div>
            <div class="nutrition-item">
              <div class="nutrition-label">脂肪</div>
              <input type="number" v-model.number="form.fat" min="0" step="0.1" class="custom-input-small" placeholder="0" />
            </div>
          </div>
        </div>
      </div>

      <!-- Exercise Form -->
      <div v-if="activeTab === 'exercise'" class="form-card">
        <div class="exercise-type-section">
          <label class="field-label">运动类型</label>
          <div class="exercise-grid">
            <div v-for="t in exerciseTypes" :key="t.id ?? t.name" class="exercise-btn" :class="{ active: form.exerciseName === t.name }" @click="form.exerciseName = t.name; form.exerciseDictId = t.id">
              <component :is="t.icon" :size="22" :stroke-width="2" />
              <span>{{ t.name }}</span>
            </div>
          </div>
        </div>
        <div class="duration-section">
          <label class="field-label">运动时长</label>
          <div class="duration-display">{{ form.exerciseDuration || 0 }}<span class="unit-lg">分钟</span></div>
          <el-slider v-model="form.exerciseDuration" :min="0" :max="120" :step="5" show-stops />
        </div>
        <div class="intensity-section">
          <label class="field-label">运动强度</label>
          <div class="intensity-row">
            <div v-for="i in intensities" :key="i.val" class="intensity-btn" :class="{ active: form.exerciseIntensity === i.val }" @click="form.exerciseIntensity = i.val">
              {{ i.label }}
            </div>
          </div>
        </div>
        <div class="form-section">
          <div class="field-group">
            <label class="field-label">消耗热量 <span class="unit">kcal (可选)</span></label>
            <input type="number" v-model.number="form.caloriesBurned" min="0" class="custom-input" placeholder="消耗热量" />
          </div>
        </div>
      </div>

      <!-- Notes -->
      <div class="notes-section">
        <label class="field-label">备注</label>
        <textarea v-model="form.notes" rows="2" placeholder="记录今天的感受..." class="custom-textarea"></textarea>
      </div>

      <!-- Save Button -->
      <button class="save-btn" :class="{ saving }" @click="save" :disabled="saving">
        <Check v-if="!saving" :size="20" :stroke-width="2.5" />
        <el-icon v-else class="spin"><Loading /></el-icon>
        <span>{{ saving ? '保存中...' : '保存记录' }}</span>
      </button>
    </div>
  </div>

  <!-- 详情抽屉 -->
  <Transition name="drawer">
    <div v-if="detailRecord" class="drawer-overlay" @click.self="detailRecord = null">
      <div class="drawer">
        <div class="drawer-handle"></div>
        <div class="drawer-header">
          <div class="drawer-title">
            <component :is="currentTab.icon" :size="18" :stroke-width="2" />
            <span>{{ currentTab.label }}详情</span>
          </div>
          <button class="drawer-close" @click="detailRecord = null">×</button>
        </div>
        <div class="drawer-body">
          <div class="detail-date">{{ detailRecord.recordDate }}</div>

          <!-- basic -->
          <template v-if="activeTab === 'basic'">
            <div class="detail-row" v-if="detailRecord.heartRate"><span class="detail-label">心率</span><span class="detail-value">{{ detailRecord.heartRate }} <em>bpm</em></span></div>
            <div class="detail-row" v-if="detailRecord.systolicPressure"><span class="detail-label">血压</span><span class="detail-value">{{ detailRecord.systolicPressure }}/{{ detailRecord.diastolicPressure }} <em>mmHg</em></span></div>
            <div class="detail-row" v-if="detailRecord.bloodSugar"><span class="detail-label">血糖</span><span class="detail-value">{{ detailRecord.bloodSugar }} <em>mmol/L</em></span></div>
            <div class="detail-row" v-if="detailRecord.weight"><span class="detail-label">体重</span><span class="detail-value">{{ detailRecord.weight }} <em>kg</em></span></div>
            <div class="detail-row" v-if="detailRecord.temperature"><span class="detail-label">体温</span><span class="detail-value">{{ detailRecord.temperature }} <em>℃</em></span></div>
          </template>

          <!-- sleep -->
          <template v-if="activeTab === 'sleep'">
            <div class="detail-row"><span class="detail-label">睡眠时长</span><span class="detail-value">{{ detailRecord.sleepHours }} <em>小时</em></span></div>
            <div class="detail-row"><span class="detail-label">睡眠质量</span><span class="detail-value">{{ '★'.repeat(detailRecord.sleepQuality || 0) }} ({{ detailRecord.sleepQuality }}/5)</span></div>
            <div class="detail-row" v-if="detailRecord.wakeCount != null"><span class="detail-label">夜醒次数</span><span class="detail-value">{{ detailRecord.wakeCount }} <em>次</em></span></div>
          </template>

          <!-- diet -->
          <template v-if="activeTab === 'diet'">
            <div class="detail-row" v-if="detailRecord.calories"><span class="detail-label">总热量</span><span class="detail-value">{{ detailRecord.calories }} <em>kcal</em></span></div>
            <div class="detail-row" v-if="detailRecord.waterIntake"><span class="detail-label">饮水量</span><span class="detail-value">{{ detailRecord.waterIntake }} <em>L</em></span></div>
            <div class="detail-row" v-if="detailRecord.mealCount"><span class="detail-label">进餐次数</span><span class="detail-value">{{ detailRecord.mealCount }} <em>餐</em></span></div>
            <div class="detail-row" v-if="detailRecord.protein"><span class="detail-label">蛋白质</span><span class="detail-value">{{ detailRecord.protein }} <em>g</em></span></div>
            <div class="detail-row" v-if="detailRecord.carbs"><span class="detail-label">碳水化合物</span><span class="detail-value">{{ detailRecord.carbs }} <em>g</em></span></div>
            <div class="detail-row" v-if="detailRecord.fat"><span class="detail-label">脂肪</span><span class="detail-value">{{ detailRecord.fat }} <em>g</em></span></div>
          </template>

          <!-- exercise -->
          <template v-if="activeTab === 'exercise'">
            <div class="detail-row"><span class="detail-label">运动类型</span><span class="detail-value">{{ detailRecord.exerciseName }}</span></div>
            <div class="detail-row"><span class="detail-label">运动时长</span><span class="detail-value">{{ detailRecord.duration }} <em>分钟</em></span></div>
            <div class="detail-row" v-if="detailRecord.intensity"><span class="detail-label">运动强度</span><span class="detail-value">{{ detailRecord.intensity }}</span></div>
            <div class="detail-row" v-if="detailRecord.caloriesBurned"><span class="detail-label">消耗热量</span><span class="detail-value">{{ detailRecord.caloriesBurned }} <em>kcal</em></span></div>
          </template>

          <div class="detail-row" v-if="detailRecord.notes"><span class="detail-label">备注</span><span class="detail-value notes-val">{{ detailRecord.notes }}</span></div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-delete-btn" @click="confirmDelete(detailRecord.id); detailRecord = null">删除记录</button>
        </div>
      </div>
    </div>
  </Transition>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { Heart, Moon, Utensils, Activity, PersonStanding, Bike, Waves, Dumbbell, Sparkles, CircleDot, TrendingUp, Plus, Check, Droplet, ChevronRight, ChevronLeft, Calendar } from 'lucide-vue-next'
import { vitalSignsAPI, exerciseDictAPI } from '../api/index.js'
import * as echarts from 'echarts'

const route = useRoute()
const userId = Number(localStorage.getItem('userId')) || 1

const tabs = [
  { key: 'basic', label: '体征', icon: Heart, color: 'var(--category-basic)' },
  { key: 'sleep', label: '睡眠', icon: Moon, color: 'var(--category-sleep)' },
  { key: 'diet', label: '饮食', icon: Utensils, color: 'var(--category-diet)' },
  { key: 'exercise', label: '运动', icon: Activity, color: 'var(--category-exercise)' },
]

const activeTab = ref(route.query.tab || 'basic')
const viewMode = ref('chart')
const currentTab = computed(() => tabs.find(t => t.key === activeTab.value))
const records = ref([])
const saving = ref(false)
const loading = ref(false)
const chartRef = ref(null)
const recordListRef = ref(null)
const longPressId = ref(null)
const longPressTimer = ref(null)
const touchStartX = ref(0)

// 无限滚动
const visibleCount = ref(10)
const visibleRecords = computed(() => records.value.slice(0, visibleCount.value))
function loadMore() { visibleCount.value += 10 }

// 详情抽屉
const detailRecord = ref(null)
function openDetail(r) {
  if (longPressId.value) return
  detailRecord.value = r
}

// 日历
const now = new Date()
const calYear = ref(now.getFullYear())
const calMonth = ref(now.getMonth())
const selectedDate = ref(null)

const recordDateSet = computed(() => new Set(records.value.map(r => r.recordDate?.toString().slice(0, 10))))

const calDays = computed(() => {
  const year = calYear.value
  const month = calMonth.value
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
    days.push({ day: d, current: true, dateStr, hasRecord: recordDateSet.value.has(dateStr), isToday: dateStr === todayStr })
  }
  const remaining = 42 - days.length
  for (let d = 1; d <= remaining; d++) {
    days.push({ day: d, current: false, dateStr: null, hasRecord: false, isToday: false })
  }
  return days
})

const selectedDayRecords = computed(() => {
  if (!selectedDate.value) return []
  return records.value.filter(r => r.recordDate?.toString().slice(0, 10) === selectedDate.value)
})

function selectDate(dateStr) { selectedDate.value = selectedDate.value === dateStr ? null : dateStr }
function prevMonth() { if (calMonth.value === 0) { calYear.value--; calMonth.value = 11 } else { calMonth.value-- } }
function nextMonth() { if (calMonth.value === 11) { calYear.value++; calMonth.value = 0 } else { calMonth.value++ } }

const newForm = () => ({
  recordDate: new Date().toISOString().slice(0, 10),
  protein: null,
  carbs: null,
  fat: null,
  caloriesBurned: null,
  exerciseName: null,
  exerciseDictId: null
})
const form = ref(newForm())

const exerciseTypes = ref([])

const iconMap = {
  running: PersonStanding, walking: PersonStanding, swimming: Waves,
  cycling: Bike, strength: Dumbbell, yoga: Sparkles, ball: CircleDot, rope: Activity, other: Activity
}

async function loadExerciseDict() {
  try {
    const res = await exerciseDictAPI.getList()
    exerciseTypes.value = (res.data || []).map(d => ({
      id: d.id,
      name: d.name,
      icon: iconMap[d.icon] || Activity
    }))
  } catch {
    exerciseTypes.value = [{ id: null, name: '其他', icon: Activity }]
  }
}

const intensities = [
  { val: '低强度', label: '低' },
  { val: '中等', label: '中' },
  { val: '高强度', label: '高' }
]

const sleepQualityLabel = computed(() => {
  const labels = ['', '很差', '较差', '一般', '较好', '很好']
  return labels[form.value.sleepQuality || 0] || '点击评分'
})

const currentStats = computed(() => {
  if (records.value.length === 0) return []
  const recent = records.value.slice(0, 7)

  if (activeTab.value === 'basic') {
    const avgHR = (recent.reduce((sum, r) => sum + (r.heartRate || 0), 0) / recent.length).toFixed(0)
    const avgWeight = (recent.reduce((sum, r) => sum + (r.weight || 0), 0) / recent.length).toFixed(1)
    return [
      { label: '平均心率', value: `${avgHR} bpm`, change: '+2%', trend: 'up' },
      { label: '平均体重', value: `${avgWeight} kg`, change: '-0.5kg', trend: 'down' },
      { label: '记录天数', value: recent.length, change: '本周', trend: 'neutral' }
    ]
  } else if (activeTab.value === 'sleep') {
    const avgSleep = (recent.reduce((sum, r) => sum + (r.sleepHours || 0), 0) / recent.length).toFixed(1)
    const avgQuality = (recent.reduce((sum, r) => sum + (r.sleepQuality || 0), 0) / recent.length).toFixed(1)
    return [
      { label: '平均时长', value: `${avgSleep}h`, change: '+0.5h', trend: 'up' },
      { label: '平均质量', value: `${avgQuality}★`, change: '良好', trend: 'up' },
      { label: '记录天数', value: recent.length, change: '本周', trend: 'neutral' }
    ]
  } else if (activeTab.value === 'diet') {
    const avgCal = (recent.reduce((sum, r) => sum + (r.calories || 0), 0) / recent.length).toFixed(0)
    const avgWater = (recent.reduce((sum, r) => sum + (r.waterIntake || 0), 0) / recent.length).toFixed(1)
    return [
      { label: '平均热量', value: `${avgCal} kcal`, change: '适中', trend: 'neutral' },
      { label: '平均饮水', value: `${avgWater}L`, change: '充足', trend: 'up' },
      { label: '记录天数', value: recent.length, change: '本周', trend: 'neutral' }
    ]
  } else if (activeTab.value === 'exercise') {
    const totalDuration = recent.reduce((sum, r) => sum + (r.duration || 0), 0)
    const avgDuration = (totalDuration / recent.length).toFixed(0)
    return [
      { label: '总时长', value: `${totalDuration}min`, change: '本周', trend: 'neutral' },
      { label: '平均时长', value: `${avgDuration}min`, change: '良好', trend: 'up' },
      { label: '运动天数', value: recent.length, change: '本周', trend: 'neutral' }
    ]
  }
  return []
})

function formatDate(dateStr) {
  const date = new Date(dateStr)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === today.toDateString()) return '今天'
  if (date.toDateString() === yesterday.toDateString()) return '昨天'
  return `${date.getMonth() + 1}/${date.getDate()}`
}

function switchTab(key) {
  activeTab.value = key
  form.value = newForm()
  viewMode.value = 'chart'
  visibleCount.value = 10
  selectedDate.value = null
  detailRecord.value = null
}

watch(activeTab, () => loadRecords())
watch(viewMode, async (newMode) => {
  if (newMode === 'chart') {
    await nextTick()
    renderChart()
  }
})

onMounted(() => {
  loadExerciseDict()
  loadRecords()
})

async function loadRecords() {
  loading.value = true
  visibleCount.value = 10
  try {
    const startDate = new Date(Date.now() - 30 * 86400000).toISOString().slice(0, 10)
    const res = await vitalSignsAPI.getVitalSigns(userId, { category: activeTab.value, startDate })
    records.value = res.data || []
    await nextTick()
    if (viewMode.value === 'chart') renderChart()
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function renderChart() {
  if (!chartRef.value || records.value.length === 0) return
  const chart = echarts.init(chartRef.value)
  const recent = [...records.value].reverse()
  const dates = recent.map(r => formatDate(r.recordDate))
  let option = {}

  const categoryColor = currentTab.value.color

  if (activeTab.value === 'basic') {
    const heartRates = recent.map(r => r.heartRate || null)
    const weights = recent.map(r => r.weight || null)
    option = {
      grid: { left: 50, right: 50, top: 40, bottom: 40 },
      tooltip: { trigger: 'axis' },
      legend: { bottom: 5, textStyle: { fontSize: 11 } },
      xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
      yAxis: [
        { type: 'value', name: '心率 (bpm)', nameTextStyle: { fontSize: 11 }, position: 'left' },
        { type: 'value', name: '体重 (kg)', nameTextStyle: { fontSize: 11 }, position: 'right' }
      ],
      series: [
        {
          name: '心率',
          data: heartRates,
          type: 'line',
          smooth: true,
          yAxisIndex: 0,
          itemStyle: { color: '#ef4444' },
          lineStyle: { width: 3 }
        },
        {
          name: '体重',
          data: weights,
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          itemStyle: { color: categoryColor },
          lineStyle: { width: 3 }
        }
      ]
    }
  } else if (activeTab.value === 'sleep') {
    const sleepHours = recent.map(r => r.sleepHours || null)
    const sleepQuality = recent.map(r => r.sleepQuality || null)
    option = {
      grid: { left: 50, right: 50, top: 40, bottom: 40 },
      tooltip: { trigger: 'axis' },
      legend: { bottom: 5, textStyle: { fontSize: 11 } },
      xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
      yAxis: [
        { type: 'value', name: '时长 (h)', nameTextStyle: { fontSize: 11 }, min: 0, max: 12, position: 'left' },
        { type: 'value', name: '质量 (★)', nameTextStyle: { fontSize: 11 }, min: 0, max: 5, position: 'right' }
      ],
      series: [
        {
          name: '睡眠时长',
          data: sleepHours,
          type: 'bar',
          yAxisIndex: 0,
          itemStyle: { color: categoryColor, borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '睡眠质量',
          data: sleepQuality,
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          itemStyle: { color: '#f59e0b' },
          lineStyle: { width: 3 }
        }
      ]
    }
  } else if (activeTab.value === 'diet') {
    const calories = recent.map(r => r.calories || null)
    const waterIntake = recent.map(r => (r.waterIntake || 0) * 1000)
    option = {
      grid: { left: 50, right: 50, top: 40, bottom: 40 },
      tooltip: { trigger: 'axis' },
      legend: { bottom: 5, textStyle: { fontSize: 11 } },
      xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
      yAxis: [
        { type: 'value', name: '热量 (kcal)', nameTextStyle: { fontSize: 11 }, position: 'left' },
        { type: 'value', name: '饮水 (ml)', nameTextStyle: { fontSize: 11 }, position: 'right' }
      ],
      series: [
        {
          name: '热量',
          data: calories,
          type: 'line',
          smooth: true,
          yAxisIndex: 0,
          itemStyle: { color: categoryColor },
          areaStyle: { color: 'rgba(245, 158, 11, 0.1)' },
          lineStyle: { width: 3 }
        },
        {
          name: '饮水',
          data: waterIntake,
          type: 'bar',
          yAxisIndex: 1,
          itemStyle: { color: '#3b82f6', borderRadius: [4, 4, 0, 0] }
        }
      ]
    }
  } else if (activeTab.value === 'exercise') {
    const durations = recent.map(r => r.duration || null)
    const caloriesBurned = recent.map(r => r.caloriesBurned || null)
    option = {
      grid: { left: 50, right: 50, top: 40, bottom: 40 },
      tooltip: { trigger: 'axis' },
      legend: { bottom: 5, textStyle: { fontSize: 11 } },
      xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
      yAxis: [
        { type: 'value', name: '时长 (min)', nameTextStyle: { fontSize: 11 }, position: 'left' },
        { type: 'value', name: '消耗 (kcal)', nameTextStyle: { fontSize: 11 }, position: 'right' }
      ],
      series: [
        {
          name: '运动时长',
          data: durations,
          type: 'bar',
          yAxisIndex: 0,
          itemStyle: { color: categoryColor, borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '消耗热量',
          data: caloriesBurned,
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          itemStyle: { color: '#ef4444' },
          lineStyle: { width: 3 }
        }
      ]
    }
  }
  chart.setOption(option)
}

async function save() {
  if (activeTab.value === 'basic') {
    if (!form.value.heartRate) return ElMessage.warning('请输入心率')
    if (!form.value.weight) return ElMessage.warning('请输入体重')
  }
  if (activeTab.value === 'sleep') {
    if (!form.value.sleepHours && form.value.sleepHours !== 0) return ElMessage.warning('请设置睡眠时长')
    if (!form.value.sleepQuality) return ElMessage.warning('请评价睡眠质量')
  }
  if (activeTab.value === 'diet') {
    if (!form.value.calories) return ElMessage.warning('请输入热量')
  }
  if (activeTab.value === 'exercise') {
    if (!form.value.exerciseName) return ElMessage.warning('请选择运动类型')
    if (!form.value.exerciseDuration) return ElMessage.warning('请设置运动时长')
  }

  saving.value = true
  try {
    const payload = { ...form.value, userId, category: activeTab.value }
    await vitalSignsAPI.addVitalSigns(payload)
    ElMessage.success('记录已保存')
    form.value = newForm()
    await loadRecords()
    viewMode.value = 'chart'
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

function onTouchStart(event, id) {
  touchStartX.value = event.touches[0].clientX
  longPressTimer.value = setTimeout(() => {
    longPressId.value = id
  }, 500)
}

function onTouchMove(event) {
  const moveX = event.touches[0].clientX
  if (Math.abs(moveX - touchStartX.value) > 10) {
    clearTimeout(longPressTimer.value)
    longPressId.value = null
  }
}

function onTouchEnd(id) {
  clearTimeout(longPressTimer.value)
}

async function confirmDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除这条记录？', '提示', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await vitalSignsAPI.deleteVitalSigns(id, activeTab.value)
    ElMessage.success('已删除')
    longPressId.value = null
    await loadRecords()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
    longPressId.value = null
  }
}
</script>

<style scoped>
.m-vitals { display: flex; flex-direction: column; gap: 20px; padding-bottom: 20px; }

/* Tabs */
.tab-row { display: flex; gap: 12px; }
.tab-btn {
  flex: 1; display: flex; flex-direction: column; align-items: center; gap: 6px;
  padding: 14px 8px; border-radius: 16px; cursor: pointer; font-size: 12px;
  background: var(--bg-surface); border: 2px solid var(--border-color);
  color: var(--text-muted); transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  -webkit-tap-highlight-color: transparent; font-weight: 600;
}
.tab-btn.active {
  border-color: var(--tab-color); color: var(--tab-color);
  background: color-mix(in srgb, var(--tab-color) 5%, var(--bg-surface));
}

/* View Toggle */
.view-toggle {
  display: flex; gap: 8px; background: var(--bg-surface-2);
  border-radius: 12px; padding: 4px;
}
.toggle-btn {
  flex: 1; display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 10px; border-radius: 8px; cursor: pointer; font-size: 13px;
  color: var(--text-muted); transition: all 0.2s; font-weight: 600;
}
.toggle-btn.active {
  background: var(--bg-surface); color: var(--text-primary);
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

/* Chart View */
.chart-view { display: flex; flex-direction: column; gap: 20px; }

.chart-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 20px; padding: 20px; box-shadow: var(--shadow);
}
.chart-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
}
.chart-title { font-size: 16px; font-weight: 700; color: var(--text-primary); }
.chart-period {
  font-size: 12px; color: var(--text-muted); background: var(--bg-surface-2);
  padding: 4px 10px; border-radius: 8px;
}
.chart-container { height: 200px; }

/* Stats Grid */
.stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.stat-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 16px; padding: 16px 12px; text-align: center;
}
.stat-label { font-size: 11px; color: var(--text-muted); margin-bottom: 8px; text-transform: uppercase; letter-spacing: 0.5px; }
.stat-value { font-size: 20px; font-weight: 800; color: var(--text-primary); margin-bottom: 4px; }
.stat-change { font-size: 11px; font-weight: 600; }
.stat-change.up { color: #10b981; }
.stat-change.down { color: #ef4444; }
.stat-change.neutral { color: var(--text-muted); }

/* Records Section */
.records-section {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 20px; padding: 20px;
}
.section-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
  font-size: 14px; font-weight: 700; color: var(--text-primary);
}
.record-count {
  background: var(--bg-surface-2); color: var(--text-muted);
  padding: 2px 8px; border-radius: 8px; font-size: 12px;
}

.loading-state, .empty-state {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 40px 20px; color: var(--text-muted);
}
.empty-icon { opacity: 0.3; margin-bottom: 12px; }
.empty-text { font-size: 14px; font-weight: 600; margin-bottom: 4px; }
.empty-hint { font-size: 12px; }

.record-list { display: flex; flex-direction: column; gap: 12px; }
.record-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 12px; background: var(--bg-surface-2); border-radius: 12px;
  position: relative; transition: all 0.2s;
}
.record-item:active { background: var(--bg-surface); }
.record-date { font-size: 12px; font-weight: 600; color: var(--text-secondary); min-width: 50px; }
.record-content {
  display: flex; gap: 12px; flex-wrap: wrap; justify-content: flex-end;
  font-size: 12px; color: var(--text-muted);
}
.record-content span {
  background: var(--bg-surface); padding: 4px 8px; border-radius: 6px;
  border: 1px solid var(--border-color);
}

.delete-action {
  position: absolute; right: 12px; top: 50%; transform: translateY(-50%);
  background: #ef4444; color: white; padding: 6px 16px; border-radius: 8px;
  font-size: 13px; font-weight: 600; cursor: pointer;
  animation: slideIn 0.2s ease-out;
}
@keyframes slideIn {
  from { opacity: 0; transform: translateY(-50%) translateX(10px); }
  to { opacity: 1; transform: translateY(-50%) translateX(0); }
}

/* Entry View */
.entry-view { display: flex; flex-direction: column; gap: 16px; padding-bottom: 20px; }

.form-card {
  background: var(--bg-surface); border: 1px solid var(--border-color);
  border-radius: 20px; padding: 20px; display: flex; flex-direction: column; gap: 20px;
  overflow: hidden;
}

.form-section { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.field-group { display: flex; flex-direction: column; gap: 8px; min-width: 0; }
.field-label {
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 0.5px;
}
.unit { font-weight: 400; color: var(--text-muted); text-transform: none; }
.field-input { width: 100%; min-width: 0; }
.field-hint { font-size: 11px; margin-top: 4px; font-weight: 600; }
.field-hint.warn { color: #ef4444; }
.field-hint.ok { color: #10b981; }

/* Custom Inputs - Instagram Style */
.custom-input, .custom-input-small {
  width: 100%; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 12px 14px; font-size: 15px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none;
}
.custom-input:focus, .custom-input-small:focus {
  border-color: var(--accent); background: var(--bg-surface);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
}
.custom-input::placeholder, .custom-input-small::placeholder {
  color: var(--text-muted); opacity: 0.6;
}
.custom-input-small {
  padding: 8px 10px; font-size: 14px; text-align: center;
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

/* Sleep */
.sleep-duration-section, .duration-section { display: flex; flex-direction: column; gap: 12px; }
.duration-display {
  font-size: 48px; font-weight: 800; text-align: center;
  background: linear-gradient(135deg, var(--accent), var(--accent-hover));
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.unit-lg { font-size: 18px; font-weight: 400; color: var(--text-muted); }

.quality-section { display: flex; flex-direction: column; gap: 12px; }
.quality-stars { display: flex; gap: 8px; justify-content: center; }
.quality-star {
  font-size: 36px; color: var(--border-color); cursor: pointer;
  transition: all 0.2s; -webkit-tap-highlight-color: transparent;
}
.quality-star.active { color: #f59e0b; transform: scale(1.1); }
.quality-label { text-align: center; font-size: 13px; color: var(--text-muted); }

.stepper {
  display: flex; align-items: center; justify-content: center; gap: 16px;
  background: var(--bg-surface-2); border-radius: 12px; padding: 8px;
}
.stepper-btn {
  width: 36px; height: 36px; border-radius: 50%; border: none;
  background: var(--bg-surface); color: var(--text-primary);
  font-size: 18px; font-weight: 700; cursor: pointer;
  transition: all 0.2s; box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}
.stepper-btn:active { transform: scale(0.9); }
.stepper-val { font-size: 24px; font-weight: 800; color: var(--text-primary); min-width: 40px; text-align: center; }

/* Diet */
.water-section { display: flex; flex-direction: column; gap: 12px; }
.water-track {
  display: grid; grid-template-columns: repeat(8, 1fr); gap: 8px;
}
.water-cup {
  aspect-ratio: 1; display: flex; align-items: center; justify-content: center;
  background: var(--bg-surface-2); border: 2px solid var(--border-color);
  border-radius: 12px; cursor: pointer; color: var(--text-muted);
  transition: all 0.2s; -webkit-tap-highlight-color: transparent;
}
.water-cup.filled {
  background: color-mix(in srgb, var(--category-diet) 15%, var(--bg-surface));
  border-color: var(--category-diet); color: var(--category-diet);
}
.water-cup:active { transform: scale(0.9); }

.nutrition-section { display: flex; flex-direction: column; gap: 12px; }
.nutrition-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.nutrition-item {
  display: flex; flex-direction: column; gap: 8px; align-items: center;
  padding: 12px 8px; background: var(--bg-surface-2); border-radius: 12px;
  min-width: 0;
}
.nutrition-label { font-size: 11px; font-weight: 700; color: var(--text-secondary); text-transform: uppercase; }

/* Exercise */
.exercise-type-section { display: flex; flex-direction: column; gap: 12px; }
.exercise-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; }
.exercise-btn {
  display: flex; flex-direction: column; align-items: center; gap: 6px;
  padding: 14px 8px; border-radius: 14px; cursor: pointer; font-size: 11px;
  background: var(--bg-surface-2); border: 2px solid var(--border-color);
  color: var(--text-secondary); transition: all 0.2s; font-weight: 600;
  -webkit-tap-highlight-color: transparent;
}
.exercise-btn.active {
  border-color: var(--category-exercise); color: var(--category-exercise);
  background: color-mix(in srgb, var(--category-exercise) 10%, var(--bg-surface));
}

.intensity-section { display: flex; flex-direction: column; gap: 12px; }
.intensity-row { display: flex; gap: 10px; }
.intensity-btn {
  flex: 1; text-align: center; padding: 12px; border-radius: 12px; cursor: pointer;
  font-size: 14px; font-weight: 700; border: 2px solid var(--border-color);
  background: var(--bg-surface-2); color: var(--text-secondary); transition: all 0.2s;
}
.intensity-btn.active {
  border-color: var(--category-exercise); color: var(--category-exercise);
  background: color-mix(in srgb, var(--category-exercise) 10%, var(--bg-surface));
}

/* Notes */
.notes-section { display: flex; flex-direction: column; gap: 8px; }

/* Save Button */
.save-btn {
  width: 100%; height: 52px; border-radius: 16px; border: none;
  background: var(--accent); color: white; font-size: 15px; font-weight: 700;
  display: flex; align-items: center; justify-content: center; gap: 8px;
  cursor: pointer; transition: all 0.2s; box-shadow: 0 2px 8px rgba(0, 200, 150, 0.2);
}
.save-btn:active { transform: scale(0.98); }
.save-btn.saving { opacity: 0.7; cursor: not-allowed; }

.spin { animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

/* 无限滚动 */
.record-arrow { color: var(--text-muted); flex-shrink: 0; }
.load-more {
  text-align: center; padding: 14px; font-size: 13px; color: var(--accent);
  font-weight: 600; cursor: pointer; border-top: 1px solid var(--border-color);
}
.list-end {
  text-align: center; padding: 12px; font-size: 12px; color: var(--text-muted);
  border-top: 1px solid var(--border-color);
}

/* 日历视图 */
.calendar-view { display: flex; flex-direction: column; gap: 16px; }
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
.cal-records { display: flex; flex-direction: column; gap: 0; }

/* 详情抽屉 */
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
.drawer-footer {
  padding: 12px 20px; border-top: 1px solid var(--border-color);
}
.drawer-delete-btn {
  width: 100%; padding: 12px; border-radius: 12px; border: none;
  background: color-mix(in srgb, #ef4444 10%, var(--bg-surface));
  color: #ef4444; font-size: 14px; font-weight: 700; cursor: pointer;
}

/* 抽屉动画 */
.drawer-enter-active, .drawer-leave-active { transition: opacity 0.25s; }
.drawer-enter-active .drawer, .drawer-leave-active .drawer { transition: transform 0.25s cubic-bezier(0.4, 0, 0.2, 1); }
.drawer-enter-from, .drawer-leave-to { opacity: 0; }
.drawer-enter-from .drawer, .drawer-leave-to .drawer { transform: translateY(100%); }
</style>

