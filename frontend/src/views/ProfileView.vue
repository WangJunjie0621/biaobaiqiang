<template>
  <div class="profile-view">
    <el-button 
      @click="$router.push('/')" 
      class="back-button"
      :icon="ArrowLeft"
    >
      返回首页
    </el-button>
    
    <el-card v-if="userInfo" class="user-info-card">
      <div class="user-header">
        <div class="user-avatar-wrapper">
          <el-avatar 
            :size="120" 
            :src="userInfo.avatar ? 'http://localhost:8080' + userInfo.avatar : ''"
            :style="{ backgroundColor: userInfo.avatar ? 'transparent' : '#2196f3' }"
          >
            {{ getAvatarText() }}
          </el-avatar>
          <el-button
            v-if="isCurrentUser"
            class="edit-avatar-btn"
            :icon="Camera"
            circle
            @click="triggerAvatarUpload"
          />
        </div>
        <div class="user-details">
          <div class="name-row">
            <h2>{{ userInfo.nickname || userInfo.username }}</h2>
            <el-button
              v-if="isCurrentUser"
              type="primary"
              :icon="Edit"
              @click="showEditDialog = true"
            >
              编辑资料
            </el-button>
          </div>
          <p v-if="userInfo.nickname" class="username">@{{ userInfo.username }}</p>
          <p v-if="userInfo.bio" class="user-bio">{{ userInfo.bio }}</p>
          <p v-if="userInfo.email" class="user-email">
            <el-icon><Message /></el-icon>
            {{ userInfo.email }}
          </p>
          <p class="user-id">ID: {{ userInfo.userId }}</p>
        </div>
      </div>
      <div class="user-stats">
        <div class="stat-item">
          <span class="stat-value">{{ userQuestions.length }}</span>
          <span class="stat-label">帖子</span>
        </div>
      </div>
    </el-card>
    
    <!-- 隐藏的头像上传 -->
    <input
      ref="avatarInput"
      type="file"
      accept="image/*"
      style="display: none"
      @change="handleAvatarChange"
    />
    
    <el-card class="user-questions-card">
      <template #header>
        <span>{{ isCurrentUser ? '我的帖子' : 'TA的帖子' }} ({{ userQuestions.length }})</span>
      </template>
      
      <el-card
        v-for="question in userQuestions"
        :key="question.id"
        class="question-card"
        @click="goToDetail(question.id)"
      >
        <div class="question-header">
          <h3>{{ question.title }}</h3>
          <el-button
            v-if="isCurrentUser"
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
          />
        </div>
        <div class="question-meta">
          <span v-if="question.isAnonymous" class="anonymous-tag">匿名</span>
          <span>发布时间：{{ formatTime(question.createTime) }}</span>
          <span>回答数：{{ question.answerCount || 0 }}</span>
        </div>
      </el-card>
      
      <el-empty v-if="userQuestions.length === 0" description="还没有发过帖子，快去发帖吧！" />
    </el-card>
    
    <!-- 编辑资料对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑资料" width="600px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input
            v-model="editForm.bio"
            type="textarea"
            :rows="4"
            placeholder="介绍一下自己吧..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveUserInfo" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Camera, Message } from '@element-plus/icons-vue'
import api from '../api/request'
import { getCurrentUser } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const userInfo = ref(null)
const userQuestions = ref([])
const showEditDialog = ref(false)
const saving = ref(false)
const avatarInput = ref(null)

const editForm = ref({
  nickname: '',
  bio: '',
  email: ''
})

const currentUser = computed(() => getCurrentUser())
const isCurrentUser = computed(() => {
  return currentUser.value && currentUser.value.userId === Number(route.params.id)
})

const getAvatarText = () => {
  if (userInfo.value?.avatar) return ''
  const name = userInfo.value?.nickname || userInfo.value?.username || 'U'
  return name.charAt(0).toUpperCase()
}

const loadUserProfile = async () => {
  const userId = route.params.id
  try {
    // 加载用户信息
    const userResponse = await api.get(`/users/${userId}`)
    userInfo.value = userResponse.data
    
    // 初始化编辑表单
    editForm.value = {
      nickname: userInfo.value.nickname || '',
      bio: userInfo.value.bio || '',
      email: userInfo.value.email || ''
    }
    
    // 加载用户的帖子
    const questionsResponse = await api.get(`/questions/user/${userId}`)
    userQuestions.value = questionsResponse.data
  } catch (error) {
    ElMessage.error('加载用户信息失败')
    console.error(error)
  }
}

const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const handleAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件')
    return
  }

  // 验证文件大小（15MB）
  if (file.size / 1024 / 1024 > 15) {
    ElMessage.error('图片大小不能超过 15MB')
    return
  }

  try {
    // 上传头像
    const formData = new FormData()
    formData.append('file', file)
    
    const uploadResponse = await api.post('/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (uploadResponse.data.url) {
      // 更新用户头像
      await api.put(`/users/${userInfo.value.userId}`, {
        avatar: uploadResponse.data.url
      })
      
      ElMessage.success('头像上传成功')
      loadUserProfile() // 重新加载用户信息
    }
  } catch (error) {
    ElMessage.error('头像上传失败')
    console.error(error)
  } finally {
    // 清空input，以便可以重复选择同一文件
    if (avatarInput.value) {
      avatarInput.value.value = ''
    }
  }
}

const saveUserInfo = async () => {
  saving.value = true
  try {
    await api.put(`/users/${userInfo.value.userId}`, editForm.value)
    ElMessage.success('保存成功')
    showEditDialog.value = false
    loadUserProfile() // 重新加载用户信息
  } catch (error) {
    ElMessage.error('保存失败')
    console.error(error)
  } finally {
    saving.value = false
  }
}

const deleteQuestion = async (id) => {
  try {
    await api.delete(`/questions/${id}`)
    ElMessage.success('删除成功')
    loadUserProfile()
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  }
}

const goToDetail = (questionId) => {
  router.push(`/question/${questionId}`)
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
  loadUserProfile()
})
</script>

<style scoped>
.profile-view {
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

.back-button {
  margin-bottom: 24px;
  border-radius: 25px;
  padding: 12px 24px;
  background: #fff;
  border: 2px solid #2196f3;
  color: #2196f3;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(33, 150, 243, 0.2);
}

.back-button:hover {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  color: white;
  border-color: #1976d2;
  transform: translateX(-5px);
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.4);
}

.user-info-card {
  margin-bottom: 28px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
}

.user-info-card :deep(.el-card__body) {
  padding: 32px;
}

.user-header {
  display: flex;
  align-items: flex-start;
  gap: 32px;
  margin-bottom: 24px;
}

.user-avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.user-avatar-wrapper .el-avatar {
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.edit-avatar-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  background: #2196f3;
  border: 3px solid white;
  color: white;
  width: 36px;
  height: 36px;
  padding: 0;
}

.edit-avatar-btn:hover {
  background: #1976d2;
  transform: scale(1.1);
}

.user-details {
  flex: 1;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.user-details h2 {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  color: #1976d2;
}

.username {
  margin: 4px 0 12px 0;
  color: #666;
  font-size: 15px;
  font-weight: 500;
}

.user-bio {
  margin: 12px 0;
  color: #555;
  font-size: 15px;
  line-height: 1.6;
  max-width: 600px;
}

.user-email {
  margin: 8px 0;
  color: #666;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.user-id {
  margin: 12px 0 0 0;
  color: #999;
  font-size: 13px;
}

.user-stats {
  display: flex;
  gap: 32px;
  padding-top: 24px;
  border-top: 2px solid rgba(255, 255, 255, 0.5);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1976d2;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.user-questions-card {
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.user-questions-card :deep(.el-card__header) {
  padding: 20px 24px;
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border-bottom: 2px solid #2196f3;
  font-weight: 600;
  font-size: 17px;
  color: #1976d2;
}

.user-questions-card :deep(.el-card__body) {
  padding: 24px;
}

.question-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.question-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.question-card :deep(.el-card__body) {
  padding: 20px;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 15px;
}

.question-card h3 {
  margin: 0;
  color: #1976d2;
  font-size: 20px;
  font-weight: 600;
  flex: 1;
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
  gap: 15px;
  align-items: center;
}

.anonymous-tag {
  padding: 4px 12px;
  background: rgba(255, 152, 0, 0.2);
  border-radius: 12px;
  color: #ff9800;
  font-weight: 600;
  font-size: 12px;
}

.question-meta span:not(.anonymous-tag) {
  padding: 4px 12px;
  background: rgba(33, 150, 243, 0.1);
  border-radius: 12px;
  color: #1976d2;
  font-weight: 500;
}

/* 对话框样式 */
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
  box-shadow: 0 0 0 1px #2196f3 inset;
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
  .user-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .name-row {
    justify-content: center;
  }
  
  .user-bio {
    max-width: 100%;
  }
  
  .user-stats {
    justify-content: center;
  }
}
</style>
