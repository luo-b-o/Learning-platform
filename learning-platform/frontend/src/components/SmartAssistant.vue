<template>
  <div
    class="smart-assistant"
    :style="{
      left: posX + 'px',
      top: posY + 'px'
    }"
  >
    <!-- 悬浮聊天面板 -->
    <div v-if="visible" class="assistant-panel">
      <div class="assistant-header" @mousedown.stop.prevent="startDrag">
        <span class="title">学习智能助手</span>
        <span class="subtitle">可以提问任何学习相关问题</span>
        <el-icon class="close-icon" @click="visible = false">
          <Close />
        </el-icon>
      </div>
      <div class="assistant-body" ref="listRef">
        <div v-for="(msg, index) in messages" :key="index" class="message-item" :class="msg.role">
          <div class="bubble">
            {{ msg.content }}
          </div>
        </div>
      </div>
      <div class="assistant-footer">
        <el-input
          v-model="inputText"
          placeholder="输入你的问题，例如：如何高效记笔记？"
          @keyup.enter.native="handleSend"
          :disabled="sending"
        />
        <el-button type="primary" size="small" :loading="sending" @click="handleSend" class="send-btn">
          发送
        </el-button>
      </div>
    </div>

    <!-- 右下角悬浮按钮 -->
    <el-tooltip content="学习智能助手" placement="left">
      <el-button
        class="assistant-float-btn"
        type="primary"
        circle
        @click="toggle"
        @mousedown.stop.prevent="startDrag"
      >
        <el-icon><ChatDotRound /></el-icon>
      </el-button>
    </el-tooltip>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Close } from '@element-plus/icons-vue'
import request from '@/api/request'

const visible = ref(false)
const inputText = ref('')
const sending = ref(false)
const listRef = ref(null)

// 可拖动位置（相对于视口左上角）
const posX = ref(0)
const posY = ref(0)
const dragging = ref(false)
const dragOffsetX = ref(0)
const dragOffsetY = ref(0)

const messages = ref([
  {
    role: 'assistant',
    content: '你好，我是学习智能助手，可以帮你解答课程、作业、考试相关的问题。请问你现在在学哪门课？'
  }
])

onMounted(() => {
  // 初始位置：右下角附近
  const margin = 24
  const width = 320
  const height = 360
  posX.value = window.innerWidth - width - margin
  posY.value = window.innerHeight - height - margin

  window.addEventListener('mousemove', onMouseMove)
  window.addEventListener('mouseup', onMouseUp)
})

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', onMouseMove)
  window.removeEventListener('mouseup', onMouseUp)
})

const scrollToBottom = () => {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

const toggle = () => {
  visible.value = !visible.value
  if (visible.value) {
    scrollToBottom()
  }
}

const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text || sending.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  scrollToBottom()

  sending.value = true
  try {
    const res = await request.post('/ai/chat', {
      message: text,
      history: messages.value
    })
    const reply = res?.data?.reply || '智能助手暂时没有返回结果，请稍后再试。'

    messages.value.push({ role: 'assistant', content: reply })
    scrollToBottom()
  } catch (e) {
    console.error('智能助手出错', e)
    ElMessage.error('智能助手暂时不可用，请稍后再试')
  } finally {
    sending.value = false
  }
}

const startDrag = (event) => {
  dragging.value = true
  dragOffsetX.value = event.clientX - posX.value
  dragOffsetY.value = event.clientY - posY.value
}

const onMouseMove = (event) => {
  if (!dragging.value) return

  const margin = 12
  const width = 320
  const height = 360

  let x = event.clientX - dragOffsetX.value
  let y = event.clientY - dragOffsetY.value

  const maxX = window.innerWidth - width - margin
  const maxY = window.innerHeight - height - margin

  if (x < margin) x = margin
  if (y < margin) y = margin
  if (x > maxX) x = maxX
  if (y > maxY) y = maxY

  posX.value = x
  posY.value = y
}

const onMouseUp = () => {
  dragging.value = false
}
</script>

<style scoped lang="scss">
.smart-assistant {
  position: fixed;
  z-index: 3000;

  .assistant-panel {
    position: absolute;
    right: 0;
    bottom: 66px;
    width: 320px;
    max-height: 480px;
    background: #fff;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
    border-radius: 12px;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    z-index: 3000;
  }

  .assistant-header {
    padding: 10px 12px;
    background: linear-gradient(135deg, #6e8efb, #a777e3);
    color: #fff;
    display: flex;
    flex-direction: column;
    position: relative;

    .title {
      font-size: 14px;
      font-weight: 600;
    }

    .subtitle {
      font-size: 12px;
      opacity: 0.9;
      margin-top: 2px;
    }

    .close-icon {
      position: absolute;
      right: 8px;
      top: 8px;
      cursor: pointer;
    }
  }

  .assistant-body {
    padding: 10px;
    flex: 1;
    overflow-y: auto;
    background-color: #f5f7fa;

    .message-item {
      margin-bottom: 8px;
      display: flex;

      &.assistant {
        justify-content: flex-start;

        .bubble {
          background: #fff;
          border: 1px solid #ebeef5;
        }
      }

      &.user {
        justify-content: flex-end;

        .bubble {
          background: #409eff;
          color: #fff;
        }
      }

      .bubble {
        max-width: 80%;
        padding: 8px 10px;
        border-radius: 6px;
        font-size: 13px;
        line-height: 1.5;
        word-break: break-word;
      }
    }
  }

  .assistant-footer {
    padding: 8px;
    border-top: 1px solid #ebeef5;
    display: flex;
    align-items: center;
    gap: 6px;
    background-color: #fff;

    .send-btn {
      white-space: nowrap;
    }
  }

  .assistant-float-btn {
    position: absolute;
    right: 0;
    bottom: 0;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }
}
</style>
