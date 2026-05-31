<template>
  <div class="scale-list-wrapper">
    <div class="page-header">
      <h2>心理测评量表库</h2>
      <p>请选择适合您的测评量表开始测试</p>
    </div>

    <el-row :gutter="25">
      <el-col :xs="24" :sm="12" :md="8" v-for="item in scaleList" :key="item.id">
        <el-card class="scale-card" shadow="hover">
          <div class="card-content">
            <h3 class="scale-name">{{ item.scaleName }}</h3>
            <p class="scale-desc">{{ item.description || '专业心理健康自评量表，帮助您了解近期的心理健康状态。' }}</p>
            <div class="scale-meta">
              <span><el-icon><Document /></el-icon> 共 {{ item.questionCount || 0 }} 题</span>
              <el-tag type="success" effect="light" round size="small">已发布</el-tag>
            </div>
          </div>
          <div class="card-action">
            <el-button type="primary" class="start-btn" @click="startTest(item)">
              开始测评 <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-empty v-if="scaleList.length === 0" description="老师暂未发布量表，请稍后再来看看吧~" style="width: 100%;" />
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Document, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const scaleList = ref([])

onMounted(async () => {
  try {
    const res = await axios.get('/api/scale/list/published')
    if (res.data.code === '200' || res.data.code === 200) {
      scaleList.value = res.data.data
    }
  } catch (error) {
    ElMessage.error('获取量表列表失败')
  }
})

const startTest = (item) => {
  router.push({ path: '/exam', query: { scaleId: item.id, category: item.scaleCategory } })
}
</script>

<style scoped>
.scale-list-wrapper { max-width: 1200px; margin: 0 auto; }
.page-header { margin-bottom: 30px; }
.page-header h2 { margin: 0 0 10px 0; color: #303133; font-size: 24px; }
.page-header p { margin: 0; color: #909399; }
.scale-card { border-radius: 12px; border: none; transition: transform 0.3s; margin-bottom: 25px; display: flex; flex-direction: column; height: 100%;}
.scale-card:hover { transform: translateY(-5px); }
.card-content { padding: 20px; flex: 1; }
.scale-name { margin: 0 0 15px 0; color: #303133; font-size: 18px; font-weight: bold; }
.scale-desc { color: #606266; font-size: 14px; line-height: 1.6; min-height: 44px; margin-bottom: 20px;}
.scale-meta { display: flex; justify-content: space-between; align-items: center; color: #909399; font-size: 13px; }
.card-action { padding: 15px 20px; background-color: #fcfdfd; border-top: 1px solid #f2f6fc; text-align: right; }
.start-btn { border-radius: 20px; font-weight: bold; background-color: #67C23A; border-color: #67C23A; }
.start-btn:hover { background-color: #85ce61; border-color: #85ce61; }
</style>