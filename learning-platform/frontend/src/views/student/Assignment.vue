<template>
  <div class="assignment-page">
    <div class="page-header">
      <h2 class="title">作业详情</h2>
      <p class="subtitle">查看和提交您的课程作业</p>
    </div>
    
    <el-card class="assignment-card" v-if="assignment">
      <div class="assignment-header">
        <h3 class="assignment-title">{{ assignment.title }}</h3>
        <div class="assignment-meta">
          <span class="course-name">所属课程: {{ assignment.courseName }}</span>
          <span class="deadline">截止日期: {{ assignment.deadline }}</span>
          <el-tag 
            :type="getStatusType(assignment.status)" 
            effect="dark"
          >
            {{ getStatusText(assignment.status) }}
          </el-tag>
        </div>
      </div>
      
      <div class="assignment-content" v-html="assignment.content"></div>
      
      <div class="assignment-attachments" v-if="assignment.attachments && assignment.attachments.length > 0">
        <h4>附件材料</h4>
        <ul class="attachment-list">
          <li v-for="(file, index) in assignment.attachments" :key="index" class="attachment-item">
            <i class="el-icon-document"></i>
            <span class="file-name">{{ file.name }}</span>
            <el-button type="text" @click="downloadFile(file)">下载</el-button>
          </li>
        </ul>
      </div>
      
      <el-divider></el-divider>
      
      <div class="submission-section">
        <h4>作业提交</h4>
        
        <div v-if="assignment.status === 'completed'" class="submission-result">
          <div class="score-info">
            <span class="score-label">得分:</span>
            <span class="score-value">{{ assignment.score }}</span>
            <span class="total-score">/ {{ assignment.totalScore }}</span>
          </div>
          
          <div class="feedback" v-if="assignment.feedback">
            <h5>教师评语</h5>
            <div class="feedback-content">{{ assignment.feedback }}</div>
          </div>
          
          <div class="submission-content">
            <h5>您的提交</h5>
            <div v-html="assignment.submissionContent"></div>
            
            <div v-if="assignment.submissionFiles && assignment.submissionFiles.length > 0" class="submission-files">
              <h5>提交的文件</h5>
              <ul class="file-list">
                <li v-for="(file, index) in assignment.submissionFiles" :key="index" class="file-item">
                  <i class="el-icon-document"></i>
                  <span class="file-name">{{ file.name }}</span>
                  <el-button type="text" @click="downloadFile(file)">下载</el-button>
                </li>
              </ul>
            </div>
          </div>
        </div>
        
        <div v-else-if="assignment.status === 'submitted'" class="submission-pending">
          <el-alert
            title="作业已提交，等待教师批阅"
            type="info"
            :closable="false"
            description="您已经提交了此作业，教师正在批阅中，请耐心等待。"
          ></el-alert>
          
          <div class="submission-preview">
            <h5>您的提交</h5>
            <div v-html="assignment.submissionContent"></div>
            
            <div v-if="assignment.submissionFiles && assignment.submissionFiles.length > 0" class="submission-files">
              <h5>提交的文件</h5>
              <ul class="file-list">
                <li v-for="(file, index) in assignment.submissionFiles" :key="index" class="file-item">
                  <i class="el-icon-document"></i>
                  <span class="file-name">{{ file.name }}</span>
                  <el-button type="text" @click="downloadFile(file)">下载</el-button>
                </li>
              </ul>
            </div>
          </div>
        </div>
        
        <div v-else-if="isExpired" class="submission-expired">
          <el-alert
            title="作业提交已截止"
            type="error"
            :closable="false"
            description="抱歉，此作业已过提交截止日期。如有特殊情况，请直接联系授课教师。"
          ></el-alert>
        </div>
        
        <div v-else class="submission-form">
          <el-form :model="submissionForm" ref="submissionFormRef" label-position="top">
            <el-form-item label="作业内容" prop="content">
              <el-input
                v-model="submissionForm.content"
                type="textarea"
                :rows="8"
                placeholder="请输入您的作业内容"
              ></el-input>
            </el-form-item>
            
            <el-form-item label="上传文件">
              <el-upload
                action="#"
                :auto-upload="false"
                multiple
                :file-list="submissionForm.files"
                :on-change="handleFileChange"
                :on-remove="handleFileRemove"
              >
                <el-button type="primary">选择文件</el-button>
                <template #tip>
                  <div class="el-upload__tip">
                    支持任意格式文件，单个文件不超过10MB
                  </div>
                </template>
              </el-upload>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="submitAssignment">提交作业</el-button>
              <el-button @click="saveAsDraft">保存为草稿</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-card>
    
    <el-empty v-else description="未找到作业信息"></el-empty>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const assignmentId = route.params.id

// 作业信息
const assignment = ref(null)
const submissionFormRef = ref(null)

// 判断是否过期
const isExpired = computed(() => {
  if (!assignment.value || !assignment.value.deadline) return false
  const now = new Date()
  const deadline = new Date(assignment.value.deadline)
  return now > deadline
})

// 提交表单
const submissionForm = reactive({
  content: '',
  files: []
})

// 状态文本和类型
const getStatusText = (status) => {
  const statusMap = {
    'pending': '待完成',
    'draft': '草稿',
    'submitted': '已提交',
    'completed': '已批阅',
    'expired': '已截止'
  }
  return statusMap[status] || '未知状态'
}

const getStatusType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'draft': 'info',
    'submitted': 'primary',
    'completed': 'success',
    'expired': 'danger'
  }
  return typeMap[status] || 'info'
}

// 文件相关方法
const handleFileChange = (file, fileList) => {
  submissionForm.files = fileList
}

const handleFileRemove = (file, fileList) => {
  submissionForm.files = fileList
}

const downloadFile = (file) => {
  // 这里应该调用下载API
  console.log('下载文件:', file.name)
  ElMessage.success(`文件 ${file.name} 开始下载`)
}

// 提交作业
const submitAssignment = async () => {
  if (!submissionForm.content && submissionForm.files.length === 0) {
    return ElMessage.warning('请至少输入作业内容或上传文件')
  }
  
  try {
    await ElMessageBox.confirm('确认提交作业？提交后将不能再修改。', '提交确认', {
      confirmButtonText: '确认提交',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 模拟提交
    assignment.value.status = 'submitted'
    assignment.value.submissionContent = submissionForm.content
    assignment.value.submissionFiles = submissionForm.files.map(file => ({
      name: file.name,
      url: URL.createObjectURL(file.raw)
    }))
    
    ElMessage.success('作业提交成功')
  } catch (error) {
    console.log('提交取消')
  }
}

// 保存草稿
const saveAsDraft = () => {
  // 模拟保存
  assignment.value.status = 'draft'
  ElMessage.success('草稿保存成功')
}

// 获取作业数据
const fetchAssignment = () => {
  // 模拟API请求
  setTimeout(() => {
    // 模拟数据
    assignment.value = {
      id: assignmentId,
      title: 'JavaScript闭包与作用域实践',
      courseName: 'JavaScript高级编程',
      deadline: '2023-05-30 23:59:59',
      content: `
        <h4>作业目标</h4>
        <p>本次作业旨在帮助你理解JavaScript中的闭包概念和作用域链，通过实践来巩固所学知识。</p>
        
        <h4>作业要求</h4>
        <ol>
          <li>创建至少3个不同的闭包实例，展示闭包的不同用法</li>
          <li>解释每个闭包的工作原理，以及其中的作用域链关系</li>
          <li>提供能够证明闭包特性的测试用例</li>
          <li>讨论闭包的优缺点，以及在实际项目中的应用场景</li>
        </ol>
        
        <h4>评分标准</h4>
        <ul>
          <li>闭包实现的正确性：40%</li>
          <li>原理解释的准确性：30%</li>
          <li>测试用例的有效性：20%</li>
          <li>讨论的深度和广度：10%</li>
        </ul>
      `,
      attachments: [
        { name: '闭包实例参考.pdf', url: '#' },
        { name: '作用域链图解.png', url: '#' }
      ],
      status: 'pending',
      totalScore: 100
    }
  }, 500)
}

// 生命周期钩子
onMounted(() => {
  fetchAssignment()
})
</script>

<style lang="scss" scoped>
.assignment-page {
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
  
  .assignment-card {
    margin-bottom: 20px;
    
    .assignment-header {
      margin-bottom: 20px;
      
      .assignment-title {
        font-size: 20px;
        margin: 0 0 10px 0;
      }
      
      .assignment-meta {
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        color: #606266;
        font-size: 14px;
        
        .course-name, .deadline {
          margin-right: 20px;
        }
      }
    }
    
    .assignment-content {
      margin-bottom: 20px;
      line-height: 1.6;
      
      h4 {
        font-size: 16px;
        margin: 15px 0 10px 0;
      }
      
      p {
        margin: 10px 0;
      }
      
      ul, ol {
        padding-left: 20px;
        margin: 10px 0;
      }
    }
    
    .assignment-attachments {
      margin-bottom: 20px;
      
      h4 {
        font-size: 16px;
        margin: 0 0 10px 0;
      }
      
      .attachment-list {
        list-style: none;
        padding: 0;
        margin: 0;
        
        .attachment-item {
          display: flex;
          align-items: center;
          padding: 8px 0;
          border-bottom: 1px solid #ebeef5;
          
          &:last-child {
            border-bottom: none;
          }
          
          i {
            margin-right: 10px;
            color: #909399;
          }
          
          .file-name {
            flex: 1;
          }
        }
      }
    }
    
    .submission-section {
      h4, h5 {
        font-size: 16px;
        margin: 0 0 15px 0;
      }
      
      .submission-result {
        .score-info {
          margin-bottom: 15px;
          
          .score-label {
            font-size: 16px;
            font-weight: bold;
            margin-right: 5px;
          }
          
          .score-value {
            font-size: 24px;
            color: #409EFF;
            font-weight: bold;
          }
          
          .total-score {
            color: #666;
          }
        }
        
        .feedback {
          margin-bottom: 20px;
          padding: 15px;
          background-color: #f8f8f8;
          border-radius: 4px;
          
          h5 {
            margin-top: 0;
          }
          
          .feedback-content {
            line-height: 1.6;
          }
        }
      }
      
      .submission-preview, .submission-content {
        margin-top: 20px;
      }
      
      .submission-pending {
        .el-alert {
          margin-bottom: 20px;
        }
      }
      
      .submission-files {
        margin-top: 15px;
        
        .file-list {
          list-style: none;
          padding: 0;
          margin: 0;
          
          .file-item {
            display: flex;
            align-items: center;
            padding: 8px 0;
            border-bottom: 1px solid #ebeef5;
            
            &:last-child {
              border-bottom: none;
            }
            
            i {
              margin-right: 10px;
              color: #909399;
            }
            
            .file-name {
              flex: 1;
            }
          }
        }
      }
    }
  }
}
</style> 