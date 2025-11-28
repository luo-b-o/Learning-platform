<template>
  <div class="course-manage-page">
    <!-- 顶部标题与刷新按钮 -->
    <div class="page-header">
      <h2 class="title">课程管理</h2>
      <div class="actions">
        <el-button type="success" @click="refreshData">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </div>

    <!-- 搜索筛选 + 列表 -->
    <el-card v-loading="loading">
      <div class="filter-form">
        <el-form :inline="true" :model="filterForm">
          <el-form-item label="课程名称">
            <el-input
              v-model="filterForm.name"
              placeholder="课程名称"
              clearable
              @keyup.enter="handleFilter"
            />
          </el-form-item>

          <el-form-item label="分类">
            <el-select v-model="filterForm.categoryId" placeholder="全部分类" clearable>
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
              <el-option label="已发布" value="published" />
              <el-option label="未发布" value="draft" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleFilter">查询</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="pagedCourses" style="width: 100%">
        <el-table-column type="index" width="50" />
        <el-table-column prop="id" label="ID" width="80" />

        <el-table-column label="课程信息" min-width="220">
          <template #default="{ row }">
            <div class="course-info">
              <el-image
                :src="row.coverImg"
                fit="cover"
                class="course-image"
              />
              <div class="course-text">
                <div class="course-name">{{ row.name }}</div>
                <div class="course-category">{{ getCategoryName(row.categoryId) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="teacherName" label="教师" width="120" />

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPublished ? 'success' : 'info'">
              {{ row.isPublished ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="学生数" width="100" align="center">
          <template #default="{ row }">
            <span class="student-count">{{ row.studentCount }}</span>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="viewCourse(row)"
            >
              查看
            </el-button>
            <el-button
              type="warning"
              size="small"
              @click="togglePublishStatus(row)"
            >
              {{ row.isPublished ? '下线' : '发布' }}
            </el-button>
            <el-popconfirm
              title="确定删除该课程吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="deleteCourse(row)"
            >
              <template #reference>
                <el-button
                  type="danger"
                  size="small"
                >
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalCourses"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 课程详情对话框 -->
    <el-dialog
      title="课程详情"
      v-model="detailDialogVisible"
      width="70%"
    >
      <template #default>
        <div v-if="currentCourse" class="course-detail">
          <div class="detail-header">
            <el-image
              :src="currentCourse.coverImg"
              fit="cover"
              class="detail-image"
            />
            <div class="detail-info">
              <h3 class="detail-title">{{ currentCourse.name }}</h3>
              <div class="detail-meta">
                <div class="meta-item">
                  <span class="meta-label">分类：</span>
                  <el-tag size="small">{{ getCategoryName(currentCourse.categoryId) }}</el-tag>
                </div>
                <div class="meta-item">
                  <span class="meta-label">教师：</span>
                  <span>{{ currentCourse.teacherName }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">学生数：</span>
                  <span>{{ currentCourse.studentCount }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">创建时间：</span>
                  <span>{{ formatDate(currentCourse.createdAt) }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">状态：</span>
                  <el-tag :type="currentCourse.isPublished ? 'success' : 'info'">
                    {{ currentCourse.isPublished ? '已发布' : '未发布' }}
                  </el-tag>
                </div>
                <div class="meta-item" v-if="currentCourse.price > 0">
                  <span class="meta-label">价格：</span>
                  <span class="price">¥{{ currentCourse.price.toFixed(2) }}</span>
                </div>
                <div class="meta-item" v-else>
                  <span class="meta-label">价格：</span>
                  <span>免费</span>
                </div>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="detail-section">
            <h4>课程简介</h4>
            <p>{{ currentCourse.description }}</p>
          </div>

          <div class="detail-section">
            <h4>课程内容</h4>
            <p>{{ currentCourse.content }}</p>
          </div>

          <div class="detail-section">
            <h4>适合人群</h4>
            <p>{{ currentCourse.targetAudience }}</p>
          </div>

          <div class="detail-section">
            <h4>学习目标</h4>
            <p>{{ currentCourse.learningObjectives }}</p>
          </div>

          <div class="detail-section">
            <h4>标签</h4>
            <div class="tags-container">
              <el-tag
                v-for="tag in currentCourse.tags"
                :key="tag"
                size="small"
                class="course-tag"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>

          <div class="detail-actions">
            <el-button
              type="warning"
              @click="togglePublishStatus(currentCourse)"
            >
              {{ currentCourse.isPublished ? '下线课程' : '发布课程' }}
            </el-button>
            <el-popconfirm
              title="确定删除该课程吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="deleteCourse(currentCourse)"
            >
              <template #reference>
                <el-button type="danger">删除课程</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import request from '@/api/request'
import cover1 from '@/assets/learn-image/1.jpg'
import cover2 from '@/assets/learn-image/2.jpg'
import cover3 from '@/assets/learn-image/3.jpg'

const loading = ref(false)
const detailDialogVisible = ref(false)
const currentCourse = ref(null)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)

// 过滤相关
const filterForm = reactive({
  name: '',
  categoryId: '',
  status: ''
})

// 分类数据
const categories = ref([
  { id: 1, name: '前端开发' },
  { id: 2, name: '后端开发' },
  { id: 3, name: '移动开发' },
  { id: 4, name: '数据分析' },
  { id: 5, name: '人工智能' }
])

// 课程列表
const courses = ref([])

// 获取课程列表（调用后端 /api/courses/admin/all，返回所有课程）
const fetchCourses = async () => {
  loading.value = true
  try {
    // 后端 /courses/admin/all 返回 List<Course>
    // 通过 axios 封装的 request，实际请求路径为 /api/courses/admin/all
    const res = await request.get('/courses/admin/all')

    const list = res.data || []

    // 映射到当前表格所需结构
    courses.value = list.map(item => ({
      id: item.id,
      name: item.name,
      // 后端字段是 cover，这里沿用 coverImg 供 el-image 使用
      coverImg: item.cover || cover1,
      description: item.description || '',
      content: '', // 后端目前没有 content 字段，先留空或后续扩展
      targetAudience: '',
      learningObjectives: '',
      categoryId: item.categoryId || 1,
      tags: [],
      teacherName: item.teacherName || '教师',
      teacherId: item.teacherId,
      price: 0,
      studentCount: item.enrollCount || 0,
      // status: 0-未发布,1-已发布,2-已下架
      isPublished: item.status === 1,
      createdAt: item.createTime
    }))
  } catch (e) {
    console.error('加载课程列表失败', e)
  } finally {
    loading.value = false
  }
}

// 计算属性：过滤后的课程
const filteredCourses = computed(() => {
  let result = [...courses.value]
  
  // 按名称过滤
  if (filterForm.name) {
    result = result.filter(item => 
      item.name.toLowerCase().includes(filterForm.name.toLowerCase())
    )
  }
  
  // 按分类过滤
  if (filterForm.categoryId) {
    result = result.filter(item => item.categoryId === filterForm.categoryId)
  }
  
  // 按状态过滤
  if (filterForm.status) {
    const isPublished = filterForm.status === 'published'
    result = result.filter(item => item.isPublished === isPublished)
  }
  
  return result
})

// 计算属性：分页后的课程
const pagedCourses = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredCourses.value.slice(start, end)
})

// 计算属性：总课程数
const totalCourses = computed(() => filteredCourses.value.length)

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = categories.value.find(item => item.id === categoryId)
  return category ? category.name : '未分类'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 刷新数据
const refreshData = () => {
  fetchCourses()
}

// 处理过滤
const handleFilter = () => {
  currentPage.value = 1
}

// 重置过滤
const resetFilter = () => {
  filterForm.name = ''
  filterForm.categoryId = ''
  filterForm.status = ''
  currentPage.value = 1
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

// 处理页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 查看课程详情
const viewCourse = (course) => {
  currentCourse.value = course
  detailDialogVisible.value = true
}

// 切换发布状态
const togglePublishStatus = (course) => {
  // 假设这是一个API调用
  course.isPublished = !course.isPublished
  
  ElMessage.success(`课程已${course.isPublished ? '发布' : '下线'}`)
  
  // 如果是在详情对话框中操作，需要同步更新currentCourse
  if (currentCourse.value && currentCourse.value.id === course.id) {
    currentCourse.value.isPublished = course.isPublished
  }
}

// 删除课程（管理员）
const deleteCourse = async (course) => {
  try {
    await request.delete(`/courses/${course.id}`)

    const index = courses.value.findIndex(item => item.id === course.id)
    if (index !== -1) {
      courses.value.splice(index, 1)
    }

    ElMessage.success('课程删除成功')

    // 如果是在详情对话框中操作，关闭对话框
    if (detailDialogVisible.value) {
      detailDialogVisible.value = false
    }
  } catch (e) {
    console.error('删除课程失败', e)
    ElMessage.error('删除课程失败')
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
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
  }
  
  .filter-form {
    margin-bottom: 20px;
  }
  
  .course-info {
    display: flex;
    align-items: center;
    
    .course-image {
      width: 60px;
      height: 40px;
      border-radius: 4px;
      margin-right: 10px;
    }
    
    .course-text {
      .course-name {
        font-weight: bold;
        margin-bottom: 5px;
      }
      
      .course-category {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .student-count {
    font-weight: bold;
    color: #409EFF;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  /* 详情对话框样式 */
  .course-detail {
    .detail-header {
      display: flex;
      margin-bottom: 20px;
      
      .detail-image {
        width: 200px;
        height: 120px;
        border-radius: 4px;
        margin-right: 20px;
      }
      
      .detail-info {
        flex: 1;
        
        .detail-title {
          font-size: 20px;
          margin: 0 0 15px 0;
        }
        
        .detail-meta {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          grid-gap: 10px;
          
          .meta-item {
            display: flex;
            align-items: center;
            
            .meta-label {
              width: 70px;
              color: #606266;
            }
            
            .price {
              font-weight: bold;
              color: #f56c6c;
            }
          }
        }
      }
    }
    
    .detail-section {
      margin-bottom: 20px;
      
      h4 {
        font-size: 16px;
        margin: 0 0 10px 0;
      }
      
      p {
        margin: 0;
        line-height: 1.6;
        color: #606266;
      }
      
      .tags-container {
        .course-tag {
          margin-right: 8px;
          margin-bottom: 8px;
        }
      }
    }
    
    .detail-actions {
      margin-top: 30px;
      text-align: right;
    }
  }
}
</style> 