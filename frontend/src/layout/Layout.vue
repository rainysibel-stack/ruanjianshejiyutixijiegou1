<template>
  <div class="app-wrapper">
    <el-container class="layout-container" direction="vertical">
      <el-header class="top-header" height="60px">
        <div class="header-content">
          <div class="header-left">
            <div class="logo">
              <span>⚡ 智慧校园能耗</span>
            </div>
            <el-menu
              :default-active="$route.path"
              class="top-menu"
              mode="horizontal"
              :ellipsis="false"
              background-color="#ffffff"
              text-color="#475569"
              active-text-color="#2563eb"
              router
            >
              <el-menu-item index="/dashboard">
                <el-icon><Odometer /></el-icon>
                <span>仪表盘</span>
              </el-menu-item>
              <el-menu-item index="/buildings">
                <el-icon><OfficeBuilding /></el-icon>
                <span>建筑管理</span>
              </el-menu-item>
              <el-menu-item index="/devices">
                <el-icon><Monitor /></el-icon>
                <span>设备管理</span>
              </el-menu-item>
              <el-menu-item index="/alarms">
                <el-icon><Warning /></el-icon>
                <span>告警记录</span>
              </el-menu-item>
            </el-menu>
          </div>
          <div class="header-right">
            <el-tag v-if="isAdmin" type="danger" size="small">管理员</el-tag>
            <el-tag v-else type="info" size="small">普通用户</el-tag>
            <el-dropdown @command="handleCommand" style="margin-left: 12px;">
              <span class="el-dropdown-link">
                {{ username }}<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')
const role = ref('')

const isAdmin = computed(() => {
  return role.value === 'ROLE_ADMIN'
})

onMounted(() => {
  username.value = localStorage.getItem('username') || 'User'
  role.value = localStorage.getItem('role') || ''
})

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    router.push('/login')
  }
}
</script>

<style scoped>
.app-wrapper {
  height: 100vh;
  width: 100vw;
  background-color: #f1f5f9;
}
.layout-container {
  height: 100%;
}
.top-header {
  background-color: #ffffff;
  border-bottom: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  padding: 0;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
}
.header-content {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.header-left {
  display: flex;
  align-items: center;
}
.logo {
  color: #1e3a5f;
  font-weight: 700;
  font-size: 18px;
  letter-spacing: 1px;
  margin-right: 40px;
  white-space: nowrap;
}
.header-right {
  display: flex;
  align-items: center;
}
.el-dropdown-link {
  color: #1e293b;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
}
.main-content {
  margin-top: 60px;
  background-color: #f1f5f9;
  padding: 24px;
  min-height: calc(100vh - 60px);
}
.top-menu {
  border-bottom: none !important;
}
:deep(.top-menu .el-menu-item) {
  height: 60px;
  line-height: 60px;
  border-bottom: 2px solid transparent;
  margin-right: 8px;
  padding: 0 20px;
  white-space: nowrap;
  overflow: visible;
}
:deep(.top-menu .el-menu-item span) {
  overflow: visible;
  text-overflow: clip;
}
:deep(.top-menu .el-menu-item:hover) {
  background-color: #f8fafc !important;
  border-bottom: 2px solid #cbd5e1;
}
:deep(.top-menu .el-menu-item.is-active) {
  background-color: #eff6ff !important;
  border-bottom: 2px solid #2563eb;
}
:deep(.el-tag--danger) {
  background-color: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
}
:deep(.el-tag--info) {
  background-color: #2563eb;
  border-color: #2563eb;
  color: #ffffff;
}
</style>
