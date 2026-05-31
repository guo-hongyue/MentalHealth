<template>
  <div class="manage-container">
    <el-card shadow="never">
      <div class="header-action">
        <h2>学生档案综合管理中心</h2>
        <el-input v-model="searchName" placeholder="输入姓名搜索..." style="width: 250px" clearable />
      </div>

      <el-table :data="filteredList" stripe border v-loading="loading">
        <el-table-column prop="username" label="学号" width="120" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column label="最近测评" width="130" align="center">
          <template #default="scope">
            <template v-if="scope.row.latestRecordCategory === 1"><el-tag type="info">兴趣测试</el-tag></template>
            <el-tag v-else :type="scope.row.isWarning ? 'danger' : 'success'">
              {{ scope.row.latestScore !== undefined ? scope.row.latestScore + '分' : '未测评' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="健康状态" align="center">
          <template #default="scope">
            <span v-if="scope.row.latestRecordCategory === 1" style="color: #909399; font-weight: bold;">已完成</span>
            <span v-else :style="{ color: scope.row.isWarning ? '#F56C6C' : '#67C23A', fontWeight: 'bold' }">
              {{ scope.row.latestScore === undefined ? '无数据' : (scope.row.isWarning ? '⚠️ 高风险 (需干预)' : '健康良好') }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="scope">
            <el-button type="success" size="small" @click="showAnalysis(scope.row)">查看综合档案</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="`档案评估 - ${currentStudent.realName}`" width="850px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="AI 心理画像" name="radar">
           <el-row :gutter="20">
             <el-col :span="12"><div ref="radarChartRef" style="height: 300px;"></div></el-col>
             <el-col :span="12"><div ref="lineChartRef" style="height: 300px;"></div></el-col>
           </el-row>
           <div style="margin-top: 20px; padding: 15px; background: #fdf6ec; border-radius: 8px;">
             <b>AI 专家建议：</b><p>{{ analysisText }}</p>
           </div>
        </el-tab-pane>
        <el-tab-pane label="线下咨询记录" name="consult">
          <el-table :data="consultHistory" border stripe size="small">
            <el-table-column prop="appointmentTime" label="时间" width="150" />
            <el-table-column prop="teacherName" label="负责老师" width="100" />
            <el-table-column prop="issueDescription" label="问题描述" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status===3?'success':'info'">{{scope.row.status===3?'已结束':'处理中'}}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="报告"><template #default="scope">
              <el-button v-if="scope.row.reportFileUrl" link type="primary" @click="window.open(scope.row.reportFileUrl)">查看</el-button>
            </template></el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'

const loading = ref(false); const allData = ref([]); const searchName = ref('')
const dialogVisible = ref(false); const currentStudent = ref({})
const radarChartRef = ref(null); const lineChartRef = ref(null); const analysisText = ref('')
const activeTab = ref('radar'); const consultHistory = ref([])

const filteredList = computed(() => {
  return allData.value.filter(item => item.realName?.includes(searchName.value))
})

const initData = async () => {
  loading.value = true
  try {
    const [userRes, recordRes, scaleRes] = await Promise.all([
      axios.get('/api/user/list'), axios.get('/api/record/all'), axios.get('/api/scale/list')
    ])
    const scales = scaleRes.data.data || []
    const records = (recordRes.data.data || []).sort((a,b)=>new Date(b.createTime)-new Date(a.createTime))
    
    allData.value = userRes.data.data.filter(u => u.role === 0).map(s => {
      const last = records.find(r => String(r.userId) === String(s.id))
      const scale = last ? scales.find(sc => sc.id === last.scaleId) : null
      return { 
        ...s, 
        latestScore: last ? last.totalScore : undefined, 
        isWarning: last ? last.isWarning : false,
        latestRecordCategory: scale ? scale.scaleCategory : 0,
        factorResult: last ? last.factorResult : null
      }
    })
  } finally { loading.value = false }
}

const showAnalysis = async (student) => {
  currentStudent.value = student; dialogVisible.value = true
  let aiObj = { assessment: '暂无分析', radar: [] }
  try { aiObj = JSON.parse(student.factorResult) } catch(e) {}
  analysisText.value = aiObj.assessment

  const [hRes, cRes] = await Promise.all([
    axios.get(`/api/record/userHistory?userId=${student.id}`),
    axios.get(`/api/appointment/student-list?studentId=${student.id}`)
  ])
  const history = hRes.data.data || []; consultHistory.value = cRes.data.data || []

  nextTick(() => {
    const radar = echarts.init(radarChartRef.value)
    radar.setOption({
      title: { text: 'AI维度分析' },
      radar: { indicator: aiObj.radar.map(i => ({ name: i.name, max: 100 })) },
      series: [{ type: 'radar', data: [{ value: aiObj.radar.map(i => i.score), areaStyle: {color:'rgba(103,194,58,0.3)'} }] }]
    })
    const line = echarts.init(lineChartRef.value)
    line.setOption({
      title: { text: '历史评分趋势' }, xAxis: { type: 'category', data: history.map(h => h.createTime.split('T')[0]) },
      yAxis: { type: 'value' }, series: [{ data: history.map(h => h.totalScore), type: 'line', smooth: true }]
    })
  })
}
onMounted(initData)
</script>