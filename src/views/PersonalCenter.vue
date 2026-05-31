<template>
  <div class="personal-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-info-card">
          <div class="user-header">
            <el-avatar :size="80" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <h3 class="user-name">{{ user.realName }}</h3>
            <el-tag type="success" style="margin-bottom: 15px;">{{ user.className || '未绑定班级' }}</el-tag>
            <br>
            <el-button type="primary" plain size="small" @click="pwdDialogVisible = true">修改登录密码</el-button>
          </div>
          
          <div class="stats-grid">
            <div class="stat-item">
              <div class="val">{{ testCount }}</div>
              <div class="lab">测评次数</div>
            </div>
            <div class="stat-item">
              <div class="val">{{ likeCount }}</div>
              <div class="lab">我的点赞</div>
            </div>
          </div>

          <div class="health-portrait">
            <div class="portrait-title">心理健康画像 (最新)</div>
            <div v-if="latestRecord" class="portrait-content">
              <el-result
                :icon="latestRecord.isWarning ? 'warning' : 'success'"
                :title="latestRecord.isWarning ? '近期风险较高' : '状态良好'"
                :sub-title="latestRecord.isWarning ? '建议预约心理老师聊聊' : '请继续保持积极的心态哦！'"
              />
            </div>
            <el-empty v-else description="暂无测评画像" :image-size="60" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="content-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="测评历史" name="history">
              <el-table :data="historyList" stripe height="500">
                <el-table-column prop="createTime" label="测评时间" width="160" :formatter="fTime" />
                <el-table-column prop="totalScore" label="总分" width="80" align="center">
                  <template #default="scope">
                    <span v-if="scope.row.category === 1" style="color: #909399;">-</span>
                    <span v-else style="font-weight: bold; color: #67C23A;">{{ scope.row.totalScore }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="结果分析">
                  <template #default="scope">
                    <span class="evaluation-text">{{ parseAdvice(scope.row) }}</span>
                  </template>
                </el-table-column>
              </el-table> 
            </el-tab-pane>

            <el-tab-pane label="我的收藏" name="favorite">
              <div class="article-list">
                <div v-for="item in favorites" :key="item.id" class="article-item" @click="goDetail(item.id)">
                  <img :src="item.coverImage" class="mini-cover">
                  <div class="item-info">
                    <h4>{{ item.title }}</h4>
                    <span>{{ item.articleType }} · {{ item.viewCount }} 阅读</span>
                  </div>
                </div>
                <el-empty v-if="favorites.length === 0" description="还没收藏过文章呢" />
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的点赞" name="like">
              <div class="article-list">
                <div v-for="item in likes" :key="item.id" class="article-item" @click="goDetail(item.id)">
                  <img :src="item.coverImage" class="mini-cover">
                  <div class="item-info">
                    <h4>{{ item.title }}</h4>
                    <span>{{ item.articleType }} · {{ item.likeCount }} 点赞</span>
                  </div>
                </div>
                <el-empty v-if="likes.length === 0" description="还没给文章点过赞呢" />
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="pwdDialogVisible" title="修改登录密码" width="400px" destroy-on-close>
      <el-form :model="pwdForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || '{}')
const activeTab = ref('history')

const historyList = ref([])
const favorites = ref([])
const likes = ref([])
const latestRecord = ref(null)
const testCount = ref(0)
const likeCount = ref(0)

// 修改密码相关的状态
const pwdDialogVisible = ref(false)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const loadData = async () => {
  const userId = user.id
  // 1. 🔥 核心修复：将 /history 改为 /userHistory，真正连通数据库
  const resH = await axios.get(`/api/record/userHistory?userId=${userId}`)
  if (resH.data.code === '200' || resH.data.code === 200) {
    historyList.value = resH.data.data
    testCount.value = historyList.value.length
    if(testCount.value > 0) latestRecord.value = historyList.value[0]
  }

  // 2. 加载收藏 (type=1)
  const resF = await axios.get(`/api/article/my-interact?userId=${userId}&type=1`)
  if (resF.data.code === '200' || resF.data.code === 200) favorites.value = resF.data.data

  // 3. 加载点赞 (type=0)
  const resL = await axios.get(`/api/article/my-interact?userId=${userId}&type=0`)
  if (resL.data.code === '200' || resL.data.code === 200) {
    likes.value = resL.data.data
    likeCount.value = likes.value.length
  }
}

const parseAdvice = (row) => {
  try { return JSON.parse(row.factorResult).assessment } 
  catch(e) { return '解析中...' }
}

const goDetail = (id) => router.push(`/article-detail?id=${id}`)
const fTime = (r, c, v) => v ? v.replace('T', ' ') : ''

// 🔥 新增：提交修改密码
const submitPassword = async () => {
  if (!pwdForm.value.oldPassword || !pwdForm.value.newPassword) {
    return ElMessage.warning('密码不能为空')
  }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    return ElMessage.error('两次输入的新密码不一致')
  }

  try {
    const res = await axios.post('/api/user/changePassword', {
      userId: user.id,
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    })
    
    if (res.data.code === '200' || res.data.code === 200) {
      ElMessage.success('密码修改成功，请重新登录！')
      localStorage.removeItem('user') // 清除登录态
      router.push('/') // 跳转回登录页
    } else {
      ElMessage.error(res.data.msg || '修改失败')
    }
  } catch (error) {
    ElMessage.error('网络请求失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.personal-container { max-width: 1200px; margin: 0 auto; padding: 30px 0; }
.user-info-card { text-align: center; border-radius: 12px; }
.user-header { padding-bottom: 20px; border-bottom: 1px solid #f2f6fc; }
.user-name { margin: 15px 0 10px; font-size: 20px; }
.stats-grid { display: flex; justify-content: space-around; padding: 20px 0; }
.stat-item .val { font-size: 22px; font-weight: bold; color: #67C23A; }
.stat-item .lab { font-size: 13px; color: #909399; }
.health-portrait { margin-top: 20px; text-align: left; background: #fafafa; padding: 15px; border-radius: 8px; }
.portrait-title { font-weight: bold; font-size: 14px; margin-bottom: 10px; color: #606266; }

.article-item { display: flex; align-items: center; padding: 15px; border-bottom: 1px solid #f2f6fc; cursor: pointer; transition: 0.2s; }
.article-item:hover { background-color: #f0f9eb; }
.mini-cover { width: 100px; height: 60px; border-radius: 4px; object-fit: cover; margin-right: 15px; }
.item-info h4 { margin: 0 0 8px 0; color: #303133; }
.item-info span { font-size: 12px; color: #909399; }
.evaluation-text { font-size: 13px; color: #666; display: -webkit-box; -webkit-line-clamp: 2; line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
</style>