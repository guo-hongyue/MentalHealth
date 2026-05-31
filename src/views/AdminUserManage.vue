<template>
  <el-container style="height: 100vh;">
    <el-aside width="220px" style="background-color: #1d1e23;">
      <div style="height: 60px; color: #E6A23C; display: flex; align-items: center; justify-content: center; font-weight: bold; border-bottom: 1px solid #333;">
        <el-icon size="20" style="margin-right: 10px;"><Setting /></el-icon> 超级管理员系统
      </div>
      <el-menu 
        :default-active="activeIndex" 
        active-text-color="#E6A23C" 
        background-color="#1d1e23" 
        text-color="#fff"
        @select="(index) => activeIndex = index"
      >
        <el-menu-item index="1"><el-icon><User /></el-icon> 账号权限管理</el-menu-item>
        <el-menu-item index="2"><el-icon><Operation /></el-icon> 系统运行日志</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee;">
        <h2>{{ activeIndex === '1' ? '后台权限控制中心' : '系统运行安全日志' }}</h2>
        <el-button type="danger" plain @click="logout">退出登录</el-button>
      </el-header>

      <el-main style="background-color: #f5f7fa;">

        <el-card v-show="activeIndex === '1'">
          <div style="margin-bottom: 20px;">
            <el-button type="primary" :icon="Plus">录入新账号</el-button>
          </div>
          
          <el-table :data="userList" stripe border>
            <el-table-column prop="username" label="登录账号(学号/工号)" width="180" />
            <el-table-column prop="realName" label="真实姓名" width="150" />
            <el-table-column prop="className" label="班级/部门" width="150" />
            
            <el-table-column label="当前角色权限" width="200">
              <template #default="scope">
                <el-select 
                  v-model="scope.row.role" 
                  @change="(newRole) => handleRoleChange(scope.row.id, newRole)"
                  style="width: 100%"
                >
                  <el-option label="学生" :value="0" />
                  <el-option label="心理教师" :value="1" />
                  <el-option label="管理员" :value="2" disabled /> 
                </el-select>
              </template>
            </el-table-column>
            
            <el-table-column label="操作">
              <template #default>
                <el-button size="small" type="warning">重置密码</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card v-show="activeIndex === '2'">
          <div style="margin-bottom: 20px;">
            <el-input v-model="searchLog" placeholder="快速搜索操作人或操作内容..." style="width: 280px" clearable />
          </div>

          <el-table :data="filteredLogList" stripe border>
            <el-table-column prop="id" label="日志ID" width="80" align="center" />
            <el-table-column prop="username" label="操作人账号" width="150" />
            <el-table-column prop="operation" label="操作内容" />
            <el-table-column prop="ip" label="IP地址" width="150" align="center">
              <template #default="scope">
                <el-tag type="info" size="small">{{ scope.row.ip || '127.0.0.1' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作时间" width="200" align="center">
              <template #default="scope">
                {{ formatTime(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>

      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Setting, User, Operation, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const activeIndex = ref('1') // 驱动左侧菜单与右侧卡片切换

// --- 账号模块数据 ---
const userList = ref([])

// --- 日志模块数据 ---
const logList = ref([])
const searchLog = ref('')

// 前端实时过滤日志
const filteredLogList = computed(() => {
  if (!searchLog.value) return logList.value
  return logList.value.filter(log => 
    log.username?.includes(searchLog.value) || 
    log.operation?.includes(searchLog.value)
  )
})

onMounted(async () => {
  // 1. 获取账号列表
  const resUser = await axios.get('/api/user/list')
  if (resUser.data.code === '200' || resUser.data.code === 200) {
    userList.value = resUser.data.data
  }

  // 2. 获取日志列表
  const resLog = await axios.get('/api/log/list')
  if (resLog.data.code === '200' || resLog.data.code === 200) {
    logList.value = resLog.data.data
  }
})

// 修改权限
const handleRoleChange = async (userId, newRole) => {
  try {
    const res = await axios.post(`/api/user/changeRole?id=${userId}&role=${newRole}`)
    if (res.data.code === '200' || res.data.code === 200) {
      ElMessage.success('权限更新成功！')
    }
  } catch (error) {
    ElMessage.error('权限更新失败')
  }
}

// 抹平不同环境下的时间戳格式差异
const formatTime = (time) => {
  if (!time) return ''
  if (typeof time === 'number') return new Date(time).toLocaleString()
  return String(time).replace('T', ' ').split('.')[0]
}

const logout = () => router.push('/')
</script>