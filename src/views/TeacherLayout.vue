<template>
  <div class="teacher-layout">
    <el-container style="height: 100vh;">
      <el-aside width="220px" class="aside-menu">
        <div class="logo-box">
          <el-icon color="#67C23A" size="24"><Platform /></el-icon>
          <span class="logo-text">教师管理端</span>
        </div>
        
        <el-menu
          active-text-color="#67C23A"
          background-color="#2b303b"
          text-color="#a3a6ad"
          router
          :default-active="$route.path"
          style="border-right: none;"
        >
          <el-menu-item index="/teacher/dashboard">
            <el-icon><DataLine /></el-icon>
            <span>数据统计大屏</span>
          </el-menu-item>

          <el-menu-item index="/teacher/scale">
            <el-icon><DocumentCopy /></el-icon>
            <span>测评量表发布</span>
          </el-menu-item>

          <el-menu-item index="/teacher/student">
            <el-icon><UserFilled /></el-icon>
            <span>学生档案管理</span>
          </el-menu-item>
          
          <el-menu-item index="/teacher/appointment">
            <el-icon><Calendar /></el-icon>
            <span>咨询预约处理</span>
          </el-menu-item>

          <el-menu-item index="/teacher/article">
            <el-icon><Reading /></el-icon>
            <span>知识科普推文</span>
          </el-menu-item>
          
        </el-menu>
      </el-aside>

      <el-container>
        <el-header class="header">
          <div class="header-left">
            <span class="header-title">心理健康测评系统 - 管理控制台</span>
          </div>
          <div class="header-right">
            <el-button type="danger" plain @click="logout" size="small">退出登录</el-button>
          </div>
        </el-header>
        
        <el-main class="main-body">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
// 核心修复：在这里完整引入了所有导航用到的图标
import { 
  Platform, 
  DataLine, 
  DocumentCopy, 
  UserFilled, 
  Calendar, 
  Reading 
} from '@element-plus/icons-vue'

const router = useRouter()

const logout = () => {
  localStorage.removeItem('user') // 建议退出时清理用户信息
  router.push('/')
}
</script>

<style scoped>
.aside-menu {
  background-color: #2b303b;
  transition: width 0.3s;
}

.logo-box {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #1f232a;
}

.logo-text {
  margin-left: 10px;
  font-weight: bold;
  color: #fff;
  font-size: 16px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  z-index: 10;
  padding: 0 20px;
}

.header-title {
  font-weight: bold;
  font-size: 18px;
  color: #303133;
}

.main-body {
  background-color: #f5f7fa;
  padding: 20px;
}

/* 菜单项激活时的背景微调 */
.el-menu-item.is-active {
  background-color: #1f232a !important;
}
</style>