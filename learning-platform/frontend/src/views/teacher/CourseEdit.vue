<template>
  <div class="course-edit-page">
    <div class="page-header">
      <h2 class="title">{{ isEdit ? '编辑课程' : '创建课程' }}</h2>
      <div class="actions">
        <el-button @click="goBack">返回</el-button>
        <el-button type="success" @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="submitForm">{{ isEdit ? '保存修改' : '创建课程' }}</el-button>
      </div>
    </div>
    
    <el-card class="form-card">
      <el-form
        ref="formRef"
        :model="courseForm"
        :rules="rules"
        label-width="120px"
        label-position="top"
        v-loading="loading"
      >
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="courseForm.name" placeholder="请输入课程名称"></el-input>
        </el-form-item>
        
        <el-form-item label="课程封面">
          <el-upload
            class="cover-uploader"
            action="/api/upload/course-cover"
            :show-file-list="false"
            :before-upload="beforeCoverUpload"
            :on-success="handleCoverSuccess"
            :headers="uploadHeaders"
          >
            <img v-if="courseForm.coverImg" :src="courseForm.coverImg" class="cover-image" />
            <div v-else class="cover-placeholder">
              <i class="el-icon-plus"></i>
              <div>点击上传封面图片</div>
            </div>
          </el-upload>
          <div class="upload-tip">建议尺寸：1200 x 600，格式：JPG、PNG</div>
        </el-form-item>
        
        <el-form-item label="课程分类" prop="categoryId">
          <el-select v-model="courseForm.categoryId" placeholder="请选择课程分类" style="width: 100%">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            ></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="课程标签">
          <el-select
            v-model="courseForm.tags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="请选择或创建标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in tagOptions"
              :key="tag"
              :label="tag"
              :value="tag"
            ></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="课程简介" prop="description">
          <el-input
            v-model="courseForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入课程简介"
          ></el-input>
        </el-form-item>
        
        <el-divider content-position="left">课程详情</el-divider>
        
        <el-form-item label="课程详细介绍" prop="content">
          <el-input
            v-model="courseForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入课程详细介绍"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="适合人群" prop="targetAudience">
          <el-input
            v-model="courseForm.targetAudience"
            type="textarea"
            :rows="4"
            placeholder="请描述适合学习此课程的人群"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="学习目标" prop="learningObjectives">
          <el-input
            v-model="courseForm.learningObjectives"
            type="textarea"
            :rows="4"
            placeholder="请描述学习完此课程可以达到的目标"
          ></el-input>
        </el-form-item>
        
        <el-divider content-position="left">价格设置</el-divider>
        
        <el-form-item label="课程价格">
          <el-radio-group v-model="priceType">
            <el-radio :label="'free'">免费</el-radio>
            <el-radio :label="'paid'">付费</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="priceType === 'paid'" label="价格" prop="price">
          <el-input-number
            v-model="courseForm.price"
            :precision="2"
            :min="0.01"
            :max="9999"
            :step="0.01"
            style="width: 200px"
          ></el-input-number>
        </el-form-item>
        
        <el-divider content-position="left">其他设置</el-divider>
        
        <el-form-item label="发布状态">
          <el-switch
            v-model="courseForm.isPublished"
            :active-value="true"
            :inactive-value="false"
            active-text="已发布"
            inactive-text="草稿"
          ></el-switch>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 课程资料上传，仅在编辑已有课程时显示 -->
    <el-card v-if="courseId" class="form-card" shadow="never">
      <template #header>
        <span>课程资料</span>
      </template>
      <ResourceUpload
        :course-id="Number(courseId)"
        :editable="true"
        title="课程资料"
        desc="上传本课程的大纲、PPT、参考资料等文件。"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ResourceUpload from '@/components/ResourceUpload.vue'
import { getCourseById, createCourse, updateCourse } from '@/api/course'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const coverImages = [
  '/learn-image/3.jpg'
]

const getRandomCover = () => {
  if (!coverImages.length) {
    return ''
  }
  const index = Math.floor(Math.random() * coverImages.length)
  return coverImages[index]
}

// 编辑模式判断
const courseId = computed(() => route.params.id)
const isEdit = computed(() => !!courseId.value)

// 表单数据
const courseForm = reactive({
  name: '',
  coverImg: '',
  categoryId: '',
  tags: [],
  description: '',
  content: '',
  targetAudience: '',
  learningObjectives: '',
  price: 0,
  isPublished: false
})

// 价格类型
const priceType = computed({
  get: () => courseForm.price > 0 ? 'paid' : 'free',
  set: (value) => {
    if (value === 'free') {
      courseForm.price = 0
    } else if (courseForm.price === 0) {
      courseForm.price = 19.99 // 默认价格
    }
  }
})

// 验证规则
const rules = {
  name: [
    { required: true, message: '请输入课程名称', trigger: 'blur' },
    { min: 3, max: 50, message: '长度在3到50个字符之间', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择课程分类', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入课程简介', trigger: 'blur' },
    { min: 10, max: 500, message: '长度在10到500个字符之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入课程详细介绍', trigger: 'blur' },
    { min: 20, message: '详细介绍不能少于20个字符', trigger: 'blur' }
  ],
  targetAudience: [
    { required: true, message: '请描述适合人群', trigger: 'blur' }
  ],
  learningObjectives: [
    { required: true, message: '请描述学习目标', trigger: 'blur' }
  ],
  price: [
    { 
      validator: (rule, value, callback) => {
        if (priceType.value === 'paid' && (value === undefined || value <= 0)) {
          callback(new Error('付费课程价格必须大于0'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// 分类数据
const categories = ref([
  { id: 1, name: '前端开发' },
  { id: 2, name: '后端开发' },
  { id: 3, name: '移动开发' },
  { id: 4, name: '数据分析' },
  { id: 5, name: '人工智能' }
])

// 标签选项
const tagOptions = ref([
  'JavaScript',
  'Python',
  'Java',
  'Vue',
  'React',
  'Node.js',
  '数据库',
  '算法',
  '机器学习',
  '移动开发',
  '前端',
  '后端'
])

// 上传请求头（从本地存储中读取 token，供 el-upload 使用）
const uploadHeaders = {
  Authorization: 'Bearer ' + (window.localStorage ? (window.localStorage.getItem('token') || '') : '')
}

// 封面上传前校验
const beforeCoverUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'

  if (!isJPG && !isPNG) {
    ElMessage.error('封面图片只能是JPG或PNG格式!')
    return false
  }

  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('封面图片大小不能超过2MB!')
    return false
  }

  return true
}

// 封面上传成功回调
const handleCoverSuccess = (response) => {
  const rawUrl = response && response.url ? response.url : ''
  if (rawUrl) {
    const fullUrl = rawUrl.startsWith('/api') ? rawUrl : '/api' + rawUrl
    courseForm.coverImg = fullUrl
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error('封面上传失败')
  }
}

// 获取课程数据
const fetchCourseData = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getCourseById(courseId.value)
    const data = res.data
    if (!data) {
      ElMessage.error('课程不存在')
      router.push('/teacher/courses')
      return
    }

    courseForm.name = data.name || ''
    courseForm.coverImg = data.cover || getRandomCover()
    courseForm.categoryId = data.categoryId || ''
    courseForm.description = data.description || ''
    // 其余字段（tags/content/目标等）目前仍为前端字段，可按需要扩展到后端
    courseForm.isPublished = data.status === 1
  } catch (e) {
    ElMessage.error('加载课程信息失败')
  } finally {
    loading.value = false
  }
}

// 组装提交给后端的课程数据
const buildCoursePayload = () => {
  return {
    name: courseForm.name,
    description: courseForm.description,
    cover: courseForm.coverImg || getRandomCover(),
    categoryId: courseForm.categoryId || null,
    status: courseForm.isPublished ? 1 : 0,
    difficulty: 1
  }
}

// 保存为草稿
const saveDraft = async () => {
  courseForm.isPublished = false
  const payload = buildCoursePayload()

  try {
    loading.value = true
    if (isEdit.value) {
      await updateCourse(courseId.value, payload)
    } else {
      await createCourse(payload)
    }
    ElMessage.success('草稿保存成功')
  } catch (e) {
    ElMessage.error('保存草稿失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    const payload = buildCoursePayload()
    loading.value = true

    if (isEdit.value) {
      await updateCourse(courseId.value, payload)
      ElMessage.success('课程更新成功!')
    } else {
      await createCourse(payload)
      ElMessage.success('课程创建成功!')
    }

    router.push('/teacher/courses')
  } catch (error) {
    console.error('表单验证失败或保存失败:', error)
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
  fetchCourseData()
})
</script>

<style lang="scss" scoped>
.course-edit-page {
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
  
  .form-card {
    margin-bottom: 40px;
  }
  
  .cover-uploader {
    display: flex;
    justify-content: center;
    width: 100%;
    
    .cover-image {
      width: 100%;
      max-width: 400px;
      height: 200px;
      object-fit: cover;
      border-radius: 4px;
    }
    
    .cover-placeholder {
      width: 400px;
      height: 200px;
      border: 1px dashed #d9d9d9;
      border-radius: 4px;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      color: #8c939d;
      cursor: pointer;
      
      i {
        font-size: 28px;
        margin-bottom: 10px;
      }
      
      &:hover {
        border-color: #409EFF;
        color: #409EFF;
      }
    }
  }
  
  .upload-tip {
    color: #909399;
    font-size: 12px;
    margin-top: 10px;
    text-align: center;
  }
}
</style> 