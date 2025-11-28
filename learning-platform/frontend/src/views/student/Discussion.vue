<template>
  <div class="discussion-page">
    <div class="page-header">
      <h2 class="title">讨论区</h2>
      <p class="subtitle">与同学和老师交流学习心得</p>
    </div>
    
    <el-card class="filter-card">
      <div class="filter-container">
        <div class="filter-left">
          <el-select
            v-model="filter.courseId"
            placeholder="全部课程"
            clearable
          >
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            ></el-option>
          </el-select>
          
          <el-select v-model="filter.sort" placeholder="排序方式" style="margin-left: 15px;">
            <el-option label="最新发布" value="latest"></el-option>
            <el-option label="最多浏览" value="views"></el-option>
            <el-option label="最多回复" value="replies"></el-option>
          </el-select>
        </div>
        
        <div class="filter-right">
          <el-button type="primary" @click="showPostDialog = true">
            <i class="el-icon-edit"></i> 发起讨论
          </el-button>
        </div>
      </div>
    </el-card>
    
    <div class="discussion-list">
      <el-card v-for="topic in topics" :key="topic.id" class="topic-card" @click="$router.push(`/discussion/detail/${topic.id}`)">
        <div class="topic-header">
          <div class="topic-author">
            <el-avatar :size="40" :src="topic.avatar"></el-avatar>
            <div class="author-info">
              <div class="author-name">{{ topic.username }}</div>
              <div class="topic-time">{{ topic.time }}</div>
            </div>
          </div>
          <div class="topic-course" v-if="topic.courseName">
            {{ topic.courseName }}
          </div>
        </div>
        <h3 class="topic-title">{{ topic.title }}</h3>
        <div class="topic-content">{{ topic.content }}</div>
        <div class="topic-footer">
          <div class="topic-stats">
            <span class="stat-item">
              <i class="el-icon-view"></i> {{ topic.viewCount }}
            </span>
            <span class="stat-item">
              <i class="el-icon-chat-dot-round"></i> {{ topic.replyCount }}
            </span>
          </div>
          <div class="topic-tags">
            <el-tag v-for="tag in topic.tags" :key="tag" size="small">{{ tag }}</el-tag>
          </div>
        </div>
      </el-card>
      
      <div class="pagination-container">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
        ></el-pagination>
      </div>
    </div>
    
    <!-- 发起讨论对话框 -->
    <el-dialog
      title="发起讨论"
      v-model="showPostDialog"
      width="700px"
    >
      <el-form :model="postForm" :rules="postRules" ref="postFormRef" label-width="80px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="postForm.courseId" placeholder="选择课程" style="width: 100%;" clearable>
            <el-option label="通用讨论" value=""></el-option>
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入讨论标题"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入讨论内容"
          ></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="postForm.tags"
            multiple
            filterable
            allow-create
            placeholder="请选择或创建标签"
          >
            <el-option
              v-for="tag in tagOptions"
              :key="tag"
              :label="tag"
              :value="tag"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPostDialog = false">取消</el-button>
          <el-button type="primary" @click="submitPost">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()

// 从路由参数获取课程ID
const courseIdFromRoute = ref(route.params.courseId ? parseInt(route.params.courseId) : null)

// 状态
const showPostDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const postFormRef = ref(null)

// 筛选条件
const filter = reactive({
  // courseId 为空表示全部课程
  courseId: courseIdFromRoute.value ?? undefined,
  sort: 'latest'
})

// 校验规则
const postRules = {
  title: [
    { required: true, message: '请输入讨论标题', trigger: 'blur' },
    { min: 5, max: 50, message: '标题长度在5到50个字符之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入讨论内容', trigger: 'blur' },
    { min: 10, message: '内容最少10个字符', trigger: 'blur' }
  ]
}

// 课程列表
const courses = ref([
  { id: 1, name: 'JavaScript高级编程' },
  { id: 2, name: 'Vue.js从入门到精通' },
  { id: 3, name: 'Python数据分析' },
  { id: 4, name: 'Web前端性能优化' },
  { id: 5, name: 'React Native移动应用开发' }
])

// 讨论主题列表
const topics = ref([])

// 标签选项
const tagOptions = ref([
  'JavaScript',
  'Python',
  'Java',
  'Vue',
  'React',
  'Node.js',
  '前端',
  '后端',
  '数据库',
  '算法',
  '学习方法',
  '项目实践'
])

// 发帖表单
const postForm = reactive({
  // '' 或 undefined 表示通用讨论（不关联课程）
  courseId: courseIdFromRoute.value ?? '',
  title: '',
  content: '',
  tags: []
})

// 监听路由参数变化
watch(() => route.params.courseId, (newVal) => {
  if (newVal) {
    const courseId = parseInt(newVal)
    filter.courseId = courseId
    postForm.courseId = courseId
  } else {
    filter.courseId = undefined
    postForm.courseId = ''
  }
  
  // 重新加载数据
  loadTopics()
})

// 方法
const handlePageChange = (page) => {
  currentPage.value = page
  loadTopics()
}

const loadTopics = async () => {
  try {
    const res = await request.get('/posts', {
      params: {
        type: 1,
        courseId: filter.courseId || undefined
      }
    })
    const list = res.data || []
    topics.value = list.map(item => {
      const courseName = item.courseId
        ? (courses.value.find(c => c.id === item.courseId)?.name || '')
        : null
      return {
        id: item.id,
        username: item.authorName,
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
        title: item.title,
        content: item.content,
        courseName,
        courseId: item.courseId,
        tags: [],
        time: item.createTime,
        viewCount: item.viewCount ?? 0,
        replyCount: item.commentCount ?? 0
      }
    })
    total.value = topics.value.length
  } catch (e) {
    console.error('加载讨论列表失败', e)
    ElMessage.error('加载讨论列表失败')
  }
}

const submitPost = async () => {
  if (!postFormRef.value) return
  
  try {
    await postFormRef.value.validate()
    const res = await request.post('/posts', {
      title: postForm.title,
      content: postForm.content,
      type: 1,
      // 为空字符串时不关联课程
      courseId: postForm.courseId ? postForm.courseId : null
    })

    const item = res.data
    const courseName = item.courseId
      ? (courses.value.find(c => c.id === item.courseId)?.name || '')
      : null
    const newTopic = {
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      courseId: item.courseId,
      courseName,
      tags: [],
      time: item.createTime,
      viewCount: item.viewCount ?? 0,
      replyCount: item.commentCount ?? 0
    }

    // 添加到列表
    topics.value.unshift(newTopic)
    total.value += 1

    // 重置表单和对话框
    postForm.title = ''
    postForm.content = ''
    postForm.tags = []
    showPostDialog.value = false

    ElMessage.success('讨论主题发布成功')
  } catch (error) {
    console.error('发布失败:', error)
  }
}

// 生命周期钩子
onMounted(() => {
  // 加载讨论主题
  loadTopics()
})
</script>

<style lang="scss" scoped>
.discussion-page {
  .page-header {
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0 0 10px 0;
    }
    
    .subtitle {
      color: #666;
      margin: 0;
    }
  }
  
  .filter-card {
    margin-bottom: 20px;
    
    .filter-container {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
  
  .discussion-list {
    .topic-card {
      margin-bottom: 20px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-3px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .topic-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        
        .topic-author {
          display: flex;
          align-items: center;
          
          .author-info {
            margin-left: 10px;
            
            .author-name {
              font-weight: bold;
            }
            
            .topic-time {
              font-size: 12px;
              color: #909399;
            }
          }
        }
        
        .topic-course {
          padding: 2px 8px;
          background-color: #f0f9eb;
          color: #67c23a;
          border-radius: 4px;
          font-size: 12px;
        }
      }
      
      .topic-title {
        margin: 0 0 10px 0;
        font-size: 18px;
      }
      
      .topic-content {
        margin-bottom: 15px;
        color: #606266;
        line-height: 1.6;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
      
      .topic-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .topic-stats {
          display: flex;
          color: #909399;
          
          .stat-item {
            margin-right: 20px;
            display: flex;
            align-items: center;
            
            i {
              margin-right: 5px;
            }
          }
        }
        
        .topic-tags {
          .el-tag {
            margin-left: 5px;
          }
        }
      }
    }
    
    .pagination-container {
      text-align: center;
      margin-top: 20px;
    }
  }
}
</style> 