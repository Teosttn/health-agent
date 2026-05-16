<template>
  <div class="vitals-page">
    <el-tabs v-model="activeCategory" @tab-change="loadData" class="category-tabs">
      <el-tab-pane label="基础体征" name="basic" />
      <el-tab-pane label="睡眠" name="sleep" />
      <el-tab-pane label="饮食" name="diet" />
      <el-tab-pane label="运动" name="exercise" />
    </el-tabs>

    <div class="tab-content">
      <!-- 基础体征 -->
      <div v-if="activeCategory === 'basic'">
        <div class="action-bar">
          <el-button type="primary" @click="openDialog('basic')">+ 添加记录</el-button>
        </div>
        <div class="table-wrap">
          <el-table :data="records" class="data-table">
            <el-table-column prop="recordDate" label="日期" width="110" />
            <el-table-column label="心率(次/分)" width="110">
              <template #default="{ row }">
                <span :class="row.heartRate < 60 || row.heartRate > 100 ? 'abnormal' : 'normal'">{{ row.heartRate }}</span>
              </template>
            </el-table-column>
            <el-table-column label="血压(mmHg)" width="120">
              <template #default="{ row }">
                <span :class="row.systolicPressure >= 140 ? 'abnormal' : 'normal'" class="nowrap">{{ row.systolicPressure }}/{{ row.diastolicPressure }}</span>
              </template>
            </el-table-column>
            <el-table-column label="血糖(mmol/L)" width="120">
              <template #default="{ row }">
                <span :class="row.bloodSugar > 6.1 ? 'abnormal' : 'normal'">{{ row.bloodSugar }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="weight" label="体重(kg)" width="100" />
            <el-table-column prop="temperature" label="体温(℃)" width="100" />
            <el-table-column prop="notes" label="备注" min-width="120" />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" link size="small" @click="deleteRecord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <!-- 睡眠 -->
      <div v-if="activeCategory === 'sleep'">
        <div class="action-bar">
          <el-button type="primary" @click="openDialog('sleep')">+ 添加记录</el-button>
        </div>
        <div class="table-wrap">
          <el-table :data="records" class="data-table">
            <el-table-column prop="recordDate" label="日期" width="110" />
            <el-table-column prop="sleepHours" label="睡眠时长(h)" width="120" />
            <el-table-column label="睡眠质量" width="160">
              <template #default="{ row }">
                <el-rate :model-value="row.sleepQuality" disabled :max="5" />
              </template>
            </el-table-column>
            <el-table-column prop="wakeCount" label="夜醒次数" width="100" />
            <el-table-column prop="notes" label="备注" min-width="120" />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" link size="small" @click="deleteRecord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <!-- 饮食 -->
      <div v-if="activeCategory === 'diet'">
        <div class="action-bar">
          <el-button type="primary" @click="openDialog('diet')">+ 添加记录</el-button>
        </div>
        <div class="table-wrap">
          <el-table :data="records" class="data-table">
            <el-table-column prop="recordDate" label="日期" width="110" />
            <el-table-column prop="calories" label="热量(kcal)" width="120" />
            <el-table-column prop="waterIntake" label="饮水量(L)" width="110" />
            <el-table-column prop="mealCount" label="进餐次数" width="100" />
            <el-table-column prop="notes" label="备注" min-width="120" />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" link size="small" @click="deleteRecord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <!-- 运动 -->
      <div v-if="activeCategory === 'exercise'">
        <div class="action-bar">
          <el-button type="primary" @click="openDialog('exercise')">+ 添加记录</el-button>
        </div>
        <div class="table-wrap">
          <el-table :data="records" class="data-table">
            <el-table-column prop="recordDate" label="日期" width="110" />
            <el-table-column prop="exerciseType" label="运动类型" width="110" />
            <el-table-column prop="exerciseDuration" label="时长(min)" width="110" />
            <el-table-column prop="exerciseIntensity" label="强度" width="90" />
            <el-table-column prop="notes" label="备注" min-width="120" />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" link size="small" @click="deleteRecord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 添加记录弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="日期" prop="recordDate">
          <el-date-picker v-model="form.recordDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>

        <!-- 基础体征字段 -->
        <template v-if="activeCategory === 'basic'">
          <div class="form-row">
            <el-form-item label="心率(次/分)" prop="heartRate"><el-input-number v-model="form.heartRate" :min="30" :max="200" style="width:100%" /></el-form-item>
            <el-form-item label="体重(kg)" prop="weight"><el-input-number v-model="form.weight" :precision="1" :min="1" :max="300" style="width:100%" /></el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="收缩压(mmHg)" prop="systolicPressure"><el-input-number v-model="form.systolicPressure" :min="60" :max="250" style="width:100%" /></el-form-item>
            <el-form-item label="舒张压(mmHg)" prop="diastolicPressure"><el-input-number v-model="form.diastolicPressure" :min="40" :max="150" style="width:100%" /></el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="血糖(mmol/L)" prop="bloodSugar"><el-input-number v-model="form.bloodSugar" :precision="1" :min="1" :max="30" style="width:100%" /></el-form-item>
            <el-form-item label="体温(℃)" prop="temperature"><el-input-number v-model="form.temperature" :precision="1" :min="35" :max="42" style="width:100%" /></el-form-item>
          </div>
        </template>

        <!-- 睡眠字段 -->
        <template v-if="activeCategory === 'sleep'">
          <div class="form-row">
            <el-form-item label="睡眠时长(h)" prop="sleepHours"><el-input-number v-model="form.sleepHours" :precision="1" :min="0" :max="24" style="width:100%" /></el-form-item>
            <el-form-item label="夜醒次数" prop="wakeCount"><el-input-number v-model="form.wakeCount" :min="0" :max="20" style="width:100%" /></el-form-item>
          </div>
          <el-form-item label="睡眠质量" prop="sleepQuality">
            <el-rate v-model="form.sleepQuality" :max="5" />
          </el-form-item>
        </template>

        <!-- 饮食字段 -->
        <template v-if="activeCategory === 'diet'">
          <div class="form-row">
            <el-form-item label="热量(kcal)" prop="calories"><el-input-number v-model="form.calories" :min="0" :max="10000" style="width:100%" /></el-form-item>
            <el-form-item label="饮水量(L)" prop="waterIntake"><el-input-number v-model="form.waterIntake" :precision="1" :min="0" :max="20" style="width:100%" /></el-form-item>
          </div>
          <el-form-item label="进餐次数" prop="mealCount"><el-input-number v-model="form.mealCount" :min="0" :max="10" style="width:100%" /></el-form-item>
        </template>

        <!-- 运动字段 -->
        <template v-if="activeCategory === 'exercise'">
          <el-form-item label="运动类型" prop="exerciseType">
            <el-select v-model="form.exerciseType" style="width:100%">
              <el-option v-for="t in exerciseTypes" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <div class="form-row">
            <el-form-item label="时长(min)" prop="exerciseDuration"><el-input-number v-model="form.exerciseDuration" :min="1" :max="600" style="width:100%" /></el-form-item>
            <el-form-item label="强度" prop="exerciseIntensity">
              <el-select v-model="form.exerciseIntensity" style="width:100%">
                <el-option label="低强度" value="低强度" />
                <el-option label="中等" value="中等" />
                <el-option label="高强度" value="高强度" />
              </el-select>
            </el-form-item>
          </div>
        </template>

        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRecord" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { vitalSignsAPI } from '../api/index.js'

const userId = ref(Number(localStorage.getItem('userId')) || 2)
const activeCategory = ref('basic')
const records = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()

const exerciseTypes = ['慢跑', '快走', '游泳', '骑行', '力量训练', '瑜伽', '篮球', '足球', '羽毛球', '其他']
const form = ref({})
const dialogTitles = { basic: '添加基础体征', sleep: '添加睡眠记录', diet: '添加饮食记录', exercise: '添加运动记录' }
const dialogTitle = ref('')

const required = { required: true, message: '此项不能为空', trigger: 'blur' }
const rules = computed(() => {
  const base = { recordDate: [required] }
  if (activeCategory.value === 'basic') return {
    ...base,
    heartRate: [required, { type: 'number', min: 30, max: 200, message: '心率范围 30-200', trigger: 'blur' }],
    systolicPressure: [required, { type: 'number', min: 60, max: 250, message: '收缩压范围 60-250', trigger: 'blur' }],
    diastolicPressure: [required, { type: 'number', min: 40, max: 150, message: '舒张压范围 40-150', trigger: 'blur' }],
    bloodSugar: [required, { type: 'number', min: 1, max: 30, message: '血糖范围 1-30', trigger: 'blur' }],
    temperature: [required, { type: 'number', min: 35, max: 42, message: '体温范围 35-42', trigger: 'blur' }],
    weight: [required, { type: 'number', min: 1, max: 300, message: '体重范围 1-300', trigger: 'blur' }],
  }
  if (activeCategory.value === 'sleep') return {
    ...base,
    sleepHours: [required, { type: 'number', min: 0, max: 24, message: '睡眠时长 0-24h', trigger: 'blur' }],
    sleepQuality: [required],
    wakeCount: [required],
  }
  if (activeCategory.value === 'diet') return {
    ...base,
    calories: [required],
    waterIntake: [required],
    mealCount: [required],
  }
  if (activeCategory.value === 'exercise') return {
    ...base,
    exerciseType: [required],
    exerciseDuration: [required, { type: 'number', min: 1, message: '时长至少1分钟', trigger: 'blur' }],
    exerciseIntensity: [required],
  }
  return base
})

onMounted(() => loadData())

async function loadData() {
  try {
    const res = await vitalSignsAPI.getVitalSigns(userId.value, { category: activeCategory.value })
    records.value = res.data
  } catch {
    ElMessage.error('加载失败')
  }
}

function openDialog(category) {
  dialogTitle.value = dialogTitles[category]
  form.value = { recordDate: new Date().toISOString().slice(0, 10), category }
  dialogVisible.value = true
  formRef.value?.resetFields()
}

async function saveRecord() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    form.value.userId = userId.value
    await vitalSignsAPI.addVitalSigns(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

async function deleteRecord(row) {
  await ElMessageBox.confirm('确认删除这条记录？', '提示', { type: 'warning' })
  try {
    await vitalSignsAPI.deleteVitalSigns(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch {
    ElMessage.error('删除失败')
  }
}
</script>

<style scoped>
.vitals-page { padding: 0; }
.action-bar { margin-bottom: 16px; }
.table-wrap { overflow-x: auto; width: 100%; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.abnormal { color: #f87171; font-weight: 600; white-space: nowrap; }
.normal { color: #34d399; white-space: nowrap; }
.nowrap { white-space: nowrap; }
:deep(.el-tabs__item) { color: var(--text-secondary); font-size: 15px; }
:deep(.el-tabs__item.is-active) { color: var(--accent); }
:deep(.el-tabs__active-bar) { background: var(--accent); }
:deep(.el-tabs__nav-wrap::after) { background: var(--border-color); }
</style>
