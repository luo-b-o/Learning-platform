<template>
  <div class="assignment-manage-page">
    <div class="page-header">
      <h2 class="title">作业管理</h2>
      <div class="actions">
        <el-button type="primary" @click="createAssignment">
          <el-icon><Plus /></el-icon> 创建作业
        </el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <div class="filter-form">
        <el-form :inline="true" :model="filterForm">
          <el-form-item label="课程">
            <el-select v-model="filterForm.courseId" placeholder="全部课程" clearable style="width: 200px">
              <el-option
                v-for="course in courses"
                :key="course.id"
                :label="course.name"
                :value="course.id"
              ></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 150px">
              <el-option label="未开始" value="pending"></el-option>
              <el-option label="进行中" value="active"></el-option>
              <el-option label="已截止" value="expired"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleFilter">查询</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table
        :data="filteredAssignments"
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column prop="title" label="作业标题" min-width="200"></el-table-column>
        <el-table-column prop="courseName" label="所属课程" width="180"></el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="截止日期" width="170">
          <template #default="{ row }">
            {{ formatDate(row.deadline) }}
          </template>
        </el-table-column>
        <el-table-column label="提交情况" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="calculateProgress(row.submittedCount, row.totalStudents)"
              :stroke-width="15"
              :text-inside="true"
              :color="getProgressColor(row.submittedCount, row.totalStudents)"
            ></el-progress>
            <div class="submission-count">
              {{ row.submittedCount }}/{{ row.totalStudents }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分进度" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="calculateProgress(row.gradedCount, row.submittedCount)"
              :stroke-width="15"
              :text-inside="true"
              :color="getProgressColor(row.gradedCount, row.submittedCount)"
            ></el-progress>
            <div class="submission-count">
              {{ row.gradedCount }}/{{ row.submittedCount }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click.stop="reviewAssignment(row)"
            >
              批阅
            </el-button>
            <el-button
              type="info"
              size="small"
              @click.stop="editAssignment(row)"
            >
              编辑
            </el-button>
            <el-popconfirm
              title="确定删除该作业吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="deleteAssignment(row)"
            >
              <template #reference>
                <el-button
                  type="danger"
                  size="small"
                  @click.stop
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
          :total="totalAssignments"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>
    
    <!-- 作业详情对话框 -->
    <el-dialog
      title="作业详情"
      v-model="detailDialogVisible"
      width="60%"
    >
      <template v-if="currentAssignment">
        <div class="assignment-detail">
          <h3 class="detail-title">{{ currentAssignment.title }}</h3>
          
          <div class="detail-info">
            <div class="info-item">
              <span class="info-label">所属课程:</span>
              <span class="info-value">{{ currentAssignment.courseName }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">截止日期:</span>
              <span class="info-value">{{ formatDate(currentAssignment.deadline) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">总分:</span>
              <span class="info-value">{{ currentAssignment.totalScore }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">允许逾期提交:</span>
              <span class="info-value">
                {{ currentAssignment.allowLateSubmission ? '是' : '否' }}
              </span>
            </div>
            <div class="info-item" v-if="currentAssignment.allowLateSubmission">
              <span class="info-label">逾期扣分:</span>
              <span class="info-value">{{ currentAssignment.lateSubmissionPenalty }}%</span>
            </div>
          </div>
          
          <div class="detail-description">
            <h4>作业说明:</h4>
            <p>{{ currentAssignment.description }}</p>
          </div>
          
          <div class="detail-content">
            <h4>作业内容:</h4>
            <div>{{ currentAssignment.content }}</div>
          </div>
          
          <div class="detail-stats">
            <h4>提交统计:</h4>
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="stat-card">
                  <div class="stat-title">总学生数</div>
                  <div class="stat-value">{{ currentAssignment.totalStudents }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-card">
                  <div class="stat-title">已提交</div>
                  <div class="stat-value">{{ currentAssignment.submittedCount }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-card">
                  <div class="stat-title">已批阅</div>
                  <div class="stat-value">{{ currentAssignment.gradedCount }}</div>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <div class="detail-actions">
            <el-button type="primary" @click="reviewAssignment(currentAssignment)">批阅作业</el-button>
            <el-button type="info" @click="editAssignment(currentAssignment)">编辑作业</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { listTeacherAssignments, deleteAssignment as apiDeleteAssignment } from '@/api/assignment'

const router = useRouter()
const loading = ref(false)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)

// 过滤相关
const filterForm = reactive({
  courseId: '',
  status: ''
})

// 对话框控制
const detailDialogVisible = ref(false)
const currentAssignment = ref(null)

// 课程列表
// TODO: 如需按真实课程过滤，可以后续接课程列表接口
const courses = ref([
  { id: 1, name: '课程1' },
  { id: 2, name: '课程2' },
  { id: 3, name: '课程3' }
])

// 作业列表（视图层数据）
const assignments = ref([])

// 从后端加载作业列表
const fetchAssignments = async () => {
  loading.value = true
  try {
    const params = {}
    if (filterForm.courseId) {
      params.courseId = filterForm.courseId
    }

    const res = await listTeacherAssignments(params)
    const data = res.data || []

    const now = new Date()

    assignments.value = data.map(item => {
      const start = item.startTime ? new Date(item.startTime) : null
      const end = item.endTime ? new Date(item.endTime) : null

      let status = 'pending'
      if (start && now < start) {
        status = 'pending'
      } else if (end && now > end) {
        status = 'expired'
      } else {
        status = 'active'
      }

      return {
        id: item.id,
        title: item.title,
        courseId: item.courseId,
        // 暂时没有课程名称字段，这里先用占位或后续结合课程列表映射
        courseName: '',
        deadline: item.endTime,
        status,
        totalScore: 100,
        description: item.content,
        content: item.content,
        totalStudents: 0,
        submittedCount: 0,
        gradedCount: 0,
        isPublished: true,
        allowLateSubmission: false,
        lateSubmissionPenalty: 0
      }
    })
  } catch (e) {
    console.error('加载作业列表失败', e)
    ElMessage.error('加载作业列表失败')
  } finally {
    loading.value = false
  }
}

// 计算属性：过滤后的作业
const filteredAssignments = computed(() => {
  let result = [...assignments.value]

  // 过滤
  if (filterForm.courseId) {
    result = result.filter(item => item.courseId === filterForm.courseId)
  }

  if (filterForm.status) {
    result = result.filter(item => item.status === filterForm.status)
  }

  return result
})

// 计算属性：总作业数
const totalAssignments = computed(() => filteredAssignments.value.length)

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

// 获取状态名称
const getStatusName = (status) => {
  const statusMap = {
    'pending': '未开始',
    'active': '进行中',
    'expired': '已截止'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    'pending': 'info',
    'active': 'success',
    'expired': 'warning'
  }
  return typeMap[status] || ''
}

// 计算进度百分比
const calculateProgress = (completed, total) => {
  if (!total || total === 0) return 0
  return Math.round((completed / total) * 100)
}

// 获取进度条颜色
const getProgressColor = (completed, total) => {
  const percentage = calculateProgress(completed, total)
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 处理过滤
const handleFilter = () => {
  currentPage.value = 1
}

// 重置过滤
const resetFilter = () => {
  filterForm.courseId = ''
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

// 行点击处理
const handleRowClick = (row) => {
  currentAssignment.value = row
  detailDialogVisible.value = true
}

// 创建作业
const createAssignment = () => {
  router.push('/teacher/assignment/edit')
}

// 编辑作业
const editAssignment = (assignment) => {
  router.push(`/teacher/assignment/edit/${assignment.id}`)
}

// 批阅作业
const reviewAssignment = (assignment) => {
  router.push(`/teacher/assignment/review/${assignment.id}`)
}

// 删除作业
const deleteAssignment = async (assignment) => {
  try {
    await apiDeleteAssignment(assignment.id)
    const index = assignments.value.findIndex(item => item.id === assignment.id)
    if (index !== -1) {
      assignments.value.splice(index, 1)
    }
    ElMessage.success('作业删除成功')
  } catch (e) {
    console.error('删除作业失败', e)
    ElMessage.error('删除作业失败')
  }
}

// 生命周期钩子
onMounted(() => {
  fetchAssignments()
})
</script>

<style lang="scss" scoped>
.assignment-manage-page {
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
  
  .submission-count {
    font-size: 12px;
    color: #606266;
    text-align: center;
    margin-top: 5px;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  /* 详情对话框样式 */
  .assignment-detail {
    .detail-title {
      font-size: 20px;
      margin: 0 0 20px 0;
      padding-bottom: 10px;
      border-bottom: 1px solid #EBEEF5;
    }
    
    .detail-info {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      grid-gap: 15px;
      margin-bottom: 20px;
      
      .info-item {
        display: flex;
        
        .info-label {
          width: 100px;
          color: #606266;
        }
        
        .info-value {
          font-weight: bold;
        }
      }
    }
    
    .detail-description, .detail-content {
      margin-bottom: 20px;
      
      h4 {
        margin: 0 0 10px 0;
        font-size: 16px;
      }
      
      p {
        margin: 0;
        line-height: 1.6;
      }
    }
    
    .detail-stats {
      margin-bottom: 20px;
      
      h4 {
        margin: 0 0 10px 0;
        font-size: 16px;
      }
      
      .stat-card {
        background-color: #f8f8f8;
        padding: 15px;
        border-radius: 4px;
        text-align: center;
        
        .stat-title {
          color: #909399;
          font-size: 14px;
          margin-bottom: 5px;
        }
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #409EFF;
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