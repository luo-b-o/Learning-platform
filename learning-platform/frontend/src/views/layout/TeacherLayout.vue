<template>
  <div class="teacher-layout">
    <!-- 左侧菜单 -->
    <el-aside class="aside" width="220px">
      <div class="logo">
        <h1>学习平台</h1>
        <p>教师中心</p>
      </div>
      <el-menu
        :default-active="activeMenu"
        :router="true"
        class="el-menu-vertical"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/teacher/home">
          <el-icon><i class="el-icon-s-home"></i></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/teacher/courses">
          <el-icon><i class="el-icon-s-grid"></i></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/assignments">
          <el-icon><i class="el-icon-document"></i></el-icon>
          <span>作业管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/messages">
          <el-icon><i class="el-icon-chat-dot-round"></i></el-icon>
          <span>消息中心</span>
        </el-menu-item>
        <el-menu-item index="/teacher/profile">
          <el-icon><i class="el-icon-user"></i></el-icon>
          <span>个人信息</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 右侧内容区 -->
    <el-container class="container">
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/teacher/home' }">教师中心</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPage }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar :size="40" :src="userAvatar"></el-avatar>
              <span class="username">{{ userStore.user.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主要内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 计算活动菜单
const activeMenu = computed(() => route.path)

// 计算当前页面名称
const currentPage = computed(() => {
  switch (route.path) {
    case '/teacher/home':
      return '首页'
    case '/teacher/courses':
      return '课程管理'
    case '/teacher/assignments':
      return '作业管理'
    case '/teacher/messages':
      return '消息中心'
    case '/teacher/profile':
      return '个人信息'
    default:
      if (route.path.includes('/teacher/course/edit')) {
        return '编辑课程'
      } else if (route.path.includes('/teacher/chapter')) {
        return '章节管理'
      } else if (route.path.includes('/teacher/section/edit')) {
        return '编辑小节'
      } else if (route.path.includes('/teacher/assignment/edit')) {
        return '编辑作业'
      } else if (route.path.includes('/teacher/assignment/review')) {
        return '作业批改'
      }
      return '教师中心'
  }
})

// 用户头像，如果没有则使用默认头像
const userAvatar = computed(() => {
  return userStore.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
})

// 处理下拉菜单命令
const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/teacher/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}

// 生命周期钩子
onMounted(() => {
  // 从服务器获取最新的用户信息
  userStore.fetchUserInfo()
})
</script>

<style lang="scss" scoped>
.teacher-layout {
  display: flex;
  min-height: 100vh;
  
  .aside {
    background-color: #304156;
    color: #bfcbd9;
    overflow: hidden;
    
    .logo {
      height: 120px;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      padding: 10px 0;
      
      h1 {
        margin: 0;
        font-size: 20px;
        color: #fff;
      }
      
      p {
        margin: 5px 0 0;
        font-size: 14px;
        color: #bfcbd9;
      }
    }
    
    .el-menu {
      border-right: none;
    }
  }
  
  .container {
    flex: 1;
    display: flex;
    flex-direction: column;
    
    .header {
      background-color: #fff;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 20px;
      height: 60px;
      
      .breadcrumb {
        .el-breadcrumb {
          font-size: 14px;
        }
      }
      
      .user-info {
        cursor: pointer;
        
        .el-dropdown-link {
          display: flex;
          align-items: center;
          
          .username {
            margin-left: 10px;
            color: #333;
          }
        }
      }
    }
    
    .main-content {
      flex: 1;
      padding: 20px;
      background-color: #f5f7fa;
    }
  }
}
</style> 