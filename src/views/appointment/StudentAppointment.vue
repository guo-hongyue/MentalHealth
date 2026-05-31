<template>
  <div class="appointment-container">
    <el-card shadow="never" class="apply-card">
      <template #header><h2>发起心理咨询预约</h2></template>
      <el-form label-width="100px" style="max-width: 600px;">
        <el-form-item label="选择咨询师">
          <el-select v-model="form.teacherId" placeholder="请选择您想预约的老师" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="期望时间">
          <el-date-picker v-model="form.appointmentTime" type="datetime" placeholder="选择具体日期和时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="问题简述">
          <el-input v-model="form.issueDescription" type="textarea" :rows="4" placeholder="请简要描述您近期遇到的困扰，以便老师提前了解..." />
        </el-form-item>
        <el-form-item>
          <el-button type="success" size="large" @click="submitApply">提交预约申请</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 20px;">
      <template #header><h2>我的预约记录</h2></template>
      <el-table :data="historyList" stripe border>
        <el-table-column prop="teacherName" label="预约咨询师" width="150" align="center" />
        <el-table-column prop="appointmentTime" label="预约时间" width="180" align="center" />
        <el-table-column prop="issueDescription" label="问题描述" show-overflow-tooltip />
        <el-table-column label="状态" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status===0" type="warning">待处理</el-tag>
            <el-tag v-else-if="scope.row.status===1" type="primary">已接受</el-tag>
            <el-tag v-else-if="scope.row.status===2" type="danger">已驳回</el-tag>
            <el-tag v-else-if="scope.row.status===3" type="success">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="teacherRemark" label="老师回复备注" show-overflow-tooltip />
       
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const form = ref({ studentId: user.id, teacherId: '', appointmentTime: '', issueDescription: '' })
const teachers = ref([])
const historyList = ref([])

onMounted(async () => {
  // 获取所有心理教师 (role=1)
  const userRes = await axios.get('/api/user/list')
  if (userRes.data.code === '200') {
    teachers.value = userRes.data.data.filter(u => u.role === 1)
  }
  loadHistory()
})

const loadHistory = async () => {
  const res = await axios.get(`/api/appointment/student-list?studentId=${user.id}`)
  if(res.data.code === '200') historyList.value = res.data.data
}

const submitApply = async () => {
  if (!form.value.teacherId || !form.value.appointmentTime || !form.value.issueDescription) {
    return ElMessage.warning('请完整填写预约信息哦！')
  }
  const res = await axios.post('/api/appointment/apply', form.value)
  if (res.data.code === '200') {
    ElMessage.success('申请成功！请等待老师审核')
    form.value.issueDescription = ''; form.value.appointmentTime = '';
    loadHistory()
  }
}

const downloadReport = (url) => {
  window.open(url, '_blank')
}
</script>

<style scoped>
.appointment-container { max-width: 1200px; margin: 0 auto; }
</style>