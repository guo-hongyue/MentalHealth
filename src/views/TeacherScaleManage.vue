<template>
  <div class="manage-container">
    <el-card shadow="never">
      <!-- 顶部操作栏 -->
      <div class="header-action">
        <el-input v-model="searchKeyword" placeholder="搜索量表名称..." style="width: 250px" clearable @clear="loadScales" />
        <div class="btns">
          <el-button type="success" @click="addScaleDialog = true">
            <el-icon style="margin-right: 5px;"><Plus /></el-icon> 新增量表
          </el-button>
        </div>
      </div>

      <!-- 量表主表单 -->
      <el-table :data="scaleList" stripe border v-loading="loading">
        <el-table-column prop="scaleName" label="量表名称" min-width="180" />
        <el-table-column label="分类" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.scaleCategory === 0 ? 'primary' : 'warning'">
              {{ scope.row.scaleCategory === 0 ? '心理' : '兴趣' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布状态" width="120" align="center">
          <template #default="scope">
            <el-switch 
              v-model="scope.row.status" 
              :active-value="1" 
              :inactive-value="0" 
              @change="(val) => handleStatusChange(scope.row.id, val)" 
            />
          </template>
        </el-table-column>
        <el-table-column label="管理控制台" width="380" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" type="primary" plain @click="openFactorDrawer(scope.row)">维度配置</el-button>
              <el-button size="small" type="success" plain @click="openQuestionDrawer(scope.row)">题目与AI</el-button>
              <el-button size="small" type="danger" plain @click="deleteScale(scope.row.id)">删除</el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 1. 维度配置抽屉 -->
    <el-drawer v-model="factorDrawerVisible" :title="`维度因子配置 - ${currentScaleName}`" size="40%">
      <div style="margin-bottom: 20px;">
        <el-button type="primary" size="small" @click="openEditFactor(null)">添加新维度</el-button>
      </div>
      <el-table :data="factorList" border size="small">
        <el-table-column prop="factorName" label="维度名称" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="openEditFactor(scope.row)">修改</el-button>
            <el-button link type="danger" @click="deleteFactor(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <!-- 2. 题目管理抽屉 (核心：集成AI与手动) -->
    <el-drawer v-model="drawerVisible" :title="`题目管理中心 - ${currentScaleName}`" size="75%">
      <div style="margin-bottom: 20px; display: flex; gap: 12px;">
        <el-button type="primary" @click="openEditQuestionDialog(null)">手动录入题目</el-button>
        <el-button type="warning" :loading="aiLoading" @click="aiDialogVisible = true">
          <el-icon style="margin-right: 5px;"><Cpu /></el-icon> AI 专家全自动出卷
        </el-button>
      </div>
      
      <el-table :data="questionList" border stripe size="small" v-loading="qLoading">
        <el-table-column prop="questionNum" label="题号" width="60" align="center" />
        <el-table-column prop="content" label="题目内容" />
        <el-table-column label="归属维度 (可手动修改)" width="200" align="center">
          <template #default="scope">
            <el-select 
              v-model="scope.row.factorId" 
              placeholder="未绑定维度" 
              size="small" 
              style="width: 100%"
              @change="(fId) => bindFactor(scope.row.id, fId)"
            >
              <el-option v-for="f in factorList" :key="f.id" :label="f.factorName" :value="f.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="管理" width="100" align="center">
          <template #default="scope">
            <el-button link type="danger" @click="deleteQuestion(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <!-- 3. AI 自动出题弹窗 (深度交互版) -->
    <el-dialog v-model="aiDialogVisible" title="AI 专家智能出卷系统" width="450px" destroy-on-close>
      <el-form label-position="top">
        <el-form-item label="测评核心主题 (如：大学生社交焦虑、职场压力)">
          <el-input v-model="aiTopic" placeholder="请输入具体主题，让 AI 生成更精准" />
        </el-form-item>
        <el-form-item label="生成题目数量">
          <el-input-number v-model="aiCount" :min="1" :max="30" />
        </el-form-item>
        <div style="color: #909399; font-size: 12px; line-height: 1.6; margin-top: -10px;">
          * 系统将调用 AI 自动分析并创建相应的测评维度。生成过程约需 20-40 秒，请勿关闭弹窗。
        </div>
      </el-form>
      <template #footer>
        <el-button @click="aiDialogVisible = false">取消</el-button>
        <el-button type="warning" :loading="aiLoading" @click="handleAiGenerate">开始一键全自动生成</el-button>
      </template>
    </el-dialog>

    <!-- 4. 新增量表弹窗 -->
    <el-dialog v-model="addScaleDialog" title="创建新测评量表" width="450px">
      <el-form label-width="80px">
        <el-form-item label="量表名称">
          <el-input v-model="newScale.scaleName" placeholder="请输入量表全称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-radio-group v-model="newScale.scaleCategory">
            <el-radio :label="0">专业心理测评</el-radio>
            <el-radio :label="1">潜能兴趣测试</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addScaleDialog = false">取消</el-button>
        <el-button type="primary" @click="submitNewScale">立即创建</el-button>
      </template>
    </el-dialog>

    <!-- 5. 因子/题目编辑弹窗 (通用) -->
    <el-dialog v-model="editFactorDialog" :title="editingFactor.id ? '修改维度' : '添加维度'" width="400px">
      <el-form label-width="80px">
        <el-form-item label="维度名称"><el-input v-model="editingFactor.factorName" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" @click="saveFactor">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="editQuestionDialog" title="手动编辑题目" width="500px">
      <el-form label-width="80px">
        <el-form-item label="题号"><el-input-number v-model="editingQuestion.questionNum" :min="1" /></el-form-item>
        <el-form-item label="题目内容"><el-input v-model="editingQuestion.content" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button type="success" @click="saveQuestion">确认保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Cpu } from '@element-plus/icons-vue'

// 响应式数据
const scaleList = ref([]); const loading = ref(false); const searchKeyword = ref('')
const currentId = ref(null); const currentScaleName = ref('')
const drawerVisible = ref(false); const qLoading = ref(false); const questionList = ref([])
const factorDrawerVisible = ref(false); const factorList = ref([])

// AI 状态控制
const aiDialogVisible = ref(false); const aiTopic = ref(''); const aiCount = ref(10); const aiLoading = ref(false)

// 基础弹窗控制
const addScaleDialog = ref(false); const newScale = ref({ scaleName: '', scaleCategory: 0 })
const editFactorDialog = ref(false); const editingFactor = ref({ id: null, factorName: '' })
const editQuestionDialog = ref(false); const editingQuestion = ref({})

// --- 业务逻辑方法 ---

const loadScales = async () => {
  loading.value = true
  try {
    const res = await axios.get(`/api/scale/list?name=${searchKeyword.value}`)
    scaleList.value = res.data.data
  } finally { loading.value = false }
}

// 维度因子管理
const openFactorDrawer = async (row) => {
  currentId.value = row.id; currentScaleName.value = row.scaleName; factorDrawerVisible.value = true
  const res = await axios.get(`/api/factor/list?scaleId=${row.id}`)
  factorList.value = res.data.data || []
}
const openEditFactor = (row) => {
  editingFactor.value = row ? { ...row } : { id: null, scaleId: currentId.value, factorName: '' }
  editFactorDialog.value = true
}
const saveFactor = async () => {
  await axios.post('/api/factor/saveOrUpdate', editingFactor.value)
  ElMessage.success('维度已更新'); editFactorDialog.value = false
  openFactorDrawer({ id: currentId.value, scaleName: currentScaleName.value })
}
const deleteFactor = async (id) => {
  await axios.post(`/api/factor/delete?id=${id}`)
  openFactorDrawer({ id: currentId.value, scaleName: currentScaleName.value })
}

// 题目管理
const openQuestionDrawer = (row) => {
  currentId.value = row.id; currentScaleName.value = row.scaleName; drawerVisible.value = true
  loadQuestions()
}
const loadQuestions = async () => {
  if (!currentId.value) return
  qLoading.value = true
  try {
    const [qRes, bindRes, fRes] = await Promise.all([
      axios.get(`/api/question/list?scaleId=${currentId.value}`),
      axios.get('/api/factorQuestion/listAll'),
      axios.get(`/api/factor/list?scaleId=${currentId.value}`)
    ])
    factorList.value = fRes.data.data || []
    const binds = bindRes.data.data || []
    questionList.value = (qRes.data.data || []).map(q => {
      const b = binds.find(item => item.questionId === q.id)
      return { ...q, factorId: b ? b.factorId : null }
    })
  } finally { qLoading.value = false }
}

// 🔥 AI 全自动生成引擎
const handleAiGenerate = async () => {
  if (!aiTopic.value) return ElMessage.warning('请输入测评主题关键词')
  aiLoading.value = true
  ElMessage.info('AI 已接收指令，正在进行深度内容构建，请耐心等待...')
  try {
    const res = await axios.post('/api/ai/generateFullScale', {
      topic: aiTopic.value,
      scaleId: currentId.value,
      count: aiCount.value
    }, { timeout: 60000 }) // 设置 60 秒长超时，防止由于 AI 思考过慢导致的“啥也没有”

    if (res.data.code === '200') {
      ElMessage.success(res.data.msg)
      aiDialogVisible.value = false; aiTopic.value = ''
      loadQuestions() // 立即重新加载，展示 AI 自动生成的题目和维度
    } else {
      ElMessageBox.alert(res.data.msg, 'AI 生成异常', { type: 'error' })
    }
  } catch (e) {
    ElMessage.error('网络通讯异常，请确认后端 AI 服务已启动')
  } finally { aiLoading.value = false }
}

// 手动绑定维度
const bindFactor = async (qId, fId) => {
  if (!fId) return
  await axios.post('/api/factorQuestion/bind', { questionId: qId, factorId: fId })
  ElMessage.success('题目维度关联成功')
}

// 基础 CRUD 操作
const submitNewScale = async () => {
  await axios.post('/api/scale/save', newScale.value)
  ElMessage.success('量表创建成功'); addScaleDialog.value = false; loadScales()
}
const handleStatusChange = async (id, status) => {
  await axios.post(`/api/scale/changeStatus?id=${id}&status=${status}`)
  ElMessage.success(status === 1 ? '量表已发布至学生端' : '量表已下架')
}
const deleteScale = async (id) => {
  ElMessageBox.confirm('确定要永久删除该量表及所有相关题目吗？', '危险操作').then(async () => {
    await axios.post(`/api/scale/delete?id=${id}`)
    loadScales()
  })
}
const openEditQuestionDialog = (row) => {
  editingQuestion.value = row ? { ...row } : { scaleId: currentId.value, questionNum: questionList.value.length + 1, content: '' }
  editQuestionDialog.value = true
}
const saveQuestion = async () => {
  await axios.post('/api/question/saveOrUpdate', editingQuestion.value)
  editQuestionDialog.value = false; loadQuestions()
}
const deleteQuestion = async (id) => {
  await axios.post(`/api/question/delete?id=${id}`); loadQuestions()
}

onMounted(loadScales)
</script>

<style scoped>
.manage-container { padding: 20px; }
.header-action { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.btns { display: flex; gap: 10px; }
:deep(.el-drawer__header) { margin-bottom: 0; padding: 20px; border-bottom: 1px solid #eee; }
:deep(.el-table) { margin-top: 5px; }
</style>