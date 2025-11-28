<template>
  <div class="teacher-home">
    <div class="welcome-section">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>欢迎回来，{{ userStore.user.username }}</h2>
            <p>开始管理您的课程和学生</p>
          </div>
          <div class="welcome-actions">
            <el-button type="primary" @click="$router.push('/teacher/course/edit')">创建新课程</el-button>
            <el-button @click="$router.push('/teacher/assignments')">管理作业</el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <el-row :gutter="20" class="stat-section">
      <el-col :md="6" :sm="12" v-for="(stat, index) in statistics" :key="index">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <i :class="stat.icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :md="16">
        <el-card class="course-card">
          <template #header>
            <div class="card-header">
              <span>我的课程</span>
              <el-button type="text" @click="$router.push('/teacher/courses')">查看全部</el-button>
            </div>
          </template>
          <div v-if="courses.length > 0">
            <div v-for="course in courses" :key="course.id" class="course-item">
              <div class="course-info">
                <div class="course-cover">
                  <img :src="course.cover || '/learn-image/3.jpg'" :alt="course.name">
                </div>
                <div class="course-detail">
                  <h3 class="course-title">{{ course.name }}</h3>
                  <div class="course-meta">
                    <span class="meta-item">
                      <i class="el-icon-user"></i>
                      <span>{{ course.enrollCount }}人学习</span>
                    </span>
                    <span class="meta-item">
                      <i class="el-icon-collection-tag"></i>
                      <span>{{ course.categoryName }}</span>
                    </span>
                    <span class="meta-item">
                      <i class="el-icon-star-on"></i>
                      <span>{{ getDifficultyText(course.difficulty) }}</span>
                    </span>
                  </div>
                </div>
              </div>
              <div class="course-actions">
                <el-button size="small" @click="$router.push(`/teacher/chapter/${course.id}`)">章节管理</el-button>
                <el-button size="small" type="primary" @click="$router.push(`/teacher/course/edit/${course.id}`)">编辑</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无课程，立即创建"></el-empty>
        </el-card>
      </el-col>
      
      <el-col :md="8">
        <el-card class="assignments-card">
          <template #header>
            <div class="card-header">
              <span>待批改作业</span>
              <el-button type="text" @click="$router.push('/teacher/assignments')">查看全部</el-button>
            </div>
          </template>
          <div v-if="pendingAssignments.length > 0">
            <div v-for="assignment in pendingAssignments" :key="assignment.id" class="assignment-item">
              <div class="assignment-info">
                <h4 class="assignment-title">{{ assignment.title }}</h4>
                <div class="assignment-meta">
                  <span>{{ assignment.courseName }}</span>
                  <span>待批改: {{ assignment.pendingCount }}</span>
                </div>
              </div>
              <el-button size="small" type="primary" @click="$router.push(`/teacher/assignment/review/${assignment.id}`)">批改</el-button>
            </div>
          </div>
          <el-empty v-else description="暂无待批改作业"></el-empty>
        </el-card>
        
        <el-card class="latest-messages-card">
          <template #header>
            <div class="card-header">
              <span>最新消息</span>
            </div>
          </template>
          <div v-if="messages.length > 0">
            <div
              v-for="message in messages"
              :key="message.id"
              class="message-item"
              @click="openMessageCenter(message)"
            >
              <div class="message-user">
                <el-avatar :size="40" :src="message.avatar"></el-avatar>
                <div class="user-info">
                  <div class="username">{{ message.username }}</div>
                  <div class="message-course">{{ message.courseName }}</div>
                </div>
              </div>
              <div class="message-content">{{ message.content }}</div>
              <div class="message-time">{{ message.time }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无消息"></el-empty>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import request from '@/api/request'
import cover1 from '@/assets/learn-image/1.jpg'
import cover3 from '@/assets/learn-image/3.jpg'

const userStore = useUserStore()
const router = useRouter()

// 统计数据
const statistics = ref([
  {
    label: '我的课程',
    value: 0,
    icon: 'el-icon-s-grid',
    color: '#409EFF'
  },
  {
    label: '学生总数',
    value: 248,
    icon: 'el-icon-user',
    color: '#67C23A'
  },
  {
    label: '平均评分',
    value: '4.8',
    icon: 'el-icon-star-on',
    color: '#E6A23C'
  },
  {
    label: '作业完成率',
    value: '85%',
    icon: 'el-icon-s-claim',
    color: '#F56C6C'
  }
])

// 课程数据（从后端加载当前教师创建的课程）
const courses = ref([])

// 待批改作业
const pendingAssignments = ref([
  {
    id: 1,
    title: 'JavaScript闭包练习',
    courseName: 'JavaScript高级编程',
    pendingCount: 15
  },
  {
    id: 2,
    title: 'Vue组件开发实战',
    courseName: 'Vue.js从入门到精通',
    pendingCount: 10
  },
  {
    id: 3,
    title: '性能优化案例分析',
    courseName: 'Web前端性能优化',
    pendingCount: 8
  }
])

// 最新消息（从后端加载）
const messages = ref([])

// 获取难度文本
const getDifficultyText = (level) => {
  switch (level) {
    case 1: return '初级'
    case 2: return '中级'
    case 3: return '高级'
    default: return '初级'
  }
}

// 加载最新消息（收件箱前几条）
const loadMessages = async () => {
  try {
    const res = await request.get('/messages/inbox', {
      params: { size: 5 }
    })
    const list = res.data || []
    messages.value = list.map(item => ({
      id: item.id,
      username: item.senderName || '学生',
      avatar: item.senderAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      courseName: item.courseName || '',
      content: item.content,
      time: item.createTime
    }))
  } catch (e) {
    console.error('加载最新消息失败', e)
  }
}

// 加载教师课程
const loadTeacherCourses = async () => {
  try {
    const res = await request.get('/courses/teacher')
    const list = res.data || []
    courses.value = list
    statistics.value[0].value = list.length
  } catch (e) {
    console.error('加载教师课程失败', e)
  }
}

// 生命周期钩子
onMounted(() => {
  loadTeacherCourses()
  loadMessages()
})
</script>

<style lang="scss" scoped>
.teacher-home {
  .welcome-section {
    margin-bottom: 20px;
    
    .welcome-card {
      background: linear-gradient(135deg, #6e8efb, #a777e3);
      color: white;
      
      .welcome-content {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .welcome-text {
          h2 {
            margin: 0 0 10px;
          }
          
          p {
            margin: 0;
            opacity: 0.8;
          }
        }
        
        .welcome-actions {
          .el-button {
            margin-left: 10px;
          }
        }
      }
    }
  }
  
  .stat-section {
    margin-bottom: 20px;
  }
  
  .stat-card {
    margin-bottom: 20px;
    
    .stat-content {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        justify-content: center;
        align-items: center;
        color: white;
        font-size: 24px;
        margin-right: 15px;
      }
      
      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          line-height: 1.2;
        }
        
        .stat-label {
          color: #909399;
          font-size: 14px;
        }
      }
    }
  }
  
  .course-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .course-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .course-info {
        display: flex;
        align-items: center;
        
        .course-cover {
          margin-right: 15px;
          
          img {
            width: 100px;
            height: 60px;
            object-fit: cover;
            border-radius: 4px;
          }
        }
        
        .course-detail {
          .course-title {
            font-size: 16px;
            margin: 0 0 5px;
          }
          
          .course-meta {
            display: flex;
            flex-wrap: wrap;
            color: #666;
            font-size: 13px;
            
            .meta-item {
              display: flex;
              align-items: center;
              margin-right: 10px;
              
              i {
                margin-right: 5px;
              }
            }
          }
        }
      }
      
      .course-actions {
        .el-button {
          margin-left: 10px;
        }
      }
    }
  }
  
  .assignments-card, .latest-messages-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .assignment-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .assignment-info {
        .assignment-title {
          font-size: 14px;
          margin: 0 0 5px;
        }
        
        .assignment-meta {
          display: flex;
          justify-content: space-between;
          color: #666;
          font-size: 12px;
        }
      }
    }
    
    .message-item {
      padding: 10px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .message-user {
        display: flex;
        align-items: center;
        margin-bottom: 5px;
        
        .user-info {
          margin-left: 10px;
          
          .username {
            font-weight: bold;
          }
          
          .message-course {
            font-size: 12px;
            color: #666;
          }
        }
      }
      
      .message-content {
        margin-bottom: 5px;
        line-height: 1.5;
      }
      
      .message-time {
        text-align: right;
        font-size: 12px;
        color: #909399;
      }
    }
  }
}
</style> 