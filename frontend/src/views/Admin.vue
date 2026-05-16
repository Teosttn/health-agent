<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <div class="admin-sidebar">
      <div class="sidebar-logo">
        <span>🏥</span>
        <span>管理后台</span>
      </div>
      <el-menu :default-active="activeMenu" @select="activeMenu = $event" background-color="transparent"
        :text-color="isDark ? '#8b949e' : '#64748b'" :active-text-color="isDark ? '#58a6ff' : '#2563eb'">
        <el-menu-item index="overview"><el-icon><DataAnalysis /></el-icon><span>数据概览</span></el-menu-item>
        <el-sub-menu index="analytics">
          <template #title><el-icon><PieChart /></el-icon><span>数据分析</span></template>
          <el-menu-item index="user-analytics">用户分析</el-menu-item>
          <el-menu-item index="vital-analytics">体征分析</el-menu-item>
          <el-menu-item index="health-trends">健康趋势</el-menu-item>
          <el-menu-item index="abnormal-report">异常报告</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="users"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="vitals"><el-icon><Monitor /></el-icon><span>体征记录</span></el-menu-item>
        <el-menu-item index="exercise-dict"><el-icon><Setting /></el-icon><span>运动字典</span></el-menu-item>
        <el-menu-item index="knowledge"><el-icon><Reading /></el-icon><span>知识库</span></el-menu-item>
        <el-menu-item index="config"><el-icon><Setting /></el-icon><span>系统配置</span></el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <div class="sidebar-user">
          <el-avatar :size="32" style="background:#6366f1;flex-shrink:0">A</el-avatar>
          <div class="user-detail">
            <div class="user-name">管理员</div>
            <div class="user-role">Administrator</div>
          </div>
        </div>
        <div class="footer-actions">
          <el-tooltip :content="isDark ? '切换日间模式' : '切换夜间模式'" placement="right">
            <el-button circle text class="footer-icon-btn" @click="themeStore.toggle()">
              <el-icon size="16"><Sunny v-if="isDark" /><Moon v-else /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="返回用户端" placement="right">
            <el-button circle text class="footer-icon-btn" @click="goBack">
              <el-icon size="16"><Back /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="退出登录" placement="right">
            <el-button circle text class="footer-icon-btn danger" @click="logout">
              <el-icon size="16"><SwitchButton /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <!-- 主内容 -->
    <div class="admin-main">

      <!-- 数据概览 -->
      <div v-if="activeMenu === 'overview'">
        <div class="page-title">数据概览</div>
        <div class="stat-cards">
          <div class="stat-card">
            <div class="stat-icon" style="background:color-mix(in srgb,#3b82f6 15%,var(--bg-surface-2))">👥</div>
            <div class="stat-body">
              <div class="stat-value">{{ stats.totalUsers ?? '-' }}</div>
              <div class="stat-label">注册用户</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background:color-mix(in srgb,#22c55e 15%,var(--bg-surface-2))">📋</div>
            <div class="stat-body">
              <div class="stat-value">{{ stats.totalProfiles ?? '-' }}</div>
              <div class="stat-label">健康档案</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background:color-mix(in srgb,#f59e0b 15%,var(--bg-surface-2))">📊</div>
            <div class="stat-body">
              <div class="stat-value">{{ stats.totalRecords ?? '-' }}</div>
              <div class="stat-label">体征记录</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background:color-mix(in srgb,#ef4444 15%,var(--bg-surface-2))">⚠️</div>
            <div class="stat-body">
              <div class="stat-value">{{ stats.abnormalCount ?? '-' }}</div>
              <div class="stat-label">异常记录</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background:color-mix(in srgb,#8b5cf6 15%,var(--bg-surface-2))">📚</div>
            <div class="stat-body">
              <div class="stat-value">{{ stats.knowledgeCount ?? '-' }}</div>
              <div class="stat-label">知识条目</div>
            </div>
          </div>
        </div>

        <div class="overview-charts">
          <div class="chart-card">
            <div class="chart-title">各类体征记录分布</div>
            <div ref="categoryChartRef" class="chart-box"></div>
          </div>
          <div class="chart-card">
            <div class="chart-title">用户年龄分布</div>
            <div ref="ageChartSmallRef" class="chart-box"></div>
          </div>
        </div>

        <div class="section-title">用户健康汇总</div>
        <div class="summary-cards-grid">
          <div v-for="row in vitalsSummary" :key="row.userId" class="summary-card">
            <div class="summary-card-top">
              <div class="summary-avatar">{{ row.username?.charAt(0)?.toUpperCase() }}</div>
              <div class="summary-user-info">
                <div class="summary-username">{{ row.username }}</div>
                <div class="summary-meta">
                  <span v-if="row.profile?.name">{{ row.profile.name }}</span>
                  <span v-if="row.profile?.age">{{ row.profile.age }}岁</span>
                  <span v-if="row.profile?.gender">{{ row.profile.gender === 1 ? '男' : '女' }}</span>
                </div>
              </div>
            </div>
            <div class="summary-vitals" v-if="row.latestVital">
              <div class="vital-chip" :class="heartRateClass(row.latestVital.heartRate)">
                <span class="vital-chip-label">心率</span>
                <span class="vital-chip-val">{{ row.latestVital.heartRate || '-' }}</span>
                <span class="vital-chip-unit">bpm</span>
              </div>
              <div class="vital-chip" :class="bpClass(row.latestVital.systolicPressure)">
                <span class="vital-chip-label">血压</span>
                <span class="vital-chip-val">{{ row.latestVital.systolicPressure ? `${row.latestVital.systolicPressure}/${row.latestVital.diastolicPressure}` : '-' }}</span>
                <span class="vital-chip-unit">mmHg</span>
              </div>
              <div class="vital-chip" :class="sugarClass(row.latestVital.bloodSugar)">
                <span class="vital-chip-label">血糖</span>
                <span class="vital-chip-val">{{ row.latestVital.bloodSugar || '-' }}</span>
                <span class="vital-chip-unit">mmol/L</span>
              </div>
              <div class="vital-chip">
                <span class="vital-chip-label">体重</span>
                <span class="vital-chip-val">{{ row.latestVital.weight || '-' }}</span>
                <span class="vital-chip-unit">kg</span>
              </div>
            </div>
            <div class="summary-no-vital" v-else>暂无体征记录</div>
            <div class="summary-actions">
              <button class="summary-btn" @click="viewUser(row)">查看体征</button>
              <button class="summary-btn outline" @click="viewUserStats(row)">统计数据</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 用户分析 -->
      <div v-if="activeMenu === 'user-analytics'">
        <div class="page-title">用户分析</div>
        <div class="charts-grid">
          <div class="chart-card large">
            <div class="chart-title">用户年龄段分布</div>
            <div ref="ageBarRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card large">
            <div class="chart-title">性别分布</div>
            <div ref="genderPieRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card full">
            <div class="chart-title">用户注册趋势（近30天）</div>
            <div ref="userRegTrendRef" class="chart-box-lg"></div>
          </div>
        </div>
      </div>

      <!-- 体征分析 -->
      <div v-if="activeMenu === 'vital-analytics'">
        <div class="page-title">体征分析</div>
        <div class="charts-grid">
          <div class="chart-card large">
            <div class="chart-title">体征类别记录占比</div>
            <div ref="categoryPieRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card large">
            <div class="chart-title">BMI 分布</div>
            <div ref="bmiBarRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card large">
            <div class="chart-title">运动类型分布</div>
            <div ref="exercisePieRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card large">
            <div class="chart-title">平均睡眠时长分布</div>
            <div ref="sleepBarRef" class="chart-box-lg"></div>
          </div>
        </div>
      </div>

      <!-- 健康趋势 -->
      <div v-if="activeMenu === 'health-trends'">
        <div class="page-title">健康趋势</div>
        <div class="charts-grid">
          <div class="chart-card full">
            <div class="chart-title">近30天体征记录趋势</div>
            <div ref="trendLineRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card full">
            <div class="chart-title">平均心率变化趋势</div>
            <div ref="heartRateTrendRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card full">
            <div class="chart-title">平均血压变化趋势</div>
            <div ref="bpTrendRef" class="chart-box-lg"></div>
          </div>
        </div>
      </div>

      <!-- 异常报告 -->
      <div v-if="activeMenu === 'abnormal-report'">
        <div class="page-title">异常报告</div>
        <div class="charts-grid">
          <div class="chart-card large">
            <div class="chart-title">异常指标统计</div>
            <div ref="abnormalBarRef" class="chart-box-lg"></div>
          </div>
          <div class="chart-card large">
            <div class="chart-title">异常率趋势</div>
            <div ref="abnormalTrendRef" class="chart-box-lg"></div>
          </div>
        </div>

        <div class="section-title">高风险用户</div>
        <div class="risk-cards-grid">
          <div v-for="user in riskUsers" :key="user.username" class="risk-card">
            <div class="risk-card-header">
              <div class="risk-avatar">{{ user.username?.charAt(0)?.toUpperCase() }}</div>
              <div class="risk-info">
                <div class="risk-username">{{ user.username }}</div>
                <a-tag :color="user.riskLevel === 'high' ? 'red' : 'orange'" size="small">
                  {{ user.riskLevel === 'high' ? '高风险' : '中风险' }}
                </a-tag>
              </div>
            </div>
            <div class="risk-card-body">
              <div class="risk-detail">
                <span class="risk-label">异常指标</span>
                <span class="risk-value">{{ user.abnormalItems }}</span>
              </div>
              <div class="risk-detail">
                <span class="risk-label">最近记录</span>
                <span class="risk-value">{{ user.lastRecord }}</span>
              </div>
            </div>
            <div class="risk-card-actions">
              <a-button type="primary" size="small" @click="viewUser(user)">查看详情</a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 用户管理 -->
      <div v-if="activeMenu === 'users'">
        <div class="page-title">用户管理</div>
        <div class="user-cards-grid">
          <div v-for="user in users" :key="user.id" class="user-card">
            <div class="user-card-header">
              <div class="user-avatar">{{ user.username?.charAt(0)?.toUpperCase() }}</div>
              <div class="user-info">
                <div class="user-name">{{ user.username }}</div>
                <a-tag :color="user.role === 'admin' ? 'red' : 'blue'" size="small">
                  {{ user.role === 'admin' ? '管理员' : '普通用户' }}
                </a-tag>
              </div>
            </div>
            <div class="user-card-body">
              <div class="user-detail-item">
                <span class="detail-label">ID</span>
                <span class="detail-value">{{ user.id }}</span>
              </div>
              <div class="user-detail-item">
                <span class="detail-label">邮箱</span>
                <span class="detail-value">{{ user.email || '-' }}</span>
              </div>
              <div class="user-detail-item">
                <span class="detail-label">手机号</span>
                <span class="detail-value">{{ user.phone || '-' }}</span>
              </div>
              <div class="user-detail-item">
                <span class="detail-label">注册时间</span>
                <span class="detail-value">{{ formatTime(user.createTime) }}</span>
              </div>
            </div>
            <div class="user-card-actions">
              <a-button type="primary" size="small" @click="viewUser(user); activeMenu='vitals'">查看体征</a-button>
              <a-popconfirm
                title="确定删除该用户吗？"
                ok-text="确定"
                cancel-text="取消"
                @confirm="deleteUser(user)"
              >
                <a-button danger size="small" :disabled="user.role==='admin'">删除</a-button>
              </a-popconfirm>
            </div>
          </div>
        </div>
      </div>

      <!-- 体征记录 -->
      <div v-if="activeMenu === 'vitals'">
        <div class="page-title">体征记录</div>
        <div class="filter-bar">
          <a-select v-model:value="selectedUserId" placeholder="选择用户" style="width:180px" @change="loadUserVitals" show-search>
            <a-select-option v-for="u in users" :key="u.id" :value="u.id">{{ u.username }}</a-select-option>
          </a-select>
          <div class="cat-tabs">
            <button v-for="cat in catOptions" :key="cat.val"
              class="cat-tab" :class="{ active: selectedCategory === cat.val, [`cat-${cat.val || 'all'}`]: true }"
              @click="selectedCategory = cat.val; loadUserVitals()">
              {{ cat.label }}
            </button>
          </div>
        </div>

        <div v-if="!selectedUserId" class="vitals-empty-hint">请先选择用户</div>
        <template v-else>
          <!-- 全部 -->
          <div v-if="selectedCategory === ''" class="vitals-table-card">
            <a-table :columns="allColumns" :data-source="userVitals"
              :pagination="{ pageSize: 20, showSizeChanger: true, showTotal: t => `共 ${t} 条` }"
              :scroll="{ x: 1000 }" size="middle" row-key="id">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'category'">
                  <span class="cat-badge" :class="`cat-badge-${record.category}`">{{ categoryLabel(record.category) }}</span>
                </template>
                <template v-if="column.key === 'heartRate'">
                  <span :style="{ color: heartRateColor(record.heartRate), fontWeight: record.heartRate ? 600 : 400 }">{{ record.heartRate || '-' }}</span>
                </template>
                <template v-if="column.key === 'bloodPressure'">
                  <span :style="{ color: bpColor(record.systolicPressure), fontWeight: record.systolicPressure ? 600 : 400 }">
                    {{ record.systolicPressure ? `${record.systolicPressure}/${record.diastolicPressure}` : '-' }}
                  </span>
                </template>
              </template>
            </a-table>
          </div>

          <!-- 基础体征 -->
          <div v-else-if="selectedCategory === 'basic'" class="vitals-table-card">
            <a-table :columns="basicColumns" :data-source="userVitals"
              :pagination="{ pageSize: 20, showSizeChanger: true, showTotal: t => `共 ${t} 条` }"
              size="middle" row-key="id">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'heartRate'">
                  <span class="vital-val" :class="heartRateClass(record.heartRate)">{{ record.heartRate || '-' }}</span>
                </template>
                <template v-if="column.key === 'bloodPressure'">
                  <span class="vital-val" :class="bpClass(record.systolicPressure)">
                    {{ record.systolicPressure ? `${record.systolicPressure}/${record.diastolicPressure}` : '-' }}
                  </span>
                </template>
                <template v-if="column.key === 'bloodSugar'">
                  <span class="vital-val" :class="sugarClass(record.bloodSugar)">{{ record.bloodSugar || '-' }}</span>
                </template>
              </template>
            </a-table>
          </div>

          <!-- 睡眠 -->
          <div v-else-if="selectedCategory === 'sleep'" class="vitals-table-card">
            <a-table :columns="sleepColumns" :data-source="userVitals"
              :pagination="{ pageSize: 20, showSizeChanger: true, showTotal: t => `共 ${t} 条` }"
              size="middle" row-key="id">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'sleepHours'">
                  <span :class="record.sleepHours < 6 ? 'vital-warn' : record.sleepHours >= 7 ? 'vital-good' : ''">
                    {{ record.sleepHours }}h
                  </span>
                </template>
                <template v-if="column.key === 'sleepQuality'">
                  <span class="star-rating">{{ '★'.repeat(record.sleepQuality || 0) }}{{ '☆'.repeat(5 - (record.sleepQuality || 0)) }}</span>
                  <span class="quality-num">({{ record.sleepQuality }}/5)</span>
                </template>
              </template>
            </a-table>
          </div>

          <!-- 饮食 -->
          <div v-else-if="selectedCategory === 'diet'" class="vitals-table-card">
            <a-table :columns="dietColumns" :data-source="userVitals"
              :pagination="{ pageSize: 20, showSizeChanger: true, showTotal: t => `共 ${t} 条` }"
              size="middle" row-key="id">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'calories'">
                  <span :class="record.calories > 2500 ? 'vital-warn' : record.calories < 1200 ? 'vital-warn' : 'vital-good'">
                    {{ record.calories || '-' }}
                  </span>
                </template>
                <template v-if="column.key === 'macros'">
                  <span v-if="record.protein || record.carbs || record.fat" class="macro-chips">
                    <span class="macro-chip protein">蛋白 {{ record.protein }}g</span>
                    <span class="macro-chip carbs">碳水 {{ record.carbs }}g</span>
                    <span class="macro-chip fat">脂肪 {{ record.fat }}g</span>
                  </span>
                  <span v-else>-</span>
                </template>
              </template>
            </a-table>
          </div>

          <!-- 运动 -->
          <div v-else-if="selectedCategory === 'exercise'" class="vitals-table-card">
            <a-table :columns="exerciseColumns" :data-source="userVitals"
              :pagination="{ pageSize: 20, showSizeChanger: true, showTotal: t => `共 ${t} 条` }"
              size="middle" row-key="id">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'exerciseName'">
                  <span class="exercise-badge">{{ record.exerciseName || '-' }}</span>
                </template>
                <template v-if="column.key === 'intensity'">
                  <span class="intensity-badge" :class="{ 'intensity-low': record.intensity === '低强度', 'intensity-mid': record.intensity === '中等', 'intensity-high': record.intensity === '高强度' }">{{ record.intensity || '-' }}</span>
                </template>
              </template>
            </a-table>
          </div>
        </template>
      </div>

      <!-- 运动字典管理 -->
      <div v-if="activeMenu === 'exercise-dict'">
        <div class="page-title-row">
          <div class="page-title" style="margin-bottom:0">运动字典</div>
          <button class="add-knowledge-btn" @click="openExerciseDictDialog()">+ 新增运动</button>
        </div>
        <div class="knowledge-cards-grid" style="margin-top:20px">
          <div v-for="item in exerciseDictList" :key="item.id" class="knowledge-card">
            <div class="knowledge-card-header">
              <div class="knowledge-title">{{ item.name }}</div>
              <el-tag :type="item.enabled ? 'success' : 'info'" size="small">{{ item.enabled ? '启用' : '禁用' }}</el-tag>
            </div>
            <div class="knowledge-card-body">
              <div class="knowledge-section">
                <div class="knowledge-label">图标标识</div>
                <div class="knowledge-text">{{ item.icon || '-' }}</div>
              </div>
              <div class="knowledge-section">
                <div class="knowledge-label">MET值</div>
                <div class="knowledge-text">{{ item.met }}</div>
              </div>
              <div class="knowledge-section">
                <div class="knowledge-label">排序</div>
                <div class="knowledge-text">{{ item.sortOrder }}</div>
              </div>
            </div>
            <div class="knowledge-card-actions">
              <button class="knowledge-btn edit" @click="openExerciseDictDialog(item)">编辑</button>
              <button class="knowledge-btn delete" @click="deleteExerciseDict(item.id)">删除</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 知识库管理 -->
      <div v-if="activeMenu === 'knowledge'">
        <div class="page-title-row">
          <div class="page-title" style="margin-bottom:0">知识库管理</div>
          <button class="add-knowledge-btn" @click="openKnowledgeDialog()">+ 新增条目</button>
        </div>
        <div class="filter-bar" style="margin-top:20px">
          <input type="text" v-model="knowledgeSearch" placeholder="搜索疾病名称..." class="filter-input" />
          <select v-model="knowledgeCategoryFilter" class="filter-select">
            <option value="">全部分类</option>
            <option v-for="c in knowledgeCategories" :key="c" :value="c">{{ c }}</option>
          </select>
        </div>
        <div class="knowledge-cards-grid">
          <div v-for="item in filteredKnowledge" :key="item.id" class="knowledge-card">
            <div class="knowledge-card-header">
              <div class="knowledge-title">{{ item.diseaseName }}</div>
              <el-tag :type="getCategoryType(item.category)" size="small">{{ item.category }}</el-tag>
            </div>
            <div class="knowledge-card-body">
              <div class="knowledge-section" v-if="item.symptoms">
                <div class="knowledge-label">症状</div>
                <div class="knowledge-text">{{ item.symptoms }}</div>
              </div>
              <div class="knowledge-section" v-if="item.causes">
                <div class="knowledge-label">病因</div>
                <div class="knowledge-text">{{ item.causes }}</div>
              </div>
              <div class="knowledge-section" v-if="item.treatment">
                <div class="knowledge-label">治疗方法</div>
                <div class="knowledge-text">{{ item.treatment }}</div>
              </div>
              <div class="knowledge-section" v-if="item.prevention">
                <div class="knowledge-label">预防措施</div>
                <div class="knowledge-text">{{ item.prevention }}</div>
              </div>
            </div>
            <div class="knowledge-card-actions">
              <button class="knowledge-btn edit" @click="openKnowledgeDialog(item)">编辑</button>
              <button class="knowledge-btn delete" @click="deleteKnowledge(item.id)">删除</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 系统配置 -->
      <div v-if="activeMenu === 'config'">
        <div class="page-title">系统配置</div>

        <div class="config-section">
          <div class="config-card">
            <div class="config-header">
              <div class="config-icon">🔑</div>
              <div>
                <div class="config-title">AI 服务配置</div>
                <div class="config-desc">配置 AI API，支持 OpenAI、Claude 及各种中转站</div>
              </div>
            </div>

            <div class="config-form" style="margin-top:24px">
              <div class="config-form-field">
                <label class="config-form-label">
                  API Base URL
                  <span class="config-badge">第一个填这里</span>
                </label>
                <input
                  type="text"
                  v-model="configForm.api_base_url"
                  placeholder="例如: https://cursor.scihub.edu.kg/api"
                  class="config-input"
                />
                <div class="config-hint">
                  OpenAI 官方: https://api.openai.com/v1 &nbsp;|&nbsp; 中转站: 填写中转站提供的地址
                </div>
              </div>

              <div class="config-form-field">
                <label class="config-form-label">
                  API Key
                  <span class="config-badge">第二个填这里</span>
                </label>
                <input
                  type="password"
                  v-model="configForm.api_key"
                  placeholder="例如: sk-xxxxxxxxxxxxxxxx"
                  class="config-input"
                />
              </div>

              <div class="config-actions">
                <button class="config-btn primary" @click="saveConfig" :disabled="savingConfig">
                  {{ savingConfig ? '保存中...' : '保存配置' }}
                </button>
                <button class="config-btn secondary" @click="testConnection" :disabled="testingConnection">
                  {{ testingConnection ? '测试中...' : '测试连接' }}
                </button>
              </div>
            </div>
          </div>

          <div class="config-card">
            <div class="config-header">
              <div class="config-icon">📊</div>
              <div>
                <div class="config-title">当前状态</div>
                <div class="config-desc">系统配置状态</div>
              </div>
            </div>

            <div class="status-list">
              <div class="status-item">
                <span class="status-label">API Key</span>
                <span class="status-badge" :class="configStatus.api_key_configured ? 'success' : 'warning'">
                  {{ configStatus.api_key_configured ? '已配置' : '未配置' }}
                </span>
              </div>
              <div class="status-item">
                <span class="status-label">当前模型</span>
                <span class="status-badge info">{{ configStatus.model || '-' }}</span>
              </div>
              <div class="status-item">
                <span class="status-label">API 端点</span>
                <span class="status-value">{{ configForm.api_base_url || '-' }}</span>
              </div>
              <div class="status-item">
                <span class="status-label">服务状态</span>
                <span class="status-badge" :class="configStatus.agent_online ? 'success' : 'danger'">
                  {{ configStatus.agent_online ? '在线' : '离线' }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 运动字典编辑弹窗 -->
    <div v-if="exerciseDictDialogVisible" class="dialog-overlay" @click.self="exerciseDictDialogVisible = false">
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="dialog-title">{{ exerciseDictForm.id ? '编辑运动' : '新增运动' }}</div>
          <button class="dialog-close" @click="exerciseDictDialogVisible = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="form-row-2">
            <div class="form-field">
              <label class="form-label">运动名称</label>
              <input type="text" v-model="exerciseDictForm.name" class="custom-input" placeholder="如：跑步" />
            </div>
            <div class="form-field">
              <label class="form-label">图标标识</label>
              <input type="text" v-model="exerciseDictForm.icon" class="custom-input" placeholder="如：running" />
            </div>
          </div>
          <div class="form-row-2">
            <div class="form-field">
              <label class="form-label">MET值</label>
              <input type="number" v-model.number="exerciseDictForm.met" step="0.1" min="1" class="custom-input" placeholder="4.0" />
            </div>
            <div class="form-field">
              <label class="form-label">排序</label>
              <input type="number" v-model.number="exerciseDictForm.sortOrder" min="0" class="custom-input" placeholder="0" />
            </div>
          </div>
          <div class="form-field">
            <label class="form-label">状态</label>
            <select v-model.number="exerciseDictForm.enabled" class="custom-select">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn secondary" @click="exerciseDictDialogVisible = false">取消</button>
          <button class="dialog-btn primary" @click="saveExerciseDict" :disabled="savingExerciseDict">
            {{ savingExerciseDict ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 用户统计弹窗 -->
    <div v-if="userStatsDialogVisible" class="dialog-overlay" @click.self="userStatsDialogVisible = false">
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="dialog-title">{{ selectedUserName }} · 近7天统计</div>
          <button class="dialog-close" @click="userStatsDialogVisible = false">×</button>
        </div>
        <div class="dialog-body">
          <div v-if="selectedUserStats" class="user-stats-grid">
            <div class="user-stat-card">
              <div class="user-stat-value">{{ selectedUserStats.exerciseDays ?? '-' }}</div>
              <div class="user-stat-label">运动天数</div>
            </div>
            <div class="user-stat-card">
              <div class="user-stat-value">{{ selectedUserStats.totalExerciseMinutes ?? '-' }}</div>
              <div class="user-stat-label">总运动时长(min)</div>
            </div>
            <div class="user-stat-card">
              <div class="user-stat-value">{{ selectedUserStats.totalCaloriesBurned ?? '-' }}</div>
              <div class="user-stat-label">消耗卡路里(kcal)</div>
            </div>
            <div class="user-stat-card">
              <div class="user-stat-value">{{ selectedUserStats.avgSleepHours ?? '-' }}</div>
              <div class="user-stat-label">平均睡眠(h)</div>
            </div>
            <div class="user-stat-card">
              <div class="user-stat-value">{{ selectedUserStats.avgSleepQuality ?? '-' }}</div>
              <div class="user-stat-label">睡眠质量(/5)</div>
            </div>
            <div class="user-stat-card">
              <div class="user-stat-value">{{ selectedUserStats.avgDailyCalories ?? '-' }}</div>
              <div class="user-stat-label">日均热量(kcal)</div>
            </div>
          </div>
          <div v-else class="empty-state" style="padding:40px;text-align:center;color:var(--text-muted)">暂无数据</div>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn secondary" @click="userStatsDialogVisible = false">关闭</button>
        </div>
      </div>
    </div>

    <!-- 知识库编辑弹窗 -->
    <div v-if="knowledgeDialogVisible" class="dialog-overlay" @click.self="knowledgeDialogVisible = false">
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="dialog-title">{{ knowledgeForm.id ? '编辑知识条目' : '新增知识条目' }}</div>
          <button class="dialog-close" @click="knowledgeDialogVisible = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="form-row-2">
            <div class="form-field">
              <label class="form-label">疾病名称</label>
              <input type="text" v-model="knowledgeForm.diseaseName" class="custom-input" placeholder="输入疾病名称" />
            </div>
            <div class="form-field">
              <label class="form-label">分类</label>
              <select v-model="knowledgeForm.category" class="custom-select">
                <option value="">选择分类</option>
                <option v-for="c in knowledgeCategories" :key="c" :value="c">{{ c }}</option>
              </select>
            </div>
          </div>
          <div class="form-field">
            <label class="form-label">症状</label>
            <textarea v-model="knowledgeForm.symptoms" rows="2" class="custom-textarea" placeholder="输入症状"></textarea>
          </div>
          <div class="form-field">
            <label class="form-label">病因</label>
            <textarea v-model="knowledgeForm.causes" rows="2" class="custom-textarea" placeholder="输入病因"></textarea>
          </div>
          <div class="form-field">
            <label class="form-label">治疗方法</label>
            <textarea v-model="knowledgeForm.treatment" rows="2" class="custom-textarea" placeholder="输入治疗方法"></textarea>
          </div>
          <div class="form-field">
            <label class="form-label">预防措施</label>
            <textarea v-model="knowledgeForm.prevention" rows="2" class="custom-textarea" placeholder="输入预防措施"></textarea>
          </div>
          <div class="form-row-2">
            <div class="form-field">
              <label class="form-label">饮食建议</label>
              <textarea v-model="knowledgeForm.dietAdvice" rows="2" class="custom-textarea" placeholder="输入饮食建议"></textarea>
            </div>
            <div class="form-field">
              <label class="form-label">相关疾病（逗号分隔）</label>
              <input type="text" v-model="knowledgeForm.relatedDiseases" class="custom-input" placeholder="输入相关疾病" />
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn secondary" @click="knowledgeDialogVisible = false">取消</button>
          <button class="dialog-btn primary" @click="saveKnowledge" :disabled="savingKnowledge">
            {{ savingKnowledge ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DataAnalysis, User, Monitor, Sunny, Moon, Reading, PieChart, Back, SwitchButton, Setting } from '@element-plus/icons-vue'
import { Table as ATable, Select as ASelect, SelectOption as ASelectOption, RadioGroup as ARadioGroup, RadioButton as ARadioButton, Tag as ATag, Button as AButton, Space as ASpace, Popconfirm as APopconfirm } from 'ant-design-vue'
import * as echarts from 'echarts'
import { adminAPI, adminKnowledgeAPI, knowledgeAPI, adminExerciseDictAPI } from '../api/index.js'
import { useThemeStore } from '../stores/theme.js'

const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)
const activeMenu = ref('overview')

const stats = ref({})
const users = ref([])
const vitalsSummary = ref([])
const selectedUserId = ref(null)
const selectedCategory = ref('')
const userVitals = ref([])

// 表格列定义
const userColumns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70, fixed: 'left' },
  { title: '用户名', dataIndex: 'username', key: 'username', width: 120 },
  { title: '邮箱', dataIndex: 'email', key: 'email', width: 200, ellipsis: true },
  { title: '手机号', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '角色', key: 'role', width: 100 },
  { title: '注册时间', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' }
]

const catOptions = [
  { val: '', label: '全部' },
  { val: 'basic', label: '基础体征' },
  { val: 'sleep', label: '睡眠' },
  { val: 'diet', label: '饮食' },
  { val: 'exercise', label: '运动' },
]

const allColumns = [
  { title: '日期', dataIndex: 'recordDate', key: 'recordDate', width: 110, fixed: 'left' },
  { title: '分类', key: 'category', width: 90 },
  { title: '心率(bpm)', key: 'heartRate', width: 100 },
  { title: '血压(mmHg)', key: 'bloodPressure', width: 120 },
  { title: '血糖(mmol/L)', dataIndex: 'bloodSugar', key: 'bloodSugar', width: 110 },
  { title: '睡眠(h)', dataIndex: 'sleepHours', key: 'sleepHours', width: 90 },
  { title: '热量(kcal)', dataIndex: 'calories', key: 'calories', width: 100 },
  { title: '运动名称', dataIndex: 'exerciseName', key: 'exerciseName', width: 100 },
  { title: '备注', dataIndex: 'notes', key: 'notes', ellipsis: true },
]

const basicColumns = [
  { title: '日期', dataIndex: 'recordDate', key: 'recordDate', width: 120, fixed: 'left' },
  { title: '心率', key: 'heartRate', width: 100 },
  { title: '血压', key: 'bloodPressure', width: 130 },
  { title: '血糖 (mmol/L)', key: 'bloodSugar', width: 130 },
  { title: '体重 (kg)', dataIndex: 'weight', key: 'weight', width: 100 },
  { title: '体温 (℃)', dataIndex: 'temperature', key: 'temperature', width: 100 },
  { title: '备注', dataIndex: 'notes', key: 'notes', ellipsis: true },
]

const sleepColumns = [
  { title: '日期', dataIndex: 'recordDate', key: 'recordDate', width: 120, fixed: 'left' },
  { title: '睡眠时长', key: 'sleepHours', width: 120 },
  { title: '睡眠质量', key: 'sleepQuality', width: 160 },
  { title: '夜醒次数', dataIndex: 'wakeCount', key: 'wakeCount', width: 100 },
  { title: '备注', dataIndex: 'notes', key: 'notes', ellipsis: true },
]

const dietColumns = [
  { title: '日期', dataIndex: 'recordDate', key: 'recordDate', width: 120, fixed: 'left' },
  { title: '总热量 (kcal)', key: 'calories', width: 130 },
  { title: '饮水量 (L)', dataIndex: 'waterIntake', key: 'waterIntake', width: 110 },
  { title: '进餐次数', dataIndex: 'mealCount', key: 'mealCount', width: 100 },
  { title: '三大营养素', key: 'macros', width: 280 },
  { title: '备注', dataIndex: 'notes', key: 'notes', ellipsis: true },
]

const exerciseColumns = [
  { title: '日期', dataIndex: 'recordDate', key: 'recordDate', width: 120, fixed: 'left' },
  { title: '运动类型', key: 'exerciseName', width: 120 },
  { title: '时长 (min)', dataIndex: 'duration', key: 'duration', width: 110 },
  { title: '强度', key: 'intensity', width: 100 },
  { title: '消耗热量 (kcal)', dataIndex: 'caloriesBurned', key: 'caloriesBurned', width: 140 },
  { title: '备注', dataIndex: 'notes', key: 'notes', ellipsis: true },
]

const riskColumns = [
  { title: '用户名', dataIndex: 'username', key: 'username', width: 120 },
  { title: '风险等级', key: 'risk', width: 100 },
  { title: '异常指标', dataIndex: 'abnormalItems', key: 'abnormalItems', ellipsis: true },
  { title: '最近记录', dataIndex: 'lastRecord', key: 'lastRecord', width: 110 },
  { title: '操作', key: 'action', width: 100 }
]

const riskUsers = ref([])

// 颜色辅助函数
const categoryTagColor = (cat) => {
  const colors = { basic: 'blue', sleep: 'purple', diet: 'green', exercise: 'orange' }
  return colors[cat] || 'default'
}

const heartRateColor = (hr) => {
  if (!hr) return ''
  if (hr < 60 || hr > 100) return '#f5222d'
  return ''
}

const bpColor = (sys) => {
  if (!sys) return ''
  if (sys > 140 || sys < 90) return '#f5222d'
  return ''
}

const sugarColor = (sugar) => {
  if (!sugar) return ''
  if (sugar > 6.1 || sugar < 3.9) return '#f5222d'
  return ''
}

// knowledge
const knowledgeList = ref([])
const knowledgeSearch = ref('')
const knowledgeCategoryFilter = ref('')
const knowledgeDialogVisible = ref(false)
const savingKnowledge = ref(false)
const knowledgeForm = ref({})
const knowledgeCategories = ['疾病', '症状', '药物', '营养', '运动', '心理', '其他']

// exercise dict
const exerciseDictList = ref([])
const exerciseDictDialogVisible = ref(false)
const savingExerciseDict = ref(false)
const exerciseDictForm = ref({})

// user stats dialog
const userStatsDialogVisible = ref(false)
const selectedUserStats = ref(null)
const selectedUserName = ref('')

// config
const configForm = ref({
  api_key: '',
  api_base_url: 'https://api.openai.com/v1'
})
const configStatus = ref({
  api_key_configured: false,
  model: '',
  agent_online: false
})
const savingConfig = ref(false)
const testingConnection = ref(false)

const filteredKnowledge = computed(() => {
  return knowledgeList.value.filter(k => {
    const matchName = !knowledgeSearch.value || k.diseaseName?.includes(knowledgeSearch.value)
    const matchCat = !knowledgeCategoryFilter.value || k.category === knowledgeCategoryFilter.value
    return matchName && matchCat
  })
})

// chart refs
const categoryChartRef = ref(null)
const ageChartSmallRef = ref(null)
const ageBarRef = ref(null)
const categoryPieRef = ref(null)
const abnormalBarRef = ref(null)
const genderPieRef = ref(null)
const trendLineRef = ref(null)
const bmiBarRef = ref(null)
const exercisePieRef = ref(null)
const sleepBarRef = ref(null)
const userRegTrendRef = ref(null)
const heartRateTrendRef = ref(null)
const bpTrendRef = ref(null)
const abnormalTrendRef = ref(null)

let charts = {}

onMounted(async () => {
  themeStore.apply?.() // ensure theme is applied on direct load
  await Promise.all([loadStats(), loadUsers(), loadVitalsSummary(), loadKnowledge(), loadConfig(), loadExerciseDict()])
  await nextTick()
  initOverviewCharts()
})

watch(activeMenu, async (val) => {
  if (val === 'overview') {
    await nextTick()
    initOverviewCharts()
  } else if (val === 'user-analytics') {
    await nextTick()
    initUserAnalyticsCharts()
  } else if (val === 'vital-analytics') {
    await nextTick()
    initVitalAnalyticsCharts()
  } else if (val === 'health-trends') {
    await nextTick()
    initHealthTrendsCharts()
  } else if (val === 'abnormal-report') {
    await nextTick()
    initAbnormalReportCharts()
    loadRiskUsers()
  }
})

watch(isDark, () => {
  Object.values(charts).forEach(c => c?.dispose())
  charts = {}
  const menu = activeMenu.value
  if (menu === 'overview') initOverviewCharts()
  else if (menu === 'user-analytics') initUserAnalyticsCharts()
  else if (menu === 'vital-analytics') initVitalAnalyticsCharts()
  else if (menu === 'health-trends') initHealthTrendsCharts()
  else if (menu === 'abnormal-report') initAbnormalReportCharts()
})

async function loadStats() {
  try { const res = await adminAPI.getStats(); stats.value = res.data } catch {}
}
async function loadUsers() {
  try { const res = await adminAPI.getUsers(); users.value = res.data } catch {}
}
async function loadVitalsSummary() {
  try { const res = await adminAPI.getVitalsSummary(); vitalsSummary.value = res.data } catch {}
}
async function loadUserVitals() {
  if (!selectedUserId.value) return
  try { const res = await adminAPI.getUserVitals(selectedUserId.value, selectedCategory.value); userVitals.value = res.data } catch {}
}
async function loadKnowledge() {
  try { const res = await knowledgeAPI.getKnowledge(); knowledgeList.value = res.data || [] } catch {}
}

async function loadExerciseDict() {
  try { const res = await adminExerciseDictAPI.getAll(); exerciseDictList.value = res.data || [] } catch {}
}

function openExerciseDictDialog(row) {
  exerciseDictForm.value = row ? { ...row } : { enabled: 1, sortOrder: 0, met: 4.0 }
  exerciseDictDialogVisible.value = true
}

async function saveExerciseDict() {
  if (!exerciseDictForm.value.name) return ElMessage.warning('请输入运动名称')
  savingExerciseDict.value = true
  try {
    if (exerciseDictForm.value.id) {
      await adminExerciseDictAPI.update(exerciseDictForm.value.id, exerciseDictForm.value)
    } else {
      await adminExerciseDictAPI.add(exerciseDictForm.value)
    }
    ElMessage.success('保存成功')
    exerciseDictDialogVisible.value = false
    loadExerciseDict()
  } catch { ElMessage.error('保存失败') } finally { savingExerciseDict.value = false }
}

async function deleteExerciseDict(id) {
  await ElMessageBox.confirm('确认删除该运动？', '提示', { type: 'warning' })
  try { await adminExerciseDictAPI.delete(id); ElMessage.success('已删除'); loadExerciseDict() } catch { ElMessage.error('删除失败') }
}

function viewUser(row) {
  selectedUserId.value = row.userId || row.id
  selectedCategory.value = ''
  activeMenu.value = 'vitals'
  loadUserVitals()
}

async function viewUserStats(row) {
  selectedUserName.value = row.username || row.userName || ''
  selectedUserStats.value = null
  userStatsDialogVisible.value = true
  try {
    const res = await adminAPI.getUserStats(row.userId || row.id)
    selectedUserStats.value = res.data
  } catch {}
}

async function deleteUser(row) {
  await ElMessageBox.confirm(`确认删除用户 ${row.username}？`, '警告', { type: 'warning' })
  try { await adminAPI.deleteUser(row.id); ElMessage.success('已删除'); loadUsers(); loadVitalsSummary() } catch { ElMessage.error('删除失败') }
}

function openKnowledgeDialog(row) {
  knowledgeForm.value = row ? { ...row } : { category: '疾病' }
  knowledgeDialogVisible.value = true
}

async function saveKnowledge() {
  savingKnowledge.value = true
  try {
    if (knowledgeForm.value.id) {
      await knowledgeAPI.updateKnowledge(knowledgeForm.value.id, knowledgeForm.value)
    } else {
      await knowledgeAPI.addKnowledge(knowledgeForm.value)
    }
    ElMessage.success('保存成功')
    knowledgeDialogVisible.value = false
    loadKnowledge()
  } catch { ElMessage.error('保存失败') } finally { savingKnowledge.value = false }
}

async function deleteKnowledge(id) {
  await ElMessageBox.confirm('确认删除该条目？', '提示', { type: 'warning' })
  try { await knowledgeAPI.deleteKnowledge(id); ElMessage.success('已删除'); loadKnowledge() } catch { ElMessage.error('删除失败') }
}

async function loadConfig() {
  try {
    const [backendRes, agentRes] = await Promise.all([
      adminAPI.getConfig().catch(() => ({ data: [] })),
      fetch('http://localhost:5000/api/config').then(r => r.json()).catch(() => ({}))
    ])

    // 从后端加载配置
    const configs = backendRes.data || []
    configs.forEach(c => {
      if (c.configKey === 'api_key') configForm.value.api_key = c.configValue || ''
      if (c.configKey === 'api_base_url') configForm.value.api_base_url = c.configValue || 'https://api.openai.com/v1'
    })

    // 更新状态
    configStatus.value.api_key_configured = agentRes.api_key_configured || false
    configStatus.value.model = agentRes.model || ''
    configStatus.value.agent_online = !!agentRes.model
  } catch (e) {
    console.error('Load config failed:', e)
  }
}

async function saveConfig() {
  savingConfig.value = true
  try {
    // 保存到后端数据库
    await Promise.all([
      adminAPI.saveConfig({ key: 'api_key', value: configForm.value.api_key, description: 'API Key' }),
      adminAPI.saveConfig({ key: 'api_base_url', value: configForm.value.api_base_url, description: 'API Base URL' })
    ])

    await fetch('http://localhost:5000/api/config', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        api_key: configForm.value.api_key,
        api_base_url: configForm.value.api_base_url
      })
    })

    ElMessage.success('配置保存成功')
    loadConfig()
  } catch (e) {
    console.error('Save config failed:', e)
    ElMessage.error('配置保存失败')
  } finally {
    savingConfig.value = false
  }
}

async function testConnection() {
  testingConnection.value = true
  try {
    const res = await fetch('http://localhost:5000/health')
    const data = await res.json()
    if (data.status === 'ok') {
      ElMessage.success(`连接成功！当前模型: ${data.model}`)
      loadConfig()
    } else {
      ElMessage.warning('连接异常')
    }
  } catch (e) {
    ElMessage.error('无法连接到 Agent 服务')
  } finally {
    testingConnection.value = false
  }
}

function logout() { localStorage.clear(); router.push('/login') }
function goBack() { router.push('/') }
function formatTime(t) { return t ? t.replace('T', ' ').slice(0, 16) : '-' }
function categoryLabel(c) { return { basic: '基础', sleep: '睡眠', diet: '饮食', exercise: '运动' }[c] || c }
function categoryTagType(c) { return { basic: 'primary', sleep: 'success', diet: 'warning', exercise: 'danger' }[c] || '' }
function heartRateClass(v) { if (!v) return ''; return v < 60 || v > 100 ? 'abnormal' : 'normal' }
function bpClass(v) { if (!v) return ''; return v >= 140 ? 'abnormal' : 'normal' }
function sugarClass(v) { if (!v) return ''; return v > 6.1 ? 'abnormal' : 'normal' }
function getCategoryType(cat) {
  return { '疾病': 'danger', '症状': 'warning', '药物': 'info', '营养': 'success', '运动': '', '心理': 'info' }[cat] || ''
}

// ---- chart helpers ----
const textColor = () => isDark.value ? '#8b949e' : '#64748b'
const lineColor = () => isDark.value ? '#30363d' : '#e2e8f0'
const accentColor = () => isDark.value ? '#58a6ff' : '#2563eb'

function mkChart(el) {
  if (!el) return null
  const c = echarts.init(el, null, { renderer: 'canvas' })
  return c
}

function initOverviewCharts() {
  // category donut (small)
  const catData = [
    { value: stats.value.categoryCount?.basic || 12, name: '基础体征' },
    { value: stats.value.categoryCount?.sleep || 8, name: '睡眠' },
    { value: stats.value.categoryCount?.diet || 6, name: '饮食' },
    { value: stats.value.categoryCount?.exercise || 5, name: '运动' },
  ]
  if (categoryChartRef.value) {
    charts.cat?.dispose()
    charts.cat = mkChart(categoryChartRef.value)
    charts.cat.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: ['40%', '70%'], data: catData, label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }

  // age bar (small) — mock from users
  const ageBuckets = buildAgeBuckets()
  if (ageChartSmallRef.value) {
    charts.ageSmall?.dispose()
    charts.ageSmall = mkChart(ageChartSmallRef.value)
    charts.ageSmall.setOption(ageBarOption(ageBuckets))
  }
}

function initAllCharts() {
  const ageBuckets = buildAgeBuckets()
  const catData = [
    { value: stats.value.categoryCount?.basic || 12, name: '基础体征' },
    { value: stats.value.categoryCount?.sleep || 8, name: '睡眠' },
    { value: stats.value.categoryCount?.diet || 6, name: '饮食' },
    { value: stats.value.categoryCount?.exercise || 5, name: '运动' },
  ]

  // age bar
  if (ageBarRef.value) {
    charts.ageBar?.dispose()
    charts.ageBar = mkChart(ageBarRef.value)
    charts.ageBar.setOption(ageBarOption(ageBuckets))
  }

  // category pie
  if (categoryPieRef.value) {
    charts.catPie?.dispose()
    charts.catPie = mkChart(categoryPieRef.value)
    charts.catPie.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: ['35%', '65%'], data: catData, label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }

  // abnormal bar
  if (abnormalBarRef.value) {
    charts.abnBar?.dispose()
    charts.abnBar = mkChart(abnormalBarRef.value)
    charts.abnBar.setOption({
      tooltip: { backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: ['心率异常', '血压偏高', '血糖偏高', '体重超标'], axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'bar', data: [3, 5, 2, 4], itemStyle: { color: '#f87171', borderRadius: [4,4,0,0] }, barMaxWidth: 48 }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }

  // gender pie
  const genderData = buildGenderData()
  if (genderPieRef.value) {
    charts.gender?.dispose()
    charts.gender = mkChart(genderPieRef.value)
    charts.gender.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: '60%', data: genderData, label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }

  // trend line (mock 30 days)
  if (trendLineRef.value) {
    charts.trend?.dispose()
    charts.trend = mkChart(trendLineRef.value)
    const days = Array.from({ length: 30 }, (_, i) => {
      const d = new Date(); d.setDate(d.getDate() - 29 + i)
      return `${d.getMonth()+1}/${d.getDate()}`
    })
    const mockData = days.map(() => Math.floor(Math.random() * 5) + 1)
    charts.trend.setOption({
      tooltip: { trigger: 'axis', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: days, axisLabel: { color: textColor(), rotate: 45 }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'line', data: mockData, smooth: true, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: accentColor() + '44' }, { offset: 1, color: accentColor() + '00' }] } }, lineStyle: { color: accentColor() }, itemStyle: { color: accentColor() } }],
      grid: { left: 40, right: 20, top: 20, bottom: 60 }
    })
  }

  // BMI bar
  if (bmiBarRef.value) {
    charts.bmi?.dispose()
    charts.bmi = mkChart(bmiBarRef.value)
    charts.bmi.setOption({
      tooltip: { backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: ['偏瘦(<18.5)', '正常(18.5-24)', '超重(24-28)', '肥胖(>28)'], axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'bar', data: [2, 8, 4, 2], itemStyle: { color: '#22c55e', borderRadius: [4,4,0,0] }, barMaxWidth: 48 }],
      grid: { left: 40, right: 20, top: 20, bottom: 60 }
    })
  }

  // exercise pie
  if (exercisePieRef.value) {
    charts.exPie?.dispose()
    charts.exPie = mkChart(exercisePieRef.value)
    charts.exPie.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: '60%', data: [
        { value: 5, name: '慢跑' }, { value: 4, name: '快走' }, { value: 3, name: '游泳' },
        { value: 2, name: '骑行' }, { value: 3, name: '力量训练' }, { value: 2, name: '其他' }
      ], label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }
}

function initUserAnalyticsCharts() {
  const ageBuckets = buildAgeBuckets()
  if (ageBarRef.value) {
    charts.ageBar?.dispose()
    charts.ageBar = mkChart(ageBarRef.value)
    charts.ageBar.setOption(ageBarOption(ageBuckets))
  }

  const genderData = buildGenderData()
  if (genderPieRef.value) {
    charts.gender?.dispose()
    charts.gender = mkChart(genderPieRef.value)
    charts.gender.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: '60%', data: genderData, label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }

  if (userRegTrendRef.value) {
    charts.userRegTrend?.dispose()
    charts.userRegTrend = mkChart(userRegTrendRef.value)
    const dates = Array.from({length: 30}, (_, i) => {
      const d = new Date(); d.setDate(d.getDate() - 29 + i)
      return `${d.getMonth()+1}/${d.getDate()}`
    })
    charts.userRegTrend.setOption({
      tooltip: { trigger: 'axis', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: dates, axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 5)), smooth: true, itemStyle: { color: '#3b82f6' }, areaStyle: { color: 'rgba(59, 130, 246, 0.1)' } }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }
}

function initVitalAnalyticsCharts() {
  const catData = [
    { value: stats.value.categoryCount?.basic || 12, name: '基础体征' },
    { value: stats.value.categoryCount?.sleep || 8, name: '睡眠' },
    { value: stats.value.categoryCount?.diet || 6, name: '饮食' },
    { value: stats.value.categoryCount?.exercise || 5, name: '运动' },
  ]

  if (categoryPieRef.value) {
    charts.catPie?.dispose()
    charts.catPie = mkChart(categoryPieRef.value)
    charts.catPie.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: ['35%', '65%'], data: catData, label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }

  if (bmiBarRef.value) {
    charts.bmi?.dispose()
    charts.bmi = mkChart(bmiBarRef.value)
    charts.bmi.setOption({
      tooltip: { backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: ['偏瘦', '正常', '偏胖', '肥胖'], axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'bar', data: [2, 15, 8, 3], itemStyle: { color: '#10b981', borderRadius: [4,4,0,0] }, barMaxWidth: 48 }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }

  if (exercisePieRef.value) {
    charts.exercise?.dispose()
    charts.exercise = mkChart(exercisePieRef.value)
    charts.exercise.setOption({
      tooltip: { trigger: 'item', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { bottom: 0, textStyle: { color: textColor() } },
      series: [{ type: 'pie', radius: '60%', data: [
        { value: 8, name: '跑步' }, { value: 5, name: '游泳' }, { value: 2, name: '骑行' }, { value: 3, name: '力量训练' }, { value: 2, name: '其他' }
      ], label: { color: textColor() }, itemStyle: { borderRadius: 4 } }]
    })
  }

  if (sleepBarRef.value) {
    charts.sleep?.dispose()
    charts.sleep = mkChart(sleepBarRef.value)
    charts.sleep.setOption({
      tooltip: { backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: ['<6h', '6-7h', '7-8h', '8-9h', '>9h'], axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'bar', data: [3, 8, 12, 5, 2], itemStyle: { color: '#8b5cf6', borderRadius: [4,4,0,0] }, barMaxWidth: 48 }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }
}

function initHealthTrendsCharts() {
  const dates = Array.from({length: 30}, (_, i) => {
    const d = new Date(); d.setDate(d.getDate() - 29 + i)
    return `${d.getMonth()+1}/${d.getDate()}`
  })

  if (trendLineRef.value) {
    charts.trend?.dispose()
    charts.trend = mkChart(trendLineRef.value)
    charts.trend.setOption({
      tooltip: { trigger: 'axis', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { top: 0, textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: dates, axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [
        { name: '基础', type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 10 + 5)), smooth: true, itemStyle: { color: '#3b82f6' } },
        { name: '睡眠', type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 8 + 3)), smooth: true, itemStyle: { color: '#8b5cf6' } },
        { name: '饮食', type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 6 + 2)), smooth: true, itemStyle: { color: '#10b981' } },
        { name: '运动', type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 5 + 2)), smooth: true, itemStyle: { color: '#f59e0b' } }
      ],
      grid: { left: 40, right: 20, top: 50, bottom: 40 }
    })
  }

  if (heartRateTrendRef.value) {
    charts.hrTrend?.dispose()
    charts.hrTrend = mkChart(heartRateTrendRef.value)
    charts.hrTrend.setOption({
      tooltip: { trigger: 'axis', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: dates, axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 20 + 70)), smooth: true, itemStyle: { color: '#ef4444' }, areaStyle: { color: 'rgba(239, 68, 68, 0.1)' } }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }

  if (bpTrendRef.value) {
    charts.bpTrend?.dispose()
    charts.bpTrend = mkChart(bpTrendRef.value)
    charts.bpTrend.setOption({
      tooltip: { trigger: 'axis', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      legend: { top: 0, textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: dates, axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [
        { name: '收缩压', type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 20 + 110)), smooth: true, itemStyle: { color: '#f59e0b' } },
        { name: '舒张压', type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 15 + 70)), smooth: true, itemStyle: { color: '#06b6d4' } }
      ],
      grid: { left: 40, right: 20, top: 50, bottom: 40 }
    })
  }
}

function initAbnormalReportCharts() {
  if (abnormalBarRef.value) {
    charts.abnBar?.dispose()
    charts.abnBar = mkChart(abnormalBarRef.value)
    charts.abnBar.setOption({
      tooltip: { backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: ['心率异常', '血压偏高', '血糖偏高', '体重超标'], axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'bar', data: [3, 5, 2, 4], itemStyle: { color: '#f87171', borderRadius: [4,4,0,0] }, barMaxWidth: 48 }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }

  if (abnormalTrendRef.value) {
    charts.abnTrend?.dispose()
    charts.abnTrend = mkChart(abnormalTrendRef.value)
    const dates = Array.from({length: 30}, (_, i) => {
      const d = new Date(); d.setDate(d.getDate() - 29 + i)
      return `${d.getMonth()+1}/${d.getDate()}`
    })
    charts.abnTrend.setOption({
      tooltip: { trigger: 'axis', backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
      xAxis: { type: 'category', data: dates, axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
      yAxis: { type: 'value', axisLabel: { color: textColor(), formatter: '{value}%' }, splitLine: { lineStyle: { color: lineColor() } } },
      series: [{ type: 'line', data: Array.from({length: 30}, () => Math.floor(Math.random() * 15 + 5)), smooth: true, itemStyle: { color: '#ef4444' }, areaStyle: { color: 'rgba(239, 68, 68, 0.1)' } }],
      grid: { left: 40, right: 20, top: 20, bottom: 40 }
    })
  }
}

async function loadRiskUsers() {
  riskUsers.value = users.value.slice(0, 5).map((u, i) => ({
    ...u,
    riskLevel: i < 2 ? 'high' : 'medium',
    abnormalItems: i < 2 ? '血压偏高, 血糖异常' : '心率偏快',
    lastRecord: '2026-04-23'
  }))
}

function buildAgeBuckets() {
  const buckets = { '0-17': 0, '18-29': 0, '30-39': 0, '40-49': 0, '50-59': 0, '60+': 0 }
  vitalsSummary.value.forEach(u => {
    const age = u.profile?.age
    if (!age) return
    if (age < 18) buckets['0-17']++
    else if (age < 30) buckets['18-29']++
    else if (age < 40) buckets['30-39']++
    else if (age < 50) buckets['40-49']++
    else if (age < 60) buckets['50-59']++
    else buckets['60+']++
  })
  return buckets
}

function buildGenderData() {
  let male = 0, female = 0, unknown = 0
  vitalsSummary.value.forEach(u => {
    const g = u.profile?.gender
    if (g === '男') male++
    else if (g === '女') female++
    else unknown++
  })
  const data = []
  if (male) data.push({ value: male, name: '男' })
  if (female) data.push({ value: female, name: '女' })
  if (unknown) data.push({ value: unknown, name: '未知' })
  return data.length ? data : [{ value: 1, name: '暂无数据' }]
}

function ageBarOption(buckets) {
  return {
    tooltip: { backgroundColor: isDark.value ? '#161b22' : '#fff', borderColor: lineColor(), textStyle: { color: textColor() } },
    xAxis: { type: 'category', data: Object.keys(buckets), axisLabel: { color: textColor() }, axisLine: { lineStyle: { color: lineColor() } } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: textColor() }, splitLine: { lineStyle: { color: lineColor() } } },
    series: [{ type: 'bar', data: Object.values(buckets), itemStyle: { color: accentColor(), borderRadius: [4,4,0,0] }, barMaxWidth: 48 }],
    grid: { left: 40, right: 20, top: 20, bottom: 40 }
  }
}
</script>

<style scoped>
.admin-layout { display: flex; height: 100vh; overflow: hidden; background: var(--bg-base); color: var(--text-primary); }

.admin-sidebar {
  width: 220px; background: var(--bg-sidebar); border-right: 1px solid var(--border-color);
  display: flex; flex-direction: column; flex-shrink: 0; height: 100vh;
  transition: background 0.25s, border-color 0.25s;
}
.sidebar-logo {
  padding: 20px; font-size: 17px; font-weight: 700; color: var(--text-primary);
  display: flex; align-items: center; gap: 10px; border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}
.sidebar-footer {
  margin-top: auto; padding: 14px 16px; border-top: 1px solid var(--border-color);
  flex-shrink: 0; display: flex; flex-direction: column; gap: 10px;
}
.sidebar-user {
  display: flex; align-items: center; gap: 10px; min-width: 0; padding: 0; border: none;
}
.user-detail { flex: 1; min-width: 0; }
.user-name { font-size: 13px; font-weight: 500; color: var(--text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.user-role { font-size: 11px; color: var(--text-muted); }
.footer-actions { display: flex; align-items: center; justify-content: space-between; }
.footer-icon-btn { color: var(--text-muted) !important; }
.footer-icon-btn:hover { color: var(--accent) !important; background: var(--menu-hover-bg) !important; }
.footer-icon-btn.danger:hover { color: #f87171 !important; background: color-mix(in srgb, #f87171 10%, transparent) !important; }

.admin-main { flex: 1; padding: 32px; overflow-y: auto; background: var(--bg-base); height: 100vh; }

.page-title { font-size: 22px; font-weight: 600; color: var(--text-primary); margin-bottom: 24px; }
.page-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.section-title { font-size: 15px; font-weight: 600; color: var(--text-secondary); margin: 28px 0 16px; }

.stat-cards { display: flex; flex-wrap: wrap; gap: 16px; margin-bottom: 28px; }
.stat-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 14px;
  padding: 20px 24px; display: flex; align-items: center; gap: 16px; min-width: 160px;
  box-shadow: var(--shadow); transition: background 0.25s, border-color 0.25s, transform 0.2s;
}
.stat-card:hover { transform: translateY(-2px); border-color: var(--accent); }
.stat-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 22px; flex-shrink: 0; }
.stat-value { font-size: 28px; font-weight: 700; color: var(--accent); line-height: 1; }
.stat-label { font-size: 12px; color: var(--text-muted); margin-top: 4px; }

.overview-charts { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 28px; }
.chart-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 14px;
  padding: 20px; box-shadow: var(--shadow);
}
.chart-card.large { /* used in charts grid */ }
.chart-card.full { grid-column: 1 / -1; }
.chart-title { font-size: 14px; font-weight: 600; color: var(--text-secondary); margin-bottom: 16px; }
.chart-box { height: 220px; }
.chart-box-lg { height: 260px; }

.charts-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }

.filter-bar { display: flex; gap: 16px; align-items: center; margin-bottom: 20px; flex-wrap: wrap; }

.admin-table { width: 100% !important; }

.table-actions { display: flex; gap: 8px; align-items: center; }
.table-wrap { overflow-x: auto; width: 100%; }
:deep(.admin-table) { white-space: nowrap; }
:deep(.admin-table th) { white-space: nowrap; }
:deep(.admin-table td) { white-space: nowrap; }

.form-row-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }

:deep(.el-menu) { border: none !important; background: transparent !important; }
:deep(.el-menu-item) { color: var(--text-secondary) !important; border-radius: 8px; margin-bottom: 2px; }
:deep(.el-menu-item:hover) { background: var(--menu-hover-bg) !important; color: var(--text-primary) !important; }
:deep(.el-menu-item.is-active) { background: var(--menu-active-bg) !important; color: var(--accent) !important; }

.abnormal { color: #f87171; font-weight: 600; }
.normal { color: #34d399; }

.config-section { display: flex; flex-direction: column; gap: 20px; max-width: 900px; }
.config-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 14px;
  padding: 24px; box-shadow: var(--shadow);
}
.config-header { display: flex; align-items: flex-start; gap: 16px; }
.config-icon {
  width: 48px; height: 48px; border-radius: 12px;
  background: color-mix(in srgb, var(--accent) 15%, var(--bg-surface-2));
  display: flex; align-items: center; justify-content: center; font-size: 24px; flex-shrink: 0;
}
.config-title { font-size: 16px; font-weight: 600; color: var(--text-primary); margin-bottom: 4px; }
.config-desc { font-size: 13px; color: var(--text-muted); }
.config-actions { display: flex; gap: 12px; margin-top: 8px; }
.form-hint { font-size: 12px; color: var(--text-muted); margin-top: 4px; }

.status-list { margin-top: 20px; display: flex; flex-direction: column; gap: 12px; }
.status-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 16px; background: var(--bg-base); border-radius: 8px;
}
.status-label { font-size: 13px; color: var(--text-secondary); font-weight: 500; }
.status-value { font-size: 13px; color: var(--text-primary); }

/* Summary cards (overview user health) */
.summary-cards-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 16px;
}
.summary-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 16px;
  padding: 18px; box-shadow: var(--shadow); transition: all 0.2s;
}
.summary-card:hover { transform: translateY(-2px); border-color: var(--accent); box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
.summary-card-top { display: flex; align-items: center; gap: 12px; margin-bottom: 14px; padding-bottom: 14px; border-bottom: 1px solid var(--border-color); }
.summary-avatar {
  width: 44px; height: 44px; border-radius: 50%; flex-shrink: 0;
  background: linear-gradient(135deg, var(--accent), var(--accent-hover));
  color: white; display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700;
}
.summary-user-info { flex: 1; min-width: 0; }
.summary-username { font-size: 15px; font-weight: 700; color: var(--text-primary); margin-bottom: 4px; }
.summary-meta { display: flex; gap: 8px; font-size: 12px; color: var(--text-muted); }
.summary-vitals { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 14px; }
.vital-chip {
  display: flex; flex-direction: column; align-items: center; padding: 8px 6px;
  background: var(--bg-surface-2); border-radius: 10px; border: 1px solid var(--border-color);
  transition: border-color 0.2s;
}
.vital-chip.abnormal { border-color: #ef4444; background: color-mix(in srgb, #ef4444 8%, var(--bg-surface-2)); }
.vital-chip.normal { border-color: #10b981; background: color-mix(in srgb, #10b981 8%, var(--bg-surface-2)); }
.vital-chip-label { font-size: 10px; font-weight: 700; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.5px; }
.vital-chip-val { font-size: 16px; font-weight: 800; color: var(--text-primary); line-height: 1.2; margin-top: 2px; }
.vital-chip.abnormal .vital-chip-val { color: #ef4444; }
.vital-chip.normal .vital-chip-val { color: #10b981; }
.vital-chip-unit { font-size: 10px; color: var(--text-muted); }
.summary-no-vital { font-size: 12px; color: var(--text-muted); text-align: center; padding: 12px; margin-bottom: 14px; }
.summary-actions { display: flex; gap: 8px; }
.summary-btn {
  flex: 1; padding: 8px 12px; border-radius: 8px; font-size: 13px; font-weight: 600;
  cursor: pointer; transition: all 0.2s; border: none; font-family: inherit;
  background: var(--accent); color: white;
}
.summary-btn:hover { background: var(--accent-hover); }
.summary-btn:active { transform: scale(0.97); }
.summary-btn.outline {
  background: var(--bg-surface-2); color: var(--text-primary); border: 1px solid var(--border-color);
}
.summary-btn.outline:hover { background: var(--menu-hover-bg); }

/* Category tabs */
.cat-tabs { display: flex; gap: 6px; flex-wrap: wrap; }
.cat-tab {
  padding: 7px 16px; border-radius: 8px; font-size: 13px; font-weight: 600; cursor: pointer;
  border: 2px solid var(--border-color); background: var(--bg-surface-2); color: var(--text-muted);
  transition: all 0.15s; font-family: inherit;
}
.cat-tab.active { color: white; border-color: transparent; }
.cat-tab.cat-all.active { background: var(--accent); }
.cat-tab.cat-basic.active { background: #3b82f6; }
.cat-tab.cat-sleep.active { background: #8b5cf6; }
.cat-tab.cat-diet.active { background: #f59e0b; }
.cat-tab.cat-exercise.active { background: #10b981; }

.vitals-empty-hint { text-align: center; color: var(--text-muted); padding: 60px; font-size: 14px; }

/* Category badge */
.cat-badge {
  display: inline-block; padding: 3px 10px; border-radius: 6px; font-size: 12px; font-weight: 600;
}
.cat-badge-basic { background: color-mix(in srgb, #3b82f6 15%, var(--bg-surface-2)); color: #3b82f6; }
.cat-badge-sleep { background: color-mix(in srgb, #8b5cf6 15%, var(--bg-surface-2)); color: #8b5cf6; }
.cat-badge-diet { background: color-mix(in srgb, #f59e0b 15%, var(--bg-surface-2)); color: #f59e0b; }
.cat-badge-exercise { background: color-mix(in srgb, #10b981 15%, var(--bg-surface-2)); color: #10b981; }

/* Vital value states */
.vital-val { font-weight: 600; }
.vital-good, .vital-val.normal { color: #10b981; font-weight: 700; }
.vital-warn, .vital-val.abnormal { color: #ef4444; font-weight: 700; }

/* Star rating */
.star-rating { color: #f59e0b; font-size: 14px; letter-spacing: 1px; }
.quality-num { font-size: 12px; color: var(--text-muted); margin-left: 4px; }

/* Macro chips */
.macro-chips { display: flex; gap: 6px; flex-wrap: wrap; }
.macro-chip { padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; }
.macro-chip.protein { background: color-mix(in srgb, #3b82f6 15%, var(--bg-surface-2)); color: #3b82f6; }
.macro-chip.carbs { background: color-mix(in srgb, #f59e0b 15%, var(--bg-surface-2)); color: #f59e0b; }
.macro-chip.fat { background: color-mix(in srgb, #ef4444 15%, var(--bg-surface-2)); color: #ef4444; }

/* Exercise badge */
.exercise-badge {
  display: inline-block; padding: 3px 10px; border-radius: 6px; font-size: 12px; font-weight: 600;
  background: color-mix(in srgb, #10b981 15%, var(--bg-surface-2)); color: #10b981;
}

/* Intensity badge */
.intensity-badge { display: inline-block; padding: 3px 10px; border-radius: 6px; font-size: 12px; font-weight: 600; background: var(--bg-surface-2); color: var(--text-muted); }
.intensity-badge.intensity-low { background: color-mix(in srgb, #10b981 15%, var(--bg-surface-2)); color: #10b981; }
.intensity-badge.intensity-mid { background: color-mix(in srgb, #f59e0b 15%, var(--bg-surface-2)); color: #f59e0b; }
.intensity-badge.intensity-high { background: color-mix(in srgb, #ef4444 15%, var(--bg-surface-2)); color: #ef4444; }

/* User Cards Grid */
.user-cards-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 20px;
}
.user-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 16px;
  padding: 20px; box-shadow: var(--shadow); transition: all 0.2s;
}
.user-card:hover {
  transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  border-color: var(--accent);
}
.user-card-header {
  display: flex; align-items: center; gap: 14px; margin-bottom: 16px;
  padding-bottom: 16px; border-bottom: 1px solid var(--border-color);
}
.user-avatar {
  width: 52px; height: 52px; border-radius: 50%;
  background: linear-gradient(135deg, var(--accent), var(--accent-hover));
  color: white; display: flex; align-items: center; justify-content: center;
  font-size: 22px; font-weight: 700; flex-shrink: 0;
}
.user-info { flex: 1; min-width: 0; }
.user-name {
  font-size: 16px; font-weight: 600; color: var(--text-primary);
  margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.user-card-body {
  display: flex; flex-direction: column; gap: 10px; margin-bottom: 16px;
}
.user-detail-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 12px; background: var(--bg-surface-2); border-radius: 8px;
}
.detail-label {
  font-size: 12px; color: var(--text-muted); font-weight: 600;
  text-transform: uppercase; letter-spacing: 0.5px;
}
.detail-value {
  font-size: 13px; color: var(--text-primary); font-weight: 500;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 200px;
}
.user-card-actions {
  display: flex; gap: 10px; padding-top: 12px; border-top: 1px solid var(--border-color);
}
.user-card-actions .ant-btn {
  flex: 1; height: 36px; border-radius: 8px; font-weight: 600;
}

/* Vitals Table Card */
.vitals-table-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 16px;
  padding: 20px; box-shadow: var(--shadow); overflow: hidden;
}
.vitals-table-card :deep(.ant-table) {
  background: transparent !important;
}
.vitals-table-card :deep(.ant-table-thead > tr > th) {
  background: var(--bg-surface-2) !important;
  font-weight: 600; font-size: 13px;
}
.vitals-table-card :deep(.ant-table-tbody > tr > td) {
  font-size: 13px;
}
.vitals-table-card :deep(.ant-table-tbody > tr:hover > td) {
  background: var(--bg-surface-2) !important;
}

/* Knowledge Cards Grid */
.knowledge-cards-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(380px, 1fr)); gap: 20px;
}
.knowledge-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 16px;
  padding: 20px; box-shadow: var(--shadow); transition: all 0.2s;
}
.knowledge-card:hover {
  transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}
.knowledge-card-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);
}
.knowledge-title {
  font-size: 16px; font-weight: 700; color: var(--text-primary);
}
.knowledge-card-body {
  display: flex; flex-direction: column; gap: 12px; margin-bottom: 16px;
}
.knowledge-section {
  display: flex; flex-direction: column; gap: 4px;
}
.knowledge-label {
  font-size: 11px; font-weight: 700; color: var(--text-muted);
  text-transform: uppercase; letter-spacing: 0.5px;
}
.knowledge-text {
  font-size: 13px; color: var(--text-primary); line-height: 1.5;
}
.knowledge-card-actions {
  display: flex; gap: 10px; padding-top: 12px; border-top: 1px solid var(--border-color);
}

/* Risk Cards Grid */
.risk-cards-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px;
}
.risk-card {
  background: var(--bg-surface); border: 1px solid var(--border-color); border-radius: 16px;
  padding: 20px; box-shadow: var(--shadow); transition: all 0.2s;
}
.risk-card:hover {
  transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  border-color: #f87171;
}
.risk-card-header {
  display: flex; align-items: center; gap: 14px; margin-bottom: 16px;
  padding-bottom: 16px; border-bottom: 1px solid var(--border-color);
}
.risk-avatar {
  width: 48px; height: 48px; border-radius: 50%;
  background: linear-gradient(135deg, #f87171, #ef4444);
  color: white; display: flex; align-items: center; justify-content: center;
  font-size: 20px; font-weight: 700; flex-shrink: 0;
}
.risk-info { flex: 1; min-width: 0; }
.risk-username {
  font-size: 15px; font-weight: 600; color: var(--text-primary);
  margin-bottom: 4px;
}
.risk-card-body {
  display: flex; flex-direction: column; gap: 10px; margin-bottom: 16px;
}
.risk-detail {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 12px; background: var(--bg-surface-2); border-radius: 8px;
}
.risk-label {
  font-size: 12px; color: var(--text-muted); font-weight: 600;
}
.risk-value {
  font-size: 13px; color: var(--text-primary); font-weight: 500;
}
.risk-card-actions {
  padding-top: 12px; border-top: 1px solid var(--border-color);
}
.risk-card-actions .ant-btn {
  width: 100%; height: 36px; border-radius: 8px; font-weight: 600;
}

/* Config Form */
.config-form { display: flex; flex-direction: column; gap: 20px; }
.config-form-field { display: flex; flex-direction: column; gap: 8px; }
.config-form-label {
  font-size: 13px; font-weight: 600; color: var(--text-primary);
  display: flex; align-items: center; gap: 8px;
}
.config-badge {
  font-size: 11px; font-weight: 500; color: var(--accent);
  background: color-mix(in srgb, var(--accent) 15%, var(--bg-surface-2));
  padding: 2px 8px; border-radius: 6px;
}
.config-input {
  width: 100%; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 12px 14px; font-size: 14px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none;
}
.config-input:focus {
  border-color: var(--accent); background: var(--bg-surface);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
}
.config-hint {
  font-size: 12px; color: var(--text-muted); margin-top: 4px;
}
.config-btn {
  padding: 10px 20px; border-radius: 10px; font-size: 14px; font-weight: 600;
  cursor: pointer; transition: all 0.2s; border: none; font-family: inherit;
}
.config-btn.primary {
  background: var(--accent); color: white;
  box-shadow: 0 2px 8px rgba(0, 200, 150, 0.2);
}
.config-btn.primary:hover { background: var(--accent-hover); }
.config-btn.primary:active { transform: scale(0.98); }
.config-btn.primary:disabled { opacity: 0.6; cursor: not-allowed; }
.config-btn.secondary {
  background: var(--bg-surface-2); color: var(--text-primary);
  border: 1px solid var(--border-color);
}
.config-btn.secondary:hover { background: var(--menu-hover-bg); }
.config-btn.secondary:active { transform: scale(0.98); }
.config-btn.secondary:disabled { opacity: 0.6; cursor: not-allowed; }

.status-badge {
  font-size: 12px; font-weight: 600; padding: 4px 10px; border-radius: 6px;
}
.status-badge.success {
  background: color-mix(in srgb, #10b981 15%, var(--bg-surface-2));
  color: #10b981;
}
.status-badge.warning {
  background: color-mix(in srgb, #f59e0b 15%, var(--bg-surface-2));
  color: #f59e0b;
}
.status-badge.danger {
  background: color-mix(in srgb, #ef4444 15%, var(--bg-surface-2));
  color: #ef4444;
}
.status-badge.info {
  background: color-mix(in srgb, var(--accent) 15%, var(--bg-surface-2));
  color: var(--accent);
}

/* Knowledge Card Actions */
.knowledge-btn {
  flex: 1; padding: 8px 16px; border-radius: 8px; font-size: 13px; font-weight: 600;
  cursor: pointer; transition: all 0.2s; border: none; font-family: inherit;
}
.knowledge-btn.edit {
  background: var(--bg-surface-2); color: var(--text-primary);
  border: 1px solid var(--border-color);
}
.knowledge-btn.edit:hover { background: var(--menu-hover-bg); }
.knowledge-btn.edit:active { transform: scale(0.98); }
.knowledge-btn.delete {
  background: color-mix(in srgb, #ef4444 15%, var(--bg-surface-2));
  color: #ef4444; border: 1px solid #ef4444;
}
.knowledge-btn.delete:hover {
  background: #ef4444; color: white;
}
.knowledge-btn.delete:active { transform: scale(0.98); }

/* Custom Dialog */
.dialog-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5); display: flex; align-items: center; justify-content: center;
  z-index: 2000; backdrop-filter: blur(4px);
}
.dialog-content {
  background: var(--bg-surface); border-radius: 20px; width: 90%; max-width: 600px;
  max-height: 90vh; overflow: hidden; display: flex; flex-direction: column;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}
.dialog-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20px 24px; border-bottom: 1px solid var(--border-color);
}
.dialog-title { font-size: 18px; font-weight: 700; color: var(--text-primary); }
.dialog-close {
  width: 32px; height: 32px; border-radius: 8px; border: none;
  background: var(--bg-surface-2); color: var(--text-secondary);
  font-size: 24px; cursor: pointer; transition: all 0.2s;
  display: flex; align-items: center; justify-content: center;
  font-family: inherit; line-height: 1;
}
.dialog-close:hover { background: var(--menu-hover-bg); color: var(--text-primary); }
.dialog-body {
  padding: 24px; overflow-y: auto; display: flex; flex-direction: column; gap: 16px;
}
.dialog-footer {
  display: flex; gap: 12px; padding: 16px 24px; border-top: 1px solid var(--border-color);
  justify-content: flex-end;
}
.dialog-btn {
  padding: 10px 24px; border-radius: 10px; font-size: 14px; font-weight: 600;
  cursor: pointer; transition: all 0.2s; border: none; font-family: inherit;
}
.dialog-btn.primary {
  background: var(--accent); color: white;
  box-shadow: 0 2px 8px rgba(0, 200, 150, 0.2);
}
.dialog-btn.primary:hover { background: var(--accent-hover); }
.dialog-btn.primary:active { transform: scale(0.98); }
.dialog-btn.primary:disabled { opacity: 0.6; cursor: not-allowed; }
.dialog-btn.secondary {
  background: var(--bg-surface-2); color: var(--text-primary);
  border: 1px solid var(--border-color);
}
.dialog-btn.secondary:hover { background: var(--menu-hover-bg); }
.dialog-btn.secondary:active { transform: scale(0.98); }

/* Custom Form Elements */
.form-field { display: flex; flex-direction: column; gap: 8px; }
.form-label {
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 0.5px;
}
.custom-input, .custom-select {
  width: 100%; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 12px 14px; font-size: 14px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none;
}
.custom-input:focus, .custom-select:focus {
  border-color: var(--accent); background: var(--bg-surface);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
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

/* Filter Inputs */
.filter-input {
  width: 240px; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 10px 14px; font-size: 14px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none;
}
.filter-input:focus {
  border-color: var(--accent);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
}
.filter-select {
  width: 140px; border: 2px solid var(--border-color); border-radius: 12px;
  padding: 10px 14px; font-size: 14px; color: var(--text-primary);
  background: var(--bg-surface); transition: all 0.2s;
  font-family: inherit; outline: none;
}
.filter-select:focus {
  border-color: var(--accent);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 10%, transparent);
}

.add-knowledge-btn {
  padding: 10px 20px; border-radius: 10px; font-size: 14px; font-weight: 600;
  background: var(--accent); color: white; border: none;
  cursor: pointer; transition: all 0.2s; font-family: inherit;
  box-shadow: 0 2px 8px rgba(0, 200, 150, 0.2);
}
.add-knowledge-btn:hover { background: var(--accent-hover); }
.add-knowledge-btn:active { transform: scale(0.98); }

.user-stats-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px;
}
.user-stat-card {
  background: var(--bg-surface-2); border: 1px solid var(--border-color);
  border-radius: 12px; padding: 16px; text-align: center;
}
.user-stat-value { font-size: 24px; font-weight: 800; color: var(--text-primary); margin-bottom: 4px; }
.user-stat-label { font-size: 11px; color: var(--text-muted); font-weight: 600; }
</style>
