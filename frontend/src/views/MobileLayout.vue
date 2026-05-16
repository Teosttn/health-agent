<template>
  <div class="mobile-layout">
    <div class="mobile-header">
      <span class="mobile-title">{{ pageTitle }}</span>
      <el-button circle text class="header-btn" @click="themeStore.toggle()">
        <el-icon size="20"><Sunny v-if="isDark" /><Moon v-else /></el-icon>
      </el-button>
    </div>

    <div class="mobile-content">
      <router-view v-slot="{ Component, route }">
        <transition :name="transitionName" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </div>

    <div class="mobile-tabbar">
      <div
        v-for="tab in tabs" :key="tab.path"
        class="tab-item"
        :class="{ active: route.path === tab.path }"
        @click="router.push(tab.path)"
      >
        <component :is="tab.icon" :size="22" :stroke-width="2" class="tab-icon" />
        <span class="tab-label">{{ tab.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Sunny, Moon } from '@element-plus/icons-vue'
import { Home, Heart, MessageCircle, User } from 'lucide-vue-next'
import { useThemeStore } from '../stores/theme.js'

const route = useRoute()
const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

onMounted(() => themeStore.apply())

const tabs = [
  { path: '/m', icon: Home, label: '首页' },
  { path: '/m/vitals', icon: Heart, label: '体征' },
  { path: '/m/consultation', icon: MessageCircle, label: '咨询' },
  { path: '/m/profile', icon: User, label: '我的' },
]

const tabOrder = tabs.map(t => t.path)
const transitionName = ref('slide-left')

watch(() => route.path, (to, from) => {
  const toIdx = tabOrder.indexOf(to)
  const fromIdx = tabOrder.indexOf(from)
  transitionName.value = toIdx >= fromIdx ? 'slide-left' : 'slide-right'
})

const titles = {
  '/m': '健康小助手',
  '/m/vitals': '体征记录',
  '/m/consultation': 'AI 咨询',
  '/m/profile': '健康档案'
}
const pageTitle = computed(() => titles[route.path] || '健康小助手')
</script>


<style scoped>
.mobile-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  height: 100dvh;
  background: var(--bg-base);
  color: var(--text-primary);
  max-width: 480px;
  margin: 0 auto;
  transition: background 0.25s, color 0.25s;
}

.mobile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 56px;
  flex-shrink: 0;
  background: var(--bg-surface);
  border-bottom: 1px solid var(--border-color);
  transition: background 0.25s, border-color 0.25s;
}

.mobile-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}

.header-btn {
  color: var(--text-secondary) !important;
  width: 40px !important;
  height: 40px !important;
}

.mobile-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  -webkit-overflow-scrolling: touch;
}

.mobile-tabbar {
  display: flex;
  height: 64px;
  flex-shrink: 0;
  background: var(--bg-surface);
  border-top: 1px solid var(--border-color);
  padding-bottom: env(safe-area-inset-bottom);
  transition: background 0.25s, border-color 0.25s;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--text-muted);
  -webkit-tap-highlight-color: transparent;
  position: relative;
}

.tab-item.active {
  color: var(--accent);
}

.tab-item.active::before {
  content: '';
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 32px;
  height: 3px;
  background: var(--accent);
  border-radius: 0 0 3px 3px;
}

.tab-icon {
  line-height: 1;
}

.tab-label {
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

/* Page transitions */
.slide-left-enter-active,
.slide-left-leave-active,
.slide-right-enter-active,
.slide-right-leave-active {
  transition: transform 0.25s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.25s ease;
  will-change: transform, opacity;
}
.slide-left-enter-from  { transform: translateX(20px); opacity: 0; }
.slide-left-leave-to    { transform: translateX(-20px); opacity: 0; }
.slide-right-enter-from { transform: translateX(-20px); opacity: 0; }
.slide-right-leave-to   { transform: translateX(20px); opacity: 0; }
</style>
