<template>
  <div class="knowledge-page">
    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-box">
        <el-input
          v-model="searchQuery"
          placeholder="搜索健康知识，如：高血压、糖尿病、睡眠..."
          size="large"
          @keyup.enter="search"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="search" :loading="searching">搜索</el-button>
          </template>
        </el-input>
        <div class="hot-tags">
          <span class="hot-label">热门：</span>
          <el-tag
            v-for="tag in hotTags"
            :key="tag"
            class="hot-tag"
            @click="quickSearch(tag)"
          >{{ tag }}</el-tag>
        </div>
      </div>
    </div>

    <div class="content-layout">
      <!-- 左侧知识列表 -->
      <div class="list-section">
        <!-- AI 搜索结果 -->
        <el-card v-if="aiResult" class="ai-result-card">
          <template #header>
            <div class="card-header">
              <span>🤖 AI 解答</span>
              <el-tag type="success" size="small">智能回答</el-tag>
            </div>
          </template>
          <pre class="ai-text">{{ aiResult }}</pre>
        </el-card>

        <!-- 知识库列表 -->
        <el-card>
          <template #header>
            <div class="card-header">
              <span>知识库</span>
              <el-button size="small" type="primary" @click="showAddDialog = true">+ 添加</el-button>
            </div>
          </template>

          <div v-if="knowledgeList.length === 0" class="empty-state">
            <div class="empty-icon">📚</div>
            <p>暂无知识条目</p>
          </div>

          <div class="knowledge-list">
            <div
              v-for="item in knowledgeList"
              :key="item.id"
              class="knowledge-item"
              @click="selectItem(item)"
              :class="{ active: selectedItem?.id === item.id }"
            >
              <div class="item-header">
                <el-tag :type="getCategoryType(item.category)" size="small">{{ item.category }}</el-tag>
                <span class="item-title">{{ item.diseaseName }}</span>
              </div>
              <p class="item-summary">{{ item.symptoms?.slice(0, 80) }}{{ item.symptoms?.length > 80 ? '...' : '' }}</p>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 右侧详情 -->
      <div class="detail-section">
        <el-card v-if="selectedItem" class="detail-card">
          <template #header>
            <div class="card-header">
              <el-tag :type="getCategoryType(selectedItem.category)">{{ selectedItem.category }}</el-tag>
              <el-button size="small" type="danger" text @click="deleteItem(selectedItem.id)">删除</el-button>
            </div>
          </template>
          <h2 class="detail-title">{{ selectedItem.diseaseName }}</h2>
          <div class="detail-meta">
            <span>分类：{{ selectedItem.category }}</span>
          </div>
          <div class="detail-section-block" v-if="selectedItem.symptoms">
            <div class="detail-label">症状</div>
            <div class="detail-content">{{ selectedItem.symptoms }}</div>
          </div>
          <div class="detail-section-block" v-if="selectedItem.causes">
            <div class="detail-label">病因</div>
            <div class="detail-content">{{ selectedItem.causes }}</div>
          </div>
          <div class="detail-section-block" v-if="selectedItem.treatment">
            <div class="detail-label">治疗方法</div>
            <div class="detail-content">{{ selectedItem.treatment }}</div>
          </div>
          <div class="detail-section-block" v-if="selectedItem.prevention">
            <div class="detail-label">预防措施</div>
            <div class="detail-content">{{ selectedItem.prevention }}</div>
          </div>
          <div class="detail-section-block" v-if="selectedItem.dietAdvice">
            <div class="detail-label">饮食建议</div>
            <div class="detail-content">{{ selectedItem.dietAdvice }}</div>
          </div>
          <div v-if="selectedItem.relatedDiseases" class="detail-tags">
            <div class="detail-label" style="margin-bottom:8px">相关疾病</div>
            <el-tag v-for="tag in selectedItem.relatedDiseases?.split(',')" :key="tag" size="small" class="detail-tag">{{ tag }}</el-tag>
          </div>
        </el-card>

        <div v-else class="empty-detail">
          <div class="empty-icon">📖</div>
          <p>选择左侧条目查看详情</p>
          <p class="empty-sub">或搜索获取 AI 智能解答</p>
        </div>
      </div>
    </div>

    <!-- 添加知识对话框 -->
    <el-dialog v-model="showAddDialog" title="添加知识条目" width="560px">
      <el-form :model="newItem" label-position="top">
        <el-form-item label="标题">
          <el-input v-model="newItem.title" placeholder="知识条目标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="newItem.category" style="width:100%">
            <el-option label="疾病" value="疾病" />
            <el-option label="症状" value="症状" />
            <el-option label="药物" value="药物" />
            <el-option label="营养" value="营养" />
            <el-option label="运动" value="运动" />
            <el-option label="心理" value="心理" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="newItem.content" type="textarea" :rows="5" placeholder="详细内容" />
        </el-form-item>
        <el-form-item label="标签（逗号分隔）">
          <el-input v-model="newItem.tags" placeholder="如：心脏,血压,预防" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addKnowledge" :loading="adding">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { knowledgeAPI, agentAPI } from '../api'

const searchQuery = ref('')
const knowledgeList = ref([])
const selectedItem = ref(null)
const aiResult = ref('')
const searching = ref(false)
const showAddDialog = ref(false)
const adding = ref(false)

const newItem = ref({ title: '', category: '疾病', content: '', tags: '', source: '' })

const hotTags = ['高血压', '糖尿病', '心脏病', '失眠', '肥胖', '骨质疏松']

const getCategoryType = (cat) => {
  const map = { '疾病': 'danger', '症状': 'warning', '药物': 'info', '营养': 'success', '运动': '', '心理': 'info' }
  return map[cat] || ''
}

onMounted(async () => {
  await loadKnowledge()
})

const loadKnowledge = async () => {
  try {
    const res = await knowledgeAPI.getKnowledge()
    knowledgeList.value = res.data || []
  } catch {}
}

const search = async () => {
  if (!searchQuery.value.trim()) return
  searching.value = true
  aiResult.value = ''
  try {
    const res = await agentAPI.queryKnowledge({ query: searchQuery.value })
    aiResult.value = res.data.answer
  } catch {
    ElMessage.error('搜索失败')
  } finally {
    searching.value = false
  }
}

const quickSearch = (tag) => {
  searchQuery.value = tag
  search()
}

const selectItem = (item) => {
  selectedItem.value = item
}

const addKnowledge = async () => {
  adding.value = true
  try {
    await knowledgeAPI.addKnowledge(newItem.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    newItem.value = { title: '', category: '疾病', content: '', tags: '', source: '' }
    await loadKnowledge()
  } catch {
    ElMessage.error('添加失败')
  } finally {
    adding.value = false
  }
}

const deleteItem = async (id) => {
  await ElMessageBox.confirm('确认删除该条目？', '提示', { type: 'warning' })
  try {
    await knowledgeAPI.deleteKnowledge(id)
    ElMessage.success('删除成功')
    selectedItem.value = null
    await loadKnowledge()
  } catch {
    ElMessage.error('删除失败')
  }
}
</script>

<style scoped>
.knowledge-page { max-width: 1100px; margin: 0 auto; }

.search-section { margin-bottom: 24px; }
.search-box {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 24px;
}
.hot-tags { display: flex; align-items: center; gap: 8px; margin-top: 12px; flex-wrap: wrap; }
.hot-label { font-size: 13px; color: var(--text-muted); }
.hot-tag {
  cursor: pointer;
  background: var(--bg-surface-2) !important;
  border-color: var(--border-color) !important;
  color: var(--text-secondary) !important;
  transition: border-color 0.15s, color 0.15s;
}
.hot-tag:hover { border-color: var(--accent) !important; color: var(--accent) !important; }

.content-layout { display: grid; grid-template-columns: 1fr 420px; gap: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }

.ai-result-card { margin-bottom: 16px; }
.ai-text {
  white-space: pre-wrap; font-family: inherit;
  font-size: 14px; line-height: 1.7; color: var(--text-primary);
}

.empty-state { text-align: center; padding: 40px; color: var(--text-muted); }
.empty-icon { font-size: 40px; margin-bottom: 12px; }
.knowledge-list { display: flex; flex-direction: column; gap: 8px; }

.knowledge-item {
  padding: 12px;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  cursor: pointer;
  transition: border-color 0.15s, background 0.15s;
}
.knowledge-item:hover { border-color: var(--accent); background: var(--menu-hover-bg); }
.knowledge-item.active { border-color: var(--accent); background: var(--menu-active-bg); }

.item-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.item-title { font-size: 14px; font-weight: 500; color: var(--text-primary); }
.item-summary { font-size: 12px; color: var(--text-secondary); line-height: 1.5; }

.detail-title { font-size: 20px; font-weight: 700; color: var(--text-primary); margin-bottom: 8px; }
.detail-meta {
  font-size: 12px; color: var(--text-muted); margin-bottom: 16px;
  padding-bottom: 16px; border-bottom: 1px solid var(--border-color);
}
.detail-content { font-size: 14px; line-height: 1.8; color: var(--text-primary); white-space: pre-wrap; }
.detail-tags { margin-top: 16px; display: flex; gap: 6px; flex-wrap: wrap; align-items: center; }
.detail-tag {
  background: var(--bg-surface-2) !important;
  border-color: var(--border-color) !important;
  color: var(--text-secondary) !important;
}

.empty-detail {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  height: 300px; color: var(--text-muted);
}
.empty-sub { font-size: 12px; color: var(--text-muted); margin-top: 6px; }

.detail-section-block {
  margin-bottom: 16px; padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
}
.detail-section-block:last-of-type { border-bottom: none; }
.detail-label {
  font-size: 12px; color: var(--text-secondary); font-weight: 600;
  text-transform: uppercase; letter-spacing: 0.5px; margin-bottom: 6px;
}
</style>
