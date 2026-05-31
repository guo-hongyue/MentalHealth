<template>
  <div class="history-container" v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div style="display:flex; align-items:center;">
          <el-icon style="margin-right:8px;"><Tickets /></el-icon>
          <b>我的心理测评历史记录</b>
        </div>
      </template>

      <el-table :data="historyList" stripe border>
        <el-table-column prop="scaleName" label="测评量表" min-width="180" />
        <el-table-column prop="createTime" label="测评时间" width="180" align="center" />
        <el-table-column label="测评结果" width="150" align="center">
          <template #default="scope">
            <span v-if="scope.row.category === 1" style="color:#909399;">测试已完成</span>
            <el-tag v-else :type="scope.row.isWarning ? 'danger' : 'success'">
              {{ scope.row.totalScore }} 分 ({{ scope.row.isWarning ? '建议咨询' : '良好' }})
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="scope">
            <el-button type="primary" link @click="viewReport(scope.row)">查看 AI 报告</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" title="测评分析报告" width="600px" @close="handleClose">
      <div v-if="selected" style="line-height: 1.8;">
        <div style="margin-bottom: 15px; padding: 15px; background: #f0f9eb; border-radius: 8px; white-space: pre-wrap; text-align: justify;">
          <b style="color: #67C23A;">AI 专家评估：</b><br>
          {{ parsedResult.assessment }}
        </div>
        
        <div v-if="parsedResult.radar && parsedResult.radar.length > 0">
           <b style="color: #409EFF;">多维健康画像：</b>
           
           <div ref="radarChartRef" style="height: 280px; width: 100%; margin-top: 10px;"></div>

           <div style="margin-top: 10px; text-align: center;">
             <el-tag v-for="tag in parsedResult.radar" :key="tag.name" style="margin-right: 8px; margin-bottom: 8px;" effect="plain">
               {{ tag.name }}: {{ tag.score }}
             </el-tag>
           </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import axios from 'axios'
import { Tickets } from '@element-plus/icons-vue'
import * as echarts from 'echarts' // 🔥 新增引入 Echarts

const loading = ref(false); const historyList = ref([])
const visible = ref(false); const selected = ref(null)

// 🔥 新增：用于获取 DOM 和保存图表实例
const radarChartRef = ref(null)
let chartInstance = null

const loadHistory = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  loading.value = true
  try {
    const res = await axios.get(`/api/record/userHistory?userId=${user.id}`)
    historyList.value = res.data.data || []
  } finally { loading.value = false }
}

const parsedResult = computed(() => {
  if (!selected.value || !selected.value.factorResult) return { assessment: '分析生成中...', radar: [] }
  try { return JSON.parse(selected.value.factorResult) } 
  catch (e) { return { assessment: selected.value.factorResult, radar: [] } }
})

const viewReport = (row) => { 
  selected.value = row; 
  visible.value = true;

  // 🔥 新增：在弹窗 DOM 渲染完毕后，初始化雷达图
  nextTick(() => {
    if (radarChartRef.value && parsedResult.value.radar && parsedResult.value.radar.length > 0) {
      if (chartInstance) chartInstance.dispose() // 销毁旧实例，防止重复渲染报错
      chartInstance = echarts.init(radarChartRef.value)
      
      chartInstance.setOption({
        tooltip: { trigger: 'item' },
        radar: {
          // 动态读取维度名称
          indicator: parsedResult.value.radar.map(item => ({ name: item.name, max: 100 })),
          radius: '65%' // 图形大小
        },
        series: [{
          name: '维度分析',
          type: 'radar',
          data: [
            {
              // 动态读取分数
              value: parsedResult.value.radar.map(item => item.score),
              name: '我的得分',
              areaStyle: { color: 'rgba(64, 158, 255, 0.3)' }, // 蓝色半透明填充
              itemStyle: { color: '#409EFF' } // 边框线颜色
            }
          ]
        }]
      })
    }
  })
}

// 弹窗关闭时释放图表内存
const handleClose = () => {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
}

onMounted(loadHistory)
</script>