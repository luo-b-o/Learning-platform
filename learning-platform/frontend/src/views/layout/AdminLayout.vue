<template>
  <div class="admin-layout">
    <el-container class="layout-container">
      <el-aside width="220px" class="layout-aside">
        <div class="logo-container">
          <img src="@/assets/logo.png" alt="Logo" class="logo" />
          <h2 class="logo-text">学习平台</h2>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          class="layout-menu"
          router
          unique-opened
          :collapse="isCollapse"
        >
          <el-menu-item index="/admin/home">
            <el-icon><HomeFilled /></el-icon>
            <span>控制台</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/users">
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/courses">
            <el-icon><Reading /></el-icon>
            <span>课程管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/categories">
            <el-icon><Menu /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/logs">
            <el-icon><Histogram /></el-icon>
            <span>系统日志</span>
          </el-menu-item>
        </el-menu>
        
        <div class="aside-footer">
          <el-button
            type="text"
            size="small"
            class="collapse-btn"
            @click="toggleCollapse"
          >
            <el-icon>
              <component :is="isCollapse ? 'Expand' : 'Fold'" />
            </el-icon>
          </el-button>
        </div>
      </el-aside>
      
      <el-container class="layout-main">
        <el-header class="layout-header">
          <div class="header-left">
            <el-breadcrumb>
              <el-breadcrumb-item v-for="(item, index) in breadcrumbs" :key="index">
                {{ item }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          
          <div class="header-right">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :src="userInfo.avatar"></el-avatar>
                <span class="user-name">{{ userInfo.name }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="layout-content">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
        
        <el-footer class="layout-footer">
          {{ currentYear }} 学习平台 - 管理系统
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox, ElMessage } from 'element-plus'

import {
  HomeFilled,
  UserFilled,
  Reading,
  Menu,
  Histogram,
  Fold,
  Expand,
  ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 菜单折叠状态
const isCollapse = ref(false)

// 当前用户信息
const userInfo = reactive({
  name: '管理员',
  avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
})

// 当前年份
const currentYear = new Date().getFullYear()

// 计算当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 计算面包屑导航
const breadcrumbs = computed(() => {
  const pathMap = {
    '/admin/home': ['首页', '控制台'],
    '/admin/users': ['首页', '用户管理'],
    '/admin/courses': ['首页', '课程管理'],
    '/admin/categories': ['首页', '分类管理'],
    '/admin/logs': ['首页', '系统日志']
  }
  
  return pathMap[route.path] || ['首页']
})

// 切换菜单折叠状态
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 处理用户下拉菜单命令
const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已成功退出登录')
    }).catch(() => {})
  } else if (command === 'profile') {
    // 这里可以导航到个人信息页面
    // router.push('/admin/profile')
    ElMessage.info('管理员个人信息页面暂未实现')
  }
}

// 初始化
onMounted(() => {
  // 从存储中获取用户信息
  if (userStore.isLoggedIn) {
    userInfo.name = userStore.userName || '管理员'
    userInfo.avatar = userStore.userAvatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  }
})
</script>

<style lang="scss" scoped>
.admin-layout {
  height: 100vh;
  
  .layout-container {
    height: 100%;
  }
  
  .layout-aside {
    background-color: #304156;
    color: #fff;
    transition: width 0.3s;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    
    .logo-container {
      height: 60px;
      padding: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .logo {
        width: 30px;
        height: 30px;
        margin-right: 10px;
      }
      
      .logo-text {
        font-size: 18px;
        font-weight: 600;
        color: #fff;
        margin: 0;
      }
    }
    
    .layout-menu {
      border-right: none;
      background-color: transparent;
      flex: 1;
      
      :deep(.el-menu-item) {
        color: #bfcbd9;
        
        &.is-active {
          color: #409EFF;
          background-color: #263445;
        }
        
        &:hover {
          background-color: #263445;
        }
      }
    }
    
    .aside-footer {
      padding: 10px;
      display: flex;
      justify-content: center;
      
      .collapse-btn {
        color: #bfcbd9;
        
        &:hover {
          color: #fff;
        }
      }
    }
  }
  
  .layout-main {
    display: flex;
    flex-direction: column;
    
    .layout-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      background-color: #fff;
      box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
      
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        
        .user-name {
          margin: 0 10px;
          font-size: 14px;
        }
      }
    }
    
    .layout-content {
      background-color: #f0f2f5;
      padding: 20px;
      overflow-y: auto;
    }
    
    .layout-footer {
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 14px;
      color: #666;
      background-color: #fff;
      border-top: 1px solid #e6e6e6;
    }
  }
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style> 