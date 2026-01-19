<template>
  <div class="home-view">
    <div class="header-actions">
      <div class="left">
        <el-button type="primary" @click="onAskQuestion" :icon="Plus">我要提问</el-button>
        <el-button 
          v-if="currentUser" 
          type="info" 
          :icon="Refresh" 
          @click="loadQuestions"
          :loading="loading"
          circle
        />
      </div>
      <div class="right">
        <template v-if="currentUser">
          <el-button type="text" @click="goToProfile">我的主页</el-button>
          <span class="welcome-text">欢迎，{{ currentUser.username }}</span>
          <el-button type="text" @click="logout">退出</el-button>
        </template>
        <template v-else>
          <el-button type="text" @click="openAuthDialog(true)">登录</el-button>
          <el-button type="text" @click="openAuthDialog(false)">注册</el-button>
        </template>
      </div>
    </div>
    
    <!-- 搜索和筛选栏 -->
    <el-card class="filter-card">
      <div class="filter-row">
        <div class="search-section">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索帖子标题或内容..."
            clearable
            size="large"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
            @input="handleSearchInput"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
        <div class="filter-section">
          <el-select v-model="filterType" placeholder="筛选" @change="handleFilterChange" clearable>
            <el-option label="全部" value="" />
            <el-option v-if="currentUser" label="我的帖子" value="my" />
            <el-option label="匿名帖子" value="anonymous" />
          </el-select>
          <el-select v-model="sortType" placeholder="排序" @change="handleSortChange">
            <el-option label="最新发布" value="time" />
            <el-option label="回答最多" value="answers" />
          </el-select>
        </div>
      </div>
    </el-card>
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="5" animated />
      <el-skeleton :rows="5" animated style="margin-top: 20px;" />
    </div>
    
    <!-- 帖子列表 -->
    <el-card
      v-for="question in displayedQuestions"
      :key="question.id"
      class="question-card"
      @click="goToDetail(question.id)"
    >
      <div class="question-header">
        <h3>{{ question.title }}</h3>
        <el-button
          v-if="currentUser && currentUser.userId === question.creatorId"
          type="danger"
          size="small"
          @click.stop="deleteQuestion(question.id)"
        >
          删除
        </el-button>
      </div>
      <p class="question-content">{{ question.content }}</p>
      <div v-if="question.images" class="question-images">
        <img 
          v-for="(img, index) in getImageList(question.images)" 
          :key="index"
          :src="'http://localhost:8080' + img"
          @click.stop="previewImage('http://localhost:8080' + img)"
          class="question-image"
          loading="lazy"
        />
      </div>
      <div class="question-meta">
        <span v-if="question.isAnonymous" class="anonymous-tag">匿名</span>
        <span class="meta-item">
          <el-icon><User /></el-icon>
          {{ question.creatorUsername }}
        </span>
        <span class="meta-item">
          <el-icon><Clock /></el-icon>
          {{ formatTime(question.createTime) }}
        </span>
        <span class="meta-item answer-count">
          <el-icon><ChatDotRound /></el-icon>
          {{ question.answerCount || 0 }} 条回答
        </span>
      </div>
    </el-card>
    
    <el-empty v-if="!loading && displayedQuestions.length === 0" description="暂无问题，快来提问吧！" />
    
    <!-- 提问对话框 -->
    <el-dialog v-model="showQuestionDialog" title="我要提问" width="600px">
      <el-form :model="questionForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="questionForm.title" placeholder="请输入问题标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input 
            v-model="questionForm.content" 
            type="textarea" 
            :rows="6"
            placeholder="请输入问题内容" 
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="questionForm.isAnonymous">匿名发帖</el-checkbox>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :file-list="questionImageList"
            :on-success="handleQuestionImageSuccess"
            :on-remove="handleQuestionImageRemove"
            :before-upload="beforeUpload"
            accept="image/*"
            multiple
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showQuestionDialog = false">取消</el-button>
        <el-button type="primary" @click="submitQuestion">提交</el-button>
      </template>
    </el-dialog>
    <!-- 登录 / 注册对话框 -->
    <el-dialog v-model="showAuthDialog" :title="isLoginMode ? '登录' : '注册'" width="400px">
      <el-form :model="authForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="authForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="authForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAuthDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAuth">
          {{ isLoginMode ? '登录' : '注册' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Plus, Refresh, User, Clock, ChatDotRound } from '@element-plus/icons-vue'
import api from '../api/request'
import { getCurrentUser, setCurrentUser, clearCurrentUser } from '../utils/auth'

const router = useRouter()
const questions = ref([])
const loading = ref(false)
const showQuestionDialog = ref(false)
const questionForm = ref({
  title: '',
  content: '',
  images: '',
  isAnonymous: false,
  creatorId: null
})
const searchKeyword = ref('')
const filterType = ref('')
const sortType = ref('time')
const questionImageList = ref([])
const uploadUrl = ref('http://localhost:8080/api/files/upload')
const uploadHeaders = ref({})

const currentUser = ref(null)
const showAuthDialog = ref(false)
const isLoginMode = ref(true)
const authForm = ref({
  username: '',
  password: ''
})

// 搜索防抖
let searchTimer = null
const handleSearchInput = () => {
  if (searchTimer) {
    clearTimeout(searchTimer)
  }
  searchTimer = setTimeout(() => {
    if (!searchKeyword.value.trim()) {
      loadQuestions()
    }
  }, 500)
}

// 筛选和排序后的帖子列表
const displayedQuestions = computed(() => {
  let result = [...questions.value]
  
  // 筛选
  if (filterType.value === 'my' && currentUser.value) {
    result = result.filter(q => q.creatorId === currentUser.value.userId)
  } else if (filterType.value === 'anonymous') {
    result = result.filter(q => q.isAnonymous)
  }
  
  // 排序
  if (sortType.value === 'time') {
    result.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  } else if (sortType.value === 'answers') {
    result.sort((a, b) => (b.answerCount || 0) - (a.answerCount || 0))
  }
  
  return result
})

const loadQuestions = async () => {
  loading.value = true
  try {
    const response = await api.get('/questions')
    questions.value = response.data
  } catch (error) {
    ElMessage.error('加载问题列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadQuestions()
    return
  }
  loading.value = true
  try {
    const response = await api.get(`/questions/search?keyword=${encodeURIComponent(searchKeyword.value)}`)
    questions.value = response.data
    if (questions.value.length === 0) {
      ElMessage.info('没有找到相关帖子')
    }
  } catch (error) {
    ElMessage.error('搜索失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  // 筛选逻辑在computed中处理
}

const handleSortChange = () => {
  // 排序逻辑在computed中处理
}

const goToProfile = () => {
  if (currentUser.value) {
    router.push(`/user/${currentUser.value.userId}`)
  }
}

const onAskQuestion = () => {
  if (!currentUser.value) {
    ElMessage.warning('请先登录后再提问')
    openAuthDialog(true)
    return
  }
  showQuestionDialog.value = true
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt15M = file.size / 1024 / 1024 < 15

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt15M) {
    ElMessage.error('图片大小不能超过 15MB!')
    return false
  }
  return true
}

const handleQuestionImageSuccess = (response) => {
  if (response.url) {
    const imageUrls = questionForm.value.images 
      ? questionForm.value.images.split(',').filter(url => url.trim())
      : []
    imageUrls.push(response.url)
    questionForm.value.images = imageUrls.join(',')
  }
}

const handleQuestionImageRemove = (file) => {
  const imageUrls = questionForm.value.images 
    ? questionForm.value.images.split(',').filter(url => url.trim())
    : []
  const urlToRemove = file.response?.url || file.url
  const filteredUrls = imageUrls.filter(url => !url.includes(urlToRemove.split('/').pop()))
  questionForm.value.images = filteredUrls.join(',')
}

const submitQuestion = async () => {
  if (!questionForm.value.title || !questionForm.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }

  if (!currentUser.value) {
    ElMessage.warning('请先登录后再提问')
    openAuthDialog(true)
    return
  }

  questionForm.value.creatorId = currentUser.value.userId
  
  try {
    await api.post('/questions', questionForm.value)
    ElMessage.success('提问成功！')
    showQuestionDialog.value = false
    questionForm.value = { title: '', content: '', images: '', isAnonymous: false, creatorId: null }
    questionImageList.value = []
    loadQuestions()
  } catch (error) {
    ElMessage.error('提问失败')
    console.error(error)
  }
}

const goToDetail = (questionId) => {
  router.push(`/question/${questionId}`)
}

const deleteQuestion = async (id) => {
  try {
    await api.delete(`/questions/${id}`)
    ElMessage.success('删除成功')
    loadQuestions()
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  }
}

const openAuthDialog = (loginMode) => {
  isLoginMode.value = loginMode
  showAuthDialog.value = true
}

const submitAuth = async () => {
  if (!authForm.value.username || !authForm.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  const path = isLoginMode.value ? '/users/login' : '/users/register'
  try {
    const res = await api.post(path, {
      username: authForm.value.username,
      password: authForm.value.password
    })
    setCurrentUser(res.data)
    currentUser.value = res.data
    ElMessage.success(isLoginMode.value ? '登录成功' : '注册成功')
    showAuthDialog.value = false
    loadQuestions()
  } catch (error) {
    const msg = error.response?.data?.error || (isLoginMode.value ? '登录失败' : '注册失败')
    ElMessage.error(msg)
    console.error(error)
  }
}

const logout = () => {
  clearCurrentUser()
  currentUser.value = null
  ElMessage.success('已退出登录')
  loadQuestions()
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

const getImageList = (images) => {
  if (!images) return []
  return images.split(',').filter(url => url.trim())
}

const previewImage = (url) => {
  window.open(url, '_blank')
}

onMounted(() => {
  currentUser.value = getCurrentUser()
  loadQuestions()
})
</script>

<style scoped>
.home-view {
  max-width: 1000px;
  margin: 0 auto;
  animation: fadeIn 0.5s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.header-actions {
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  padding: 20px 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.header-actions .left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-actions .left .el-button {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  border: none;
  padding: 14px 28px;
  font-size: 15px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(33, 150, 243, 0.4);
  transition: all 0.3s ease;
  border-radius: 25px;
  letter-spacing: 0.5px;
}

.header-actions .left .el-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(33, 150, 243, 0.5);
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
}

.header-actions .right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.welcome-text {
  font-size: 15px;
  margin-right: 4px;
  color: #333;
  font-weight: 500;
}

.header-actions .right .el-button {
  color: #2196f3;
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.header-actions .right .el-button:hover {
  background: rgba(33, 150, 243, 0.1);
  color: #1976d2;
}

.filter-card {
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.filter-card :deep(.el-card__body) {
  padding: 20px;
}

.filter-row {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
}

.search-section {
  flex: 1;
  min-width: 300px;
}

.filter-section {
  display: flex;
  gap: 12px;
}

.filter-section .el-select {
  width: 140px;
}

.search-section :deep(.el-input__wrapper) {
  border-radius: 25px 0 0 25px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}

.search-section :deep(.el-input-group__append) {
  border-radius: 0 25px 25px 0;
}

.search-section :deep(.el-input-group__append .el-button) {
  border-radius: 0 25px 25px 0;
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  border: none;
  padding: 0 24px;
  font-weight: 600;
}

.loading-container {
  margin-bottom: 24px;
}

.question-card {
  margin-bottom: 28px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  background: white;
  position: relative;
}

.question-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.question-card:hover::before {
  opacity: 1;
}

.question-card:hover {
  transform: translateY(-6px) scale(1.01);
  box-shadow: 0 12px 32px rgba(33, 150, 243, 0.15);
}

.question-card :deep(.el-card__body) {
  padding: 24px;
}

.question-card h3 {
  margin-top: 0;
  margin-bottom: 12px;
  color: #1976d2;
  font-size: 22px;
  font-weight: 600;
  line-height: 1.5;
  transition: color 0.3s ease;
}

.question-card:hover h3 {
  color: #1565c0;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 15px;
}

.question-header .el-button {
  flex-shrink: 0;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.question-header .el-button--danger {
  background: #ff6b6b;
  border-color: #ff6b6b;
}

.question-header .el-button--danger:hover {
  background: #ff5252;
  border-color: #ff5252;
  transform: scale(1.05);
}

.question-content {
  color: #555;
  margin: 12px 0;
  line-height: 1.7;
  font-size: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.question-images {
  margin: 15px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.question-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.question-image:hover {
  transform: scale(1.08);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.question-meta {
  font-size: 13px;
  color: #888;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: rgba(33, 150, 243, 0.1);
  border-radius: 12px;
  color: #1976d2;
  font-weight: 500;
}

.meta-item .el-icon {
  font-size: 14px;
}

.answer-count {
  background: rgba(76, 175, 80, 0.1);
  color: #4caf50;
  font-weight: 600;
}

.anonymous-tag {
  padding: 6px 12px;
  background: rgba(255, 152, 0, 0.2);
  border-radius: 12px;
  color: #ff9800;
  font-weight: 600;
  font-size: 12px;
}

/* 空状态优化 */
:deep(.el-empty) {
  padding: 60px 20px;
}

:deep(.el-empty__description) {
  color: #999;
  font-size: 15px;
}

/* 对话框优化 */
:deep(.el-dialog) {
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

:deep(.el-dialog__header) {
  padding: 24px 28px;
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  border-radius: 16px 16px 0 0;
  margin: 0;
}

:deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 600;
  color: white;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
  font-size: 20px;
}

:deep(.el-dialog__body) {
  padding: 28px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #667eea inset;
}

:deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 1px #667eea inset;
}

:deep(.el-textarea__inner) {
  border-radius: 8px;
  transition: all 0.3s;
}

:deep(.el-textarea__inner:hover) {
  border-color: #2196f3;
}

:deep(.el-textarea__inner:focus) {
  border-color: #2196f3;
}

:deep(.el-dialog__footer) {
  padding: 20px 28px;
  border-top: 1px solid #f0f0f0;
}

:deep(.el-dialog__footer .el-button) {
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 500;
}

:deep(.el-dialog__footer .el-button--primary) {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  border: none;
  border-radius: 8px;
  padding: 10px 28px;
  font-weight: 500;
  transition: all 0.3s ease;
}

:deep(.el-dialog__footer .el-button--primary):hover {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.4);
}

/* 响应式 */
@media (max-width: 768px) {
  .header-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header-actions .left {
    width: 100%;
    justify-content: space-between;
  }
  
  .filter-row {
    flex-direction: column;
  }
  
  .search-section {
    width: 100%;
  }
  
  .filter-section {
    width: 100%;
    justify-content: space-between;
  }
  
  .filter-section .el-select {
    flex: 1;
  }
  
  .question-card :deep(.el-card__body) {
    padding: 16px;
  }
  
  .question-card h3 {
    font-size: 18px;
  }
  
  .question-image {
    max-width: 150px;
    max-height: 150px;
  }
}
</style>
