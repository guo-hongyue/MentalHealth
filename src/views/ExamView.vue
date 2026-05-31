<template>
  <div class="exam-wrapper" v-loading="loading">
    <el-card class="exam-card" shadow="always" v-if="questions.length > 0">
      <template #header>
        <div class="card-header">
          <h2 class="scale-title">{{ category === 0 ? '心理健康测评' : '兴趣潜能测试' }}</h2>
          <el-button type="success" size="large" @click="submitExam">提交试卷</el-button>
        </div>
      </template>

      <div v-for="(q, index) in questions" :key="q.id" class="question-block">
        <div class="q-content">{{ index + 1 }}. {{ q.content }}</div>
        <el-radio-group v-model="answers[index]" class="answer-group">
          <el-radio v-for="i in [0,1,2,3,4]" :key="i" :value="i" border>
            {{ category === 0 ? ['没有','偶尔','经常','总是','严重'][i] : ['不符','较不符','一般','较符合','符合'][i] }}
          </el-radio>
        </el-radio-group>
      </div>
    </el-card>
    <el-empty v-else-if="!loading" description="量表暂无题目，请联系管理员" />

    <el-dialog v-model="resultVisible" title="测评结果分析报告" width="650px" :before-close="handleCloseResult">
      <div v-if="submitResult" style="line-height: 1.8;">
        <div style="text-align: center; margin-bottom: 20px;">
          <span v-if="category === 0">您的测评总分为：<b style="color:#67C23A;font-size:22px;">{{ submitResult.totalScore }}分</b></span>
          <span v-else><b style="color:#409EFF;font-size:22px;">测试已顺利完成！</b></span>
        </div>

        <div style="margin-bottom: 15px; padding: 15px; background: #f0f9eb; border-radius: 8px; white-space: pre-wrap; text-align: justify;">
          <b style="color: #67C23A;">AI 专家评估：</b><br>
          {{ parsedResult.assessment }}
        </div>
        
        <div v-if="parsedResult.radar && parsedResult.radar.length > 0">
           <b style="color: #409EFF;">多维健康画像：</b>
           <div ref="resultRadarRef" style="height: 300px; width: 100%; margin-top: 10px;"></div>
           <div style="margin-top: 10px; text-align: center;">
             <el-tag v-for="tag in parsedResult.radar" :key="tag.name" style="margin-right: 8px; margin-bottom: 8px;" effect="plain">
               {{ tag.name }}: {{ tag.score }}
             </el-tag>
           </div>
        </div>
      </div>
      <template #footer>
        <el-button type="success" size="large" @click="goHistory">进入测评历史</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts' // 🔥 新增引入 Echarts 组件

const route = useRoute(); const router = useRouter()
const questions = ref([]); const answers = ref([]); const loading = ref(false)
const category = ref(Number(route.query.category) || 0)
const startTime = ref(Date.now())

// 结果弹窗控制状态
const resultVisible = ref(false)
const submitResult = ref(null)
const resultRadarRef = ref(null)
let chartInstance = null

onMounted(async () => {
  loading.value = true
  try {
    const res = await axios.get(`/api/question/list?scaleId=${route.query.scaleId}`)
    questions.value = res.data.data || []
    answers.value = new Array(questions.value.length).fill(null)
  } finally { loading.value = false }
})

const parsedResult = computed(() => {
  if (!submitResult.value || !submitResult.value.factorResult) return { assessment: '分析生成中...', radar: [] }
  try { return JSON.parse(submitResult.value.factorResult) } 
  catch (e) { return { assessment: submitResult.value.factorResult, radar: [] } }
})

const submitExam = async () => {
  if (answers.value.includes(null)) return ElMessage.warning('请回答所有题目')

  const timeUsed = (Date.now() - startTime.value) / 1000
  if (timeUsed < questions.value.length * 1.5) {
    return ElMessageBox.alert('检测到您的作答时间过短，请仔细阅读题目！', '提交失败', { type: 'error' })
  }

  loading.value = true
  try {
    const res = await axios.post('/api/record/submit', {
      userId: JSON.parse(localStorage.getItem('user')).id,
      scaleId: route.query.scaleId,
      answers: answers.value
    })

    if (res.data.code === '200' || res.data.code === 200) {
      submitResult.value = res.data.data
      resultVisible.value = true

      // 🔥 核心逻辑：利用次轮渲染钩子挂载 Echarts 实例并生成动态维度
      nextTick(() => {
        if (resultRadarRef.value && parsedResult.value.radar && parsedResult.value.radar.length > 0) {
          if (chartInstance) chartInstance.dispose()
          chartInstance = echarts.init(resultRadarRef.value)
          chartInstance.setOption({
            tooltip: { trigger: 'item' },
            radar: {
              indicator: parsedResult.value.radar.map(item => ({ name: item.name, max: 100 })),
              radius: '65%'
            },
            series: [{
              name: '维度分析',
              type: 'radar',
              data: [
                {
                  value: parsedResult.value.radar.map(item => item.score),
                  name: '当前得分',
                  areaStyle: { color: 'rgba(103, 194, 58, 0.25)' }, // 浅绿健康色填充
                  itemStyle: { color: '#67C23A' }
                }
              ]
            }]
          })
        }
      })
    } else {
      ElMessageBox.alert(res.data.msg, '提示', { type: 'warning' })
    }
  } catch (e) { 
    ElMessage.error('提交试卷失败') 
  } finally {
    loading.value = false
  }
}

const handleCloseResult = () => {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  resultVisible.value = false
}

const goHistory = () => {
  handleCloseResult()
  router.push('/history')
}
</script>

<style scoped>
.exam-wrapper { display: flex; justify-content: center; padding: 20px; }
.exam-card { max-width: 900px; width: 100%; border-radius: 12px; }
.question-block { padding: 25px; border-bottom: 1px solid #f0f2f5; }
.q-content { font-size: 17px; font-weight: bold; margin-bottom: 20px; }
.answer-group { display: flex; gap: 10px; flex-wrap: wrap; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>