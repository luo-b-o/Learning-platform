<template>
  <div class="student-home">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>欢迎回来，{{ userStore.user.username }}</h2>
            <p>继续学习，提升自己</p>
          </div>
          <div class="welcome-actions">
            <el-button type="primary" @click="$router.push('/courses')">浏览课程</el-button>
            <el-button @click="$router.push('/progress')">查看进度</el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 学习数据概览 -->
    <div class="statistics-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="statistic-card">
            <div class="statistic-item">
              <div class="statistic-icon" style="background-color: #409EFF">
                <i class="el-icon-s-grid"></i>
              </div>
              <div class="statistic-info">
                <div class="statistic-value">{{ statistics.enrolledCourses }}</div>
                <div class="statistic-label">已报名课程</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="statistic-card">
            <div class="statistic-item">
              <div class="statistic-icon" style="background-color: #67C23A">
                <i class="el-icon-video-play"></i>
              </div>
              <div class="statistic-info">
                <div class="statistic-value">{{ statistics.completedSections }}</div>
                <div class="statistic-label">已完成小节</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="statistic-card">
            <div class="statistic-item">
              <div class="statistic-icon" style="background-color: #E6A23C">
                <i class="el-icon-document"></i>
              </div>
              <div class="statistic-info">
                <div class="statistic-value">{{ statistics.assignments }}</div>
                <div class="statistic-label">待完成作业</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="statistic-card">
            <div class="statistic-item">
              <div class="statistic-icon" style="background-color: #F56C6C">
                <i class="el-icon-collection"></i>
              </div>
              <div class="statistic-info">
                <div class="statistic-value">{{ formatStudyTime(statistics.totalStudyTime) }}</div>
                <div class="statistic-label">累计学习时长</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 最近学习 -->
    <div class="recent-section">
      <h3 class="section-title">最近学习</h3>
      <el-divider></el-divider>
      
      <div v-if="recentCourses.length > 0">
        <el-row :gutter="20">
          <el-col :span="8" v-for="course in recentCourses" :key="course.id">
            <el-card class="recent-course-card" @click="goToLearning(course)">
              <div class="course-info">
                <div class="course-cover">
                  <img :src="course.cover || '/learn-image/3.jpg'" :alt="course.name">
                </div>
                <div class="course-detail">
                  <h4>{{ course.name }}</h4>
                  <div class="progress-info">
                    <span>进度：{{ course.progress }}%</span>
                    <span>最近：{{ formatDate(course.lastStudyTime) }}</span>
                  </div>
                  <el-progress :percentage="course.progress"></el-progress>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="暂无学习记录"></el-empty>
    </div>
    
    <!-- 推荐课程 -->
    <div class="recommend-section">
      <h3 class="section-title">推荐课程</h3>
      <el-divider></el-divider>
      
      <div v-if="recommendCourses.length > 0">
        <el-row :gutter="20">
          <el-col :span="6" v-for="course in recommendCourses" :key="course.id">
            <el-card class="course-card" @click="$router.push(`/course/${course.id}`)">
              <div class="course-cover">
                <img :src="course.cover || '/learn-image/3.jpg'" :alt="course.name">
                <span class="difficulty" :class="getDifficultyClass(course.difficulty)">
                  {{ getDifficultyText(course.difficulty) }}
                </span>
              </div>
              <div class="course-info">
                <div class="course-title">{{ course.name }}</div>
                <div class="course-meta">
                  <span>{{ course.teacherName }}</span>
                  <span>{{ course.enrollCount }}人学习</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="暂无推荐课程"></el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import request from '@/api/request'
import cover1 from '@/assets/learn-image/1.jpg'
import cover2 from '@/assets/learn-image/2.jpg'
import cover3 from '@/assets/learn-image/3.jpg'

const router = useRouter()
const userStore = useUserStore()

// 学习统计数据（从后端加载）
const statistics = ref({
  enrolledCourses: 0,
  completedSections: 0,
  assignments: 0,
  totalStudyTime: 0 // 秒
})

const recentCourses = ref([
  {
    id: 1,
    name: 'JavaScript高级编程',
    cover: cover1,
    progress: 65,
    lastStudyTime: '2023-04-15T14:30:45'
  },
  {
    id: 2,
    name: 'Vue.js从入门到精通',
    cover: cover2,
    progress: 42,
    lastStudyTime: '2023-04-14T09:15:22'
  },
  {
    id: 3,
    name: 'Python数据分析',
    cover: cover3,
    progress: 18,
    lastStudyTime: '2023-04-10T18:45:12'
  }
])

const recommendCourses = ref([
  {
    id: 4,
    name: 'Web前端性能优化',
    cover: cover1,
    teacherName: '张老师',
    enrollCount: 1254,
    difficulty: 2
  },
  {
    id: 5,
    name: 'React Native移动应用开发',
    cover: cover2,
    teacherName: '李老师',
    enrollCount: 856,
    difficulty: 3
  },
  {
    id: 6,
    name: 'Flutter跨平台开发实战',
    cover: cover3,
    teacherName: '王老师',
    enrollCount: 658,
    difficulty: 2
  },
  {
    id: 7,
    name: 'Node.js服务端开发',
    cover: cover3,
    teacherName: '刘老师',
    enrollCount: 1023,
    difficulty: 1
  }
])

// 格式化学习时长
const formatStudyTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  } else {
    return `${minutes}分钟`
  }
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

// 获取难度级别样式类
const getDifficultyClass = (level) => {
  switch (level) {
    case 1: return 'beginner'
    case 2: return 'intermediate'
    case 3: return 'advanced'
    default: return 'beginner'
  }
}

// 获取难度级别文本
const getDifficultyText = (level) => {
  switch (level) {
    case 1: return '初级'
    case 2: return '中级'
    case 3: return '高级'
    default: return '初级'
  }
}

// 跳转到学习页面
const goToLearning = (course) => {
  // 这里应该跳转到上次学习的小节
  router.push(`/learning/${course.id}/1`) // 假设小节ID为1
}

// 生命周期钩子
onMounted(async () => {
  try {
    const res = await request.get('/progress')
    const data = res.data || {}
    const ov = data.overview || {}

    statistics.value.enrolledCourses = ov.enrolledCourses || 0
    statistics.value.completedSections = ov.completedSections || 0
    statistics.value.totalStudyTime = ov.totalDuration || 0
    // assignments 后续可接入作业模块统计，这里先保持为 0
  } catch (e) {
    console.error('加载学生首页统计数据失败', e)
  }
})
</script>

<style lang="scss" scoped>
.student-home {
  .section-title {
    font-size: 18px;
    margin: 30px 0 10px;
  }
  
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
  
  .statistics-section {
    margin-bottom: 30px;
    
    .statistic-card {
      .statistic-item {
        display: flex;
        align-items: center;
        
        .statistic-icon {
          width: 60px;
          height: 60px;
          border-radius: 50%;
          display: flex;
          justify-content: center;
          align-items: center;
          color: white;
          font-size: 24px;
          margin-right: 15px;
        }
        
        .statistic-info {
          .statistic-value {
            font-size: 24px;
            font-weight: bold;
            line-height: 1.2;
          }
          
          .statistic-label {
            color: #909399;
            font-size: 14px;
          }
        }
      }
    }
  }
  
  .recent-section {
    margin-bottom: 30px;
    
    .recent-course-card {
      cursor: pointer;
      transition: transform 0.3s;
      
      &:hover {
        transform: translateY(-5px);
      }
      
      .course-info {
        .course-cover {
          height: 140px;
          overflow: hidden;
          margin-bottom: 10px;
          
          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }
        
        .course-detail {
          h4 {
            margin: 0 0 10px;
            font-size: 16px;
          }
          
          .progress-info {
            display: flex;
            justify-content: space-between;
            color: #909399;
            font-size: 13px;
            margin-bottom: 5px;
          }
        }
      }
    }
  }
  
  .recommend-section {
    margin-bottom: 30px;
  }
}
</style> 