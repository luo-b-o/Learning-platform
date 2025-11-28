<template>
  <div class="teacher-messages">
    <el-row :gutter="20">
      <el-col :md="8" class="conversation-list-wrapper">
        <el-card class="conversation-card">
          <template #header>
            <div class="card-header">
              <span>会话列表</span>
              <el-select
                v-model="selectedCourseId"
                placeholder="全部课程"
                clearable
                size="small"
                @change="loadConversations"
              >
                <el-option
                  v-for="course in courses"
                  :key="course.id"
                  :label="course.name"
                  :value="course.id"
                />
              </el-select>
            </div>
          </template>
          <el-empty v-if="conversations.length === 0" description="暂无会话" />
          <div v-else class="conversation-list">
            <div
              v-for="conv in conversations"
              :key="conv.key"
              :class="['conversation-item', conv.key === activeKey ? 'active' : '']"
              @click="selectConversation(conv)"
            >
              <el-badge :value="conv.unreadCount" :hidden="!conv.unreadCount" class="conversation-badge">
                <el-avatar :size="40" :src="conv.otherUserAvatar" />
              </el-badge>
              <div class="conversation-info">
                <div class="conversation-title">
                  <span class="name">{{ conv.otherUserName }}</span>
                  <span class="time">{{ conv.lastTime }}</span>
                </div>
                <div class="conversation-course">{{ conv.courseName || '未关联课程' }}</div>
                <div class="conversation-preview">{{ conv.lastContent }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :md="16" class="conversation-detail-wrapper">
        <el-card class="detail-card">
          <template #header>
            <div class="card-header">
              <span v-if="activeConversation">{{ activeConversation.otherUserName }}（{{ activeConversation.courseName || '未关联课程' }}）</span>
              <span v-else>请选择左侧会话</span>
            </div>
          </template>

          <div v-if="!activeConversation" class="empty-detail">
            <el-empty description="请选择左侧会话查看详情" />
          </div>

          <div v-else class="detail-content">
            <div class="message-list" ref="messageListRef">
              <div
                v-for="msg in messages"
                :key="msg.id"
                :class="['message-item', msg.senderId === currentUserId ? 'self' : 'other']"
              >
                <el-avatar :size="36" :src="msg.senderAvatar" />
                <div class="message-body">
                  <div class="meta">
                    <span class="name">{{ msg.senderName }}</span>
                    <span class="time">{{ msg.createTime }}</span>
                  </div>
                  <div class="content">{{ msg.content }}</div>
                </div>
              </div>
            </div>

            <div class="message-input">
              <el-input
                v-model="newMessage"
                type="textarea"
                :rows="3"
                placeholder="输入要发送的消息"
              />
              <div class="actions">
                <el-button type="primary" @click="sendMessage" :disabled="!newMessage.trim()">发送</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentUserId = userStore.user.id

const courses = ref([])
const selectedCourseId = ref()
const conversations = ref([])
const activeKey = ref(null)
const activeConversation = ref(null)
const messages = ref([])
const newMessage = ref('')
const messageListRef = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  const el = messageListRef.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
}

const loadCourses = async () => {
  try {
    const res = await request.get('/teacher/courses')
    courses.value = res.data || []
  } catch (e) {
    console.error('加载课程列表失败', e)
  }
}

const loadConversations = async () => {
  try {
    const res = await request.get('/messages/conversations', {
      params: {
        courseId: selectedCourseId.value ?? undefined
      }
    })
    const list = res.data || []
    conversations.value = list.map(item => ({
      key: `${item.otherUserId}_${item.courseId || 0}`,
      otherUserId: item.otherUserId,
      otherUserName: item.otherUserName,
      otherUserAvatar: item.otherUserAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      courseId: item.courseId,
      courseName: item.courseName,
      lastContent: item.lastContent,
      lastTime: item.lastTime,
      unreadCount: item.unreadCount || 0
    }))

    // 如果通过路由 query 传来了目标会话，优先选中
    const { otherUserId, courseId } = route.query
    let initial = null
    if (otherUserId) {
      const key = `${otherUserId}_${courseId || 0}`
      initial = conversations.value.find(c => c.key === key)
    }
    if (!initial && conversations.value.length > 0) {
      initial = conversations.value[0]
    }
    if (initial) {
      selectConversation(initial)
    }
  } catch (e) {
    console.error('加载会话列表失败', e)
    ElMessage.error('加载会话列表失败')
  }
}

const loadMessages = async () => {
  if (!activeConversation.value) return
  try {
    const res = await request.get('/messages/conversation', {
      params: {
        otherUserId: activeConversation.value.otherUserId,
        courseId: activeConversation.value.courseId || undefined
      }
    })
    const list = res.data || []
    messages.value = list.map(item => ({
      id: item.id,
      content: item.content,
      createTime: item.createTime,
      senderId: item.senderId,
      receiverId: item.receiverId,
      isRead: item.isRead,
      senderName: item.senderName,
      senderAvatar: item.senderAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    }))
    // 将未读数清零
    const conv = conversations.value.find(c => c.key === activeKey.value)
    if (conv) conv.unreadCount = 0
    scrollToBottom()
  } catch (e) {
    console.error('加载会话消息失败', e)
    ElMessage.error('加载会话消息失败')
  }
}

const selectConversation = (conv) => {
  activeKey.value = conv.key
  activeConversation.value = conv
  loadMessages()
}

const sendMessage = async () => {
  if (!activeConversation.value) return
  const content = newMessage.value.trim()
  if (!content) return
  try {
    await request.post('/messages', {
      receiverId: activeConversation.value.otherUserId,
      courseId: activeConversation.value.courseId,
      content
    })
    newMessage.value = ''
    // 重新加载消息列表和会话列表（更新时间和未读数）
    await loadMessages()
    await loadConversations()
  } catch (e) {
    console.error('发送消息失败', e)
    ElMessage.error('发送消息失败，请稍后重试')
  }
}

onMounted(() => {
  loadCourses()
  loadConversations()
})

// 当路由 query 变化时（从首页点进来），尝试重新选中会话
watch(
  () => route.query,
  () => {
    loadConversations()
  }
)
</script>

<style lang="scss" scoped>
.teacher-messages {
  .conversation-card,
  .detail-card {
    /* 让卡片高度跟随父容器，而不是强行使用视口高度，避免在不同缩放比例下裁掉底部输入框 */
    height: 100%;
    display: flex;
    flex-direction: column;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .conversation-list {
    flex: 1;
    overflow-y: auto;

    .conversation-item {
      display: flex;
      padding: 10px;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;

      &.active {
        background-color: #f5f7fa;
      }

      .conversation-badge {
        margin-right: 10px;
      }

      .conversation-info {
        flex: 1;
        .conversation-title {
          display: flex;
          justify-content: space-between;
          .name {
            font-weight: bold;
          }
          .time {
            font-size: 12px;
            color: #909399;
          }
        }
        .conversation-course {
          font-size: 12px;
          color: #909399;
          margin: 2px 0;
        }
        .conversation-preview {
          font-size: 13px;
          color: #606266;
        }
      }
    }
  }

  .detail-content {
    display: flex;
    flex-direction: column;
    flex: 1;
    overflow: hidden;

    .message-list {
      flex: 1;
      overflow-y: auto;
      padding: 10px;

      .message-item {
        display: flex;
        margin-bottom: 10px;

        &.self {
          flex-direction: row-reverse;

          .message-body {
            align-items: flex-end;
          }
        }

        .message-body {
          max-width: 70%;
          display: flex;
          flex-direction: column;
          margin: 0 10px;

          .meta {
            font-size: 12px;
            color: #909399;
            margin-bottom: 2px;

            .name {
              margin-right: 6px;
            }
          }

          .content {
            background-color: #f5f7fa;
            padding: 8px 12px;
            border-radius: 4px;
            line-height: 1.5;
          }
        }
      }
    }

    .message-input {
      border-top: 1px solid #ebeef5;
      padding-top: 10px;
      padding-bottom: 10px;
      background-color: #fff;

      .actions {
        margin-top: 8px;
        text-align: right;
      }
    }
  }
}
</style>
