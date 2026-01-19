<template>
  <div class="detail-view">
    <el-button 
      @click="$router.push('/')" 
      class="back-button"
      :icon="'ArrowLeft'"
    >
      返回首页
    </el-button>
    
    <el-card v-if="question" class="question-card">
      <div class="question-title-row">
        <h2>{{ question.title }}</h2>
        <el-button
          v-if="currentUser && currentUser.userId === question.creatorId"
          type="danger"
          size="small"
          @click="deleteQuestion"
        >
          删除问题
        </el-button>
      </div>
      <p class="question-content">{{ question.content }}</p>
      <div v-if="question.images" class="question-images">
        <img 
          v-for="(img, index) in getImageList(question.images)" 
          :key="index"
          :src="'http://localhost:8080' + img"
          @click="previewImage('http://localhost:8080' + img)"
          class="question-image"
        />
      </div>
      <div class="question-meta">
        <span v-if="question.isAnonymous" class="anonymous-tag">匿名</span>
        <span>提问者：{{ creatorUsername }}</span>
        <span>提问时间：{{ formatTime(question.createTime) }}</span>
      </div>
    </el-card>
    
    <el-card class="answers-section">
      <template #header>
        <span>回答 ({{ answers.length }})</span>
      </template>
      
      <div v-for="answer in answers" :key="answer.id" class="answer-item">
        <p class="answer-content">{{ answer.content }}</p>
        <div v-if="answer.images" class="answer-images">
          <img 
            v-for="(img, index) in getImageList(answer.images)" 
            :key="index"
            :src="'http://localhost:8080' + img"
            @click="previewImage('http://localhost:8080' + img)"
            class="answer-image"
          />
        </div>
        <div class="answer-footer">
          <div class="answer-meta">
            <span v-if="answer.isAnonymous" class="anonymous-tag">匿名</span>
            <span class="answer-creator">回答者：{{ answer.creatorUsername }}</span>
            <span class="answer-time">{{ formatTime(answer.createTime) }}</span>
          </div>
          <div class="answer-actions">
            <el-button 
              :type="answer.isLiked ? 'success' : 'primary'"
              size="small" 
              @click="toggleLike(answer.id)"
            >
              {{ answer.isLiked ? '已点赞' : '点赞' }} ({{ answer.likeCount }})
            </el-button>
            <el-button
              v-if="currentUser && currentUser.userId === answer.creatorId"
              type="danger"
              size="small"
              @click="deleteAnswer(answer.id)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-if="answers.length === 0" description="暂无回答，快来回答吧！" />
    </el-card>
    
    <el-card class="answer-form-card">
      <h3>写下你的回答</h3>
      <el-input 
        v-model="answerContent" 
        type="textarea" 
        :rows="6"
        placeholder="请输入你的回答..." 
      />
      <div style="margin-top: 10px;">
        <el-checkbox v-model="answerIsAnonymous">匿名回复</el-checkbox>
      </div>
      <div style="margin-top: 10px;">
        <el-upload
          :action="uploadUrl"
          :headers="uploadHeaders"
          list-type="picture-card"
          :file-list="answerImageList"
          :on-success="handleAnswerImageSuccess"
          :on-remove="handleAnswerImageRemove"
          :before-upload="beforeUpload"
          accept="image/*"
          multiple
        >
          <el-icon><Plus /></el-icon>
        </el-upload>
      </div>
      <el-button 
        type="primary" 
        style="margin-top: 10px" 
        @click="submitAnswer"
        :loading="submitting"
      >
        提交回答
      </el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
// Plus 图标已全局注册
import api from '../api/request'
import { getCurrentUser } from '../utils/auth'

const route = useRoute()
const question = ref(null)
const creatorUsername = ref('')
const questionIsAnonymous = ref(false)
const answers = ref([])
const answerContent = ref('')
const answerImages = ref('')
const answerIsAnonymous = ref(false)
const answerImageList = ref([])
const submitting = ref(false)
const currentUser = ref(null)
const uploadUrl = ref('http://localhost:8080/api/files/upload')
const uploadHeaders = ref({})

const loadQuestionDetail = async () => {
  const questionId = route.params.id
  const userId = currentUser.value ? currentUser.value.userId : null
  try {
    const url = userId ? `/questions/${questionId}?userId=${userId}` : `/questions/${questionId}`
    const response = await api.get(url)
    question.value = response.data.question
    creatorUsername.value = response.data.creatorUsername || '未知用户'
    questionIsAnonymous.value = question.value.isAnonymous || false
    answers.value = response.data.answers
  } catch (error) {
    ElMessage.error('加载问题详情失败')
    console.error(error)
  }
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

const handleAnswerImageSuccess = (response) => {
  if (response.url) {
    const imageUrls = answerImages.value 
      ? answerImages.value.split(',').filter(url => url.trim())
      : []
    imageUrls.push(response.url)
    answerImages.value = imageUrls.join(',')
  }
}

const handleAnswerImageRemove = (file) => {
  const imageUrls = answerImages.value 
    ? answerImages.value.split(',').filter(url => url.trim())
    : []
  const urlToRemove = file.response?.url || file.url
  const filteredUrls = imageUrls.filter(url => !url.includes(urlToRemove.split('/').pop()))
  answerImages.value = filteredUrls.join(',')
}

const submitAnswer = async () => {
  if (!answerContent.value.trim()) {
    ElMessage.warning('请输入回答内容')
    return
  }

  const user = getCurrentUser()
  if (!user) {
    ElMessage.warning('请先在首页登录后再回答')
    return
  }
  
  submitting.value = true
  try {
    await api.post('/answers', {
      content: answerContent.value,
      images: answerImages.value,
      isAnonymous: answerIsAnonymous.value,
      questionId: question.value.id,
      creatorId: user.userId
    })
    ElMessage.success('回答提交成功！')
    answerContent.value = ''
    answerImages.value = ''
    answerIsAnonymous.value = false
    answerImageList.value = []
    loadQuestionDetail() // 重新加载回答列表
  } catch (error) {
    ElMessage.error('回答提交失败')
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const toggleLike = async (answerId) => {
  if (!currentUser.value) {
    ElMessage.warning('请先登录后再点赞')
    return
  }
  
  try {
    const response = await api.post(`/answers/${answerId}/like?userId=${currentUser.value.userId}`)
    // 更新本地答案的点赞数和状态
    const answer = answers.value.find(a => a.id === answerId)
    if (answer) {
      answer.likeCount = response.data.likeCount
      answer.isLiked = response.data.isLiked
    }
    ElMessage.success(answer.isLiked ? '点赞成功！' : '已取消点赞')
  } catch (error) {
    ElMessage.error('操作失败')
    console.error(error)
  }
}

const deleteAnswer = async (answerId) => {
  try {
    await api.delete(`/answers/${answerId}`)
    ElMessage.success('删除成功')
    loadQuestionDetail()
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  }
}

const deleteQuestion = async () => {
  try {
    await api.delete(`/questions/${question.value.id}`)
    ElMessage.success('问题已删除')
    // 删除后返回首页
    window.location.href = '/'
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  }
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN')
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
  loadQuestionDetail()
})
</script>

<style scoped>
.detail-view {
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

.detail-view .el-button {
  border-radius: 8px;
  font-weight: 500;
}

.question-card {
  margin-bottom: 28px;
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  background: white;
  position: relative;
  overflow: hidden;
}

.question-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
}

.question-card :deep(.el-card__body) {
  padding: 28px;
}

.question-title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
  gap: 15px;
}

.question-title-row .el-button--danger {
  background: #ff6b6b;
  border-color: #ff6b6b;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.question-title-row .el-button--danger:hover {
  background: #ff5252;
  border-color: #ff5252;
  transform: scale(1.05);
}

.question-card h2 {
  margin: 0;
  color: #1976d2;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.5;
  flex: 1;
  transition: color 0.3s ease;
}

.question-card:hover h2 {
  color: #1565c0;
}

.question-content {
  color: #444;
  line-height: 1.8;
  margin: 16px 0;
  font-size: 16px;
}

.question-images {
  margin: 20px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.question-image {
  max-width: 300px;
  max-height: 300px;
  object-fit: cover;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.question-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.question-meta {
  font-size: 13px;
  color: #888;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.question-meta span {
  padding: 6px 14px;
  background: rgba(33, 150, 243, 0.1);
  border-radius: 15px;
  color: #1976d2;
  font-weight: 500;
  font-size: 13px;
}

.question-meta span:before {
  display: none;
}

.answers-section {
  margin-bottom: 28px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  background: white;
  overflow: hidden;
}

.answers-section :deep(.el-card__header) {
  padding: 20px 24px;
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border-bottom: 2px solid #2196f3;
  font-weight: 600;
  font-size: 17px;
  color: #1976d2;
}

.answers-section :deep(.el-card__body) {
  padding: 24px;
}

.answer-item {
  padding: 24px 0;
  border-bottom: 1px solid #e3f2fd;
  transition: all 0.3s ease;
  position: relative;
  padding-left: 16px;
  border-left: 3px solid transparent;
}

.answer-item:hover {
  background: linear-gradient(90deg, rgba(33, 150, 243, 0.05) 0%, transparent 100%);
  border-left-color: #2196f3;
  padding-left: 20px;
  transform: translateX(4px);
}

.answer-item:last-child {
  border-bottom: none;
}

.answer-content {
  color: #333;
  line-height: 1.8;
  margin-bottom: 12px;
  font-size: 15px;
}

.answer-images {
  margin: 12px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.answer-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.answer-image:hover {
  transform: scale(1.08);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.answer-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.answer-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.answer-creator {
  font-size: 13px;
  color: #1976d2;
  font-weight: 500;
  padding: 6px 14px;
  background: rgba(33, 150, 243, 0.1);
  border-radius: 15px;
  display: inline-block;
}

.answer-time {
  font-size: 13px;
  color: #1976d2;
  font-weight: 500;
  padding: 6px 14px;
  background: rgba(33, 150, 243, 0.1);
  border-radius: 15px;
  display: inline-block;
}

.anonymous-tag {
  padding: 6px 14px;
  background: rgba(255, 152, 0, 0.2);
  border-radius: 15px;
  color: #ff9800;
  font-weight: 600;
  font-size: 12px;
  display: inline-block;
}

.answer-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.answer-actions .el-button {
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.answer-actions .el-button--danger {
  background: #ff6b6b;
  border-color: #ff6b6b;
}

.answer-actions .el-button--danger:hover {
  background: #ff5252;
  border-color: #ff5252;
  transform: scale(1.05);
}

.answer-actions .el-button--success {
  background: #51cf66;
  border-color: #51cf66;
}

.answer-actions .el-button--success:hover {
  background: #40c057;
  border-color: #40c057;
}

.answer-form-card {
  margin-top: 28px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  background: white;
  border: 2px solid rgba(33, 150, 243, 0.1);
}

.answer-form-card :deep(.el-card__body) {
  padding: 24px;
}

.answer-form-card h3 {
  margin: 0 0 24px 0;
  font-size: 20px;
  font-weight: 700;
  color: #1976d2;
  padding-bottom: 16px;
  border-bottom: 3px solid #2196f3;
  position: relative;
}

.answer-form-card h3::after {
  content: '';
  position: absolute;
  bottom: -3px;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  border-radius: 2px;
}

.answer-form-card .el-button {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  border: none;
  padding: 14px 32px;
  font-weight: 600;
  font-size: 15px;
  border-radius: 25px;
  box-shadow: 0 4px 15px rgba(33, 150, 243, 0.4);
  transition: all 0.3s ease;
  letter-spacing: 0.5px;
}

.answer-form-card .el-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(33, 150, 243, 0.5);
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
}

/* 上传组件优化 */
:deep(.el-upload--picture-card) {
  border-radius: 8px;
  border: 2px dashed #d9d9d9;
  transition: all 0.3s;
}

:deep(.el-upload--picture-card):hover {
  border-color: #2196f3;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  border-radius: 8px;
}

/* 响应式 */
@media (max-width: 768px) {
  .question-card :deep(.el-card__body) {
    padding: 16px;
  }
  
  .question-card h2 {
    font-size: 20px;
  }
  
  .question-image {
    max-width: 100%;
    max-height: 250px;
  }
  
  .answer-image {
    max-width: 150px;
    max-height: 150px;
  }
  
  .answer-footer {
    flex-direction: column;
    align-items: stretch;
  }
  
  .answer-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>


