<template>
  <div class="not-found">
    <div class="not-found-content">
      <h1>404</h1>
      <h2>页面未找到</h2>
      <p>抱歉，您访问的页面不存在。</p>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()

// 根据用户角色返回对应的首页
const goHome = () => {
  const role = userStore.userRole
  
  if (role === 'ADMIN') {
    router.push('/admin/home')
  } else if (role === 'TEACHER') {
    router.push('/teacher/home')
  } else if (role === 'STUDENT') {
    router.push('/home')
  } else {
    router.push('/login')
  }
}
</script>

<style lang="scss" scoped>
.not-found {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  
  .not-found-content {
    text-align: center;
    
    h1 {
      font-size: 120px;
      margin: 0;
      color: #409EFF;
      line-height: 1;
    }
    
    h2 {
      font-size: 30px;
      margin: 20px 0;
      color: #606266;
    }
    
    p {
      font-size: 16px;
      color: #909399;
      margin: 0 0 30px;
    }
  }
}
</style> 