<template>
  <div class="profile-page">
    <div class="page-layout">
      <!-- 左侧表单 -->
      <div class="form-section">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>个人健康档案</span>
              <el-button type="primary" size="small" @click="saveProfile" :loading="saving">
                保存档案
              </el-button>
            </div>
          </template>

          <el-form :model="profile" label-position="top" class="profile-form">
            <div class="form-row">
              <el-form-item label="姓名">
                <el-input v-model="profile.name" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="年龄">
                <el-input-number v-model="profile.age" :min="0" :max="150" style="width:100%" />
              </el-form-item>
            </div>

            <div class="form-row">
              <el-form-item label="性别">
                <el-radio-group v-model="profile.gender">
                  <el-radio-button :label="1">男</el-radio-button>
                  <el-radio-button :label="0">女</el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="血型">
                <el-select v-model="profile.bloodType" placeholder="选择血型" style="width:100%">
                  <el-option label="A 型" value="A" />
                  <el-option label="B 型" value="B" />
                  <el-option label="AB 型" value="AB" />
                  <el-option label="O 型" value="O" />
                </el-select>
              </el-form-item>
            </div>

            <el-form-item label="身高 (cm)">
              <el-input-number v-model="profile.height" :min="0" :max="300" :precision="1" style="width:100%" />
            </el-form-item>

            <el-form-item label="既往病史">
              <el-input v-model="profile.medicalHistory" type="textarea" :rows="3"
                placeholder="请描述您的既往病史，如无请填写「无」" />
            </el-form-item>

            <el-form-item label="家族病史">
              <el-input v-model="profile.familyHistory" type="textarea" :rows="3"
                placeholder="请描述家族遗传病史，如高血压、糖尿病等" />
            </el-form-item>

            <el-form-item label="过敏史">
              <el-input v-model="profile.allergies" type="textarea" :rows="2"
                placeholder="请描述药物或食物过敏史" />
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <!-- 右侧 AI 分析 -->
      <div class="analysis-section">
        <el-card class="analysis-card">
          <template #header>
            <div class="card-header">
              <span>🤖 AI 健康风险分析</span>
              <el-button size="small" @click="analyzeProfile" :loading="analyzing">
                开始分析
              </el-button>
            </div>
          </template>

          <div v-if="!analysis && !analyzing" class="empty-state">
            <div class="empty-icon">🔍</div>
            <p>填写档案后点击「开始分析」</p>
            <p class="empty-sub">AI 将分析您的遗传风险和健康隐患</p>
          </div>

          <div v-if="analyzing" class="analyzing-state">
            <el-icon class="loading-icon"><Loading /></el-icon>
            <p>AI 正在分析您的健康档案...</p>
          </div>

          <div v-if="analysis" class="analysis-result">
            <pre>{{ analysis }}</pre>
          </div>
        </el-card>

        <!-- 档案摘要 -->
        <el-card class="summary-card" v-if="profile.name">
          <template #header>
            <span>档案摘要</span>
          </template>
          <div class="summary-items">
            <div class="summary-item">
              <span class="summary-label">姓名</span>
              <span class="summary-value">{{ profile.name || '-' }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">年龄</span>
              <span class="summary-value">{{ profile.age ? profile.age + ' 岁' : '-' }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">性别</span>
              <span class="summary-value">{{ profile.gender === 1 ? '男' : '女' }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">血型</span>
              <span class="summary-value">{{ profile.bloodType ? profile.bloodType + ' 型' : '-' }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">身高</span>
              <span class="summary-value">{{ profile.height ? profile.height + ' cm' : '-' }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { healthProfileAPI, agentAPI } from '../api'

const userId = Number(localStorage.getItem('userId')) || 1
const profile = ref({
  userId,
  name: '',
  gender: 1,
  age: null,
  height: null,
  bloodType: '',
  medicalHistory: '',
  familyHistory: '',
  allergies: ''
})

const analysis = ref('')
const saving = ref(false)
const analyzing = ref(false)

onMounted(async () => {
  try {
    const res = await healthProfileAPI.getProfile(userId)
    if (res.data) profile.value = res.data
  } catch {}
})

const saveProfile = async () => {
  saving.value = true
  try {
    await healthProfileAPI.saveProfile(profile.value)
    ElMessage.success('档案保存成功')
  } catch {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

const analyzeProfile = async () => {
  analyzing.value = true
  analysis.value = ''
  try {
    const res = await agentAPI.analyzeProfile(profile.value)
    analysis.value = res.data.analysis
  } catch {
    ElMessage.error('分析失败，请检查网���连接')
  } finally {
    analyzing.value = false
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 1100px;
  margin: 0 auto;
}

.page-layout {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* 分析区域 */
.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #8b949e;
}

.empty-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.empty-sub {
  font-size: 12px;
  margin-top: 6px;
  color: #484f58;
}

.analyzing-state {
  text-align: center;
  padding: 40px 20px;
  color: #8b949e;
}

.loading-icon {
  font-size: 32px;
  animation: spin 1s linear infinite;
  margin-bottom: 12px;
  display: block;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.analysis-result pre {
  white-space: pre-wrap;
  font-family: inherit;
  font-size: 13px;
  line-height: 1.7;
  color: #c9d1d9;
}

/* 摘要卡片 */
.summary-card {
  margin-top: 16px;
}

.summary-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #21262d;
}

.summary-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.summary-label {
  font-size: 13px;
  color: #8b949e;
}

.summary-value {
  font-size: 13px;
  color: #e6edf3;
  font-weight: 500;
}
</style>
