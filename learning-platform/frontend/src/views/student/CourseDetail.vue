<template>
  <div class="course-detail">
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
    
    <div v-else>
      <!-- 课程头部信息 -->
      <div class="course-header">
        <el-row :gutter="30">
          <el-col :md="16">
            <div class="course-info">
              <h1 class="course-title">{{ course.name }}</h1>
              <div class="course-meta">
                <span class="meta-item">
                  <i class="el-icon-user"></i>
                  <span>讲师: {{ course.teacherName }}</span>
                </span>
                <span class="meta-item">
                  <i class="el-icon-collection-tag"></i>
                  <span>分类: {{ course.categoryName }}</span>
                </span>
                <span class="meta-item">
                  <i class="el-icon-star-on"></i>
                  <span>难度: {{ getDifficultyText(course.difficulty) }}</span>
                </span>
                <span class="meta-item">
                  <i class="el-icon-user"></i>
                  <span>{{ course.enrollCount }}人学习</span>
                </span>
              </div>
              <div class="course-description">{{ course.description }}</div>
            </div>
          </el-col>
          <el-col :md="8">
            <div class="course-action">
              <el-card class="action-card">
                <div class="course-cover">
                  <img :src="course.cover || '/learn-image/3.jpg'" :alt="course.name">
                </div>
                <div class="action-buttons">
                  <el-button type="primary" size="large" @click="handlePrimaryAction">
                    {{ isEnrolled ? '开始学习' : '报名课程' }}
                  </el-button>
                  <el-button size="large" @click="collectCourse">{{ isCollected ? '取消收藏' : '收藏课程' }}</el-button>
                  <el-button size="large" @click="showMessageDialog = true">给老师发消息</el-button>
                </div>
              </el-card>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 课程内容 -->
      <div class="course-content">
        <el-tabs class="custom-tabs">
          <el-tab-pane label="课程大纲">
            <div class="outline-container">
              <el-collapse v-model="activeChapters">
                <el-collapse-item v-for="chapter in course.chapters" :key="chapter.id" :name="chapter.id">
                  <template #title>
                    <div class="chapter-title">
                      <span>{{ chapter.title }}</span>
                      <span class="chapter-sections">{{ chapter.sections.length }}节</span>
                    </div>
                  </template>
                  <ul class="section-list">
                    <li v-for="section in chapter.sections" :key="section.id" class="section-item">
                      <div class="section-info" @click="goToLearning(section.id)">
                        <i class="el-icon-video-play"></i>
                        <span class="section-title">{{ section.title }}</span>
                        <span class="section-duration">{{ formatDuration(section.duration) }}</span>
                      </div>
                    </li>
                  </ul>
                </el-collapse-item>
              </el-collapse>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="课程评价">
            <div class="review-container">
              <div class="review-stats">
                <div class="stats-box">
                  <div class="rating-score">4.8</div>
                  <div class="rating-stars">
                    <i class="el-icon-star-on"></i>
                    <i class="el-icon-star-on"></i>
                    <i class="el-icon-star-on"></i>
                    <i class="el-icon-star-on"></i>
                    <i class="el-icon-star-on"></i>
                  </div>
                  <div class="rating-count">128人评价</div>
                </div>
              </div>
              
              <div class="review-list">
                <div class="review-item" v-for="(review, index) in reviews" :key="index">
                  <div class="review-header">
                    <div class="reviewer-info">
                      <el-avatar :size="40" :src="review.avatar"></el-avatar>
                      <div class="reviewer-meta">
                        <div class="reviewer-name">{{ review.username }}</div>
                        <div class="review-time">{{ review.time }}</div>
                      </div>
                    </div>
                    <div class="reviewer-rating">
                      <i class="el-icon-star-on" v-for="i in review.rating" :key="i"></i>
                    </div>
                  </div>
                  <div class="review-content">{{ review.content }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="讨论区">
            <div class="discussion-container">
              <div class="discussion-list">
                <div class="empty-tip" v-if="discussions.length === 0">
                  <el-empty description="暂无讨论"></el-empty>
                </div>
                <div class="discussion-item" v-for="discussion in discussions" :key="discussion.id">
                  <div class="discussion-header">
                    <div class="poster-info">
                      <el-avatar :size="40" :src="discussion.avatar"></el-avatar>
                      <div class="poster-meta">
                        <div class="poster-name">{{ discussion.username }}</div>
                        <div class="post-time">{{ discussion.time }}</div>
                      </div>
                    </div>
                  </div>
                  <div class="discussion-title">{{ discussion.title }}</div>
                  <div class="discussion-content">{{ discussion.content }}</div>
                  <div class="discussion-actions">
                    <span class="action-item">
                      <i class="el-icon-view"></i>
                      <span>{{ discussion.viewCount }}</span>
                    </span>
                    <span class="action-item">
                      <i class="el-icon-chat-dot-round"></i>
                      <span>{{ discussion.commentCount }}</span>
                    </span>
                  </div>
                </div>
              </div>
              
              <div class="post-discussion">
                <el-button type="primary" @click="showPostDialog = true">发表讨论</el-button>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
    
    <!-- 发表讨论对话框 -->
    <el-dialog
      title="发表讨论"
      v-model="showPostDialog"
      width="600px"
    >
      <el-form :model="postForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="postForm.title" placeholder="请输入讨论标题"></el-input>
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入讨论内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPostDialog = false">取消</el-button>
          <el-button type="primary" @click="submitPost">发布</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 给老师发消息对话框 -->
    <el-dialog
      title="给老师发消息"
      v-model="showMessageDialog"
      width="600px"
    >
      <el-input
        v-model="messageContent"
        type="textarea"
        :rows="6"
        placeholder="请输入要发送给老师的消息"
      ></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showMessageDialog = false">取消</el-button>
          <el-button type="primary" @click="sendMessageToTeacher">发送</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCourseOutline } from '@/api/courseOutline'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const courseId = route.params.id

// 状态
const loading = ref(true)
const isCollected = ref(false)
const isEnrolled = ref(false)

const activeChapters = ref([1])
const showPostDialog = ref(false)
const showMessageDialog = ref(false)

// 表单数据
const postForm = reactive({
  title: '',
  content: ''
})

// 发送消息内容
const messageContent = ref('')

// 课程数据（从后端加载真实课程大纲）
const course = ref({
  id: null,
  name: '',
  description: '',
  cover: '',
  teacherId: null,
  teacherName: '',
  categoryName: '',
  difficulty: 1,
  enrollCount: 0,
  chapters: []
})

const reviews = ref([
  {
    id: 1,
    username: '用户A',
    avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
    rating: 5,
    content: '非常棒的课程，老师讲解深入浅出，易于理解。学完后对JavaScript的理解更深入了。',
    time: '2023-04-15'
  },
  {
    id: 2,
    username: '用户B',
    avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
    rating: 4,
    content: '课程内容丰富，案例实用。希望能有更多的实战项目练习。',
    time: '2023-04-12'
  },
  {
    id: 3,
    username: '用户C',
    avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
    rating: 5,
    content: '讲解清晰，深入浅出，收获很大！',
    time: '2023-04-10'
  }
])

const discussions = ref([])

// 格式化时长
const formatDuration = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remainSeconds = seconds % 60
  return `${minutes}:${remainSeconds.toString().padStart(2, '0')}`
}

// 获取难度文本
const getDifficultyText = (level) => {
  switch (level) {
    case 1: return '初级'
    case 2: return '中级'
    case 3: return '高级'
    default: return '初级'
  }
}

// 开始学习
const startLearning = () => {
  // 跳转到第一个章节的第一个小节（基于真实大纲）
  if (course.value.chapters.length > 0 && (course.value.chapters[0].sections || []).length > 0) {
    const firstSectionId = course.value.chapters[0].sections[0].id
    router.push(`/learning/${courseId}/${firstSectionId}`)
  } else {
    ElMessage.warning('该课程尚未配置章节内容')
  }
}

// 报名课程
const enrollCourse = async () => {
  if (isEnrolled.value) {
    startLearning()
    return
  }

  if (course.value.chapters.length === 0 || !(course.value.chapters[0].sections || []).length) {
    ElMessage.warning('该课程尚未配置章节内容，无法报名')
    return
  }

  const firstSectionId = course.value.chapters[0].sections[0].id

  try {
    await request.post('/progress', {
      courseId,
      sectionId: firstSectionId,
      progress: 0,
      duration: 0
    })

    isEnrolled.value = true
    course.value.enrollCount = (course.value.enrollCount || 0) + 1
    ElMessage.success('报名成功，开始学习吧')
    startLearning()
  } catch (e) {
    console.error('报名课程失败', e)
    ElMessage.error('报名课程失败，请稍后重试')
  }
}

const handlePrimaryAction = () => {
  if (isEnrolled.value) {
    startLearning()
  } else {
    enrollCourse()
  }
}

// 收藏课程
const collectCourse = () => {
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '收藏成功' : '取消收藏成功')
}

// 跳转到学习页面
const goToLearning = (sectionId) => {
  router.push(`/learning/${courseId}/${sectionId}`)
}

// 加载课程讨论列表
const loadDiscussions = async () => {
  try {
    const res = await request.get('/posts', {
      params: {
        type: 1,
        courseId
      }
    })
    const list = res.data || []
    discussions.value = list.map(item => ({
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      time: item.createTime,
      viewCount: item.viewCount ?? 0,
      commentCount: item.commentCount ?? 0
    }))
  } catch (e) {
    console.error('加载课程讨论失败', e)
    ElMessage.error('加载课程讨论失败')
  }
}

// 提交讨论
const submitPost = async () => {
  if (!postForm.title.trim() || !postForm.content.trim()) {
    ElMessage.warning('标题和内容不能为空')
    return
  }

  try {
    const res = await request.post('/posts', {
      title: postForm.title,
      content: postForm.content,
      type: 1,
      courseId
    })
    const item = res.data
    const newPost = {
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      time: item.createTime,
      viewCount: item.viewCount ?? 0,
      commentCount: item.commentCount ?? 0
    }
    discussions.value.unshift(newPost)

    // 重置表单
    postForm.title = ''
    postForm.content = ''
    showPostDialog.value = false

    ElMessage.success('发表成功')
  } catch (e) {
    console.error('发表课程讨论失败', e)
    ElMessage.error('发表课程讨论失败，请稍后重试')
  }
}

// 从后端加载课程大纲
const loadCourseOutline = async () => {
  try {
    const res = await getCourseOutline(courseId)
    const data = res.data || {}

    course.value.id = data.id || null
    course.value.name = data.name || ''
    course.value.description = data.description || ''
    course.value.cover = data.cover || course.value.cover
    course.value.chapters = Array.isArray(data.chapters) ? data.chapters : []

    // 默认展开第一个章节
    if (course.value.chapters.length > 0) {
      activeChapters.value = [course.value.chapters[0].id]
    }
  } catch (e) {
    console.error('加载课程大纲失败', e)
    ElMessage.error('加载课程大纲失败')
  } finally {
    loading.value = false
  }
}

// 加载课程基本信息（获取 teacherId 等）
const loadCourseBaseInfo = async () => {
  try {
    const res = await request.get(`/courses/${courseId}`)
    const data = res.data || {}
    course.value.teacherId = data.teacherId || null
    course.value.teacherName = data.teacherName || course.value.teacherName
    course.value.categoryName = data.categoryName || course.value.categoryName
    course.value.enrollCount = data.enrollCount ?? course.value.enrollCount
  } catch (e) {
    console.error('加载课程基本信息失败', e)
  }
}

// 检查当前用户是否已报名该课程
const checkEnrollment = async () => {
  try {
    const res = await request.get(`/progress/course/${courseId}`)
    const list = res.data && res.data.items ? res.data.items : []
    isEnrolled.value = Array.isArray(list) && list.length > 0
  } catch (e) {
    console.error('检查课程报名状态失败', e)
  }
}

// 发送消息给老师
const sendMessageToTeacher = async () => {
  if (!messageContent.value.trim()) {
    ElMessage.warning('消息内容不能为空')
    return
  }
  if (!course.value.teacherId) {
    ElMessage.error('暂未获取到老师信息，无法发送消息')
    return
  }
  try {
    await request.post('/messages', {
      receiverId: course.value.teacherId,
      courseId,
      content: messageContent.value
    })
    messageContent.value = ''
    showMessageDialog.value = false
    ElMessage.success('消息已发送给老师')
  } catch (e) {
    console.error('发送消息给老师失败', e)
    ElMessage.error('发送消息失败，请稍后重试')
  }
}

// 生命周期钩子
onMounted(() => {
  loadCourseOutline()
  loadCourseBaseInfo()
  loadDiscussions()
  checkEnrollment()
})
</script>

<style lang="scss" scoped>
.course-detail {
  .loading-container {
    padding: 20px;
  }
  
  .course-header {
    margin-bottom: 30px;
    
    .course-info {
      .course-title {
        font-size: 28px;
        margin: 0 0 15px 0;
      }
      
      .course-meta {
        display: flex;
        flex-wrap: wrap;
        margin-bottom: 15px;
        
        .meta-item {
          display: flex;
          align-items: center;
          margin-right: 20px;
          margin-bottom: 10px;
          color: #666;
          
          i {
            margin-right: 5px;
          }
        }
      }
      
      .course-description {
        color: #666;
        line-height: 1.6;
      }
    }
    
    .course-action {
      .action-card {
        .course-cover {
          margin-bottom: 20px;
          
          img {
            width: 100%;
            border-radius: 4px;
          }
        }
        
        .action-buttons {
          display: flex;
          flex-direction: column;
          
          .el-button {
            margin-bottom: 10px;
            
            &:last-child {
              margin-bottom: 0;
            }
          }
        }
      }
    }
  }
  
  .course-content {
    background-color: #fff;
    border-radius: 4px;
    
    .custom-tabs {
      .outline-container {
        .chapter-title {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-weight: bold;
          
          .chapter-sections {
            font-size: 14px;
            color: #909399;
            font-weight: normal;
          }
        }
        
        .section-list {
          list-style: none;
          padding: 0;
          margin: 0;
          
          .section-item {
            padding: 12px 15px;
            border-bottom: 1px dashed #ebeef5;
            
            &:last-child {
              border-bottom: none;
            }
            
            .section-info {
              display: flex;
              align-items: center;
              cursor: pointer;
              
              i {
                color: #409EFF;
                margin-right: 10px;
              }
              
              .section-title {
                flex: 1;
              }
              
              .section-duration {
                color: #909399;
              }
              
              &:hover {
                color: #409EFF;
              }
            }
          }
        }
      }
      
      .review-container {
        .review-stats {
          display: flex;
          justify-content: center;
          margin-bottom: 30px;
          
          .stats-box {
            text-align: center;
            padding: 20px;
            background-color: #f8f9fa;
            border-radius: 4px;
            width: 200px;
            
            .rating-score {
              font-size: 36px;
              font-weight: bold;
              color: #F56C6C;
            }
            
            .rating-stars {
              color: #F56C6C;
              margin: 5px 0;
              
              i {
                margin: 0 2px;
              }
            }
            
            .rating-count {
              color: #909399;
            }
          }
        }
        
        .review-list {
          .review-item {
            margin-bottom: 20px;
            padding-bottom: 20px;
            border-bottom: 1px solid #ebeef5;
            
            &:last-child {
              border-bottom: none;
            }
            
            .review-header {
              display: flex;
              justify-content: space-between;
              margin-bottom: 10px;
              
              .reviewer-info {
                display: flex;
                align-items: center;
                
                .reviewer-meta {
                  margin-left: 10px;
                  
                  .reviewer-name {
                    font-weight: bold;
                  }
                  
                  .review-time {
                    font-size: 12px;
                    color: #909399;
                  }
                }
              }
              
              .reviewer-rating {
                color: #F56C6C;
              }
            }
            
            .review-content {
              color: #606266;
              line-height: 1.6;
            }
          }
        }
      }
      
      .discussion-container {
        .discussion-list {
          .discussion-item {
            margin-bottom: 20px;
            padding: 20px;
            background-color: #f8f9fa;
            border-radius: 4px;
            
            .discussion-header {
              display: flex;
              justify-content: space-between;
              margin-bottom: 10px;
              
              .poster-info {
                display: flex;
                align-items: center;
                
                .poster-meta {
                  margin-left: 10px;
                  
                  .poster-name {
                    font-weight: bold;
                  }
                  
                  .post-time {
                    font-size: 12px;
                    color: #909399;
                  }
                }
              }
            }
            
            .discussion-title {
              font-size: 16px;
              font-weight: bold;
              margin-bottom: 10px;
            }
            
            .discussion-content {
              color: #606266;
              line-height: 1.6;
              margin-bottom: 10px;
            }
            
            .discussion-actions {
              display: flex;
              align-items: center;
              
              .action-item {
                display: flex;
                align-items: center;
                margin-right: 20px;
                color: #909399;
                font-size: 14px;
                
                i {
                  margin-right: 5px;
                }
              }
            }
          }
        }
        
        .post-discussion {
          text-align: center;
          margin-top: 20px;
        }
      }
    }
  }
}
</style> 