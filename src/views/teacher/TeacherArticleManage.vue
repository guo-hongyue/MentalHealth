<template>
  <div class="manage-container">
    <el-card shadow="never">
      <div class="header-action">
        <h2>知识科普推文中心</h2>
        <el-button type="success" size="large" @click="openCreate">
          <el-icon style="margin-right: 5px;"><EditPen /></el-icon> 开始创作推文
        </el-button>
      </div>

      <el-table :data="articleList" stripe border v-loading="loading" @row-click="openPreview" style="cursor: pointer;">
        <el-table-column prop="title" label="推文标题" min-width="250" />
        <el-table-column prop="articleType" label="分类" width="120" align="center">
          <template #default="scope"><el-tag effect="plain">{{ scope.row.articleType }}</el-tag></template>
        </el-table-column>
        <el-table-column label="阅读/点赞/收藏" width="200" align="center">
          <template #default="scope">
            <div style="font-size:13px; color:#606266; display: flex; justify-content: center; gap: 10px;">
              <span>👀 {{ scope.row.viewCount || 0 }}</span>
              <span style="color: #dcdfe6;">|</span>
              <span>👍 {{ scope.row.likeCount || 0 }}</span>
              <span style="color: #dcdfe6;">|</span>
              <span>⭐ {{ scope.row.favoriteCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160" align="center">
          <template #default="scope">{{ scope.row.createTime?.replace('T', ' ') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button type="danger" link @click.stop="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="previewVisible" title="推文效果预览" width="800px" top="5vh">
      <div v-if="previewArticle" class="preview-box">
        <h1 style="text-align: center; color: #303133;">{{ previewArticle.title }}</h1>
        <div style="text-align: center; color: #909399; margin-bottom: 20px; font-size: 14px;">
          分类：{{ previewArticle.articleType }} &nbsp;|&nbsp; 
          发布时间：{{ previewArticle.createTime?.replace('T', ' ') }}
        </div>
        <img v-if="previewArticle.coverImage" :src="previewArticle.coverImage" style="width: 100%; max-height: 350px; object-fit: cover; border-radius: 8px; margin-bottom: 20px;" />
        <div v-html="previewArticle.content" class="rich-text-content"></div>
      </div>
    </el-dialog>

    <el-dialog v-model="dialogVisible" title="新推文创作" width="900px" top="5vh" destroy-on-close>
      <el-form :model="form" label-position="top">
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="文章标题">
              <el-input v-model="form.title" placeholder="输入吸引人的标题..." size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="文章分类">
              <el-select v-model="form.articleType" placeholder="选择分类" style="width: 100%" size="large">
                <el-option label="情绪管理" value="情绪管理" />
                <el-option label="人际交往" value="人际交往" />
                <el-option label="自我成长" value="自我成长" />
                <el-option label="趣味心理" value="趣味心理" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="文章封面图 (建议比例 16:9，大小不超过 2MB)">
          <el-upload
            class="cover-uploader"
            action="#"
            :http-request="customCoverUpload"
            :show-file-list="false"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="cover-preview" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="正文创作">
          <div style="border: 1px solid #ccc; border-radius: 8px; overflow: hidden;">
            <Toolbar style="border-bottom: 1px solid #ccc" :editor="editorRef" mode="default" />
            <Editor style="height: 400px; overflow-y: hidden;" v-model="valueHtml" :defaultConfig="editorConfig" mode="default" @onCreated="handleCreated" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="success" size="large" @click="publishArticle" :loading="publishing">立即发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { onBeforeUnmount, ref, shallowRef, onMounted } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { EditPen, Plus } from '@element-plus/icons-vue'

const articleList = ref([]); const loading = ref(false); const dialogVisible = ref(false)
const publishing = ref(false); const form = ref({ title: '', articleType: '情绪管理', coverImage: '' })
const editorRef = shallowRef(); const valueHtml = ref('')

const previewVisible = ref(false); const previewArticle = ref(null)

// 文本编辑器图片上传
const editorConfig = { 
  placeholder: '请输入正文内容...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const formData = new FormData(); formData.append('file', file)
        try {
          // 🔥 强制指定头部类型，防止浏览器漏掉导致后端接不到文件
          const res = await axios.post('/api/file/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
          if (res.data.code === '200' || res.data.code === 200) {
            insertFn(res.data.data, '图片', res.data.data)
          } else {
            ElMessage.error(res.data.msg || '插入失败')
          }
        } catch (e) {
          ElMessage.error('图片过大或网络错误')
        }
      }
    }
  }
}

onBeforeUnmount(() => { if (editorRef.value) editorRef.value.destroy() })
const handleCreated = (editor) => { editorRef.value = editor }

const loadArticles = async () => {
  loading.value = true
  const res = await axios.get('/api/article/list')
  if (res.data.code === "200" || res.data.code === 200) articleList.value = res.data.data
  loading.value = false
}

const openPreview = (row) => { previewArticle.value = row; previewVisible.value = true }

const openCreate = () => {
  form.value = { title: '', articleType: '情绪管理', coverImage: '' }
  valueHtml.value = ''; dialogVisible.value = true
}

// 🔥 封面图上传
const customCoverUpload = async (options) => {
  const formData = new FormData(); formData.append('file', options.file)
  try {
    const res = await axios.post('/api/file/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.data.code === '200' || res.data.code === 200) {
      form.value.coverImage = res.data.data
      ElMessage.success('上传成功！')
      options.onSuccess(res.data) 
    } else {
      ElMessage.error(res.data.msg || '上传失败，服务器拒绝')
      options.onError(new Error('上传失败'))
    }
  } catch (e) {
    ElMessage.error('网络错误或图片文件过大(超1MB)')
    options.onError(e)
  }
}

const publishArticle = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const res = await axios.post('/api/article/save', { ...form.value, content: valueHtml.value, authorId: user.id })
  if (res.data.code === '200' || res.data.code === 200) {
    ElMessage.success('推文发布成功！'); dialogVisible.value = false; loadArticles()
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await axios.post(`/api/article/delete?id=${id}`)
    if (res.data.code === '200' || res.data.code === 200) { ElMessage.success('已删除'); loadArticles() }
  })
}

onMounted(loadArticles)
</script>

<style scoped>
.manage-container { padding: 20px; }
.header-action { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.cover-uploader { border: 1px dashed #d9d9d9; border-radius: 8px; cursor: pointer; width: 320px; height: 180px; display: flex; align-items: center; justify-content: center; background: #fafafa; overflow: hidden; }
.cover-preview { width: 100%; height: 100%; object-fit: cover; }
.rich-text-content :deep(img) { max-width: 100%; height: auto; border-radius: 4px; }
</style>