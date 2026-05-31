<template>
  <div class="article-container">
    <div class="page-header">
      <h2>心理成长专栏</h2>
      <p>发现更好的自己，每天进步一点点</p>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="8" v-for="item in articleList" :key="item.id">
        <el-card :body-style="{ padding: '0px' }" class="article-card" shadow="hover" @click="goDetail(item.id)">
          <div class="img-wrapper">
            <img :src="item.coverImage || 'https://images.unsplash.com/photo-1499209974431-9dddcece7f88?auto=format&fit=crop&w=600&q=80'" class="image">
            <div class="type-badge">{{ item.articleType || '精选推荐' }}</div>
          </div>
          <div class="card-content">
            <h3 class="title">{{ item.title }}</h3>
            <div class="bottom">
              <span class="view-count"><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
              <span class="like-count"><el-icon><Star /></el-icon> {{ item.likeCount || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { View, Star } from '@element-plus/icons-vue'

const router = useRouter()
const articleList = ref([])

const loadArticles = async () => {
  const res = await axios.get('/api/article/list')
  if (res.data.code === "200") articleList.value = res.data.data
}

const goDetail = (id) => {
  router.push(`/article-detail?id=${id}`)
}

onMounted(loadArticles)
</script>

<style scoped>
.article-container { max-width: 1200px; margin: 0 auto; padding: 20px 0; }
.page-header { margin-bottom: 30px; text-align: center; }
.page-header h2 { font-size: 28px; color: #303133; margin-bottom: 10px; }
.page-header p { color: #909399; font-size: 15px; }

.article-card { border-radius: 12px; margin-bottom: 25px; cursor: pointer; transition: transform 0.3s; overflow: hidden; }
.article-card:hover { transform: translateY(-8px); box-shadow: 0 12px 24px rgba(0,0,0,0.1); }
.img-wrapper { position: relative; height: 200px; overflow: hidden; }
.image { width: 100%; height: 100%; object-fit: cover; transition: transform 0.5s; }
.article-card:hover .image { transform: scale(1.05); }
.type-badge { position: absolute; top: 15px; left: 15px; background: rgba(0,0,0,0.6); color: #fff; padding: 4px 10px; border-radius: 4px; font-size: 12px; }

.card-content { padding: 15px; }
.title { font-size: 18px; font-weight: bold; color: #303133; margin: 0 0 15px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.bottom { display: flex; gap: 15px; color: #909399; font-size: 13px; align-items: center; }
</style>