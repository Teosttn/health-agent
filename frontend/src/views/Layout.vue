<template>
  <div id="app">
    <el-container class="layout">
      <el-aside width="220px" class="sidebar">
        <div class="logo">
          <span class="logo-icon">🏥</span>
          <span class="logo-text">健康小助手</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="transparent"
          :text-color="isDark ? '#c9d1d9' : '#374151'"
          :active-text-color="isDark ? '#58a6ff' : '#2563eb'"
          class="side-menu"
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon><span>首页</span>
          </el-menu-item>
          <el-menu-item index="/profile">
            <el-icon><User /></el-icon><span>健康档案</span>
          </el-menu-item>
          <el-menu-item index="/vitals">
            <el-icon><DataLine /></el-icon><span>体征管理</span>
          </el-menu-item>
          <el-menu-item index="/knowledge">
            <el-icon><Reading /></el-icon><span>知识库</span>
          </el-menu-item>
          <el-menu-item index="/consultation">
            <el-icon><ChatDotRound /></el-icon><span>AI 健康咨询</span>
          </el-menu-item>
          <el-menu-item v-if="isAdmin" index="/admin">
            <el-icon><Setting /></el-icon><span>管理后台</span>
          </el-menu-item>
        </el-menu>
        <div class="sidebar-user">
          <div class="user-info">
            <el-avatar :size="32" style="background:#6366f1;flex-shrink:0">
              {{ username?.charAt(0)?.toUpperCase() }}
            </el-avatar>
            <div class="user-detail">
              <div class="user-name">{{ username }}</div>
              <div class="user-role">{{ isAdmin ? '管理员' : '普通用户' }}</div>
            </div>
          </div>
          <el-button text size="small" @click="logout" class="logout-btn">退出</el-button>
        </div>
      </el-aside>

      <el-container class="main-container">
        <el-header class="header">
          <div class="header-title">{{ pageTitle }}</div>
          <div class="header-right">
            <el-tag type="success" effect="plain" round size="small">系统正常</el-tag>
            <el-tooltip :content="isDark ? '切换日间模式' : '切换夜间模式'" placement="bottom">
              <el-button circle text class="theme-btn" @click="themeStore.toggle()">
                <el-icon size="18">
                  <Sunny v-if="isDark" />
                  <Moon v-else />
                </el-icon>
              </el-button>
            </el-tooltip>
          </div>
        </el-header>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { House, User, DataLine, Reading, ChatDotRound, Setting, Sunny, Moon } from '@element-plus/icons-vue'
import { useThemeStore } from '../stores/theme.js'

const route = useRoute()
const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

const username = ref(localStorage.getItem('username') || '')
const isAdmin = ref(localStorage.getItem('role') === 'admin')
const activeMenu = ref('/')

const pageTitles = {
  '/': '首页', '/profile': '健康档案', '/vitals': '体征管理',
  '/knowledge': '健康知识库', '/consultation': 'AI 健康咨询', '/admin': '管理后台'
}
const pageTitle = computed(() => pageTitles[route.path] || '健康小助手')
watch(() => route.path, p => { activeMenu.value = p }, { immediate: true })

function logout() {
  localStorage.clear()
  router.push('/login')
}
</script>

<style>
#app { height: 100vh; overflow: hidden; }
.layout { height: 100vh; }

/* ===== 侧边栏 ===== */
.sidebar {
  background: var(--bg-sidebar) !important;
  border-right: 1px solid var(--border-color) !important;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: background 0.25s, border-color 0.25s;
}

.logo {
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid var(--border-color);
}
.logo-icon { font-size: 26px; }
.logo-text { font-size: 17px; font-weight: 700; color: var(--text-primary); }

.side-menu { border: none !important; padding: 10px 8px; flex: 1; background: transparent !important; }
.side-menu .el-menu-item {
  border-radius: 8px;
  margin-bottom: 2px;
  height: 42px;
  line-height: 42px;
  font-size: 14px;
  transition: background 0.15s, color 0.15s;
  position: relative;
}
.side-menu .el-menu-item:hover {
  background-color: var(--menu-hover-bg) !important;
  color: var(--text-primary) !important;
}
.side-menu .el-menu-item.is-active {
  background-color: var(--menu-active-bg) !important;
  color: var(--accent) !important;
  font-weight: 500;
}
.side-menu .el-menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 0; top: 20%; bottom: 20%;
  width: 3px;
  background: var(--accent);
  border-radius: 0 3px 3px 0;
}

.sidebar-user {
  padding: 14px 16px;
  border-top: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.user-info { display: flex; align-items: center; gap: 10px; min-width: 0; }
.user-detail { min-width: 0; }
.user-name { font-size: 13px; color: var(--text-primary); font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.user-role { font-size: 11px; color: var(--text-muted); }
.logout-btn { color: var(--text-muted) !important; flex-shrink: 0; }
.logout-btn:hover { color: var(--text-secondary) !important; }

/* ===== 顶部栏 ===== */
.header {
  background: var(--bg-header) !important;
  border-bottom: 1px solid var(--border-color) !important;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 58px !important;
  box-shadow: var(--shadow);
  transition: background 0.25s, border-color 0.25s;
}
.header-title { font-size: 17px; font-weight: 600; color: var(--text-primary); }
.header-right { display: flex; align-items: center; gap: 12px; }
.theme-btn { color: var(--text-secondary) !important; }
.theme-btn:hover { color: var(--accent) !important; background: var(--menu-hover-bg) !important; }

/* ===== 主内容 ===== */
.main-container { flex: 1; overflow: hidden; display: flex; flex-direction: column; }
.main-content {
  background: var(--bg-base) !important;
  overflow-y: auto;
  padding: 24px;
  flex: 1;
  transition: background 0.25s;
}

/* ===== Element Plus 组件覆盖（通用） ===== */
.el-card {
  background: var(--bg-surface) !important;
  border: 1px solid var(--border-color) !important;
  border-radius: 12px !important;
  color: var(--text-primary) !important;
  box-shadow: var(--shadow) !important;
  transition: background 0.25s, border-color 0.25s;
}
.el-card__header {
  border-bottom: 1px solid var(--border-color) !important;
  padding: 16px 20px !important;
  font-weight: 600;
  font-size: 15px;
  color: var(--text-primary) !important;
  background: var(--bg-surface) !important;
}
.el-card__body { padding: 20px !important; background: var(--bg-surface) !important; }

.el-input__wrapper {
  background-color: var(--bg-surface) !important;
  border: 1px solid var(--border-color) !important;
  box-shadow: none !important;
  transition: border-color 0.15s;
}
.el-input__wrapper:hover { border-color: var(--accent) !important; }
.el-input__wrapper.is-focus { border-color: var(--accent) !important; box-shadow: 0 0 0 2px color-mix(in srgb, var(--accent) 15%, transparent) !important; }
.el-input__inner { color: var(--text-primary) !important; background: transparent !important; }
.el-input__inner::placeholder { color: var(--text-muted) !important; }

.el-textarea__inner {
  background-color: var(--bg-surface) !important;
  border: 1px solid var(--border-color) !important;
  color: var(--text-primary) !important;
  box-shadow: none !important;
}
.el-textarea__inner:hover { border-color: var(--accent) !important; }
.el-textarea__inner:focus { border-color: var(--accent) !important; box-shadow: 0 0 0 2px color-mix(in srgb, var(--accent) 15%, transparent) !important; }

.el-form-item__label { color: var(--text-secondary) !important; font-size: 13px !important; }

.el-button--primary {
  background-color: var(--accent) !important;
  border-color: var(--accent) !important;
  color: #fff !important;
}
.el-button--primary:hover {
  background-color: var(--accent-hover) !important;
  border-color: var(--accent-hover) !important;
}

/* ===== 表格卡片风格 ===== */
.el-table {
  background-color: var(--bg-surface) !important;
  color: var(--text-primary) !important;
  border-radius: 14px !important;
  overflow: hidden;
  width: 100% !important;
  border: 1px solid var(--border-color) !important;
  box-shadow: var(--shadow) !important;
  transition: background 0.25s, border-color 0.25s, box-shadow 0.25s;
}
.el-table table { width: 100% !important; }
.el-table .el-table__body, .el-table .el-table__header { width: 100% !important; }
.el-table th.el-table__cell {
  background-color: var(--bg-surface-2) !important;
  color: var(--text-secondary) !important;
  border-bottom: 2px solid var(--border-color) !important;
  font-weight: 700;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 13px 18px !important;
}
.el-table td.el-table__cell {
  border-bottom: 1px solid var(--border-color) !important;
  color: var(--text-primary) !important;
  background: var(--bg-surface) !important;
  padding: 14px 18px !important;
  font-size: 14px;
  transition: background 0.15s;
}
.el-table tr:last-child td.el-table__cell { border-bottom: none !important; }
.el-table tr:hover td.el-table__cell {
  background-color: var(--menu-hover-bg) !important;
}
.el-table__empty-block {
  background: var(--bg-surface) !important;
  color: var(--text-muted) !important;
  padding: 40px 0 !important;
}
.el-table__body-wrapper { background: var(--bg-surface) !important; }
.el-table--border { border: 1px solid var(--border-color) !important; border-radius: 14px !important; }
.el-table--border::after, .el-table--border::before { display: none; }
.el-table__inner-wrapper::before { display: none; }

.el-select .el-input__wrapper { background-color: var(--bg-surface) !important; }
.el-select-dropdown {
  background-color: var(--bg-surface) !important;
  border: 1px solid var(--border-color) !important;
  box-shadow: var(--shadow) !important;
}
.el-select-dropdown__item { color: var(--text-primary) !important; }
.el-select-dropdown__item:hover,
.el-select-dropdown__item.is-hovering { background-color: var(--menu-hover-bg) !important; }
.el-select-dropdown__item.is-selected { color: var(--accent) !important; }

.el-dialog {
  background-color: var(--bg-surface) !important;
  border: 1px solid var(--border-color) !important;
  border-radius: 14px !important;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15) !important;
}
.el-dialog__title { color: var(--text-primary) !important; font-weight: 600; }
.el-dialog__header { border-bottom: 1px solid var(--border-color) !important; padding: 18px 20px !important; }
.el-dialog__body { padding: 20px !important; }
.el-dialog__footer { border-top: 1px solid var(--border-color) !important; padding: 14px 20px !important; }
.el-overlay { background: rgba(0,0,0,0.5) !important; }

.el-descriptions__label {
  background-color: var(--bg-surface-2) !important;
  color: var(--text-secondary) !important;
}
.el-descriptions__content {
  background-color: var(--bg-surface) !important;
  color: var(--text-primary) !important;
}
.el-descriptions__cell { border-color: var(--border-color) !important; }

.el-input-number .el-input__wrapper { background-color: var(--bg-surface) !important; }
.el-input-number__decrease,
.el-input-number__increase {
  background: var(--bg-surface-2) !important;
  border-color: var(--border-color) !important;
  color: var(--text-secondary) !important;
}

.el-date-editor .el-input__wrapper { background-color: var(--bg-surface) !important; }
.el-date-picker { background: var(--bg-surface) !important; border-color: var(--border-color) !important; }
.el-date-picker__header { color: var(--text-primary) !important; }
.el-date-table td { color: var(--text-primary) !important; }
.el-date-table td.today .el-date-table-cell__text { color: var(--accent) !important; }
.el-date-table td.available:hover .el-date-table-cell__text { background: var(--menu-hover-bg) !important; }

.el-radio-button__inner {
  background: var(--bg-surface) !important;
  border-color: var(--border-color) !important;
  color: var(--text-secondary) !important;
}
.el-radio-button__original-radio:checked + .el-radio-button__inner {
  background: var(--accent) !important;
  border-color: var(--accent) !important;
  color: #fff !important;
  box-shadow: none !important;
}

.el-tabs__nav-wrap::after { background: var(--border-color) !important; height: 1px !important; }
.el-tabs__item { color: var(--text-secondary) !important; }
.el-tabs__item.is-active { color: var(--accent) !important; }
.el-tabs__active-bar { background: var(--accent) !important; }

.el-tag { border-radius: 6px !important; }

.el-menu { background: transparent !important; }
.el-menu--popup { background: var(--bg-surface) !important; border: 1px solid var(--border-color) !important; }

.el-tooltip__popper {
  background: var(--bg-surface-2) !important;
  border: 1px solid var(--border-color) !important;
  color: var(--text-primary) !important;
}

.el-message-box {
  background: var(--bg-surface) !important;
  border: 1px solid var(--border-color) !important;
  border-radius: 12px !important;
}
.el-message-box__title { color: var(--text-primary) !important; }
.el-message-box__content { color: var(--text-secondary) !important; }

/* ===== 滚动条 ===== */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-track { background: transparent; }
::-webkit-scrollbar-thumb { background: var(--border-color); border-radius: 3px; }
::-webkit-scrollbar-thumb:hover { background: var(--text-muted); }
</style>
