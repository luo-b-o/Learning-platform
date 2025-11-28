<template>
  <div class="student-layout">
    <el-container class="layout-container">
      <el-header class="layout-header">
        <div class="header-left">
          <div class="logo-container">
            <img src="@/assets/logo.png" alt="Logo" class="logo" />
            <h2 class="logo-text">学习平台</h2>
          </div>
          
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            router
            class="header-menu"
          >
            <el-menu-item index="/home">
              <el-icon><HomeFilled /></el-icon>
              首页
            </el-menu-item>
            
            <el-menu-item index="/courses">
              <el-icon><Reading /></el-icon>
              课程
            </el-menu-item>
            
            <el-menu-item index="/my-courses">
              <el-icon><Reading /></el-icon>
              我的课程
            </el-menu-item>
            
            <el-menu-item index="/groups">
              <el-icon><UserFilled /></el-icon>
              学习小组
            </el-menu-item>
            
            <el-menu-item index="/discussion">
              <el-icon><ChatDotRound /></el-icon>
              讨论区
            </el-menu-item>
            
            <el-menu-item index="/messages">
              <el-icon><Bell /></el-icon>
              消息中心
            </el-menu-item>
            
            <el-menu-item index="/blog">
              <el-icon><Document /></el-icon>
              学习笔记
            </el-menu-item>
          </el-menu>
        </div>
        
        <div class="header-right">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索课程..."
            prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
          ></el-input>
          
          <div class="notifications">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
              <el-icon class="notification-icon" @click="showNotifications"><Bell /></el-icon>
            </el-badge>
          </div>
          
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userInfo.avatar"></el-avatar>
              <span class="user-name">{{ userInfo.name }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="progress">学习进度</el-dropdown-item>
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
        <div class="footer-links">
          <a href="#" target="_blank">关于我们</a>
          <a href="#" target="_blank">使用条款</a>
          <a href="#" target="_blank">隐私政策</a>
          <a href="#" target="_blank">帮助中心</a>
          <a href="#" target="_blank">联系我们</a>
        </div>
        <div class="footer-copyright">
          {{ currentYear }} 学习平台 - 版权所有
        </div>
      </el-footer>
    </el-container>
    
    <!-- 通知抽屉 -->
    <el-drawer
      v-model="notificationsVisible"
      title="消息通知"
      direction="rtl"
      size="350px"
    >
      <div class="notifications-container">
        <div v-if="notifications.length > 0">
          <div v-for="(notification, index) in notifications" :key="index" class="notification-item" :class="{ 'is-unread': !notification.read }">
            <div class="notification-icon">
              <el-icon :size="20">
                <component :is="getNotificationIcon(notification.type)" />
              </el-icon>
            </div>
            <div class="notification-content">
              <div class="notification-title">{{ notification.title }}</div>
              <div class="notification-message">{{ notification.message }}</div>
              <div class="notification-time">{{ formatTime(notification.time) }}</div>
            </div>
          </div>
          
          <div class="notification-actions">
            <el-button type="primary" plain size="small" @click="markAllAsRead">全部标为已读</el-button>
          </div>
        </div>
        
        <div v-else class="empty-notifications">
          <el-empty description="暂无消息通知"></el-empty>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox, ElMessage } from 'element-plus'

import {
  HomeFilled,
  Reading,
  UserFilled,
  ChatDotRound,
  Document,
  Search,
  Bell,
  ArrowDown,
  InfoFilled,
  WarningFilled,
  SuccessFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 搜索关键字
const searchKeyword = ref('')

// 默认头像
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

// 用户信息（从全局 userStore 派生，头像更新时自动刷新）
const userInfo = computed(() => {
  const user = userStore.user || {}
  return {
    name: user.name || user.username || '学生',
    avatar: user.avatar || defaultAvatar
  }
})

// 当前年份
const currentYear = new Date().getFullYear()

// 通知相关
const unreadCount = ref(0)
const notificationsVisible = ref(false)
const notifications = ref([
  {
    id: 1,
    type: 'info',
    title: '课程通知',
    message: '《JavaScript高级编程》课程有新的作业发布，请查看',
    time: new Date(new Date().getTime() - 3600000),
    read: false
  },
  {
    id: 2,
    type: 'success',
    title: '作业评分',
    message: '你的《Web前端开发实战》作业已评分，得分：95分',
    time: new Date(new Date().getTime() - 86400000),
    read: false
  },
  {
    id: 3,
    type: 'warning',
    title: '截止提醒',
    message: '《Node.js全栈开发》的作业将在24小时后截止',
    time: new Date(new Date().getTime() - 172800000),
    read: true
  }
])

// 计算未读消息数
unreadCount.value = computed(() => {
  return notifications.value.filter(item => !item.read).length
}).value

// 计算当前激活的菜单
const activeMenu = computed(() => {
  if (route.path.startsWith('/course/')) {
    return '/courses'
  }
  return route.path
})

// 处理搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/courses',
      query: { keyword: searchKeyword.value }
    })
  }
}

// 显示通知
const showNotifications = () => {
  notificationsVisible.value = true
}

// 标记所有通知为已读
const markAllAsRead = () => {
  notifications.value.forEach(item => {
    item.read = true
  })
  unreadCount.value = 0
}

// 获取通知图标
const getNotificationIcon = (type) => {
  switch (type) {
    case 'info':
      return 'InfoFilled'
    case 'warning':
      return 'WarningFilled'
    case 'success':
      return 'SuccessFilled'
    default:
      return 'InfoFilled'
  }
}

// 格式化时间
const formatTime = (time) => {
  const now = new Date()
  const diff = now - new Date(time)
  
  // 1小时内
  if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  }
  
  // 24小时内
  if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  }
  
  // 超过24小时
  return new Date(time).toLocaleDateString()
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
    router.push('/profile')
  } else if (command === 'progress') {
    router.push('/progress')
  }
}

// 初始化
onMounted(() => {
  // 这里暂时不需要手动设置 userInfo，
  // userInfo 会自动从 userStore.user 中派生。
})
</script>

<style lang="scss" scoped>
.student-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  
  .layout-container {
    min-height: 100vh;
  }
  
  .layout-header {
    background-color: #fff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    height: 60px;
    
    .header-left {
      display: flex;
      align-items: center;
      
      .logo-container {
        display: flex;
        align-items: center;
        margin-right: 30px;
        
        .logo {
          width: 30px;
          height: 30px;
          margin-right: 10px;
        }
        
        .logo-text {
          font-size: 18px;
          font-weight: 600;
          color: #333;
          margin: 0;
        }
      }
      
      .header-menu {
        border-bottom: none;
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      
      .search-input {
        width: 200px;
        margin-right: 20px;
      }
      
      .notifications {
        margin-right: 20px;
        
        .notification-icon {
          font-size: 20px;
          color: #606266;
          cursor: pointer;
          
          &:hover {
            color: #409EFF;
          }
        }
      }
      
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
  }
  
  .layout-content {
    background-color: #f5f7fa;
    flex: 1;
    padding: 20px;
  }
  
  .layout-footer {
    background-color: #fff;
    padding: 20px;
    text-align: center;
    
    .footer-links {
      margin-bottom: 10px;
      
      a {
        color: #606266;
        margin: 0 10px;
        text-decoration: none;
        font-size: 14px;
        
        &:hover {
          color: #409EFF;
        }
      }
    }
    
    .footer-copyright {
      font-size: 12px;
      color: #909399;
    }
  }
  
  // 通知样式
  .notifications-container {
    .notification-item {
      display: flex;
      padding: 15px;
      border-bottom: 1px solid #ebeef5;
      transition: background-color 0.3s;
      
      &.is-unread {
        background-color: #f0f9ff;
      }
      
      &:hover {
        background-color: #f5f7fa;
      }
      
      .notification-icon {
        margin-right: 15px;
        color: #409EFF;
      }
      
      .notification-content {
        flex: 1;
        
        .notification-title {
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .notification-message {
          font-size: 14px;
          margin-bottom: 5px;
          color: #606266;
        }
        
        .notification-time {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .notification-actions {
      display: flex;
      justify-content: center;
      margin-top: 20px;
    }
    
    .empty-notifications {
      padding: 30px 0;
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