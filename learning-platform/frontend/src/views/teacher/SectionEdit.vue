<template>
  <div class="section-edit-page">
    <div class="page-header">
      <h2 class="title">{{ isEdit ? '编辑小节' : '创建小节' }}</h2>
      <div class="actions">
        <el-button @click="goBack">返回章节管理</el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="小节名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入小节名称"></el-input>
        </el-form-item>
        
        <el-form-item label="内容类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择内容类型" style="width: 100%">
            <el-option label="视频" value="video"></el-option>
            <el-option label="文章" value="article"></el-option>
            <el-option label="练习" value="exercise"></el-option>
            <el-option label="附件" value="attachment"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="学习时长" v-if="form.type === 'video' || form.type === 'article'" prop="duration">
          <el-input-number v-model="form.duration" :min="1" :max="999" placeholder="分钟"></el-input-number>
        </el-form-item>
        
        <div v-if="form.type === 'video'">
          <el-form-item label="视频来源" prop="videoSource">
            <el-radio-group v-model="form.videoSource">
              <el-radio label="upload">上传视频</el-radio>
              <el-radio label="link">外部链接</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="视频文件" v-if="form.videoSource === 'upload'" prop="videoFile">
            <el-upload
              class="upload-video"
              action="/api/resources/upload"
              :headers="uploadHeaders"
              :data="uploadData"
              :on-success="handleVideoUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeVideoUpload"
              :limit="1"
              :file-list="videoFileList"
            >
              <el-button type="primary">选择视频</el-button>
              <template #tip>
                <div class="el-upload__tip">支持mp4、webm格式，最大100MB</div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item label="视频链接" v-if="form.videoSource === 'link'" prop="resourceUrl">
            <el-input v-model="form.resourceUrl" placeholder="请输入视频链接"></el-input>
          </el-form-item>
        </div>
        
        <el-form-item label="内容" v-if="form.type === 'article'" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="12"
            placeholder="请输入文章内容"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="练习题" v-if="form.type === 'exercise'">
          <div class="exercise-editor">
            <div class="exercise-list">
              <div v-for="(question, index) in form.questions" :key="index" class="question-item">
                <div class="question-header">
                  <span class="question-index">问题 {{ index + 1 }}</span>
                  <el-button type="danger" size="small" @click="removeQuestion(index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
                
                <el-form-item :prop="`questions.${index}.content`" :rules="{ required: true, message: '请输入问题内容' }">
                  <el-input 
                    v-model="question.content" 
                    type="textarea" 
                    :rows="2" 
                    placeholder="请输入问题内容"
                  ></el-input>
                </el-form-item>
                
                <el-form-item label="题目类型" :prop="`questions.${index}.type`">
                  <el-select v-model="question.type" placeholder="请选择题目类型">
                    <el-option label="单选题" value="single"></el-option>
                    <el-option label="多选题" value="multiple"></el-option>
                  </el-select>
                </el-form-item>
                
                <div class="options-list">
                  <div v-for="(option, optionIndex) in question.options" :key="optionIndex" class="option-item">
                    <el-checkbox 
                      v-if="question.type === 'multiple'"
                      v-model="option.isCorrect"
                    ></el-checkbox>
                    <el-radio 
                      v-else
                      v-model="question.correctOption" 
                      :label="optionIndex"
                    ></el-radio>
                    
                    <el-input 
                      v-model="option.content" 
                      placeholder="选项内容"
                    ></el-input>
                    
                    <el-button 
                      v-if="question.options.length > 2"
                      type="danger" 
                      size="small" 
                      circle 
                      @click="removeOption(question, optionIndex)"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                  
                  <el-button type="primary" plain size="small" @click="addOption(question)">
                    <el-icon><Plus /></el-icon> 添加选项
                  </el-button>
                </div>
              </div>
            </div>
            
            <el-button type="primary" @click="addQuestion">
              <el-icon><Plus /></el-icon> 添加问题
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="附件" v-if="form.type === 'attachment'">
          <el-upload
            class="upload-attachment"
            action="/api/resources/upload"
            :headers="uploadHeaders"
            :data="uploadData"
            :on-success="handleAttachmentUploadSuccess"
            :on-error="handleUploadError"
            :file-list="attachmentFileList"
            multiple
          >
            <el-button type="primary">上传附件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持pdf、doc、ppt、zip等常见格式，单文件最大50MB</div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitForm">保存</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 小节课件上传：仅在已存在小节ID时可用 -->
    <el-card class="mt-16" shadow="never">
      <template #header>
        <span>小节课件</span>
      </template>
      <template v-if="sectionId">
        <ResourceUpload
          :course-id="Number(courseId)"
          :chapter-id="Number(chapterId)"
          :section-id="Number(sectionId)"
          :editable="true"
          title="小节课件"
          desc="为当前小节上传 PPT、讲义、练习资料等文件。"
        />
      </template>
      <template v-else>
        <el-alert
          type="info"
          title="请先保存小节信息，生成小节ID后再上传课件"
          show-icon
        />
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import ResourceUpload from '@/components/ResourceUpload.vue'
import { getSection, createSection, updateSection } from '@/api/section'

const route = useRoute()
const router = useRouter()
const courseId = computed(() => route.params.courseId)
const chapterId = computed(() => route.params.chapterId)
const sectionId = computed(() => route.params.id)
const isEdit = computed(() => !!sectionId.value)

// 状态
const loading = ref(false)
const formRef = ref(null)
const videoFileList = ref([])
const attachmentFileList = ref([])

// 表单数据
const form = reactive({
  name: '',
  type: 'video',
  duration: 10,
  videoSource: 'upload',
  resourceUrl: '',
  content: '',
  questions: [],
  attachments: []
})

// 上传请求头和附加数据（用于带上 token 和课程层级信息）
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const uploadData = computed(() => {
  const data = {}

  if (courseId.value) {
    data.courseId = Number(courseId.value)
  }
  if (chapterId.value) {
    data.chapterId = Number(chapterId.value)
  }
  if (sectionId.value) {
    data.sectionId = Number(sectionId.value)
  }

  return data
})

// 验证规则
const rules = {
  name: [
    { required: true, message: '请输入小节名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符之间', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择内容类型', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请输入学习时长', trigger: 'blur' }
  ],
  resourceUrl: [
    { required: true, message: '请输入视频链接', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' }
  ]
}

// 方法
const fetchSectionData = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getSection(Number(sectionId.value))
    const data = res.data || {}
    form.name = data.title || ''
    // 目前后端 Section 只有基础字段，这里先按视频小节兼容：
    form.type = 'video'
    form.duration = data.duration ? Math.round(data.duration / 60) : 10
    form.videoSource = 'upload'
    form.resourceUrl = data.videoUrl || ''
    form.content = data.content || ''
    // 练习题与附件暂未接后端，保持默认空
  } catch (e) {
    console.error('加载小节详情失败', e)
    ElMessage.error('加载小节详情失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push(`/teacher/chapter/${courseId.value}`)
}

const handleVideoUploadSuccess = (response) => {
  form.resourceUrl = response.url
  ElMessage.success('视频上传成功')
}

const handleAttachmentUploadSuccess = (response) => {
  form.attachments.push({
    name: response.name,
    url: response.url,
    size: response.size
  })
  ElMessage.success('附件上传成功')
}

const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

const beforeVideoUpload = (file) => {
  const isValidType = ['video/mp4', 'video/webm'].includes(file.type)
  const isLt100M = file.size / 1024 / 1024 < 100
  
  if (!isValidType) {
    ElMessage.error('视频格式不正确！')
  }
  if (!isLt100M) {
    ElMessage.error('视频大小不能超过100MB！')
  }
  return isValidType && isLt100M
}

// 问题管理
const addQuestion = () => {
  form.questions.push({
    content: '',
    type: 'single',
    correctOption: 0,
    options: [
      { content: '', isCorrect: true },
      { content: '', isCorrect: false }
    ]
  })
}

const removeQuestion = (index) => {
  form.questions.splice(index, 1)
}

const addOption = (question) => {
  question.options.push({
    content: '',
    isCorrect: false
  })
}

const removeOption = (question, index) => {
  question.options.splice(index, 1)
  
  // 如果删除的是正确选项，重新设置单选题的正确选项
  if (question.type === 'single' && question.correctOption === index) {
    question.correctOption = 0
  } else if (question.type === 'single' && question.correctOption > index) {
    // 如果删除的是之前的选项，需要调整正确选项的索引
    question.correctOption--
  }
}

const submitForm = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    loading.value = true

    // 将表单数据转换为后端 Section 模型
    const payload = {
      chapterId: Number(chapterId.value),
      title: form.name,
      // 将分钟转为秒存储
      duration: form.duration ? form.duration * 60 : null,
      videoUrl: form.videoSource === 'upload' ? form.resourceUrl : form.resourceUrl,
      content: form.type === 'article' ? form.content : null,
      sort: 0
    }

    if (!chapterId.value) {
      ElMessage.error('缺少章节ID，无法保存小节')
      return
    }

    if (isEdit.value) {
      await updateSection(Number(sectionId.value), payload)
    } else {
      await createSection(payload)
    }

    ElMessage.success(`小节${isEdit.value ? '更新' : '创建'}成功`)
    goBack()
  } catch (error) {
    console.error('保存小节失败:', error)
    ElMessage.error('保存小节失败')
  } finally {
    loading.value = false
  }
}

// 生命周期钩子
onMounted(() => {
  fetchSectionData()
})
</script>

<style lang="scss" scoped>
.section-edit-page {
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
  
  .upload-video,
  .upload-attachment {
    width: 100%;
  }
  
  .exercise-editor {
    .exercise-list {
      margin-bottom: 20px;
    }
    
    .question-item {
      padding: 15px;
      border: 1px solid #ebeef5;
      border-radius: 4px;
      margin-bottom: 15px;
      background-color: #f9f9f9;
      
      .question-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
        
        .question-index {
          font-weight: bold;
        }
      }
    }
    
    .options-list {
      margin-top: 10px;
      margin-left: 20px;
      
      .option-item {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        .el-input {
          margin: 0 10px;
          width: 80%;
        }
      }
    }
  }
}
</style> 