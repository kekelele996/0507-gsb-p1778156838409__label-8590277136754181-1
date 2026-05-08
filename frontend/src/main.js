import { createApp } from 'vue'
import ElementPlus, { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import './styles/index.css' // Global styles
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import axios from 'axios'

const app = createApp(App)

app.config.errorHandler = (err, instance, info) => {
  console.error('Global Error:', err)
  // 避免 axios 拦截器已经处理过的错误再次弹窗
  if (err.isAxiosError) return
  ElMessage.error(`系统错误: ${err.message}`)
}

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(ElementPlus)
app.use(router)

// 配置axios
axios.defaults.baseURL = '/api'
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

axios.interceptors.response.use(
  response => {
    const res = response.data
    // 如果返回的状态码不是200，说明接口报错
    if (res.code && res.code !== 200) {
      // 401: 未登录或token过期
      if (res.code === 401 || res.message?.includes('token') || res.message?.includes('权限') || res.message?.includes('expired')) {
        localStorage.removeItem('token')
        router.push('/login')
        ElMessage.error('登录已过期，请重新登录')
      } else {
        ElMessage.error(res.message || '系统错误')
      }
      const err = new Error(res.message || 'Error')
      err.isHandled = true
      return Promise.reject(err)
    }
    return res
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

app.mount('#app')
