<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <img src="@/assets/logo.png" alt="Logo" class="logo" />
        <h2>学习平台</h2>
        <p>在线学习，随时随地</p>
      </div>
      
      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="el-icon-user" />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="el-icon-lock" show-password />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" class="login-button" @click="handleLogin">登录</el-button>
        </el-form-item>
        
        <div class="login-actions">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()


const useDefaultAccount = async (account) => {
  loginForm.username = account.username
  loginForm.password = account.password

  try {
    loading.value = true
    await userStore.login(loginForm.username, loginForm.password)

    ElMessage.success(`${account.role} 账号登录成功`)
    const redirectPath = route.query.redirect || getDefaultRedirect()
    router.push(redirectPath)
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error('登录失败，请检查网络或重试')
  } finally {
    loading.value = false
  }
}


// 使用默认账号登录
const useDefaultLogin = async () => {
  // 填充表单
  loginForm.username = defaultCredentials.username
  loginForm.password = defaultCredentials.password

  try {
    loading.value = true
    await userStore.login(loginForm.username, loginForm.password)

    ElMessage.success('默认账号登录成功')

    const redirectPath = route.query.redirect || getDefaultRedirect()
    router.push(redirectPath)
  } catch (error) {
    console.error('默认登录失败:', error)
    ElMessage.error('默认登录失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

// 登录表单数据
const loginForm = reactive({
  username: '',
  password: ''
})

// 表单校验规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6个字符', trigger: 'blur' }
  ]
}

// 状态
const loading = ref(false)
const loginFormRef = ref(null)

// 登录处理
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    
    loading.value = true
    await userStore.login(loginForm.username, loginForm.password)
    
    ElMessage.success('登录成功')
    
    // 根据角色跳转到对应页面
    const redirectPath = route.query.redirect || getDefaultRedirect()
    router.push(redirectPath)
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.response?.data?.message || '用户名或密码错误')
  } finally {
    loading.value = false
  }
}

// 根据角色获取默认跳转路径
const getDefaultRedirect = () => {
  const role = userStore.userRole
  if (role === 'ADMIN') {
    return '/admin/home'
  } else if (role === 'TEACHER') {
    return '/teacher/home'
  } else {
    return '/home'
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #6e8efb, #a777e3);
  
  .login-box {
    width: 400px;
    padding: 40px;
    background-color: white;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    
    .login-header {
      text-align: center;
      margin-bottom: 30px;

      .logo {
        width: 80px;
        height: 80px;
        object-fit: contain;
        margin-bottom: 10px;
      }

      h2 {
        font-size: 28px;
        color: #333;
        margin-bottom: 10px;
      }
      
      p {
        font-size: 16px;
        color: #666;
      }
    }
    
    .login-form {
      .login-button {
        width: 100%;
        height: 40px;
      }
      
      .login-actions {
        margin-top: 15px;
        text-align: center;
        color: #666;
        
        a {
          color: #409EFF;
          text-decoration: none;
          margin-left: 5px;
          
          &:hover {
            text-decoration: underline;
          }
        }
      }
    }
  }
}
</style> 