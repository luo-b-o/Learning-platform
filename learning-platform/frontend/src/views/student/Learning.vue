<template>
  <div class="learning-page">
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
    
    <div v-else class="learning-container">
      <!-- 顶部导航 -->
      <div class="course-navbar">
        <div class="left">
          <el-button plain @click="$router.push(`/course/${courseId}`)">
            <i class="el-icon-arrow-left"></i> 返回课程
          </el-button>
          <div class="course-info">
            <span class="course-title">{{ course.name }}</span>
            <span class="section-title">{{ currentSection.title }}</span>
          </div>
        </div>
        <div class="right">
          <el-button @click="handlePrev" :disabled="!hasPrev">上一节</el-button>
          <el-button type="primary" @click="handleNext" :disabled="!hasNext">{{ isLast ? '完成学习' : '下一节' }}</el-button>
        </div>
      </div>
      
      <!-- 内容区域 -->
      <div class="content-container">
        <!-- 左侧视频/内容区域 -->
        <div class="main-content">
          <div class="video-container" v-if="previewVideoUrl || currentSection.videoUrl">
            <!-- 优先播放课件视频，其次播放当前小节自带的视频地址（示例数据） -->
            <video
              class="video-player"
              controls
              :src="buildFileUrl(previewVideoUrl || currentSection.videoUrl)"
              @ended="handleVideoEnded"
            ></video>
          </div>
          <div class="rich-content">
            <div v-if="currentSection.content" v-html="currentSection.content"></div>
            <div v-else-if="previewDocUrl" class="doc-preview">
              <iframe
                v-if="isPdfUrl(previewDocUrl)"
                :src="buildFileUrl(previewDocUrl)"
                frameborder="0"
                width="100%"
                height="600"
              ></iframe>
              <img
                v-else
                :src="buildFileUrl(previewDocUrl)"
                class="doc-image"
              />
            </div>
            <el-empty
              v-else-if="!previewVideoUrl && !currentSection.videoUrl"
              description="本小节暂无图文内容"
              :image-size="80"
            />
          </div>

          <!-- 小节课件下载列表 -->
          <div class="resource-panel">
            <h3 class="resource-title">课件下载</h3>
            <div v-if="resourceLoading" class="resource-loading">
              <el-skeleton :rows="3" animated />
            </div>
            <div v-else>
              <div v-if="resources.length === 0" class="resource-empty">
                <el-empty description="本小节暂无课件" :image-size="80" />
              </div>
              <el-table
                v-else
                :data="resources"
                size="small"
                border
                class="resource-table"
              >
                <el-table-column prop="name" label="文件名" min-width="200" />
                <el-table-column prop="fileType" label="类型" width="160" />
                <el-table-column prop="size" label="大小" width="140">
                  <template #default="scope">
                    {{ formatSize(scope.row.size) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="260" fixed="right">
                  <template #default="scope">
                    <el-button
                      type="primary"
                      link
                      size="small"
                      @click="downloadResource(scope.row)"
                    >
                      下载
                    </el-button>
                    <el-button
                      v-if="isVideoResource(scope.row)"
                      type="success"
                      link
                      size="small"
                      @click="playResource(scope.row)"
                    >
                      播放
                    </el-button>
                    <el-button
                      v-if="isPreviewableDoc(scope.row)"
                      type="primary"
                      link
                      size="small"
                      @click="previewDoc(scope.row)"
                    >
                      预览
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>
        
        <!-- 右侧大纲 -->
        <div class="course-outline">
          <div class="outline-header">
            <h3>课程大纲</h3>
            <div class="progress-info">
              <span>已学习 {{ finishedCount }}/{{ totalCount }} 节</span>
              <el-progress :percentage="progressPercentage" :show-text="false"></el-progress>
            </div>
          </div>
          <el-scrollbar height="calc(100vh - 200px)">
            <el-collapse v-model="activeChapters" accordion>
              <el-collapse-item v-for="chapter in course.chapters" :key="chapter.id" :name="chapter.id">
                <template #title>
                  <div class="chapter-title">
                    <span>{{ chapter.title }}</span>
                    <span class="chapter-progress">
                      {{ getChapterProgress(chapter) }}/{{ (chapter.sections || []).length }}
                    </span>
                  </div>
                </template>
                <ul class="section-list">
                  <li 
                    v-for="section in (chapter.sections || [])" 
                    :key="section.id" 
                    :class="['section-item', { active: section.id === currentSection.id, finished: isFinished(section.id) }]"
                    @click="switchSection(section.id)"
                  >
                    <div class="section-info">
                      <i :class="getSectionIcon(section)"></i>
                      <span class="section-title">{{ section.title }}</span>
                      <span class="section-duration">{{ formatDuration(section.duration) }}</span>
                    </div>
                  </li>
                </ul>
              </el-collapse-item>
            </el-collapse>
          </el-scrollbar>
        </div>
      </div>
      
      <!-- 讨论区 -->
      <div class="discussion-area">
        <div class="discussion-header">
          <h3>讨论区</h3>
          <el-button type="primary" size="small" @click="showCommentDialog = true">发表评论</el-button>
        </div>
        
        <div class="comment-list">
          <div v-if="comments.length === 0" class="empty-tip">
            <el-empty description="暂无评论，快来发表第一条评论吧"></el-empty>
          </div>
          <div v-else class="comment-items">
            <div class="comment-item" v-for="comment in comments" :key="comment.id">
              <div class="comment-user">
                <el-avatar :size="40" :src="comment.avatar"></el-avatar>
                <div class="user-info">
                  <div class="username">{{ comment.username }}</div>
                  <div class="comment-time">{{ comment.time }}</div>
                </div>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-actions">
                <span class="action-item" @click="replyTo(comment)">
                  <i class="el-icon-chat-dot-round"></i> 回复
                </span>
                <span class="action-item">
                  <i class="el-icon-thumb"></i> {{ comment.likes }}
                </span>
              </div>
              
              <!-- 回复列表 -->
              <div class="reply-list" v-if="comment.replies && comment.replies.length > 0">
                <div class="reply-item" v-for="reply in comment.replies" :key="reply.id">
                  <div class="reply-user">
                    <el-avatar :size="30" :src="reply.avatar"></el-avatar>
                    <div class="user-info">
                      <div class="username">{{ reply.username }}</div>
                      <div class="reply-time">{{ reply.time }}</div>
                    </div>
                  </div>
                  <div class="reply-content">
                    <span class="reply-to" v-if="reply.replyTo">@{{ reply.replyTo }}</span>
                    {{ reply.content }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 发表评论对话框 -->
    <el-dialog title="发表评论" v-model="showCommentDialog" width="500px">
      <el-form :model="commentForm">
        <el-form-item>
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入评论内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCommentDialog = false">取消</el-button>
          <el-button type="primary" @click="submitComment">发布</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 文档预览对话框 -->
    <el-dialog title="文档预览" v-model="previewDocVisible" width="800px">
      <iframe :src="buildFileUrl(previewDocUrl)" frameborder="0" width="100%" height="600"></iframe>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listResources } from '@/api/resources'
import { getCourseOutline } from '@/api/courseOutline'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const courseId = route.params.courseId
const sectionId = ref(parseInt(route.params.sectionId))

// 状态
const loading = ref(true)
const activeChapters = ref([1])
const showCommentDialog = ref(false)
const finishedSections = ref([]) // 存储已完成小节的ID（Number）

// 小节课件资源
const resources = ref([])
const resourceLoading = ref(false)

// 课件视频预览地址（优先于 currentSection.videoUrl 展示）
const previewVideoUrl = ref('')

// 文档预览
const previewDocVisible = ref(false)
const previewDocUrl = ref('')

// 表单数据
const commentForm = reactive({
  content: '',
  replyTo: null
})

// 模拟数据 - 评论
const comments = ref([
  {
    id: 1,
    username: '用户A',
    avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
    content: '这节课讲得很清楚，对课程内容的理解更深入了！',
    time: '2023-04-15 14:30',
    likes: 5,
    replies: []
  }
])

// 课程信息（从后端课程大纲接口加载）
const course = ref({
  id: null,
  name: '',
  chapters: []
})

// 计算当前小节
const currentSection = computed(() => {
  let section = null
  const currentId = Number(sectionId.value)
  
  course.value.chapters.forEach(chapter => {
    ;(chapter.sections || []).forEach(s => {
      if (Number(s.id) === currentId) {
        section = s
      }
    })
  })
  
  return section || { title: '加载中...', content: '' }
})

// 计算进度相关
const totalCount = computed(() => {
  let count = 0
  course.value.chapters.forEach(chapter => {
    count += (chapter.sections || []).length
  })
  return count
})

const finishedCount = computed(() => {
  return finishedSections.value.length
})

const progressPercentage = computed(() => {
  return Math.round((finishedCount.value / totalCount.value) * 100)
})

// 计算上一节/下一节
const sectionList = computed(() => {
  const list = []
  course.value.chapters.forEach(chapter => {
    (chapter.sections || []).forEach(section => {
      list.push(section)
    })
  })
  return list
})

const currentIndex = computed(() => {
  const currentId = Number(sectionId.value)
  return sectionList.value.findIndex(s => Number(s.id) === currentId)
})

const hasPrev = computed(() => {
  return currentIndex.value > 0
})

const hasNext = computed(() => {
  return currentIndex.value < sectionList.value.length - 1
})

const isLast = computed(() => {
  return currentIndex.value === sectionList.value.length - 1
})

// 调用后端接口记录当前小节学习进度
const recordSectionProgress = async (sid, progress = 100) => {
  try {
    await request.post('/progress', {
      courseId: Number(courseId),
      sectionId: sid,
      progress,
      duration: 0
    })
  } catch (e) {
    console.error('记录学习进度失败', e)
  }
}

// 方法
const formatDuration = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remainSeconds = seconds % 60
  return `${minutes}:${remainSeconds.toString().padStart(2, '0')}`
}

const formatSize = (size) => {
  if (!size && size !== 0) return ''
  const kb = size / 1024
  if (kb < 1024) return kb.toFixed(1) + ' KB'
  const mb = kb / 1024
  if (mb < 1024) return mb.toFixed(1) + ' MB'
  const gb = mb / 1024
  return gb.toFixed(1) + ' GB'
}

const getChapterProgress = (chapter) => {
  let count = 0
  ;(chapter.sections || []).forEach(section => {
    if (isFinished(section.id)) {
      count++
    }
  })
  return count
}

const isFinished = (id) => {
  const target = Number(id)
  return finishedSections.value.includes(target)
}

const getSectionIcon = (section) => {
  if (section.id === currentSection.value.id) {
    return 'el-icon-video-play'
  }
  return isFinished(section.id) ? 'el-icon-check' : 'el-icon-video-camera'
}

// 从后端加载课程大纲（章节/小节）
const loadCourseOutline = async () => {
  if (!courseId) return
  try {
    const res = await getCourseOutline(courseId)
    const data = res.data || {}
    course.value.id = data.id || null
    course.value.name = data.name || ''
    course.value.chapters = Array.isArray(data.chapters) ? data.chapters : []

    // 如果当前路由没有有效的小节ID，则默认选中第一个小节
    if (!sectionId.value) {
      for (const chapter of course.value.chapters) {
        if ((chapter.sections || []).length > 0) {
          sectionId.value = chapter.sections[0].id
          break
        }
      }
    }

    // 根据当前小节ID设置展开的章节
    course.value.chapters.forEach(chapter => {
      if ((chapter.sections || []).some(s => s.id === sectionId.value)) {
        activeChapters.value = [chapter.id]
      }
    })
  } catch (e) {
    ElMessage.error('加载课程大纲失败')
  }
}

// 从后端加载当前课程下已完成的小节进度
const loadCourseProgress = async () => {
  try {
    const res = await request.get(`/progress/course/${courseId}`)
    const data = res.data || {}
    const items = Array.isArray(data.items) ? data.items : []
    finishedSections.value = items
      .filter(item => (item.progress || 0) >= 100 && item.sectionId)
      .map(item => Number(item.sectionId))
  } catch (e) {
    console.error('加载课程进度失败', e)
  }
}

const switchSection = (id) => {
  router.push(`/learning/${courseId}/${id}`)
}

const handlePrev = () => {
  if (hasPrev.value) {
    const prevSection = sectionList.value[currentIndex.value - 1]
    switchSection(prevSection.id)
  }
}

const handleNext = () => {
  if (hasNext.value) {
    const nextSection = sectionList.value[currentIndex.value + 1]
    switchSection(nextSection.id)
  } else {
    // 学习完成，返回课程详情页
    finishCourse()
  }
}

const finishCourse = () => {
  ElMessage.success('恭喜你完成了本课程的学习！')
  router.push(`/course/${courseId}`)
}

const handleVideoEnded = () => {
  // 视频播放结束，标记为已完成
  const sid = Number(sectionId.value)
  if (!isFinished(sid)) {
    finishedSections.value.push(sid)
  }

  // 记录学习进度（本小节进度记为 100，时长暂不统计或后续由播放器上报）
  recordSectionProgress(sid, 100)
  
  // 询问是否继续下一节
  if (hasNext.value) {
    ElMessage({
      message: '本节学习完成，是否继续下一节？',
      type: 'success',
      duration: 5000,
      showClose: true
    })
  }
}

const replyTo = (comment) => {
  commentForm.replyTo = comment.username
  showCommentDialog.value = true
}

const submitComment = () => {
  if (!commentForm.content.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  
  const now = new Date()
  const formattedTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
  
  if (commentForm.replyTo) {
    // 添加回复
    const parentComment = comments.value.find(c => c.username === commentForm.replyTo)
    if (parentComment) {
      if (!parentComment.replies) {
        parentComment.replies = []
      }
      parentComment.replies.push({
        id: Date.now(),
        username: '当前用户',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
        content: commentForm.content,
        time: formattedTime,
        replyTo: commentForm.replyTo
      })
    }
  } else {
    // 添加新评论
    comments.value.unshift({
      id: Date.now(),
      username: '当前用户',
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      content: commentForm.content,
      time: formattedTime,
      likes: 0,
      replies: []
    })
  }
  
  // 重置表单和对话框
  commentForm.content = ''
  commentForm.replyTo = null
  showCommentDialog.value = false
  
  ElMessage.success('评论发表成功')
}

// 加载课件资源：优先按小节过滤，其次按课程维度展示全部课件
const loadResources = async () => {
  if (!courseId) return
  resourceLoading.value = true
  try {
    const params = {
      courseId: Number(courseId)
    }
    if (sectionId.value) {
      params.sectionId = sectionId.value
    }
    const res = await listResources(params)
    const raw = res.data
    const list = Array.isArray(raw) ? raw : (Array.isArray(raw?.records) ? raw.records : [])
    resources.value = list

    if (Array.isArray(list) && list.length > 0) {
      // 优先自动选择视频资源进行播放
      if (!previewVideoUrl.value) {
        const firstVideo = list.find(item => isVideoResource(item))
        if (firstVideo && firstVideo.fileUrl) {
          previewVideoUrl.value = firstVideo.fileUrl
        }
      }

      // 如果没有可播放视频，则自动选择第一个可预览文档在正文区域展示
      if (!previewVideoUrl.value && !previewDocUrl.value) {
        const firstDoc = list.find(item => isPreviewableDoc(item))
        if (firstDoc && firstDoc.fileUrl) {
          previewDocUrl.value = firstDoc.fileUrl
        }
      }
    }
  } catch (e) {
    ElMessage.error('加载课件资源失败')
  } finally {
    resourceLoading.value = false
  }
}

// 构建可访问的完整文件 URL（后端 context-path 为 /api，返回的 fileUrl 为 /uploads/...）
const buildFileUrl = (url) => {
  if (!url) return ''
  // 已经是绝对地址（http/https），直接返回
  if (/^https?:\/\//i.test(url)) return url
  // 相对路径统一加上 /api 前缀，通过 Vite 代理转发到后端
  return `/api${url}`
}

// 判断课件是否为视频资源（根据 fileType 或扩展名）
const isVideoResource = (row) => {
  if (!row) return false
  const type = (row.fileType || '').toLowerCase()
  if (type.startsWith('video')) return true
  const name = (row.name || '').toLowerCase()
  return name.endsWith('.mp4') || name.endsWith('.webm') || name.endsWith('.ogg')
}

// 在播放器中在线播放选中的课件
const playResource = (row) => {
  if (!row || !row.fileUrl) return
  // 只存原始后端路径，渲染时再通过 buildFileUrl 处理
  previewVideoUrl.value = row.fileUrl
}

// 下载课件资源（包括 docx、pdf 等），在新标签页中打开文件链接
const downloadResource = (row) => {
  if (!row || !row.fileUrl) return
  const url = buildFileUrl(row.fileUrl)
  window.open(url, '_blank')
}

// 判断课件是否为可在线预览的文档（PDF / 图片）
const isPreviewableDoc = (row) => {
  if (!row) return false
  const type = (row.fileType || '').toLowerCase()
  if (type.startsWith('image') || type === 'application/pdf') return true
  const name = (row.name || '').toLowerCase()
  return name.endsWith('.pdf') || name.endsWith('.png') || name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.gif')
}

// 预览文档
const previewDoc = (row) => {
  if (!row || !row.fileUrl) return
  // 点击“预览”按钮时，在正文区域切换当前预览文档
  previewDocUrl.value = row.fileUrl
}

// 判断 URL 是否为 PDF，用于选择 iframe 或 img 预览方式
const isPdfUrl = (url) => {
  if (!url) return false
  const lower = url.toLowerCase()
  return lower.endsWith('.pdf') || lower.includes('application/pdf')
}

// 监听路由参数变化
watch(() => route.params.sectionId, (newVal) => {
  if (newVal) {
    sectionId.value = parseInt(newVal)

    // 切换小节时重新加载课件
    loadResources()
    // 记录最近访问小节（进度记为 0，用于“继续学习”定位）
    recordSectionProgress(Number(sectionId.value), 0)
    
    // 更新当前章节展开状态
    course.value.chapters.forEach(chapter => {
      if ((chapter.sections || []).some(s => s.id === sectionId.value)) {
        activeChapters.value = [chapter.id]
      }
    })
  }
})

// 生命周期钩子
onMounted(async () => {
  // 加载课程大纲
  await loadCourseOutline()

  // 加载当前课程已完成小节进度
  await loadCourseProgress()
  

  // 模拟加载数据的等待效果
  setTimeout(() => {
    loading.value = false

    // 初次进入时加载课件
    loadResources()
  }, 500)
})
</script>

<style lang="scss" scoped>
.learning-page {
  height: 100%;
  
  .loading-container {
    padding: 20px;
  }
  
  .learning-container {
    display: flex;
    flex-direction: column;
    height: 100%;
    
    .course-navbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 20px;
      background-color: #fff;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
      position: sticky;
      top: 0;
      z-index: 10;
      
      .left {
        display: flex;
        align-items: center;
        
        .course-info {
          margin-left: 15px;
          
          .course-title {
            font-weight: bold;
            margin-right: 10px;
          }
          
          .section-title {
            color: #666;
          }
        }
      }
      
      .right {
        .el-button {
          margin-left: 10px;
        }
      }
    }
    
    .content-container {
      display: flex;
      flex: 1;
      overflow: hidden;
      
      .main-content {
        flex: 1;
        padding: 20px;
        overflow-y: auto;
        
        .video-container {
          margin-bottom: 20px;
          
          .video-player {
            width: 100%;
            max-width: 960px;
            aspect-ratio: 16 / 9;
            display: block;
            margin: 0 auto;
            background-color: #000;
            object-fit: contain;
          }
        }
        
        .rich-content {
          line-height: 1.6;
          
          h2 {
            font-size: 24px;
            margin-bottom: 16px;
            color: #333;
          }
          
          p {
            margin-bottom: 16px;
          }
          
          ul, ol {
            margin-bottom: 16px;
            padding-left: 25px;
            
            li {
              margin-bottom: 8px;
            }
          }
        }
      }
      
      .course-outline {
        width: 300px;
        border-left: 1px solid #ebeef5;
        background-color: #f5f7fa;
        
        .outline-header {
          padding: 15px;
          border-bottom: 1px solid #ebeef5;
          
          h3 {
            margin: 0 0 10px 0;
          }
          
          .progress-info {
            font-size: 14px;
            color: #666;
            margin-bottom: 5px;
          }
        }
        
        .el-collapse {
          border: none;
          
          .el-collapse-item {
            .chapter-title {
              display: flex;
              justify-content: space-between;
              align-items: center;
              font-weight: bold;
              
              .chapter-progress {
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
                cursor: pointer;
                
                &:hover {
                  background-color: #f0f2f5;
                }
                
                &.active {
                  background-color: #ecf5ff;
                  color: #409EFF;
                }
                
                &.finished {
                  .section-info {
                    i {
                      color: #67C23A;
                    }
                  }
                }
                
                &:last-child {
                  border-bottom: none;
                }
                
                .section-info {
                  display: flex;
                  align-items: center;
                  
                  i {
                    margin-right: 10px;
                  }
                  
                  .section-title {
                    flex: 1;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;
                  }
                  
                  .section-duration {
                    color: #909399;
                    font-size: 12px;
                  }
                }
              }
            }
          }
        }
      }
    }
    
    .discussion-area {
      padding: 20px;
      border-top: 1px solid #ebeef5;
      
      .discussion-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
        
        h3 {
          margin: 0;
        }
      }
      
      .comment-list {
        .empty-tip {
          padding: 20px 0;
        }
        
        .comment-items {
          .comment-item {
            margin-bottom: 20px;
            padding-bottom: 20px;
            border-bottom: 1px solid #ebeef5;
            
            &:last-child {
              border-bottom: none;
            }
            
            .comment-user {
              display: flex;
              align-items: center;
              margin-bottom: 10px;
              
              .user-info {
                margin-left: 10px;
                
                .username {
                  font-weight: bold;
                }
                
                .comment-time {
                  font-size: 12px;
                  color: #909399;
                }
              }
            }
            
            .comment-content {
              margin-bottom: 10px;
              line-height: 1.6;
            }
            
            .comment-actions {
              display: flex;
              align-items: center;
              margin-bottom: 10px;
              
              .action-item {
                display: flex;
                align-items: center;
                margin-right: 20px;
                color: #909399;
                font-size: 14px;
                cursor: pointer;
                
                i {
                  margin-right: 5px;
                }
                
                &:hover {
                  color: #409EFF;
                }
              }
            }
            
            .reply-list {
              margin-left: 50px;
              background-color: #f5f7fa;
              border-radius: 4px;
              padding: 10px;
              
              .reply-item {
                margin-bottom: 10px;
                padding-bottom: 10px;
                border-bottom: 1px dashed #ebeef5;
                
                &:last-child {
                  margin-bottom: 0;
                  padding-bottom: 0;
                  border-bottom: none;
                }
                
                .reply-user {
                  display: flex;
                  align-items: center;
                  margin-bottom: 5px;
                  
                  .user-info {
                    margin-left: 10px;
                    
                    .username {
                      font-weight: bold;
                    }
                    
                    .reply-time {
                      font-size: 12px;
                      color: #909399;
                    }
                  }
                }
                
                .reply-content {
                  line-height: 1.6;
                  
                  .reply-to {
                    color: #409EFF;
                    margin-right: 5px;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
</style> 