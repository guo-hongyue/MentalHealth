<template>
  <div class="detail-wrapper" v-loading="loading">
    <div v-if="article" class="article-content-box">
      <h1 class="article-title">{{ article.title }}</h1>
      <div class="article-meta">
        <span class="author">校心理中心发布</span>
        <span class="time">{{ article.createTime?.replace('T', ' ') }}</span>
        <span class="views"><el-icon><View /></el-icon> {{ article.viewCount }} 阅读</span>
      </div>

      <img v-if="article.coverImage" :src="article.coverImage" class="main-cover" />
      <div class="rich-text-body" v-html="article.content"></div>

      <div class="interaction-bar">
        <el-button 
          :type="hasLiked ? 'primary' : 'default'" 
          :plain="!hasLiked"
          size="large" 
          class="action-btn"
          @click="handleLike"
        >
          <el-icon style="margin-right: 5px;"><Pointer /></el-icon>
          {{ hasLiked ? '已点赞' : '点赞' }} ({{ article.likeCount }})
        </el-button>

        <el-button 
          :type="hasFavorited ? 'warning' : 'default'" 
          :plain="!hasFavorited"
          size="large" 
          class="action-btn"
          @click="handleFavorite"
        >
          <el-icon style="margin-right: 5px;"><Star /></el-icon>
          {{ hasFavorited ? '已收藏' : '收藏' }} ({{ article.favoriteCount }})
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'
import { View, Pointer, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const article = ref(null)
const loading = ref(true)

const hasLiked = ref(false)
const hasFavorited = ref(false)

// 拿到当前登录的用户ID
const getUserId = () => {
  const userStr = localStorage.getItem('user')
  return userStr ? JSON.parse(userStr).id : 4
}

onMounted(async () => {
  const id = route.query.id
  if (!id) return
  const userId = getUserId()

  // 1. 获取文章详情
  const res = await axios.get(`/api/article/detail?id=${id}`)
  if (res.data.code === '200' || res.data.code === 200) {
    article.value = res.data.data
  }

  // 2. 核心：查我是不是点过赞/收藏了！
  const checkRes = await axios.get(`/api/article/check-interact?userId=${userId}&articleId=${id}`)
  if (checkRes.data.code === '200' || checkRes.data.code === 200) {
    hasLiked.value = checkRes.data.data.hasLiked
    hasFavorited.value = checkRes.data.data.hasFavorited
  }
  loading.value = false
})

const handleLike = async () => {
  const userId = getUserId()
  // type=0 代表点赞
  const res = await axios.post(`/api/article/interact?userId=${userId}&articleId=${article.value.id}&type=0`)
  if (res.data.code === '200' || res.data.code === 200) {
    article.value.likeCount = res.data.data
    hasLiked.value = !hasLiked.value // 取反状态
    if (hasLiked.value) ElMessage.success('点赞成功！')
    else ElMessage.info('已取消点赞')
  }
}

const handleFavorite = async () => {
  const userId = getUserId()
  // type=1 代表收藏
  const res = await axios.post(`/api/article/interact?userId=${userId}&articleId=${article.value.id}&type=1`)
  if (res.data.code === '200' || res.data.code === 200) {
    article.value.favoriteCount = res.data.data
    hasFavorited.value = !hasFavorited.value // 取反状态
    if (hasFavorited.value) ElMessage.success('收藏成功！')
    else ElMessage.info('已取消收藏')
  }
}
</script>

<style scoped>
.detail-wrapper { display: flex; justify-content: center; padding: 20px 0 50px; background-color: #f5f7fa; min-height: calc(100vh - 60px); }
.article-content-box { width: 100%; max-width: 800px; background: #fff; padding: 40px 50px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.article-title { font-size: 28px; color: #303133; margin-top: 0; line-height: 1.4; }
.article-meta { margin: 20px 0 30px; color: #909399; font-size: 14px; display: flex; gap: 20px; align-items: center; }
.author { color: #576b95; cursor: pointer; }
.main-cover { width: 100%; max-height: 400px; object-fit: cover; border-radius: 8px; margin-bottom: 30px; }
.rich-text-body { font-size: 17px; color: #333; line-height: 1.8; letter-spacing: 0.5px; }
:deep(.rich-text-body p) { margin-bottom: 1em; }
:deep(.rich-text-body img) { max-width: 100%; height: auto; border-radius: 6px; margin: 15px 0; }
.interaction-bar { margin-top: 50px; padding-top: 30px; border-top: 1px solid #ebeef5; display: flex; justify-content: center; gap: 30px; }
.action-btn { width: 150px; border-radius: 20px; font-size: 16px; font-weight: bold; }
</style>