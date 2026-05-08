<template>
  <div class="login-wrapper">
    <div class="login-left">
      <div class="left-content">
        <div class="logo-area">
          <el-icon class="logo-icon"><Monitor /></el-icon>
          <h1>运营商在线系统</h1>
        </div>
        <p class="slogan">高效 · 智能 · 便捷的电信业务管理平台</p>
        <ul class="feature-list">
          <li>
            <el-icon><Check /></el-icon> 全流程业务办理数字化
          </li>
          <li>
            <el-icon><DataAnalysis /></el-icon> 实时数据报表与可视化
          </li>
          <li>
            <el-icon><User /></el-icon> 完善的权限与员工管理
          </li>
          <li>
            <el-icon><Connection /></el-icon> 极速宽带与融合套餐支持
          </li>
        </ul>
        <div class="bg-decoration"></div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-form-container">
        <div class="form-header">
          <h2>欢迎登录</h2>
          <p>请输入您的账号和密码</p>
        </div>
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          size="large"
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input 
              v-model="loginForm.username" 
              placeholder="用户名" 
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button 
              type="primary" 
              :loading="loading" 
              @click="handleLogin" 
              class="login-btn"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer">
          <span>&copy; 2026 运营商在线系统 版权所有</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Monitor, Check, DataAnalysis, Connection } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { setToken } from '../utils/auth'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await authApi.login(loginForm)
        if (res.code === 200) {
          setToken(res.data.token)
          localStorage.setItem('role', res.data.role)
          localStorage.setItem('username', res.data.username || loginForm.username)
          ElMessage.success('登录成功')
          router.push('/')
        } else {
          ElMessage.error(res.message || '登录失败')
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-wrapper {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

.login-left {
  width: 50%;
  background: linear-gradient(135deg, #001529 0%, #003366 100%);
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
  padding: 0 80px;
  overflow: hidden;
}

/* Dynamic background decoration */
.login-left::before {
  content: '';
  position: absolute;
  top: -10%;
  left: -10%;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(255,255,255,0.05) 0%, rgba(255,255,255,0) 70%);
  border-radius: 50%;
}

.login-left::after {
  content: '';
  position: absolute;
  bottom: -10%;
  right: -10%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(64,158,255,0.1) 0%, rgba(64,158,255,0) 70%);
  border-radius: 50%;
}

.left-content {
  position: relative;
  z-index: 1;
  max-width: 600px;
}

.logo-area {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.logo-icon {
  font-size: 48px;
  margin-right: 15px;
  color: #409EFF;
}

.logo-area h1 {
  font-size: 36px;
  margin: 0;
  font-weight: 600;
  letter-spacing: 2px;
}

.slogan {
  font-size: 20px;
  opacity: 0.9;
  margin-bottom: 40px;
  font-weight: 300;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.feature-list li {
  display: flex;
  align-items: center;
  font-size: 16px;
  margin-bottom: 20px;
  opacity: 0.8;
  transition: opacity 0.3s;
}

.feature-list li:hover {
  opacity: 1;
}

.feature-list li .el-icon {
  margin-right: 12px;
  font-size: 20px;
  color: #409EFF;
}

.login-right {
  width: 50%;
  background: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.login-form-container {
  width: 100%;
  max-width: 420px;
  padding: 40px;
}

.form-header {
  text-align: left;
  margin-bottom: 40px;
}

.form-header h2 {
  font-size: 32px;
  color: #303133;
  margin: 0 0 10px 0;
  font-weight: 600;
}

.form-header p {
  color: #909399;
  font-size: 16px;
  margin: 0;
}

.login-form .el-input {
  --el-input-height: 50px;
}

.login-btn {
  width: 100%;
  height: 50px;
  font-size: 18px;
  letter-spacing: 4px;
  margin-top: 10px;
  background: linear-gradient(90deg, #409EFF 0%, #0052cc 100%);
  border: none;
  transition: transform 0.2s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.form-footer {
  text-align: center;
  margin-top: 40px;
  color: #C0C4CC;
  font-size: 12px;
}

@media (max-width: 900px) {
  .login-left {
    display: none;
  }
  .login-right {
    width: 100%;
  }
}
</style>
