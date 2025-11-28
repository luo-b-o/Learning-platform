<template>
  <div class="course-list">
    <div class="page-header">
      <h2 class="title">全部课程</h2>
      <p class="description">探索各种精品课程，提升你的技能</p>
    </div>
    
    <!-- 筛选区域 -->
    <el-card class="filter-card">
      <div class="filter-container">
        <div class="filter-item">
          <span class="filter-label">分类：</span>
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable>
            <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </div>
        <div class="filter-item">
          <span class="filter-label">难度：</span>
          <el-select v-model="filters.difficulty" placeholder="全部难度" clearable>
            <el-option label="初级" :value="1"></el-option>
            <el-option label="中级" :value="2"></el-option>
            <el-option label="高级" :value="3"></el-option>
          </el-select>
        </div>
        <div class="filter-item">
          <span class="filter-label">排序：</span>
          <el-select v-model="filters.sort" placeholder="默认排序">
            <el-option label="最新" value="latest"></el-option>
            <el-option label="最热" value="popular"></el-option>
          </el-select>
        </div>
        <div class="filter-item search">
          <el-input v-model="filters.keyword" placeholder="搜索课程" clearable>
            <template #append>
              <el-button>搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-card>
    
    <!-- 课程列表 -->
    <div class="course-container">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="course in courses" :key="course.id" class="course-col">
          <el-card class="course-card" @click="$router.push(`/course/${course.id}`)">
            <div class="course-cover">
              <img :src="course.cover || '/learn-image/3.jpg'" :alt="course.name">
              <span class="difficulty" :class="getDifficultyClass(course.difficulty)">
                {{ getDifficultyText(course.difficulty) }}
              </span>
            </div>
            <div class="course-info">
              <div class="course-title">{{ course.name }}</div>
              <div class="course-description">{{ course.description }}</div>
              <div class="course-meta">
                <span>{{ course.teacherName }}</span>
                <span>{{ course.enrollCount }}人学习</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 分页 -->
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
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPublicCourses } from '../../api/course'

// 筛选条件
const filters = reactive({
  categoryId: null,
  difficulty: null,
  sort: 'latest',
  keyword: ''
})

// 分页
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 分类列表
const categories = ref([
  { id: 1, name: '前端开发' },
  { id: 2, name: '后端开发' },
  { id: 3, name: '移动开发' },
  { id: 4, name: '人工智能' },
  { id: 5, name: '大数据' },
  { id: 6, name: '云计算' }
])

// 课程列表（从后端加载）
const courses = ref([])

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

// 处理页码变化
const handlePageChange = (page) => {
  currentPage.value = page
  // 这里应该调用API重新加载数据
  // loadCourses()
}

// 加载课程数据（简单版本：一次性加载全部已发布课程）
const loadCourses = async () => {
  try {
    const res = await getPublicCourses()
    const list = res.data || []
    courses.value = list
    total.value = list.length
  } catch (e) {
    console.error('加载课程列表失败', e)
  }
}

onMounted(() => {
  // 加载分类数据
  // loadCategories()
  
  // 加载课程数据
  loadCourses()
})
</script>

<style lang="scss" scoped>
.course-list {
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
  
  .filter-card {
    margin-bottom: 20px;
    
    .filter-container {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      
      .filter-item {
        margin-right: 20px;
        margin-bottom: 10px;
        display: flex;
        align-items: center;
        
        .filter-label {
          margin-right: 8px;
        }
        
        &.search {
          margin-left: auto;
          margin-right: 0;
          width: 250px;
        }
      }
    }
  }
  
  .course-container {
    margin-bottom: 20px;
    
    .course-col {
      margin-bottom: 20px;
    }
    
    .course-card {
      height: 100%;
      transition: all 0.3s;
      cursor: pointer;
      
      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .course-cover {
        position: relative;
        height: 160px;
        background-color: #f5f5f5;
        overflow: hidden;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        
        .difficulty {
          position: absolute;
          top: 10px;
          right: 10px;
          padding: 2px 8px;
          border-radius: 10px;
          font-size: 12px;
          color: #fff;
          
          &.beginner {
            background-color: #67C23A;
          }
          
          &.intermediate {
            background-color: #E6A23C;
          }
          
          &.advanced {
            background-color: #F56C6C;
          }
        }
      }
      
      .course-info {
        padding: 15px;
        
        .course-title {
          font-size: 16px;
          font-weight: bold;
          margin-bottom: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .course-description {
          color: #666;
          font-size: 14px;
          margin-bottom: 10px;
          height: 40px;
          overflow: hidden;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }
        
        .course-meta {
          display: flex;
          justify-content: space-between;
          color: #999;
          font-size: 13px;
        }
      }
    }
  }
  
  .pagination-container {
    text-align: center;
    padding: 20px 0;
  }
}
</style> 