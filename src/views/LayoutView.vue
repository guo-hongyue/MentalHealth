<template>
  <el-container class="main-layout">
    <el-header class="header">
      <div class="logo-area">
        <el-icon class="logo-icon" color="#67C23A"><Checked /></el-icon>
        <span class="logo-text">心理健康测评系统</span>
      </div>
      
      <el-menu mode="horizontal" router :default-active="$route.path" class="nav-menu" text-color="#303133" active-text-color="#67C23A">
        
        <el-menu-item index="/article/list">
          <el-icon><Reading /></el-icon>心理科普专栏
        </el-menu-item>

        <el-menu-item index="/scale-list">
          <el-icon><EditPen /></el-icon>量表大厅
        </el-menu-item>
        
        <el-menu-item index="/history">
          <el-icon><Tickets /></el-icon>测评历史
        </el-menu-item>
        
        <el-menu-item index="/appointment/apply">
          <el-icon><Calendar /></el-icon>线下咨询预约
        </el-menu-item>

        <el-menu-item index="/personal">
          <el-icon><User /></el-icon>个人中心
        </el-menu-item>
      </el-menu>
      
      <div class="user-action">
        <el-dropdown>
          <span class="el-dropdown-link">
            202201 同学<el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="logout" style="color: #F56C6C">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
// 补全了 Reading, Calendar, User 三个图标的引入
import { 
  Checked, 
  Reading, 
  EditPen, 
  Tickets, 
  Calendar, 
  User, 
  ArrowDown, 
  SwitchButton 
} from '@element-plus/icons-vue'

const router = useRouter()

const logout = () => {
  // 建议在这里清理一下缓存
  localStorage.removeItem('user')
  router.push('/')
}
</script>

<style scoped>
.main-layout { height: 100vh; display: flex; flex-direction: column; }
.header { 
  display: flex; 
  align-items: center; 
  justify-content: space-between; 
  background-color: #fff; 
  border-bottom: 1px solid #e6e6e6;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05); 
  padding: 0 50px;
  z-index: 100;
}
.logo-area { display: flex; align-items: center; }
.logo-icon { font-size: 28px; margin-right: 10px; }
.logo-text { font-size: 22px; font-weight: bold; color: #303133; }
.nav-menu { border-bottom: none; flex: 1; margin-left: 80px; height: 100%; }
.nav-menu :deep(.el-menu-item.is-active) { font-weight: bold; border-bottom-width: 3px; }
.el-dropdown-link { cursor: pointer; color: #606266; display: flex; align-items: center; font-size: 15px; }
.main-content { background-color: #f0f9eb; padding: 40px; }
</style>