<template>
  <div class="assignment-review-page">
    <div class="page-header">
      <h2 class="title">作业批阅</h2>
      <div class="actions">
        <el-button @click="goBack">返回作业管理</el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <template v-if="assignment">
        <div class="assignment-info">
          <h3 class="assignment-title">{{ assignment.title }}</h3>
          <div class="assignment-meta">
            <span class="course-name">课程：{{ assignment.courseName }}</span>
            <span class="deadline">截止日期：{{ formatDate(assignment.deadline) }}</span>
            <el-tag type="success" v-if="assignment.status === 'active'">进行中</el-tag>
            <el-tag type="info" v-else>已截止</el-tag>
          </div>
          <div class="assignment-description" v-if="assignment.description">
            {{ assignment.description }}
          </div>
        </div>
        
        <el-divider content-position="center">学生提交情况</el-divider>
        
        <div class="filter-bar">
          <el-input
            v-model="searchQuery"
            placeholder="搜索学生姓名"
            prefix-icon="el-icon-search"
            clearable
            @clear="handleSearchClear"
            style="width: 250px;"
          ></el-input>
          
          <el-select v-model="statusFilter" placeholder="提交状态" clearable style="width: 150px; margin-left: 10px;">
            <el-option label="全部" value=""></el-option>
            <el-option label="已提交" value="submitted"></el-option>
            <el-option label="未提交" value="notSubmitted"></el-option>
            <el-option label="已批阅" value="graded"></el-option>
            <el-option label="未批阅" value="notGraded"></el-option>
          </el-select>
          
          <el-select v-model="sortBy" placeholder="排序方式" style="width: 150px; margin-left: 10px;">
            <el-option label="学号升序" value="studentId_asc"></el-option>
            <el-option label="学号降序" value="studentId_desc"></el-option>
            <el-option label="姓名升序" value="name_asc"></el-option>
            <el-option label="姓名降序" value="name_desc"></el-option>
            <el-option label="提交时间升序" value="submitTime_asc"></el-option>
            <el-option label="提交时间降序" value="submitTime_desc"></el-option>
            <el-option label="分数升序" value="score_asc"></el-option>
            <el-option label="分数降序" value="score_desc"></el-option>
          </el-select>
        </div>
        
        <el-table :data="filteredSubmissions" style="width: 100%">
          <el-table-column prop="studentId" label="学号" width="120"></el-table-column>
          <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
          <el-table-column label="提交状态" width="120">
            <template #default="{ row }">
              <el-tag type="success" v-if="row.status === 'submitted' || row.status === 'graded'">已提交</el-tag>
              <el-tag type="danger" v-else>未提交</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="submitTime" label="提交时间" width="180">
            <template #default="{ row }">
              {{ row.submitTime ? formatDate(row.submitTime) : '未提交' }}
            </template>
          </el-table-column>
          <el-table-column label="得分" width="100">
            <template #default="{ row }">
              <span v-if="row.status === 'graded'">{{ row.score }} / {{ assignment.totalScore }}</span>
              <span v-else-if="row.status === 'submitted'">未批阅</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="评语" min-width="200">
            <template #default="{ row }">
              <span v-if="row.status === 'graded'">{{ row.comment || '无评语' }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button 
                v-if="row.status === 'submitted' || row.status === 'graded'" 
                type="primary" 
                size="small" 
                @click="openReviewDialog(row)"
              >
                {{ row.status === 'graded' ? '修改评分' : '评分' }}
              </el-button>
              <el-button 
                v-if="row.status === 'submitted' || row.status === 'graded'" 
                type="info" 
                size="small" 
                @click="viewSubmission(row)"
              >
                查看
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination-container">
          <el-pagination
            layout="total, sizes, prev, pager, next, jumper"
            :total="totalSubmissions"
            :page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          ></el-pagination>
        </div>
      </template>
      
      <div v-else-if="!loading" class="empty-tip">
        <el-empty description="找不到该作业信息"></el-empty>
      </div>
    </el-card>
    
    <!-- 批阅对话框 -->
    <el-dialog
      title="作业批阅"
      v-model="reviewDialogVisible"
      width="50%"
    >
      <template v-if="currentSubmission">
        <div class="student-info">
          <div class="student-name">{{ currentSubmission.studentName }}</div>
          <div class="student-id">学号：{{ currentSubmission.studentId }}</div>
          <div class="submit-time">提交时间：{{ formatDate(currentSubmission.submitTime) }}</div>
        </div>
        
        <el-divider></el-divider>
        
        <div class="submission-content">
          <h4>作业内容</h4>
          <div v-html="currentSubmission.content || '无文本内容'"></div>
          
          <div class="attachment-list" v-if="currentSubmission.attachments && currentSubmission.attachments.length > 0">
            <h4>附件</h4>
            <ul>
              <li v-for="(file, index) in currentSubmission.attachments" :key="index">
                <a :href="file.url" target="_blank">{{ file.name }}</a>
                <span class="file-size">({{ formatFileSize(file.size) }})</span>
              </li>
            </ul>
          </div>
        </div>
        
        <el-divider></el-divider>
        
        <el-form :model="gradeForm" :rules="gradeRules" ref="gradeFormRef" label-width="100px">
          <el-form-item label="分数" prop="score">
            <el-input-number
              v-model="gradeForm.score"
              :min="0"
              :max="assignment.totalScore"
              :step="1"
            ></el-input-number>
            <span class="score-total">/ {{ assignment.totalScore }}</span>
          </el-form-item>
          
          <el-form-item label="评语" prop="comment">
            <el-input
              v-model="gradeForm.comment"
              type="textarea"
              :rows="4"
              placeholder="请输入评语（选填）"
            ></el-input>
          </el-form-item>
        </el-form>
      </template>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reviewDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitGrade">提交评分</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看提交对话框 -->
    <el-dialog
      title="作业提交详情"
      v-model="viewDialogVisible"
      width="60%"
    >
      <template v-if="currentSubmission">
        <div class="student-info">
          <div class="student-name">{{ currentSubmission.studentName }}</div>
          <div class="student-id">学号：{{ currentSubmission.studentId }}</div>
          <div class="submit-time">提交时间：{{ formatDate(currentSubmission.submitTime) }}</div>
          
          <div class="grade-info" v-if="currentSubmission.status === 'graded'">
            <div class="score">得分：{{ currentSubmission.score }} / {{ assignment.totalScore }}</div>
            <div class="comment">评语：{{ currentSubmission.comment || '无评语' }}</div>
          </div>
        </div>
        
        <el-divider></el-divider>
        
        <div class="submission-content">
          <h4>作业内容</h4>
          <div v-html="currentSubmission.content || '无文本内容'"></div>
          
          <div class="attachment-list" v-if="currentSubmission.attachments && currentSubmission.attachments.length > 0">
            <h4>附件</h4>
            <ul>
              <li v-for="(file, index) in currentSubmission.attachments" :key="index">
                <a :href="file.url" target="_blank">{{ file.name }}</a>
                <span class="file-size">({{ formatFileSize(file.size) }})</span>
              </li>
            </ul>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const assignmentId = computed(() => route.params.id)

// 状态
const loading = ref(true)
const assignment = ref(null)
const submissions = ref([])
const searchQuery = ref('')
const statusFilter = ref('')
const sortBy = ref('submitTime_desc')
const currentPage = ref(1)
const pageSize = ref(10)

// 提交详情
const currentSubmission = ref(null)
const reviewDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const gradeFormRef = ref(null)
const gradeForm = reactive({
  score: 0,
  comment: ''
})

const gradeRules = {
  score: [
    { required: true, message: '请输入分数', trigger: 'blur' }
  ]
}

// 计算属性
const filteredSubmissions = computed(() => {
  let result = [...submissions.value]
  
  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item => 
      item.studentName.toLowerCase().includes(query) || 
      item.studentId.toLowerCase().includes(query)
    )
  }
  
  // 状态过滤
  if (statusFilter.value) {
    switch (statusFilter.value) {
      case 'submitted':
        result = result.filter(item => item.status === 'submitted')
        break
      case 'notSubmitted':
        result = result.filter(item => item.status === 'notSubmitted')
        break
      case 'graded':
        result = result.filter(item => item.status === 'graded')
        break
      case 'notGraded':
        result = result.filter(item => item.status === 'submitted')
        break
    }
  }
  
  // 排序
  if (sortBy.value) {
    const [field, direction] = sortBy.value.split('_')
    result.sort((a, b) => {
      let compareResult = 0
      
      switch (field) {
        case 'studentId':
          compareResult = a.studentId.localeCompare(b.studentId)
          break
        case 'name':
          compareResult = a.studentName.localeCompare(b.studentName)
          break
        case 'submitTime':
          if (!a.submitTime) return 1
          if (!b.submitTime) return -1
          compareResult = new Date(a.submitTime) - new Date(b.submitTime)
          break
        case 'score':
          if (a.status !== 'graded') return 1
          if (b.status !== 'graded') return -1
          compareResult = a.score - b.score
          break
      }
      
      return direction === 'asc' ? compareResult : -compareResult
    })
  }
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

const totalSubmissions = computed(() => {
  let result = [...submissions.value]
  
  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item => 
      item.studentName.toLowerCase().includes(query) || 
      item.studentId.toLowerCase().includes(query)
    )
  }
  
  // 状态过滤
  if (statusFilter.value) {
    switch (statusFilter.value) {
      case 'submitted':
        result = result.filter(item => item.status === 'submitted')
        break
      case 'notSubmitted':
        result = result.filter(item => item.status === 'notSubmitted')
        break
      case 'graded':
        result = result.filter(item => item.status === 'graded')
        break
      case 'notGraded':
        result = result.filter(item => item.status === 'submitted')
        break
    }
  }
  
  return result.length
})

// 方法
const fetchAssignmentData = () => {
  loading.value = true
  
  // 模拟API请求
  setTimeout(() => {
    assignment.value = {
      id: assignmentId.value,
      title: 'JavaScript闭包实践作业',
      courseName: 'JavaScript高级编程',
      description: '请根据课程内容，完成以下闭包相关的编程练习，并提交代码和说明文档。',
      deadline: '2023-12-01T23:59:59',
      totalScore: 100,
      status: 'active'
    }
    
    submissions.value = [
      {
        id: 1,
        studentId: '2023001',
        studentName: '张三',
        status: 'graded',
        submitTime: '2023-11-20T14:30:00',
        content: '<p>我的闭包实践作业</p><pre><code>function counter() {\n  let count = 0;\n  return function() {\n    return ++count;\n  }\n}</code></pre>',
        score: 85,
        comment: '理解正确，代码实现简洁清晰，可以加入更多的应用示例',
        attachments: [
          { name: '闭包实践.pdf', url: '#', size: 1024 * 1024 }
        ]
      },
      {
        id: 2,
        studentId: '2023002',
        studentName: '李四',
        status: 'submitted',
        submitTime: '2023-11-22T16:45:00',
        content: '<p>闭包实践作业提交</p><p>代码见附件</p>',
        attachments: [
          { name: '闭包作业.zip', url: '#', size: 2.5 * 1024 * 1024 }
        ]
      },
      {
        id: 3,
        studentId: '2023003',
        studentName: '王五',
        status: 'notSubmitted'
      },
      {
        id: 4,
        studentId: '2023004',
        studentName: '赵六',
        status: 'graded',
        submitTime: '2023-11-19T09:15:00',
        content: '<p>闭包练习</p><pre><code>// 实现私有变量\nfunction createCounter() {\n  let count = 0;\n  return {\n    increment() { count += 1; },\n    decrement() { count -= 1; },\n    getCount() { return count; }\n  };\n}</code></pre>',
        score: 92,
        comment: '代码实现优秀，能灵活运用闭包实现模块化',
        attachments: []
      },
      {
        id: 5,
        studentId: '2023005',
        studentName: '钱七',
        status: 'submitted',
        submitTime: '2023-11-21T22:30:00',
        content: '<p>闭包作业提交</p>',
        attachments: [
          { name: '作业文档.docx', url: '#', size: 0.8 * 1024 * 1024 }
        ]
      }
    ]
    
    loading.value = false
  }, 800)
}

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

const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

const handleSearchClear = () => {
  searchQuery.value = ''
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

const goBack = () => {
  router.push('/teacher/assignments')
}

const openReviewDialog = (submission) => {
  currentSubmission.value = submission
  
  // 填充表单
  if (submission.status === 'graded') {
    gradeForm.score = submission.score
    gradeForm.comment = submission.comment || ''
  } else {
    gradeForm.score = 0
    gradeForm.comment = ''
  }
  
  reviewDialogVisible.value = true
  
  // 重置表单验证
  if (gradeFormRef.value) {
    gradeFormRef.value.resetFields()
  }
}

const viewSubmission = (submission) => {
  currentSubmission.value = submission
  viewDialogVisible.value = true
}

const submitGrade = async () => {
  if (!gradeFormRef.value) return
  
  try {
    await gradeFormRef.value.validate()
    
    // 模拟API请求
    setTimeout(() => {
      // 更新本地数据
      const index = submissions.value.findIndex(s => s.id === currentSubmission.value.id)
      if (index !== -1) {
        submissions.value[index].status = 'graded'
        submissions.value[index].score = gradeForm.score
        submissions.value[index].comment = gradeForm.comment
        
        // 同步当前查看的提交
        currentSubmission.value.status = 'graded'
        currentSubmission.value.score = gradeForm.score
        currentSubmission.value.comment = gradeForm.comment
      }
      
      reviewDialogVisible.value = false
      ElMessage.success('评分提交成功')
    }, 500)
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 生命周期钩子
onMounted(() => {
  fetchAssignmentData()
})
</script>

<style lang="scss" scoped>
.assignment-review-page {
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
  
  .assignment-info {
    margin-bottom: 20px;
    
    .assignment-title {
      font-size: 18px;
      margin: 0 0 10px 0;
    }
    
    .assignment-meta {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
      color: #606266;
      font-size: 14px;
      
      > * {
        margin-right: 15px;
      }
    }
    
    .assignment-description {
      color: #606266;
      line-height: 1.5;
    }
  }
  
  .filter-bar {
    display: flex;
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  /* 批阅对话框样式 */
  .student-info {
    margin-bottom: 20px;
    
    .student-name {
      font-size: 18px;
      font-weight: bold;
      margin-bottom: 5px;
    }
    
    .student-id, .submit-time {
      color: #606266;
      margin-bottom: 5px;
    }
    
    .grade-info {
      margin-top: 10px;
      padding: 10px;
      background-color: #f8f8f8;
      border-radius: 4px;
      
      .score {
        color: #e6a23c;
        font-weight: bold;
        margin-bottom: 5px;
      }
    }
  }
  
  .submission-content {
    h4 {
      margin: 15px 0 10px;
      font-size: 16px;
    }
    
    pre {
      background-color: #f8f8f8;
      padding: 10px;
      border-radius: 4px;
      overflow: auto;
    }
    
    .attachment-list {
      margin-top: 15px;
      
      ul {
        list-style: none;
        padding: 0;
        
        li {
          margin-bottom: 5px;
          
          .file-size {
            color: #909399;
            font-size: 12px;
            margin-left: 5px;
          }
        }
      }
    }
  }
  
  .score-total {
    margin-left: 5px;
    color: #606266;
  }
}
</style> 