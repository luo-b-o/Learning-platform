<template>
  <div class="progress-page">
    <div class="page-header">
      <h2 class="title">学习进度</h2>
      <p class="description">跟踪您的学习情况和课程完成情况</p>
    </div>
    
    <!-- 进度概览 -->
    <el-card class="overview-card">
      <div class="overview-content">
        <div class="overview-item">
          <div class="overview-value">{{ overview.enrolledCourses }}</div>
          <div class="overview-label">已报名课程</div>
        </div>
        <div class="overview-item">
          <div class="overview-value">{{ overview.completedCourses }}</div>
          <div class="overview-label">已完成课程</div>
        </div>
        <div class="overview-item">
          <div class="overview-value">{{ overview.totalLearningTime }}</div>
          <div class="overview-label">总学习时长</div>
        </div>
        <div class="overview-item">
          <div class="overview-value">{{ overview.completionRate }}%</div>
          <div class="overview-label">课程完成率</div>
        </div>
        <div class="overview-item">
          <div class="overview-value">{{ overview.averageScore }}分</div>
          <div class="overview-label">平均成绩</div>
        </div>
      </div>
    </el-card>
    
    <!-- 学习曲线图 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>近期学习活跃度</span>
          <el-select v-model="timeRange" size="small" @change="updateChartData">
            <el-option label="近7天" value="week"></el-option>
            <el-option label="近30天" value="month"></el-option>
            <el-option label="近3个月" value="quarter"></el-option>
          </el-select>
        </div>
      </template>
      <div class="chart-container" ref="activityChart"></div>
    </el-card>
    
    <!-- 课程进度列表 -->
    <el-card class="course-progress-card">
      <template #header>
        <div class="card-header">
          <span>课程进度</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索课程"
              prefix-icon="el-icon-search"
              clearable
              size="small"
              style="width: 200px; margin-right: 10px"
            ></el-input>
            <el-select v-model="progressFilter" size="small" placeholder="进度筛选">
              <el-option label="全部" value="all"></el-option>
              <el-option label="进行中" value="inProgress"></el-option>
              <el-option label="已完成" value="completed"></el-option>
              <el-option label="未开始" value="notStarted"></el-option>
            </el-select>
          </div>
        </div>
      </template>
      
      <div v-if="filteredCourses.length > 0">
        <div v-for="course in filteredCourses" :key="course.id" class="course-progress-item">
          <div class="course-info">
            <div class="course-cover">
              <img :src="course.cover || '/learn-image/3.jpg'" :alt="course.name">
            </div>
            <div class="course-detail">
              <h3 class="course-title">{{ course.name }}</h3>
              <div class="course-meta">
                <span>{{ course.teacherName }} · {{ course.categoryName }}</span>
                <span>最近学习: {{ course.lastStudyTime || '从未学习' }}</span>
              </div>
              <div class="progress-bar">
                <el-progress 
                  :percentage="course.progress" 
                  :status="getProgressStatus(course.progress)"
                ></el-progress>
              </div>
            </div>
          </div>
          <div class="course-actions">
            <span class="study-time">
              学习时长: {{ course.studyTime }}
            </span>
            <el-button 
              size="small" 
              type="primary" 
              @click="continueLearning(course)"
            >
              {{ course.progress > 0 ? '继续学习' : '开始学习' }}
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无符合条件的课程"></el-empty>
    </el-card>
    
    <!-- 学习证书 -->
    <el-card class="certificates-card">
      <template #header>
        <div class="card-header">
          <span>我的证书</span>
          <el-button type="text" @click="$router.push('/certificates')">查看全部</el-button>
        </div>
      </template>
      
      <div v-if="certificates.length > 0" class="certificates-list">
        <el-row :gutter="20">
          <el-col :span="8" v-for="certificate in certificates" :key="certificate.id">
            <div class="certificate-item">
              <div class="certificate-cover">
                <img :src="certificate.cover" :alt="certificate.name">
                <div class="certificate-info">
                  <div class="certificate-title">{{ certificate.name }}</div>
                  <div class="certificate-date">获得时间: {{ certificate.issueDate }}</div>
                </div>
              </div>
              <div class="certificate-actions">
                <el-button size="small" type="primary" @click="viewCertificate(certificate)">查看证书</el-button>
                <el-button size="small" @click="downloadCertificate(certificate)">下载</el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="您还没有获得任何证书，继续努力学习吧！"></el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import request from '@/api/request'
import certCover1 from '@/assets/learn-image/1.jpg'
import certCover2 from '@/assets/learn-image/2.jpg'
import defaultCourseCover from '@/assets/learn-image/3.jpg'

const router = useRouter()

// 数据状态（从后端加载）
const overview = ref({
  enrolledCourses: 0,
  completedCourses: 0,
  totalLearningTime: 0, // 秒
  completionRate: 0,
  averageScore: null
})

const timeRange = ref('week')
const searchKeyword = ref('')
const progressFilter = ref('all')

// 课程数据（后端返回的 courses 映射）
const courses = ref([])

// 课程过滤后的结果，用于列表展示
const filteredCourses = computed(() => {
  let result = courses.value || []

  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(course => {
      const name = (course.name || '').toLowerCase()
      const teacher = (course.teacherName || '').toLowerCase()
      const category = (course.categoryName || '').toLowerCase()
      return name.includes(keyword) || teacher.includes(keyword) || category.includes(keyword)
    })
  }

  // 进度过滤
  if (progressFilter.value !== 'all') {
    if (progressFilter.value === 'completed') {
      result = result.filter(course => course.progress === 100)
    } else if (progressFilter.value === 'inProgress') {
      result = result.filter(course => course.progress > 0 && course.progress < 100)
    } else if (progressFilter.value === 'notStarted') {
      result = result.filter(course => course.progress === 0)
    }
  }

  return result
})

// 证书数据
const certificates = ref([
  {
    id: 1,
    name: 'Web前端开发认证',
    cover: certCover1,
    issueDate: '2023-04-05',
    url: 'https://example.com/certificate/1'
  },
  {
    id: 2,
    name: 'Vue.js开发工程师',
    cover: certCover2,
    issueDate: '2023-03-15',
    url: 'https://example.com/certificate/2'
  }
])

// 最近7天学习时长（日粒度），单位：小时（用于图表）
const dailyStudyHours = ref([])

// ECharts引用
const activityChart = ref(null)
let chartInstance = null

// 方法
const getProgressStatus = (progress) => {
  if (progress === 100) {
    return 'success'
  } else if (progress > 60) {
    return ''
  } else if (progress > 30) {
    return 'warning'
  } else {
    return 'exception'
  }
}

const continueLearning = (course) => {
  // 跳转到学习页面，具体小节ID 后续可由后端返回“上次学到的小节”
  router.push(`/learning/${course.id}/1`)
}

const viewCertificate = (certificate) => {
  window.open(certificate.url, '_blank')
}

const downloadCertificate = (certificate) => {
  // 这里应该调用API下载证书
  console.log('下载证书:', certificate.id)
}

const initChart = () => {
  if (!activityChart.value) return
  
  chartInstance = echarts.init(activityChart.value)
  updateChartData()
}

const updateChartData = () => {
  if (!chartInstance) return
  
  // 目前后端返回最近7天数据，timeRange 先只支持 week，其它保留占位
  let xAxisData = []
  let seriesData = []

  if (dailyStudyHours.value.length > 0) {
    xAxisData = dailyStudyHours.value.map(item => item.label)
    seriesData = dailyStudyHours.value.map(item => item.hours)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        return `${params[0].name}<br/>${params[0].marker}学习时长: ${params[0].value}小时`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: xAxisData,
        axisTick: {
          alignWithLabel: true
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '学习时长(小时)'
      }
    ],
    series: [
      {
        name: '学习时长',
        type: 'bar',
        barWidth: '60%',
        data: seriesData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  
  chartInstance.setOption(option)
}

// 将秒数格式化成人类可读的“X小时Y分钟”
const formatDuration = (seconds) => {
  if (!seconds || seconds <= 0) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  if (h > 0) {
    return `${h}小时${m}分钟`
  }
  return `${m}分钟`
}

// 从后端加载学习进度数据
const loadProgress = async () => {
  try {
    const res = await request.get('/progress')
    const data = res.data || {}

    // 概览
    const ov = data.overview || {}
    overview.value.enrolledCourses = ov.enrolledCourses || 0
    overview.value.completedCourses = ov.completedCourses || 0
    overview.value.totalLearningTime = ov.totalDuration || 0
    overview.value.completionRate = ov.completionRate || 0
    overview.value.averageScore = ov.averageScore ?? null

    // 课程列表
    const list = data.courses || []
    courses.value = list.map(item => ({
      id: item.courseId,
      name: item.courseName,
      cover: item.cover || defaultCourseCover,
      teacherName: item.teacherName || '',
      categoryName: item.categoryName || '',
      progress: item.progress || 0,
      studyTime: formatDuration(item.duration || 0),
      lastStudyTime: item.lastStudyTime
    }))

    // 近期学习活跃度（按天）
    const daily = data.dailyStudy || []
    dailyStudyHours.value = daily.map(d => {
      const date = new Date(d.day)
      const label = `${date.getMonth() + 1}/${date.getDate()}`
      const hours = (d.duration || 0) / 3600
      return { label, hours: Number(hours.toFixed(2)) }
    })

    // 更新图表
    updateChartData()
  } catch (e) {
    console.error('加载学习进度失败', e)
  }
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  chartInstance && chartInstance.resize()
}

// 生命周期钩子
onMounted(async () => {
  await nextTick()
  initChart()
  window.addEventListener('resize', handleResize)
  loadProgress()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance && chartInstance.dispose()
})
</script>

<style lang="scss" scoped>
.progress-page {
  .page-header {
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0 0 10px 0;
    }
    
    .description {
      color: #666;
      margin: 0;
    }
  }
  
  .overview-card {
    margin-bottom: 20px;
    
    .overview-content {
      display: flex;
      justify-content: space-between;
      
      .overview-item {
        text-align: center;
        padding: 0 10px;
        
        .overview-value {
          font-size: 28px;
          font-weight: bold;
          color: #409EFF;
          margin-bottom: 5px;
        }
        
        .overview-label {
          color: #666;
        }
      }
    }
  }
  
  .chart-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .chart-container {
      height: 300px;
    }
  }
  
  .course-progress-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-actions {
        display: flex;
        align-items: center;
      }
    }
    
    .course-progress-item {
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
        flex: 1;
        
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
          flex: 1;
          
          .course-title {
            font-size: 16px;
            margin: 0 0 5px 0;
          }
          
          .course-meta {
            display: flex;
            justify-content: space-between;
            color: #666;
            font-size: 13px;
            margin-bottom: 10px;
          }
          
          .progress-bar {
            width: 100%;
          }
        }
      }
      
      .course-actions {
        margin-left: 20px;
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        
        .study-time {
          margin-bottom: 10px;
          color: #666;
          font-size: 13px;
        }
      }
    }
  }
  
  .certificates-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .certificates-list {
      .certificate-item {
        margin-bottom: 20px;
        
        .certificate-cover {
          position: relative;
          margin-bottom: 10px;
          
          img {
            width: 100%;
            height: 160px;
            object-fit: cover;
            border-radius: 4px;
          }
          
          .certificate-info {
            position: absolute;
            bottom: 0;
            left: 0;
            right: 0;
            background: rgba(0, 0, 0, 0.6);
            color: white;
            padding: 10px;
            
            .certificate-title {
              font-weight: bold;
              margin-bottom: 5px;
            }
            
            .certificate-date {
              font-size: 12px;
            }
          }
        }
        
        .certificate-actions {
          display: flex;
          justify-content: space-between;
          
          .el-button {
            flex: 1;
            margin: 0 5px;
            
            &:first-child {
              margin-left: 0;
            }
            
            &:last-child {
              margin-right: 0;
            }
          }
        }
      }
    }
  }
}
</style>