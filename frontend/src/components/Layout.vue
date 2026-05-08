<template>
  <el-container class="app-wrapper">
    <el-aside width="240px" class="sidebar-container">
      <div class="logo-container">
        <el-icon class="logo-icon"><Monitor /></el-icon>
        <span class="logo-text">运营商在线</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
        background-color="#001529"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        :unique-opened="true"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>首页仪表盘</span>
        </el-menu-item>

        <el-sub-menu index="1">
          <template #title>
            <el-icon><Service /></el-icon>
            <span>业务办理</span>
          </template>
          <el-menu-item index="/open-card">
            <el-icon><Document /></el-icon>
            <span>开手机卡</span>
          </el-menu-item>
          <el-menu-item index="/cancel-card">
            <el-icon><Delete /></el-icon>
            <span>销手机卡</span>
          </el-menu-item>
          <el-menu-item index="/change-package">
            <el-icon><Switch /></el-icon>
            <span>套餐变更</span>
          </el-menu-item>
          <el-menu-item index="/broadband-apply">
            <el-icon><Connection /></el-icon>
            <span>宽带办理</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="2" v-if="role === 'ADMIN'">
          <template #title>
            <el-icon><PieChart /></el-icon>
            <span>报表展示</span>
          </template>
          <el-menu-item index="/package-report">
            <el-icon><DataAnalysis /></el-icon>
            <span>手机套餐报表</span>
          </el-menu-item>
          <el-menu-item index="/sales-report">
            <el-icon><TrendCharts /></el-icon>
            <span>销售报表</span>
          </el-menu-item>
          <el-menu-item index="/finance-report">
            <el-icon><Money /></el-icon>
            <span>财务报表</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="3" v-if="role === 'ADMIN'">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/employee-management">
            <el-icon><User /></el-icon>
            <span>员工管理</span>
          </el-menu-item>
          <el-menu-item index="/package-management">
            <el-icon><Box /></el-icon>
            <span>套餐管理</span>
          </el-menu-item>
          <el-menu-item index="/number-pool-management">
            <el-icon><Cellphone /></el-icon>
            <span>号池管理</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    
    <el-container class="main-container">
      <el-header class="navbar">
        <div class="header-left">
          <!-- Breadcrumb could go here -->
          <h2 class="page-title">{{ currentRouteName }}</h2>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click">
            <div class="avatar-wrapper">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="user-name">{{ username }}</span>
              <el-icon><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <div :key="route.path" style="width: 100%">
              <component :is="Component" />
            </div>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { removeToken } from '../utils/auth'
import { 
  Monitor, Odometer, Service, Document, Delete, Switch, Connection,
  DataAnalysis, TrendCharts, Money, Setting, User, Box, Cellphone,
  UserFilled, CaretBottom, PieChart
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const role = localStorage.getItem('role') || 'USER'
const username = ref('管理员')

onMounted(() => {
  const storedName = localStorage.getItem('username')
  if (storedName) {
    username.value = storedName
  }
})

const activeMenu = computed(() => route.path)
const currentRouteName = computed(() => route.matched[route.matched.length - 1]?.meta?.title || '')

const logout = () => {
  removeToken()
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  router.push('/login')
}
</script>

<style scoped>
.app-wrapper {
  height: 100vh;
  width: 100%;
}

.sidebar-container {
  background-color: #001529;
  height: 100%;
  overflow: hidden;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
  z-index: 10;
}

.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #002140;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.logo-icon {
  font-size: 24px;
  margin-right: 10px;
  color: #409EFF;
}

.sidebar-menu {
  border: none;
  height: calc(100% - 60px);
}

.main-container {
  background-color: #f0f2f5;
  display: flex;
  flex-direction: column;
}

.navbar {
  height: 60px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  z-index: 9;
}

.page-title {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
}

.user-name {
  margin: 0 8px;
  font-size: 14px;
}

.app-main {
  padding: 20px;
  overflow-y: auto;
}

/* Transition effects */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
