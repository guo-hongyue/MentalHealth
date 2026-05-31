<template>
  <div class="login-wrapper">
    <div class="login-box" :style="{ width: isLogin ? '420px' : '460px' }">
      <div class="login-header">
        <h2 class="title">心理健康测评系统</h2>
        <p class="subtitle">{{ isLogin ? '欢迎回来，请登录您的账号' : '欢迎加入，请注册您的专属账号' }}</p>
      </div>

      <el-form v-if="isLogin" :model="loginForm" class="login-form">
        <el-form-item>
          <el-input v-model="loginForm.username" size="large" placeholder="请输入账号(学号/工号)" :prefix-icon="User"/>
        </el-form-item>
        <el-form-item>
          <el-input v-model="loginForm.password" type="password" size="large" placeholder="请输入密码" :prefix-icon="Lock" show-password/>
        </el-form-item>
        <el-form-item>
          <el-button type="success" size="large" class="login-btn" @click="handleLogin">立即登录</el-button>
        </el-form-item>
        <div class="toggle-link">
          还没有账号？<el-button link type="primary" @click="isLogin = false">点击注册</el-button>
        </div>
      </el-form>

      <el-form v-else :model="registerForm" class="login-form">
        <el-form-item>
          <el-input v-model="registerForm.username" size="large" placeholder="请输入学号 (作为登录账号)" :prefix-icon="User"/>
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.password" type="password" size="large" placeholder="请设置您的密码" :prefix-icon="Lock" show-password/>
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.realName" size="large" placeholder="请输入真实姓名 (便于教师评估)" :prefix-icon="Postcard"/>
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.className" size="large" placeholder="请输入班级名称 (如：计科2201)" :prefix-icon="School"/>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn btn-register" @click="handleRegister">确认注册</el-button>
        </el-form-item>
        <div class="toggle-link">
          已有账号？<el-button link type="success" @click="isLogin = true">返回登录</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
// 引入图标
import { User, Lock, Postcard, School } from '@element-plus/icons-vue' 

const router = useRouter()

// 控制当前显示登录还是注册
const isLogin = ref(true)

const loginForm = ref({ username: '', password: '' })
const registerForm = ref({ username: '', password: '', realName: '', className: '' })

// 登录逻辑 (保留你原本写好的完美逻辑)
const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    return ElMessage.warning('请输入完整的账号和密码哦')
  }

  try {
    const res = await axios.post('/api/user/login', loginForm.value)
    if (res.data.code === '200' || res.data.code === 200) {
      const user = res.data.data
      localStorage.setItem('user', JSON.stringify(user))
      
      if (user.role == 0) {
        ElMessage.success(`登录成功，欢迎 ${user.realName || '同学'}`)
        router.push('/scale-list')
      } else if (user.role == 1) {
        ElMessage.success(`欢迎回来，${user.realName || '老师'}`)
        router.push('/teacher/dashboard')
      } else if (user.role == 2) {
        ElMessage.success('管理员身份确认，进入超级控制台')
        router.push('/admin/users')
      }
    } else {
      ElMessage.error(res.data.msg || '账号或密码错误')
    }
  } catch (error) {
    ElMessage.error('网络请求失败，请检查后端是否启动')
  }
}

// 注册逻辑
const handleRegister = async () => {
  if (!registerForm.value.username || !registerForm.value.password || !registerForm.value.realName) {
    return ElMessage.warning('学号、密码和姓名是必填项哦')
  }

  try {
    const res = await axios.post('/api/user/register', registerForm.value)
    if (res.data.code === '200' || res.data.code === 200) {
      ElMessage.success('注册成功，请使用新账号登录！')
      // 清空注册表单并切回登录页
      registerForm.value = { username: '', password: '', realName: '', className: '' }
      isLogin.value = true 
    } else {
      ElMessage.error(res.data.msg || '注册失败')
    }
  } catch (error) {
    ElMessage.error('网络请求失败')
  }
}
</script>

<style scoped>
.login-wrapper {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f9eb;
  background-image: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
}

.login-box {
  background: #ffffff;
  padding: 40px 50px;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(103, 194, 58, 0.15);
  transition: width 0.3s ease; /* 宽度变化的动画 */
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.title {
  margin: 0;
  font-size: 26px;
  color: #303133;
  letter-spacing: 2px;
}

.subtitle {
  margin: 10px 0 0;
  font-size: 14px;
  color: #909399;
}

.login-btn {
  width: 100%;
  font-weight: bold;
  letter-spacing: 4px;
  border-radius: 8px;
  margin-top: 10px;
}

.btn-register {
  background-color: #409EFF;
  border-color: #409EFF;
}

.toggle-link {
  text-align: center;
  margin-top: 15px;
  font-size: 14px;
  color: #606266;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
}
</style>