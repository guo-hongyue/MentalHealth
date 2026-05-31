<template>
  <div class="manage-container">
    <el-card shadow="never">
      <div class="header-action">
        <h2>学生线下咨询预约处理</h2>
      </div>

      <el-table :data="appointmentList" stripe border>
        <el-table-column prop="studentName" label="申请学生" width="120" align="center" />
        <el-table-column prop="appointmentTime" label="期望时间" width="180" align="center" />
        <el-table-column prop="issueDescription" label="问题简述" show-overflow-tooltip />
        <el-table-column label="当前状态" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status===0" type="warning">待处理</el-tag>
            <el-tag v-else-if="scope.row.status===1" type="primary">已接受</el-tag>
            <el-tag v-else-if="scope.row.status===2" type="danger">已驳回</el-tag>
            <el-tag v-else-if="scope.row.status===3" type="success">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作台" width="280" align="center">
          <template #default="scope">
            <template v-if="scope.row.status === 0">
              <el-button size="small" type="primary" plain @click="openDialog(scope.row, 1)">接受</el-button>
              <el-button size="small" type="danger" plain @click="openDialog(scope.row, 2)">驳回</el-button>
            </template>
            <template v-else-if="scope.row.status === 1">
              <el-button size="small" type="success" @click="openCompleteDialog(scope.row)">结束本次咨询 (可传报告)</el-button>
            </template>
            <template v-else>
              <span style="color:#999; font-size:13px;">流程已完结</span>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="handleDialog" :title="handleForm.status === 1 ? '接受预约' : '驳回预约'" width="400px">
      <el-form label-position="top">
        <el-form-item label="给学生的意见/回复备注：">
          <el-input v-model="handleForm.teacherRemark" type="textarea" :rows="3" placeholder="例如：地点在心理咨询室101，请准时到..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialog = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认发送</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="completeDialog" title="结束咨询与归档" width="450px">
      <el-form label-position="top">
        <el-form-item label="咨询总结备注：">
          <el-input v-model="completeForm.teacherRemark" type="textarea" :rows="3" placeholder="记录本次咨询的核心点..." />
        </el-form-item>
        <el-form-item label="上传咨询报告 (Word/PDF)：">
          <el-upload
            class="upload-demo"
            drag
            :limit="1"
            :http-request="customUpload"
            :show-file-list="true"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">将文件拖到此处，或 <em>点击上传</em></div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="success" @click="submitComplete">标记为已结束</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const appointmentList = ref([])

const handleDialog = ref(false)
const handleForm = ref({ id: null, status: null, teacherRemark: '' })

const completeDialog = ref(false)
const completeForm = ref({ id: null, status: 3, teacherRemark: '', reportFileUrl: '' })

onMounted(() => loadList())

const loadList = async () => {
  const res = await axios.get(`/api/appointment/teacher-list?teacherId=${user.id}`)
  if(res.data.code === '200' || res.data.code === 200) appointmentList.value = res.data.data
}

// 核心修复函数：使用 axios 手动上传，严禁手动设置 Content-Type
const customUpload = async (options) => {
  const formData = new FormData();
  formData.append('file', options.file);
  
  try {
    // 关键：不写 headers，让浏览器自动识别并添加 boundary
    const res = await axios.post('/api/file/upload', formData);
    
    if (res.data.code === '200' || res.data.code === 200) {
      completeForm.value.reportFileUrl = res.data.data;
      ElMessage.success('报告文件已预上传成功！');
      options.onSuccess(res.data); 
    } else {
      ElMessage.error(res.data.msg || '上传失败，服务器拒绝');
      options.onError(new Error('upload fail'));
    }
  } catch (error) {
    console.error("上传错误详情：", error);
    ElMessage.error('网络错误或文件过大，上传失败');
    options.onError(error); 
  }
};

const openDialog = (row, status) => {
  handleForm.value = { id: row.id, status, teacherRemark: '' }
  handleDialog.value = true
}

const submitHandle = async () => {
  await axios.post('/api/appointment/handle', handleForm.value)
  ElMessage.success('操作成功')
  handleDialog.value = false
  loadList()
}

const openCompleteDialog = (row) => {
  completeForm.value = { id: row.id, status: 3, teacherRemark: '', reportFileUrl: '' }
  completeDialog.value = true
}

const submitComplete = async () => {
  // 最终提交，包含备注和刚才上传的文件路径
  await axios.post('/api/appointment/handle', completeForm.value)
  ElMessage.success('本次咨询已正式结束并归档！')
  completeDialog.value = false
  loadList()
}
</script>

<style scoped>
.manage-container { padding: 20px; }
.header-action { margin-bottom: 20px; }
</style>