import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import axios from 'axios'

// 1. 先引入官方的基础样式（承重墙）
import 'element-plus/dist/index.css'

// 2. 后引入我们的嫩绿色主题（绿漆）
// 这样我们的颜色变量才能覆盖官方的蓝色，同时保留官方的排版
import './assets/main.css'

axios.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = token
  }
  return config
})

axios.defaults.baseURL = 'http://localhost:8081'

const app = createApp(App)
app.use(router)
app.use(ElementPlus)
app.mount('#app')