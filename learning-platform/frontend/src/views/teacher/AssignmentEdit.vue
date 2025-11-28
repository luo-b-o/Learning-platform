<template>
  <div class="assignment-edit-page">
    <div class="page-header">
      <h2 class="title">{{ isEdit ? '编辑作业' : '创建作业' }}</h2>
      <div class="actions">
        <el-button @click="goBack">返回作业管理</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入作业标题"></el-input>
        </el-form-item>
        
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            ></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            placeholder="选择截止日期"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
        
        <el-form-item label="总分" prop="totalScore">
          <el-input-number v-model="form.totalScore" :min="1" :max="100" style="width: 200px"></el-input-number>
        </el-form-item>
        
        <el-form-item label="作业说明" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入作业说明"
          ></el-input>
        </el-form-item>
        
        <el-divider content-position="left">作业内容</el-divider>
        
        <el-form-item label="内容类型" prop="contentType">
          <el-radio-group v-model="form.contentType">
            <el-radio label="text">文本编辑</el-radio>
            <el-radio label="richText">富文本编辑</el-radio>
            <el-radio label="fileUpload">文件上传</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="form.contentType === 'text' || form.contentType === 'richText'">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="10"
            placeholder="请输入作业内容"
          ></el-input>
        </el-form-item>
        
        <el-form-item v-if="form.contentType === 'fileUpload'" label="附件">
          <el-upload
            class="upload-demo"
            action="/api/upload/file"
            :file-list="fileList"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            multiple
          >
            <el-button type="primary">上传文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持任意类型文件，单个文件不超过50MB</div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-divider content-position="left">附加选项</el-divider>
        
        <el-form-item label="发布状态">
          <el-switch
            v-model="form.isPublished"
            :active-value="true"
            :inactive-value="false"
            active-text="已发布"
            inactive-text="草稿"
          ></el-switch>
        </el-form-item>
        
        <el-form-item label="允许逾期提交">
          <el-switch
            v-model="form.allowLateSubmission"
            :active-value="true"
            :inactive-value="false"
          ></el-switch>
        </el-form-item>
        
        <el-form-item v-if="form.allowLateSubmission" label="逾期扣分">
          <el-input-number
            v-model="form.lateSubmissionPenalty"
            :min="0"
            :max="100"
            :step="5"
            :precision="0"
          ></el-input-number>
          <span class="penalty-unit">%</span>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAssignment, createAssignment, updateAssignment } from '@/api/assignment'

const route = useRoute()
const router = useRouter()
const assignmentId = computed(() => route.params.id)
const isEdit = computed(() => !!assignmentId.value)

const loading = ref(false)
const formRef = ref(null)
const fileList = ref([])

// 表单数据
const form = reactive({
  title: '',
  courseId: '',
  deadline: '',
  totalScore: 100,
  description: '',
  contentType: 'text',
  content: '',
  attachments: [],
  isPublished: false,
  allowLateSubmission: false,
  lateSubmissionPenalty: 10
})

// 验证规则
const rules = {
  title: [
    { required: true, message: '请输入作业标题', trigger: 'blur' },
    { min: 3, max: 100, message: '长度在3到100个字符之间', trigger: 'blur' }
  ],
  courseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  deadline: [
    { required: true, message: '请选择截止日期', trigger: 'change' }
  ],
  totalScore: [
    { required: true, message: '请输入总分', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入作业说明', trigger: 'blur' }
  ]
}

// 课程列表
// TODO: 如需使用真实课程列表，可后续对接课程接口
const courses = ref([
  { id: 1, name: '课程1' },
  { id: 2, name: '课程2' },
  { id: 3, name: '课程3' }
])

// 获取作业数据
const fetchAssignmentData = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getAssignment(assignmentId.value)
    const data = res.data
    if (!data) {
      ElMessage.error('作业不存在')
      router.push('/teacher/assignments')
      return
    }

    form.title = data.title || ''
    form.courseId = data.courseId || ''
    // 使用后端的 endTime 作为截止时间
    form.deadline = data.endTime || ''
    form.totalScore = 100
    form.description = data.content || ''
    form.contentType = 'text'
    form.content = data.content || ''
    form.isPublished = true
    form.allowLateSubmission = false
    form.lateSubmissionPenalty = 0

    // 附件功能暂未接入后端，这里先保持为空
    form.attachments = []
    fileList.value = []
  } catch (e) {
    console.error('加载作业详情失败', e)
    ElMessage.error('加载作业详情失败')
  } finally {
    loading.value = false
  }
}

// 文件上传处理
const handleUploadSuccess = (response, file) => {
  form.attachments.push({
    name: file.name,
    url: response.url,
    size: file.size
  })
  ElMessage.success('文件上传成功')
}

const handleRemove = (file) => {
  const index = form.attachments.findIndex(item => item.name === file.name)
  if (index !== -1) {
    form.attachments.splice(index, 1)
  }
}

// 构建提交给后端的作业数据
const buildAssignmentPayload = () => {
  const now = new Date()
  // 如果没有单独设置开始时间，这里简单使用当前时间
  return {
    courseId: form.courseId ? Number(form.courseId) : null,
    title: form.title,
    content: form.description || form.content || '',
    startTime: now,
    endTime: form.deadline || now
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    const payload = buildAssignmentPayload()
    loading.value = true

    if (isEdit.value) {
      await updateAssignment(assignmentId.value, payload)
      ElMessage.success('作业更新成功!')
    } else {
      await createAssignment(payload)
      ElMessage.success('作业创建成功!')
    }

    router.push('/teacher/assignments')
  } catch (error) {
    console.error('表单验证失败或保存失败:', error)
    if (error?.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('保存作业失败')
    }
  } finally {
    loading.value = false
  }
}

// 返回上一页
const goBack = () => {
  if (isFormChanged()) {
    ElMessageBox.confirm(
      '你有未保存的更改，确定要离开吗？',
      '提示',
      {
        confirmButtonText: '确定离开',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      router.back()
    }).catch(() => {
      // 用户取消
    })
  } else {
    router.back()
  }
}

// 检查表单是否有修改
const isFormChanged = () => {
  // 简单判断，实际项目中应该比较表单数据和原始数据
  return true
}

// 生命周期钩子
onMounted(() => {
  fetchAssignmentData()
})
</script>

<style lang="scss" scoped>
.assignment-edit-page {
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
  
  .penalty-unit {
    margin-left: 8px;
    color: #606266;
  }
  
  .upload-demo {
    width: 100%;
  }
}
</style> 