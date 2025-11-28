<template>
  <div class="profile-page">
    <div class="page-header">
      <h2 class="title">个人资料</h2>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="avatar-container">
            <el-avatar :size="120" :src="userInfo.avatar || defaultAvatar"></el-avatar>
            <div class="upload-avatar">
              <el-upload
                class="avatar-uploader"
                action="/api/upload/avatar"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
                :headers="uploadHeaders"
              >
                <el-button type="primary" size="small">更换头像</el-button>
              </el-upload>
            </div>
          </div>
          
          <div class="user-info">
            <h3 class="username">{{ userInfo.name }}</h3>
            <div class="user-role">
              <el-tag type="success">教师</el-tag>
            </div>
            <div class="user-id">教师编号：{{ userInfo.teacherId }}</div>
            <div class="user-stats">
              <div class="stat-item">
                <div class="stat-value">{{ userInfo.courseCount }}</div>
                <div class="stat-label">课程数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ userInfo.studentCount }}</div>
                <div class="stat-label">学生数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ userInfo.rating }}</div>
                <div class="stat-label">平均评分</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="form-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="basic">
              <el-form
                ref="basicFormRef"
                :model="basicForm"
                :rules="basicRules"
                label-width="100px"
                v-loading="loading"
              >
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="basicForm.name" placeholder="请输入姓名"></el-input>
                </el-form-item>
                
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="basicForm.email" placeholder="请输入邮箱"></el-input>
                </el-form-item>
                
                <el-form-item label="手机" prop="phone">
                  <el-input v-model="basicForm.phone" placeholder="请输入手机号"></el-input>
                </el-form-item>
                
                <el-form-item label="所属院系" prop="department">
                  <el-select v-model="basicForm.department" placeholder="请选择院系" style="width: 100%">
                    <el-option
                      v-for="dept in departments"
                      :key="dept.value"
                      :label="dept.label"
                      :value="dept.value"
                    ></el-option>
                  </el-select>
                </el-form-item>
                
                <el-form-item label="职称" prop="title">
                  <el-select v-model="basicForm.title" placeholder="请选择职称" style="width: 100%">
                    <el-option
                      v-for="title in titles"
                      :key="title.value"
                      :label="title.label"
                      :value="title.value"
                    ></el-option>
                  </el-select>
                </el-form-item>
                
                <el-form-item label="个人简介" prop="bio">
                  <el-input
                    v-model="basicForm.bio"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入个人简介"
                  ></el-input>
                </el-form-item>
                
                <el-form-item>
                  <el-button type="primary" @click="saveBasicInfo">保存</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="修改密码" name="password">
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="120px"
                v-loading="loading"
              >
                <el-form-item label="当前密码" prop="currentPassword">
                  <el-input
                    v-model="passwordForm.currentPassword"
                    type="password"
                    placeholder="请输入当前密码"
                    show-password
                  ></el-input>
                </el-form-item>
                
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                  ></el-input>
                </el-form-item>
                
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  ></el-input>
                </el-form-item>
                
                <el-form-item>
                  <el-button type="primary" @click="changePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="账号设置" name="settings">
              <div class="settings-section">
                <h4>通知设置</h4>
                <el-divider></el-divider>
                
                <div class="setting-item">
                  <span class="setting-label">新作业提交通知</span>
                  <el-switch v-model="settings.notifyNewSubmissions"></el-switch>
                </div>
                
                <div class="setting-item">
                  <span class="setting-label">课程问答通知</span>
                  <el-switch v-model="settings.notifyQuestions"></el-switch>
                </div>
                
                <div class="setting-item">
                  <span class="setting-label">系统公告通知</span>
                  <el-switch v-model="settings.notifyAnnouncements"></el-switch>
                </div>
                
                <h4 class="mt-4">隐私设置</h4>
                <el-divider></el-divider>
                
                <div class="setting-item">
                  <span class="setting-label">公开个人资料</span>
                  <el-switch v-model="settings.publicProfile"></el-switch>
                </div>
                
                <div class="setting-item">
                  <span class="setting-label">显示邮箱</span>
                  <el-switch v-model="settings.showEmail"></el-switch>
                </div>
                
                <div class="setting-item">
                  <span class="setting-label">显示手机号</span>
                  <el-switch v-model="settings.showPhone"></el-switch>
                </div>
                
                <div class="action-buttons">
                  <el-button type="primary" @click="saveSettings">保存设置</el-button>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store/user'

const loading = ref(false)
const activeTab = ref('basic')
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 全局用户状态，用于同步头像到顶部布局
const userStore = useUserStore()

// 上传请求头（从本地存储中读取 token）
const uploadHeaders = {
  Authorization: 'Bearer ' + (window.localStorage ? (window.localStorage.getItem('token') || '') : '')
}

// 表单引用
const basicFormRef = ref(null)
const passwordFormRef = ref(null)

// 用户信息（初始头像从全局 userStore 读取，避免与顶部头像不一致）
const userInfo = ref({
  id: 1001,
  teacherId: 'T2023001',
  name: '张教授',
  avatar: userStore.user.avatar || defaultAvatar,
  email: 'zhang@example.com',
  phone: '13800138000',
  department: 'cs',
  title: 'professor',
  bio: '计算机科学教授，专注于人工智能和机器学习领域研究，有10年教学经验。',
  courseCount: 5,
  studentCount: 243,
  rating: 4.8
})

// 基本信息表单
const basicForm = reactive({
  name: '',
  email: '',
  phone: '',
  department: '',
  title: '',
  bio: ''
})

// 密码表单
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 账号设置
const settings = reactive({
  notifyNewSubmissions: true,
  notifyQuestions: true,
  notifyAnnouncements: true,
  publicProfile: true,
  showEmail: false,
  showPhone: false
})

// 院系选项
const departments = ref([
  { value: 'cs', label: '计算机科学与技术' },
  { value: 'ee', label: '电子工程' },
  { value: 'math', label: '数学' },
  { value: 'physics', label: '物理' },
  { value: 'chem', label: '化学' }
])

// 职称选项
const titles = ref([
  { value: 'assistant', label: '助教' },
  { value: 'lecturer', label: '讲师' },
  { value: 'associate', label: '副教授' },
  { value: 'professor', label: '教授' }
])

// 验证规则
const basicRules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请选择院系', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请选择职称', trigger: 'change' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 初始化表单数据
const initFormData = () => {
  // 填充基本信息表单
  basicForm.name = userInfo.value.name
  basicForm.email = userInfo.value.email
  basicForm.phone = userInfo.value.phone
  basicForm.department = userInfo.value.department
  basicForm.title = userInfo.value.title
  basicForm.bio = userInfo.value.bio
}

// 头像上传
const handleAvatarSuccess = (response) => {
  const rawUrl = response && response.url ? response.url : ''
  if (rawUrl) {
    const fullUrl = rawUrl.startsWith('/api') ? rawUrl : '/api' + rawUrl
    // 更新当前页面显示的头像
    userInfo.value.avatar = fullUrl
    // 同步到全局用户信息，触发 TeacherLayout 顶部小头像刷新
    userStore.updateUserInfo({ avatar: fullUrl })
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('头像只能是JPG或PNG格式!')
    return false
  }
  
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过2MB!')
    return false
  }
  
  return true
}

// 保存基本信息
const saveBasicInfo = async () => {
  if (!basicFormRef.value) return
  
  try {
    await basicFormRef.value.validate()
    
    loading.value = true
    
    // 模拟API请求
    setTimeout(() => {
      // 更新用户信息
      userInfo.value.name = basicForm.name
      userInfo.value.email = basicForm.email
      userInfo.value.phone = basicForm.phone
      userInfo.value.department = basicForm.department
      userInfo.value.title = basicForm.title
      userInfo.value.bio = basicForm.bio
      
      loading.value = false
      ElMessage.success('基本信息保存成功')
    }, 800)
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 修改密码
const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    loading.value = true
    
    // 模拟API请求
    setTimeout(() => {
      loading.value = false
      ElMessage.success('密码修改成功')
      
      // 重置表单
      passwordForm.currentPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      
      if (passwordFormRef.value) {
        passwordFormRef.value.resetFields()
      }
    }, 800)
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 保存设置
const saveSettings = () => {
  loading.value = true
  
  // 模拟API请求
  setTimeout(() => {
    loading.value = false
    ElMessage.success('设置保存成功')
  }, 800)
}

// 生命周期钩子
onMounted(() => {
  // 每次进入页面时，用全局用户信息同步头像，保证与顶部小头像一致
  if (userStore.user && userStore.user.avatar) {
    userInfo.value.avatar = userStore.user.avatar
  }

  initFormData()
})
</script>

<style lang="scss" scoped>
.profile-page {
  .page-header {
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
  }
  
  .profile-card {
    margin-bottom: 20px;
    
    .avatar-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      margin-bottom: 20px;
      
      .upload-avatar {
        margin-top: 10px;
      }
    }
    
    .user-info {
      text-align: center;
      
      .username {
        font-size: 18px;
        margin: 0 0 10px 0;
      }
      
      .user-role {
        margin-bottom: 10px;
      }
      
      .user-id {
        color: #909399;
        margin-bottom: 15px;
      }
      
      .user-stats {
        display: flex;
        justify-content: space-around;
        margin-top: 20px;
        
        .stat-item {
          .stat-value {
            font-size: 24px;
            font-weight: bold;
            color: #409EFF;
          }
          
          .stat-label {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
  }
  
  .form-card {
    margin-bottom: 20px;
  }
  
  .settings-section {
    h4 {
      margin: 20px 0 10px;
      font-size: 16px;
    }
    
    .setting-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 0;
      border-bottom: 1px solid #EBEEF5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .setting-label {
        font-size: 14px;
        color: #606266;
      }
    }
    
    .action-buttons {
      margin-top: 30px;
      text-align: right;
    }
  }
  
  .mt-4 {
    margin-top: 25px;
  }
}
</style> 