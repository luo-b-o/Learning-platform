<template>
  <div class="profile-page">
    <div class="page-header">
      <h2 class="title">个人资料</h2>
      <p class="subtitle">管理您的个人信息和账户设置</p>
    </div>
    
    <el-card class="profile-card">
      <el-tabs>
        <!-- 基本信息标签页 -->
        <el-tab-pane label="基本信息">
          <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px" class="profile-form">
            <el-form-item label="头像">
              <div class="avatar-uploader">
                <el-avatar :size="100" :src="userForm.avatar || defaultAvatar"></el-avatar>
                <div class="avatar-actions">
                  <el-upload
                    class="avatar-uploader-control"
                    action="/api/upload/avatar"
                    :show-file-list="false"
                    :on-success="handleAvatarSuccess"
                    :before-upload="beforeAvatarUpload"
                    :headers="{ Authorization: 'Bearer ' + userStore.token }"
                  >
                    <el-button size="small" type="primary">更换头像</el-button>
                  </el-upload>
                </div>
              </div>
            </el-form-item>
            
            <el-form-item label="用户名" prop="username">
              <el-input v-model="userForm.username" placeholder="请输入用户名"></el-input>
            </el-form-item>
            
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="userForm.realName" placeholder="请输入真实姓名"></el-input>
            </el-form-item>
            
            <el-form-item label="电子邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入电子邮箱"></el-input>
            </el-form-item>
            
            <el-form-item label="手机号码" prop="phone">
              <el-input v-model="userForm.phone" placeholder="请输入手机号码"></el-input>
            </el-form-item>
            
            <el-form-item label="个人简介">
              <el-input type="textarea" v-model="userForm.bio" :rows="4" placeholder="请输入个人简介"></el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveUserInfo" :loading="loading">保存信息</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <!-- 安全设置标签页 -->
        <el-tab-pane label="安全设置">
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" class="password-form">
            <el-form-item label="当前密码" prop="currentPassword">
              <el-input v-model="passwordForm.currentPassword" type="password" placeholder="请输入当前密码" show-password></el-input>
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password></el-input>
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password></el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="pwdLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <!-- 学习偏好标签页 -->
        <el-tab-pane label="学习偏好">
          <el-form :model="preferencesForm" label-width="100px" class="preferences-form">
            <el-form-item label="感兴趣领域">
              <el-select v-model="preferencesForm.interests" multiple placeholder="请选择感兴趣的领域" style="width: 100%">
                <el-option v-for="item in interestOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="学习提醒">
              <el-switch v-model="preferencesForm.studyReminder"></el-switch>
              <span class="form-tip">开启后，系统会定期发送学习提醒</span>
            </el-form-item>
            
            <el-form-item label="推送通知">
              <el-checkbox-group v-model="preferencesForm.notifications">
                <el-checkbox label="courseUpdate">课程更新</el-checkbox>
                <el-checkbox label="assignmentDue">作业截止</el-checkbox>
                <el-checkbox label="forumReply">讨论回复</el-checkbox>
                <el-checkbox label="systemMessage">系统消息</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="savePreferences" :loading="prefLoading">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 表单引用
const userFormRef = ref(null)
const passwordFormRef = ref(null)

// 加载状态
const loading = ref(false)
const pwdLoading = ref(false)
const prefLoading = ref(false)

// 用户表单数据
const userForm = reactive({
  username: userStore.user.username || '',
  realName: userStore.user.realName || '',
  email: userStore.user.email || '',
  phone: userStore.user.phone || '',
  bio: userStore.user.bio || '',
  avatar: userStore.user.avatar || ''
})

// 密码表单数据
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 偏好设置表单数据
const preferencesForm = reactive({
  interests: [],
  studyReminder: true,
  notifications: ['courseUpdate', 'assignmentDue', 'systemMessage']
})

// 兴趣选项
const interestOptions = [
  { value: 'frontEnd', label: '前端开发' },
  { value: 'backEnd', label: '后端开发' },
  { value: 'mobile', label: '移动开发' },
  { value: 'ai', label: '人工智能' },
  { value: 'bigData', label: '大数据' },
  { value: 'cloud', label: '云计算' }
]

// 表单校验规则
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入电子邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 头像上传成功回调
const handleAvatarSuccess = (response) => {
  const rawUrl = response && response.url ? response.url : ''
  if (rawUrl) {
    // 补上 /api 前缀，确保通过网关访问静态资源
    const fullUrl = rawUrl.startsWith('/api') ? rawUrl : '/api' + rawUrl
    userForm.avatar = fullUrl
    // 同步到全局用户状态并持久化
    userStore.updateUserInfo({ avatar: fullUrl })
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

// 头像上传前校验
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

// 保存用户信息
const saveUserInfo = async () => {
  if (!userFormRef.value) return
  
  try {
    await userFormRef.value.validate()
    
    loading.value = true
    // 这里应该调用API保存用户信息
    // const response = await userApi.updateUserInfo(userForm)
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新用户状态
    userStore.updateUserInfo(userForm)
    
    ElMessage.success('个人信息保存成功')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请重试')
  } finally {
    loading.value = false
  }
}

// 修改密码
const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    pwdLoading.value = true
    // 这里应该调用API修改密码
    // const response = await userApi.changePassword(passwordForm)
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    ElMessage.success('密码修改成功')
    
    // 重置表单
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('修改失败:', error)
    ElMessage.error('密码修改失败，请重试')
  } finally {
    pwdLoading.value = false
  }
}

// 保存偏好设置
const savePreferences = async () => {
  try {
    prefLoading.value = true
    // 这里应该调用API保存偏好设置
    // const response = await userApi.savePreferences(preferencesForm)
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    ElMessage.success('偏好设置保存成功')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请重试')
  } finally {
    prefLoading.value = false
  }
}

// 生命周期钩子
onMounted(() => {
  // 每次进入页面时，用最新的全局用户信息同步表单数据，避免重新登录后头像不同步
  userForm.username = userStore.user.username || ''
  userForm.realName = userStore.user.realName || ''
  userForm.email = userStore.user.email || ''
  userForm.phone = userStore.user.phone || ''
  userForm.bio = userStore.user.bio || ''
  userForm.avatar = userStore.user.avatar || ''

  // 这里可以获取用户的偏好设置数据
  // userApi.getUserPreferences().then(res => {
  //   preferencesForm.interests = res.data.interests
  //   preferencesForm.studyReminder = res.data.studyReminder
  //   preferencesForm.notifications = res.data.notifications
  // })
  
  // 模拟数据
  preferencesForm.interests = ['frontEnd', 'backEnd']
})
</script>

<style lang="scss" scoped>
.profile-page {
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
  
  .profile-card {
    margin-bottom: 20px;
  }
  
  .profile-form, .password-form, .preferences-form {
    max-width: 600px;
    margin: 20px auto;
    
    .avatar-uploader {
      display: flex;
      align-items: center;
      
      .avatar-actions {
        margin-left: 20px;
      }
    }
    
    .form-tip {
      margin-left: 10px;
      color: #909399;
      font-size: 14px;
    }
  }
}
</style> 