<template>
  <div class="dashboard-container" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in stats" :key="item.title">
        <el-card shadow="hover" :class="['stat-card', item.type]">
          <div class="stat-label">{{ item.title }}</div>
          <div class="stat-value">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="10">
        <el-card header="全校学生心理状态分布 (按实际人数)" class="chart-card">
          <div ref="pieChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card header="近 7 天测评活跃趋势 (人次)" class="chart-card">
          <div ref="barChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="listVisible" :title="listTitle" width="700px" destroy-on-close>
      <el-table :data="studentList" border stripe max-height="400">
        <el-table-column prop="realName" label="姓名" width="120" align="center" />
        <el-table-column prop="username" label="学号" width="140" align="center" />
        <el-table-column prop="scaleName" label="最近量表" show-overflow-tooltip />
        <el-table-column prop="totalScore" label="得分" width="100" align="center">
          <template #default="scope">
            <b :style="{color: scope.row.totalScore > 80 ? '#F56C6C' : '#67C23A'}">{{scope.row.totalScore}}</b>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="测评日期" width="160" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref, nextTick } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'

const loading = ref(false)
const stats = ref([
  { title: '总测评记录 (人次)', value: 0, type: 'blue' },
  { title: '高风险预警 (人数)', value: 0, type: 'red' }, // 🔥 标题修改明确单位
  { title: '状态良好 (人数)', value: 0, type: 'green' }  // 🔥 标题修改明确单位
])

const pieChartRef = ref(null); const barChartRef = ref(null)
let myPieChart = null

const listVisible = ref(false)
const listTitle = ref('')
const studentList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/record/dashboard/stat')
    if (res.data.code === '200') {
      const data = res.data.data
      stats.value[0].value = data.totalCount
      stats.value[1].value = data.warningCount
      stats.value[2].value = data.normalCount
      await nextTick()
      renderCharts(data)
    }
  } finally { loading.value = false }
}

const renderCharts = (data) => {
  myPieChart = echarts.init(pieChartRef.value)
  myPieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    series: [{
      name: '心理状态',
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}' },
      data: [
        { value: data.normalCount, name: '状态良好', itemStyle: { color: '#67C23A' } },
        { value: data.warningCount, name: '高风险', itemStyle: { color: '#F56C6C' } }
      ]
    }]
  })

  myPieChart.on('click', (params) => {
    showStudentList(params.name)
  })

  const bar = echarts.init(barChartRef.value)
  
  // 🔥 核心防白屏修复：增加双重容错获取键值，避免 undefined
  const trendData = data.trendData || []
  const xAxisData = trendData.map(i => i.day || i.DAY || '')
  const yAxisData = trendData.map(i => i.count || i.COUNT || 0)

  bar.setOption({
    tooltip: { trigger: 'axis' }, // 新增悬浮提示
    xAxis: { 
      type: 'category', 
      data: xAxisData 
    },
    yAxis: { 
      type: 'value', 
      minInterval: 1 // 测评次数只能是整数
    },
    series: [{ 
      data: yAxisData, 
      type: 'bar', 
      barWidth: '30%', // 防止只有一天数据时柱子铺满全屏
      itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] } 
    }]
  })
}

const showStudentList = async (statusName) => {
  listTitle.value = `【${statusName}】学生详细名单`
  const isWarning = statusName === '高风险'
  
  loading.value = true
  try {
    const res = await axios.get(`/api/record/listByStatus?isWarning=${isWarning}`)
    if (res.data.code === '200') {
      studentList.value = res.data.data
      listVisible.value = true
    }
  } finally { loading.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.dashboard-container { padding: 20px; background-color: #f5f7fa; min-height: 100vh; }
.stat-card { border: none; color: white; border-radius: 12px; margin-bottom: 10px; }
.stat-card.blue { background: linear-gradient(135deg, #409EFF, #79bbff); }
.stat-card.red { background: linear-gradient(135deg, #F56C6C, #fab6b6); }
.stat-card.green { background: linear-gradient(135deg, #67C23A, #95d475); }
.stat-label { font-size: 14px; opacity: 0.9; }
.stat-value { font-size: 32px; font-weight: bold; margin-top: 10px; }
.chart-card { border-radius: 12px; }
</style>