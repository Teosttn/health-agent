<template>
  <div class="auth-page">
    <div class="auth-box">
      <div class="auth-logo">
        <span class="logo-icon">🏥</span>
        <h1>健康小助手</h1>
        <p>智能健康管理平台</p>
      </div>

      <el-tabs v-model="activeTab" class="auth-tabs">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" @submit.prevent="handleLogin" class="auth-form">
            <el-form-item>
              <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="handleLogin">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" @submit.prevent="handleRegister" class="auth-form">
            <el-form-item>
              <el-input v-model="registerForm.username" placeholder="用户名" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.email" placeholder="邮箱（选填）" prefix-icon="Message" size="large" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.phone" placeholder="手机号（选填）" prefix-icon="Phone" size="large" />
            </el-form-item>
            <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="handleRegister">
              注册
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="demo-hint">
        <span>演示账号：admin / 123456 &nbsp;|&nbsp; zhangsan / 123456</span>
      </div>
      <div class="theme-toggle">
        <el-button text size="small" @click="themeStore.toggle()" style="color:var(--text-muted)">
          <el-icon><Sunny v-if="isDark" /><Moon v-else /></el-icon>
          {{ isDark ? '切换日间' : '切换夜间' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Sunny, Moon } from '@element-plus/icons-vue'
import { authAPI } from '../api/index.js'
import { useThemeStore } from '../stores/theme.js'

const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)
const activeTab = ref('login')
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', password: '', email: '', phone: '' })

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await authAPI.login(loginForm)
    const data = res.data
    if (data.success) {
      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId)
      localStorage.setItem('username', data.username)
      localStorage.setItem('role', data.role)
      ElMessage.success('登录成功')
      router.push(data.role === 'admin' ? '/admin' : '/')
    } else {
      ElMessage.error(data.message || '登录失败')
    }
  } catch (e) {
    ElMessage.error('登录失败，请检查网络')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await authAPI.register(registerForm)
    const data = res.data
    if (data.success) {
      ElMessage.success('注册成功，请登录')
      activeTab.value = 'login'
      loginForm.username = registerForm.username
    } else {
      ElMessage.error(data.message || '注册失败')
    }
  } catch (e) {
    ElMessage.error('注册失败，请检查网络')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: var(--bg-base);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.25s;
}
.auth-box {
  width: 420px;
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
  transition: background 0.25s, border-color 0.25s;
}
.auth-logo { text-align: center; margin-bottom: 32px; }
.logo-icon { font-size: 48px; }
.auth-logo h1 { color: var(--text-primary); font-size: 24px; margin: 8px 0 4px; }
.auth-logo p { color: var(--text-muted); font-size: 14px; }
.auth-form { margin-top: 16px; }
.auth-form .el-form-item { margin-bottom: 16px; }
.demo-hint { text-align: center; margin-top: 20px; color: var(--text-muted); font-size: 12px; }
.theme-toggle { text-align: center; margin-top: 12px; }
:deep(.el-tabs__nav-wrap::after) { display: none; }
:deep(.el-tabs__item) { color: var(--text-secondary); }
:deep(.el-tabs__item.is-active) { color: var(--accent); }
:deep(.el-tabs__active-bar) { background: var(--accent); }
</style>
