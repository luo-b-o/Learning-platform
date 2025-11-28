<template>
  <div class="admin-home">
    <div class="dashboard-header">
      <h2 class="title">控制台</h2>
      <p class="subtitle">平台数据统计</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, index) in statCards" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: item.color }">
              <i :class="item.icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
              <el-select v-model="userChartTimeRange" size="small" placeholder="选择时间范围">
                <el-option label="近7天" value="week"></el-option>
                <el-option label="近30天" value="month"></el-option>
                <el-option label="近3个月" value="quarter"></el-option>
              </el-select>
            </div>
          </template>
          <div class="chart-container" ref="userChart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>课程分类分布</span>
            </div>
          </template>
          <div class="chart-container" ref="categoryChart"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="data-row">
      <el-col :span="12">
        <el-card class="data-card">
          <template #header>
            <div class="card-header">
              <span>最新用户</span>
              <el-button type="text" @click="$router.push('/admin/users')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="latestUsers" style="width: 100%" max-height="350">
            <el-table-column prop="id" label="ID" width="70"></el-table-column>
            <el-table-column prop="username" label="用户名"></el-table-column>
            <el-table-column prop="role" label="角色">
              <template #default="scope">
                <el-tag :type="getRoleTagType(scope.row.role)">
                  {{ formatRole(scope.row.role) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="data-card">
          <template #header>
            <div class="card-header">
              <span>热门课程</span>
              <el-button type="text" @click="$router.push('/admin/courses')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="popularCourses" style="width: 100%" max-height="350">
            <el-table-column prop="id" label="ID" width="70"></el-table-column>
            <el-table-column prop="name" label="课程名称"></el-table-column>
            <el-table-column prop="teacherName" label="教师"></el-table-column>
            <el-table-column prop="enrollCount" label="报名人数" sortable></el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'

// 仪表盘统计卡片
const statCards = ref([
  {
    label: '注册用户',
    value: 1285,
    icon: 'el-icon-user',
    color: '#409EFF'
  },
  {
    label: '课程总数',
    value: 86,
    icon: 'el-icon-s-grid',
    color: '#67C23A'
  },
  {
    label: '今日活跃',
    value: 328,
    icon: 'el-icon-data-line',
    color: '#E6A23C'
  },
  {
    label: '总收入',
    value: '￥32,580',
    icon: 'el-icon-money',
    color: '#F56C6C'
  }
])

// 图表时间范围
const userChartTimeRange = ref('week')

// 最新用户数据
const latestUsers = ref([
  { id: 101, username: 'user1001', role: 'STUDENT', createTime: '2023-04-15 14:30' },
  { id: 102, username: 'teacher42', role: 'TEACHER', createTime: '2023-04-15 10:15' },
  { id: 103, username: 'student99', role: 'STUDENT', createTime: '2023-04-14 18:45' },
  { id: 104, username: 'learner888', role: 'STUDENT', createTime: '2023-04-14 16:20' },
  { id: 105, username: 'teacher56', role: 'TEACHER', createTime: '2023-04-14 09:30' }
])

// 热门课程数据
const popularCourses = ref([
  { id: 1, name: 'JavaScript高级编程', teacherName: '张老师', enrollCount: 1254 },
  { id: 2, name: 'Vue.js从入门到精通', teacherName: '李老师', enrollCount: 856 },
  { id: 3, name: 'Web前端性能优化', teacherName: '张老师', enrollCount: 752 },
  { id: 4, name: 'React Native移动应用开发', teacherName: '李老师', enrollCount: 685 },
  { id: 5, name: 'Python数据分析', teacherName: '王老师', enrollCount: 658 }
])

// 图表实例
let userChartInstance = null
let categoryChartInstance = null

// ECharts DOM引用
const userChart = ref(null)
const categoryChart = ref(null)

// 格式化角色
const formatRole = (role) => {
  switch(role) {
    case 'ADMIN': return '管理员'
    case 'TEACHER': return '教师'
    case 'STUDENT': return '学生'
    default: return role
  }
}

// 获取角色标签类型
const getRoleTagType = (role) => {
  switch(role) {
    case 'ADMIN': return 'danger'
    case 'TEACHER': return 'warning'
    case 'STUDENT': return 'success'
    default: return 'info'
  }
}

// 初始化用户增长趋势图表
const initUserChart = () => {
  if (!userChart.value) return
  
  userChartInstance = echarts.init(userChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        data: [20, 32, 45, 37, 55, 60, 45],
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.8)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ]
          }
        },
        itemStyle: {
          color: '#409EFF'
        },
        lineStyle: {
          width: 3,
          color: '#409EFF'
        }
      }
    ]
  }
  
  userChartInstance.setOption(option)
}

// 初始化课程分类分布图表
const initCategoryChart = () => {
  if (!categoryChart.value) return
  
  categoryChartInstance = echarts.init(categoryChart.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      data: ['前端开发', '后端开发', '移动开发', '人工智能', '大数据', '云计算']
    },
    series: [
      {
        name: '课程分类',
        type: 'pie',
        radius: ['50%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 28, name: '前端开发' },
          { value: 24, name: '后端开发' },
          { value: 15, name: '移动开发' },
          { value: 8, name: '人工智能' },
          { value: 6, name: '大数据' },
          { value: 5, name: '云计算' }
        ]
      }
    ]
  }
  
  categoryChartInstance.setOption(option)
}

// 处理窗口大小变化
const handleResize = () => {
  userChartInstance && userChartInstance.resize()
  categoryChartInstance && categoryChartInstance.resize()
}

// 监听时间范围变化
const handleTimeRangeChange = () => {
  // 这里可以根据选择的时间范围重新获取数据
  console.log('Time range changed to:', userChartTimeRange.value)
}

// 生命周期钩子
onMounted(async () => {
  await nextTick()
  initUserChart()
  initCategoryChart()
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  userChartInstance && userChartInstance.dispose()
  categoryChartInstance && categoryChartInstance.dispose()
})
</script>

<style lang="scss" scoped>
.admin-home {
  .dashboard-header {
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      font-weight: bold;
      margin: 0 0 8px 0;
    }
    
    .subtitle {
      font-size: 14px;
      color: #606266;
      margin: 0;
    }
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
        color: #fff;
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
  
  .chart-row, .data-row {
    margin-bottom: 20px;
  }
  
  .chart-card, .data-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .chart-container {
      height: 350px;
    }
  }
}
</style> 