<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #0d1117;
  color: #e6edf3;
}

#app {
  height: 100vh;
  overflow: hidden;
}

.layout {
  height: 100vh;
}

/* 侧边栏 */
.sidebar {
  background: #161b22;
  border-right: 1px solid #30363d;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.logo {
  padding: 24px 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid #30363d;
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #e6edf3;
  letter-spacing: 0.5px;
}

.side-menu {
  border: none !important;
  padding: 12px 8px;
  flex: 1;
}

.side-menu .el-menu-item {
  border-radius: 8px;
  margin-bottom: 4px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
}

.side-menu .el-menu-item:hover {
  background-color: #21262d !important;
  color: #e6edf3 !important;
}

.side-menu .el-menu-item.is-active {
  background-color: #1f3a5f !important;
  color: #58a6ff !important;
}

/* 顶部栏 */
.header {
  background: #161b22;
  border-bottom: 1px solid #30363d;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px !important;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #e6edf3;
}

/* 主内容 */
.main-container {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.main-content {
  background: #0d1117;
  overflow-y: auto;
  padding: 24px;
  flex: 1;
}

/* 全局卡片样式 */
.el-card {
  background: #161b22 !important;
  border: 1px solid #30363d !important;
  border-radius: 12px !important;
  color: #e6edf3 !important;
}

.el-card__header {
  border-bottom: 1px solid #30363d !important;
  padding: 16px 20px !important;
  font-weight: 600;
  font-size: 15px;
  color: #e6edf3 !important;
}

.el-card__body {
  padding: 20px !important;
}

/* 全局表单样式 */
.el-input__wrapper {
  background-color: #0d1117 !important;
  border: 1px solid #30363d !important;
  box-shadow: none !important;
}

.el-input__wrapper:hover,
.el-input__wrapper.is-focus {
  border-color: #58a6ff !important;
}

.el-input__inner {
  color: #e6edf3 !important;
}

.el-textarea__inner {
  background-color: #0d1117 !important;
  border: 1px solid #30363d !important;
  color: #e6edf3 !important;
  box-shadow: none !important;
}

.el-textarea__inner:hover,
.el-textarea__inner:focus {
  border-color: #58a6ff !important;
}

.el-form-item__label {
  color: #8b949e !important;
  font-size: 13px !important;
}

/* 全局按钮 */
.el-button--primary {
  background-color: #238636 !important;
  border-color: #238636 !important;
}

.el-button--primary:hover {
  background-color: #2ea043 !important;
  border-color: #2ea043 !important;
}

/* 表格 */
.el-table {
  background-color: #161b22 !important;
  color: #e6edf3 !important;
}

.el-table th {
  background-color: #21262d !important;
  color: #8b949e !important;
  border-bottom: 1px solid #30363d !important;
}

.el-table td {
  border-bottom: 1px solid #21262d !important;
  color: #e6edf3 !important;
}

.el-table tr {
  background-color: #161b22 !important;
}

.el-table tr:hover td {
  background-color: #21262d !important;
}

/* Select */
.el-select .el-input__wrapper {
  background-color: #0d1117 !important;
}

.el-select-dropdown {
  background-color: #161b22 !important;
  border: 1px solid #30363d !important;
}

.el-select-dropdown__item {
  color: #e6edf3 !important;
}

.el-select-dropdown__item:hover,
.el-select-dropdown__item.is-hovering {
  background-color: #21262d !important;
}

/* Dialog */
.el-dialog {
  background-color: #161b22 !important;
  border: 1px solid #30363d !important;
  border-radius: 12px !important;
}

.el-dialog__title {
  color: #e6edf3 !important;
}

.el-dialog__header {
  border-bottom: 1px solid #30363d !important;
}

/* Descriptions */
.el-descriptions__label {
  background-color: #21262d !important;
  color: #8b949e !important;
}

.el-descriptions__content {
  background-color: #161b22 !important;
  color: #e6edf3 !important;
}

.el-descriptions__cell {
  border-color: #30363d !important;
}

/* Radio */
.el-radio__label {
  color: #e6edf3 !important;
}

/* InputNumber */
.el-input-number .el-input__wrapper {
  background-color: #0d1117 !important;
}

/* DatePicker */
.el-date-editor .el-input__wrapper {
  background-color: #0d1117 !important;
}

/* Scrollbar */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: #0d1117;
}

::-webkit-scrollbar-thumb {
  background: #30363d;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #484f58;
}
</style>
