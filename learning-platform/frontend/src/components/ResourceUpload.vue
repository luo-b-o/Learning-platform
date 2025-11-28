<template>
  <div class="resource-upload">
    <div class="resource-upload__header" v-if="title || showHeader">
      <span class="resource-upload__title">{{ title || '课件资源' }}</span>
      <span class="resource-upload__desc" v-if="desc">{{ desc }}</span>
    </div>

    <el-upload
      class="resource-upload__uploader"
      :show-file-list="false"
      :http-request="handleUpload"
      :before-upload="beforeUpload"
      :disabled="uploading"
    >
      <el-button type="primary" :loading="uploading">
        上传课件
      </el-button>
      <template #tip>
        <div class="el-upload__tip">
          支持 PPT、Word、PDF、Excel、ZIP 等文件，大小建议不超过 50MB
        </div>
      </template>
    </el-upload>

    <el-table
      v-if="resources.length"
      :data="resources"
      size="small"
      class="resource-upload__table"
      :border="false"
    >
      <el-table-column prop="name" label="文件名" min-width="200" />
      <el-table-column prop="fileType" label="类型" width="130" />
      <el-table-column prop="size" label="大小" width="120">
        <template #default="scope">
          {{ formatSize(scope.row.size) }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="上传时间" width="180">
        <template #default="scope">
          {{ formatTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="scope">
          <el-button
            type="primary"
            link
            size="small"
            :href="scope.row.fileUrl"
            target="_blank"
          >
            下载
          </el-button>
          <el-button
            v-if="editable"
            type="danger"
            link
            size="small"
            @click="onDelete(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty
      v-else
      description="暂无课件资源"
      class="resource-upload__empty"
    />
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadResource, listResources, deleteResource } from '../api/resources'

const props = defineProps({
  courseId: {
    type: Number,
    required: true
  },
  chapterId: {
    type: Number,
    default: null
  },
  sectionId: {
    type: Number,
    default: null
  },
  // 是否允许删除等编辑操作
  editable: {
    type: Boolean,
    default: true
  },
  // 标题与说明
  title: {
    type: String,
    default: ''
  },
  desc: {
    type: String,
    default: ''
  },
  showHeader: {
    type: Boolean,
    default: true
  }
})

const resources = ref([])
const loading = ref(false)
const uploading = ref(false)

function loadResources() {
  if (!props.courseId) return
  loading.value = true
  listResources({
    courseId: props.courseId,
    chapterId: props.chapterId || undefined,
    sectionId: props.sectionId || undefined
  })
    .then(res => {
      resources.value = res.data || []
    })
    .catch(() => {
      ElMessage.error('加载课件资源失败')
    })
    .finally(() => {
      loading.value = false
    })
}

// 监听 courseId / chapterId / sectionId 变化，自动刷新
watch(
  () => [props.courseId, props.chapterId, props.sectionId],
  () => {
    loadResources()
  }
)

onMounted(() => {
  loadResources()
})

// 上传前校验文件类型/大小
function beforeUpload(file) {
  const maxSize = 50 * 1024 * 1024 // 50MB
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过 50MB')
    return false
  }
  // 简单做个类型白名单，实际可以再细化
  const allowedExt = ['ppt', 'pptx', 'doc', 'docx', 'pdf', 'xls', 'xlsx', 'zip']
  const name = file.name.toLowerCase()
  const valid = allowedExt.some(ext => name.endsWith('.' + ext))
  if (!valid) {
    ElMessage.error('不支持的文件类型')
    return false
  }
  return true
}

// el-upload 自定义上传逻辑
async function handleUpload({ file }) {
  if (!props.courseId) {
    ElMessage.error('缺少课程ID，无法上传')
    return
  }
  uploading.value = true
  const formData = new FormData()
  formData.append('file', file)
  formData.append('courseId', props.courseId)
  if (props.chapterId) {
    formData.append('chapterId', props.chapterId)
  }
  if (props.sectionId) {
    formData.append('sectionId', props.sectionId)
  }

  try {
    await uploadResource(formData)
    ElMessage.success('上传成功')
    loadResources()
  } catch (e) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

function onDelete(row) {
  ElMessageBox.confirm('确定删除该课件吗？', '提示', {
    type: 'warning'
  })
    .then(async () => {
      await deleteResource(row.id)
      ElMessage.success('删除成功')
      loadResources()
    })
    .catch(() => {})
}

function formatSize(size) {
  if (!size && size !== 0) return ''
  const kb = size / 1024
  if (kb < 1024) return kb.toFixed(1) + ' KB'
  const mb = kb / 1024
  if (mb < 1024) return mb.toFixed(1) + ' MB'
  const gb = mb / 1024
  return gb.toFixed(1) + ' GB'
}

function formatTime(val) {
  if (!val) return ''
  // 后端如果返回 ISO 字符串，直接 new Date 即可
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return val
  const pad = n => (n < 10 ? '0' + n : '' + n)
  const y = d.getFullYear()
  const m = pad(d.getMonth() + 1)
  const day = pad(d.getDate())
  const h = pad(d.getHours())
  const mm = pad(d.getMinutes())
  return `${y}-${m}-${day} ${h}:${mm}`
}
</script>

<style scoped>
.resource-upload {
  width: 100%;
}

.resource-upload__header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.resource-upload__title {
  font-weight: 600;
  margin-right: 8px;
}

.resource-upload__desc {
  font-size: 12px;
  color: #909399;
}

.resource-upload__uploader {
  margin-bottom: 12px;
}

.resource-upload__table {
  margin-top: 8px;
}

.resource-upload__empty {
  margin-top: 12px;
}
</style>
