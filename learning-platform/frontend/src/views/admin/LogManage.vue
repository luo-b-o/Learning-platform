<template>
  <div class="log-manage-page">
    <div class="page-header">
      <h2 class="title">系统日志</h2>
      <div class="actions">
        <el-button type="primary" @click="exportLogs">
          <el-icon><Download /></el-icon> 导出日志
        </el-button>
        <el-button type="success" @click="refreshData">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <div class="filter-form">
        <el-form :inline="true" :model="filterForm">
          <el-form-item label="日志类型">
            <el-select v-model="filterForm.type" placeholder="全部类型" clearable>
              <el-option label="用户操作" value="user"></el-option>
              <el-option label="系统事件" value="system"></el-option>
              <el-option label="错误警告" value="error"></el-option>
              <el-option label="安全相关" value="security"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="级别">
            <el-select v-model="filterForm.level" placeholder="全部级别" clearable>
              <el-option label="INFO" value="info"></el-option>
              <el-option label="WARNING" value="warning"></el-option>
              <el-option label="ERROR" value="error"></el-option>
              <el-option label="DEBUG" value="debug"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="filterForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 260px"
            ></el-date-picker>
          </el-form-item>
          
          <el-form-item label="关键词">
            <el-input 
              v-model="filterForm.keyword" 
              placeholder="搜索关键词" 
              clearable
              @keyup.enter="handleFilter"
            ></el-input>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleFilter">查询</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table :data="pagedLogs" style="width: 100%">
        <el-table-column type="index" width="50"></el-table-column>
        <el-table-column prop="timestamp" label="时间" width="180" sortable>
          <template #default="{ row }">
            {{ formatDateTime(row.timestamp) }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)" effect="dark">
              {{ row.level }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户" width="120"></el-table-column>
        <el-table-column prop="ip" label="IP地址" width="140"></el-table-column>
        <el-table-column prop="action" label="操作/事件" min-width="150"></el-table-column>
        <el-table-column prop="message" label="详细信息" min-width="250"></el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small"
              @click="viewLogDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalLogs"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>
    
    <!-- 日志详情对话框 -->
    <el-dialog
      title="日志详情"
      v-model="detailDialogVisible"
      width="60%"
    >
      <template v-if="currentLog">
        <div class="log-detail">
          <div class="detail-header">
            <div class="header-item">
              <span class="label">时间：</span>
              <span class="value">{{ formatDateTime(currentLog.timestamp) }}</span>
            </div>
            <div class="header-item">
              <span class="label">类型：</span>
              <el-tag :type="getTypeTagType(currentLog.type)">
                {{ getTypeName(currentLog.type) }}
              </el-tag>
            </div>
            <div class="header-item">
              <span class="label">级别：</span>
              <el-tag :type="getLevelTagType(currentLog.level)" effect="dark">
                {{ currentLog.level }}
              </el-tag>
            </div>
            <div class="header-item">
              <span class="label">用户：</span>
              <span class="value">{{ currentLog.username }}</span>
            </div>
          </div>
          
          <el-divider></el-divider>
          
          <div class="detail-section">
            <div class="section-item">
              <span class="label">IP地址：</span>
              <span class="value">{{ currentLog.ip }}</span>
            </div>
            <div class="section-item">
              <span class="label">操作/事件：</span>
              <span class="value">{{ currentLog.action }}</span>
            </div>
            <div class="section-item">
              <span class="label">URL：</span>
              <span class="value">{{ currentLog.url || '-' }}</span>
            </div>
            <div class="section-item">
              <span class="label">方法：</span>
              <span class="value">{{ currentLog.method || '-' }}</span>
            </div>
            <div class="section-item">
              <span class="label">操作系统：</span>
              <span class="value">{{ currentLog.os || '-' }}</span>
            </div>
            <div class="section-item">
              <span class="label">浏览器：</span>
              <span class="value">{{ currentLog.browser || '-' }}</span>
            </div>
          </div>
          
          <div class="detail-section">
            <div class="section-title">详细信息</div>
            <div class="message-content">
              {{ currentLog.message }}
            </div>
          </div>
          
          <div v-if="currentLog.stackTrace" class="detail-section">
            <div class="section-title">堆栈跟踪</div>
            <pre class="stack-trace">{{ currentLog.stackTrace }}</pre>
          </div>
          
          <div v-if="currentLog.params" class="detail-section">
            <div class="section-title">请求参数</div>
            <pre class="params">{{ JSON.stringify(currentLog.params, null, 2) }}</pre>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const detailDialogVisible = ref(false)
const currentLog = ref(null)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)

// 过滤相关
const filterForm = reactive({
  type: '',
  level: '',
  dateRange: null,
  keyword: ''
})

// 日志列表
const logs = ref([])

// 获取日志列表
const fetchLogs = () => {
  loading.value = true
  
  // 模拟API请求
  setTimeout(() => {
    logs.value = [
      {
        id: 1,
        timestamp: '2023-11-01T08:20:30',
        type: 'user',
        level: 'INFO',
        username: 'admin',
        ip: '192.168.1.100',
        action: '用户登录',
        message: '管理员用户登录成功',
        browser: 'Chrome 118.0.0',
        os: 'Windows 10',
        method: 'POST',
        url: '/api/auth/login'
      },
      {
        id: 2,
        timestamp: '2023-11-01T09:15:45',
        type: 'system',
        level: 'INFO',
        username: 'system',
        ip: '192.168.1.1',
        action: '系统启动',
        message: '应用服务器启动完成，初始化资源池'
      },
      {
        id: 3,
        timestamp: '2023-11-01T10:30:22',
        type: 'user',
        level: 'INFO',
        username: 'teacher1',
        ip: '192.168.1.101',
        action: '创建课程',
        message: '教师用户创建了新课程：JavaScript高级编程',
        browser: 'Firefox 117.0',
        os: 'macOS 12.6',
        method: 'POST',
        url: '/api/courses'
      },
      {
        id: 4,
        timestamp: '2023-11-01T11:45:10',
        type: 'error',
        level: 'ERROR',
        username: 'student1',
        ip: '192.168.1.102',
        action: '提交作业',
        message: '提交作业时发生错误：文件上传失败',
        browser: 'Chrome 118.0.0',
        os: 'Windows 11',
        method: 'POST',
        url: '/api/assignments/submit',
        stackTrace: 'java.io.IOException: 无法保存文件\n  at com.learning.platform.service.FileService.saveFile(FileService.java:78)\n  at com.learning.platform.controller.AssignmentController.submitAssignment(AssignmentController.java:142)'
      },
      {
        id: 5,
        timestamp: '2023-11-01T13:20:15',
        type: 'security',
        level: 'WARNING',
        username: 'unknown',
        ip: '203.0.113.42',
        action: '登录尝试失败',
        message: '多次登录尝试失败，可能存在暴力破解尝试',
        method: 'POST',
        url: '/api/auth/login'
      },
      {
        id: 6,
        timestamp: '2023-11-01T14:10:55',
        type: 'user',
        level: 'INFO',
        username: 'admin',
        ip: '192.168.1.100',
        action: '更新用户状态',
        message: '管理员禁用了用户账号：student2',
        browser: 'Chrome 118.0.0',
        os: 'Windows 10',
        method: 'PUT',
        url: '/api/users/5/status'
      },
      {
        id: 7,
        timestamp: '2023-11-01T15:05:30',
        type: 'system',
        level: 'INFO',
        username: 'system',
        ip: '192.168.1.1',
        action: '定时任务执行',
        message: '执行了系统数据备份定时任务'
      },
      {
        id: 8,
        timestamp: '2023-11-01T16:30:12',
        type: 'error',
        level: 'ERROR',
        username: 'system',
        ip: '192.168.1.1',
        action: '数据库连接',
        message: '数据库连接池出现异常，尝试重新连接',
        stackTrace: 'java.sql.SQLException: 连接超时\n  at com.learning.platform.config.DatabaseConfig.getConnection(DatabaseConfig.java:125)\n  at com.learning.platform.service.CourseService.getCourses(CourseService.java:56)'
      },
      {
        id: 9,
        timestamp: '2023-11-01T17:45:20',
        type: 'user',
        level: 'INFO',
        username: 'teacher2',
        ip: '192.168.1.103',
        action: '发布作业',
        message: '教师发布了新作业：Vue组件开发实践',
        browser: 'Safari 16.0',
        os: 'macOS 13.0',
        method: 'POST',
        url: '/api/assignments'
      },
      {
        id: 10,
        timestamp: '2023-11-01T19:15:40',
        type: 'security',
        level: 'WARNING',
        username: 'admin',
        ip: '192.168.1.100',
        action: '权限变更',
        message: '管理员修改了用户权限：teacher1 添加了课程管理权限',
        browser: 'Chrome 118.0.0',
        os: 'Windows 10',
        method: 'PUT',
        url: '/api/users/2/roles'
      }
    ]
    
    loading.value = false
  }, 800)
}

// 计算属性：过滤后的日志
const filteredLogs = computed(() => {
  let result = [...logs.value]
  
  // 类型过滤
  if (filterForm.type) {
    result = result.filter(item => item.type === filterForm.type)
  }
  
  // 级别过滤
  if (filterForm.level) {
    result = result.filter(item => item.level.toLowerCase() === filterForm.level.toLowerCase())
  }
  
  // 日期范围过滤
  if (filterForm.dateRange && filterForm.dateRange[0] && filterForm.dateRange[1]) {
    const startDate = new Date(filterForm.dateRange[0])
    startDate.setHours(0, 0, 0, 0)
    
    const endDate = new Date(filterForm.dateRange[1])
    endDate.setHours(23, 59, 59, 999)
    
    result = result.filter(item => {
      const logDate = new Date(item.timestamp)
      return logDate >= startDate && logDate <= endDate
    })
  }
  
  // 关键词过滤
  if (filterForm.keyword) {
    const keyword = filterForm.keyword.toLowerCase()
    result = result.filter(item => 
      item.username.toLowerCase().includes(keyword) || 
      item.action.toLowerCase().includes(keyword) || 
      item.message.toLowerCase().includes(keyword)
    )
  }
  
  return result
})

// 计算属性：分页后的日志
const pagedLogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredLogs.value.slice(start, end)
})

// 计算属性：总日志数
const totalLogs = computed(() => filteredLogs.value.length)

// 类型名称映射
const getTypeName = (type) => {
  const typeMap = {
    'user': '用户操作',
    'system': '系统事件',
    'error': '错误警告',
    'security': '安全相关'
  }
  return typeMap[type] || type
}

// 类型标签样式映射
const getTypeTagType = (type) => {
  const typeMap = {
    'user': 'primary',
    'system': 'info',
    'error': 'danger',
    'security': 'warning'
  }
  return typeMap[type] || 'info'
}

// 级别标签样式映射
const getLevelTagType = (level) => {
  const levelMap = {
    'INFO': 'info',
    'WARNING': 'warning',
    'ERROR': 'danger',
    'DEBUG': 'success'
  }
  return levelMap[level] || 'info'
}

// 格式化日期时间
const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 刷新数据
const refreshData = () => {
  fetchLogs()
}

// 处理过滤
const handleFilter = () => {
  currentPage.value = 1
}

// 重置过滤
const resetFilter = () => {
  filterForm.type = ''
  filterForm.level = ''
  filterForm.dateRange = null
  filterForm.keyword = ''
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

// 查看日志详情
const viewLogDetail = (log) => {
  currentLog.value = log
  detailDialogVisible.value = true
}

// 导出日志
const exportLogs = () => {
  ElMessage.success('日志导出功能开发中...')
}

// 生命周期钩子
onMounted(() => {
  fetchLogs()
})
</script>

<style lang="scss" scoped>
.log-manage-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
    
    .actions {
      .el-button {
        margin-left: 10px;
      }
    }
  }
  
  .filter-form {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  .log-detail {
    .detail-header {
      display: flex;
      flex-wrap: wrap;
      gap: 15px;
      
      .header-item {
        display: flex;
        align-items: center;
        
        .label {
          font-weight: bold;
          margin-right: 5px;
          color: #606266;
        }
      }
    }
    
    .detail-section {
      margin-top: 20px;
      
      .section-title {
        font-weight: bold;
        font-size: 16px;
        margin-bottom: 10px;
        color: #303133;
      }
      
      .section-item {
        margin-bottom: 10px;
        
        .label {
          font-weight: bold;
          margin-right: 5px;
          color: #606266;
        }
      }
      
      .message-content {
        background-color: #f8f8f8;
        padding: 10px;
        border-radius: 4px;
        white-space: pre-line;
        line-height: 1.5;
      }
      
      .stack-trace, .params {
        background-color: #f8f8f8;
        padding: 10px;
        border-radius: 4px;
        font-family: monospace;
        white-space: pre-wrap;
        word-break: break-all;
        max-height: 200px;
        overflow-y: auto;
        font-size: 12px;
        line-height: 1.5;
      }
    }
  }
}
</style> 