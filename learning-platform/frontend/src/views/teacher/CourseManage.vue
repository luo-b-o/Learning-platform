<template>
  <div class="course-manage-page">
    <div class="page-header">
      <h2 class="title">课程管理</h2>
      <p class="subtitle">管理和编辑您创建的课程</p>
    </div>
    
    <el-card class="tools-card">
      <div class="tools-container">
        <div class="search-filters">
          <el-input
            v-model="search"
            placeholder="搜索课程名称"
            clearable
            class="search-input"
            prefix-icon="el-icon-search"
          ></el-input>
          
          <el-select v-model="filter.status" placeholder="状态" clearable style="width: 120px; margin-left: 15px;">
            <el-option label="全部" :value="null"></el-option>
            <el-option label="已发布" value="published"></el-option>
            <el-option label="草稿" value="draft"></el-option>
          </el-select>
          
          <el-select v-model="filter.category" placeholder="分类" clearable style="width: 150px; margin-left: 15px;">
            <el-option label="全部" :value="null"></el-option>
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id"></el-option>
          </el-select>
        </div>
        
        <div class="action-buttons">
          <el-button type="primary" @click="createCourse">
            <i class="el-icon-plus"></i> 创建课程
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 课程列表 -->
    <el-table
      v-loading="loading"
      :data="filteredCourses"
      style="width: 100%; margin-top: 20px;"
      :empty-text="emptyText"
    >
      <el-table-column prop="name" label="课程名称" min-width="200">
        <template #default="scope">
          <div class="course-name-cell">
            <el-image
              :src="scope.row.coverImg"
              fit="cover"
              style="width: 60px; height: 40px; margin-right: 10px; border-radius: 4px;"
            ></el-image>
            <span>{{ scope.row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="120"></el-table-column>
      <el-table-column prop="price" label="价格" width="120">
        <template #default="scope">
          <span v-if="scope.row.price === 0">免费</span>
          <span v-else>¥{{ scope.row.price.toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="totalStudents" label="学生数" width="100"></el-table-column>
      <el-table-column prop="lastUpdated" label="最后更新" width="180"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'published' ? 'success' : 'info'">
            {{ scope.row.status === 'published' ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="scope">
          <el-button size="small" @click="editCourse(scope.row)">编辑</el-button>
          <el-button size="small" type="primary" @click="manageChapters(scope.row)">章节管理</el-button>
          <el-dropdown trigger="click">
            <el-button size="small">
              更多<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="previewCourse(scope.row)">预览</el-dropdown-item>
                <el-dropdown-item v-if="scope.row.status === 'draft'" @click="publishCourse(scope.row)">发布</el-dropdown-item>
                <el-dropdown-item v-else @click="unpublishCourse(scope.row)">取消发布</el-dropdown-item>
                <el-dropdown-item @click="duplicateCourse(scope.row)">复制</el-dropdown-item>
                <el-dropdown-item divided @click="confirmDeleteCourse(scope.row)" style="color: #F56C6C;">删除</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      >
      </el-pagination>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTeacherCourses, updateCourse, deleteCourse as apiDeleteCourse } from '@/api/course'

const router = useRouter()

// 状态
const loading = ref(true)
const courses = ref([])
const categories = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const search = ref('')

// 筛选器
const filter = reactive({
  status: null,
  category: null
})

// 计算属性：过滤后的课程列表
const filteredCourses = computed(() => {
  let result = courses.value

  // 搜索过滤
  if (search.value) {
    const searchText = search.value.toLowerCase()
    result = result.filter(course => 
      course.name.toLowerCase().includes(searchText)
    )
  }

  // 状态过滤
  if (filter.status) {
    result = result.filter(course => course.status === filter.status)
  }

  // 分类过滤
  if (filter.category) {
    result = result.filter(course => course.categoryId === filter.category)
  }

  return result
})

// 空列表提示
const emptyText = computed(() => {
  if (loading.value) return '加载中...'
  if (search.value || filter.status || filter.category) return '没有符合条件的课程'
  return '您还没有创建任何课程，点击"创建课程"按钮开始创建'
})

// 方法
const fetchCourses = async () => {
  loading.value = true
  try {
    const res = await getTeacherCourses()
    const list = res.data || []

    // 将后端 Course 数据转换为当前表格使用的结构
    courses.value = list.map(item => ({
      id: item.id,
      name: item.name,
      description: item.description,
      coverImg: item.cover || '/learn-image/3.jpg',
      price: 0,
      categoryId: item.categoryId,
      categoryName: '',
      totalStudents: item.enrollCount || 0,
      lastUpdated: item.updateTime || '',
      status: item.status === 1 ? 'published' : 'draft'
    }))

    total.value = courses.value.length
  } catch (e) {
    ElMessage.error('加载课程列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  // 重新加载数据
  // fetchCourses()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  // 重新加载数据
  // fetchCourses()
}

const createCourse = () => {
  router.push('/teacher/course/edit')
}

const editCourse = (course) => {
  router.push(`/teacher/course/edit/${course.id}`)
}

const manageChapters = (course) => {
  router.push(`/teacher/chapter/${course.id}`)
}

const previewCourse = (course) => {
  router.push(`/course/${course.id}`)
}

const publishCourse = async (course) => {
  try {
    await ElMessageBox.confirm(
      '确定要发布该课程吗？发布后学生将能够查看此课程。',
      '发布确认',
      {
        confirmButtonText: '确定发布',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    // 调用后端更新课程状态为已发布（1）
    await updateCourse(course.id, { status: 1 })
    course.status = 'published'
    ElMessage.success('课程发布成功')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('发布课程失败', e)
      ElMessage.error('发布课程失败')
    }
  }
}

const unpublishCourse = async (course) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消发布该课程吗？取消发布后学生将无法看到此课程。',
      '取消发布确认',
      {
        confirmButtonText: '确定取消发布',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 调用后端更新课程状态为草稿（0）
    await updateCourse(course.id, { status: 0 })
    course.status = 'draft'
    ElMessage.success('课程已取消发布')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('取消发布课程失败', e)
      ElMessage.error('取消发布失败')
    }
  }
}

const duplicateCourse = (course) => {
  // 复制课程
  const newCourse = { ...course }
  newCourse.id = Date.now() // 模拟新ID
  newCourse.name = `${course.name} (复制)`
  newCourse.totalStudents = 0
  newCourse.status = 'draft'
  newCourse.lastUpdated = new Date().toLocaleString()
  
  courses.value.unshift(newCourse)
  total.value += 1
  
  ElMessage.success('课程复制成功')
}

const confirmDeleteCourse = async (course) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该课程吗？删除后不可恢复，已报名学生的学习记录将会保留。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 调用后端删除课程
    await apiDeleteCourse(course.id)

    const index = courses.value.findIndex(c => c.id === course.id)
    if (index !== -1) {
      courses.value.splice(index, 1)
      total.value -= 1
    }

    ElMessage.success('课程删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除课程失败', e)
      ElMessage.error('删除课程失败')
    }
  }
}

// 生命周期钩子
onMounted(() => {
  fetchCourses()
})
</script>

<style lang="scss" scoped>
.course-manage-page {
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
  
  .tools-card {
    margin-bottom: 20px;
    
    .tools-container {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .search-filters {
        display: flex;
        align-items: center;
        
        .search-input {
          width: 250px;
        }
      }
    }
  }
  
  .course-name-cell {
    display: flex;
    align-items: center;
  }
  
  .pagination-container {
    margin-top: 20px;
    text-align: center;
  }
}
</style> 