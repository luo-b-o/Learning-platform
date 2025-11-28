<template>
  <div class="group-list-page">
    <div class="page-header">
      <h2 class="title">学习小组</h2>
      <p class="subtitle">加入学习小组，与志同道合的同学一起学习</p>
    </div>
    
    <el-card class="filter-card">
      <div class="filter-container">
        <div class="filter-left">
          <el-select
            v-model="filter.category"
            placeholder="全部分类"
            clearable
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            ></el-option>
          </el-select>
          
          <el-select v-model="filter.sort" placeholder="排序方式" style="margin-left: 15px;">
            <el-option label="最新创建" value="latest"></el-option>
            <el-option label="成员最多" value="members"></el-option>
            <el-option label="活跃度最高" value="active"></el-option>
          </el-select>
        </div>
        
        <div class="filter-right">
          <el-button type="primary" @click="showCreateDialog = true">
            <i class="el-icon-plus"></i> 创建小组
          </el-button>
        </div>
      </div>
    </el-card>
    
    <div class="group-list">
      <el-row :gutter="20">
        <el-col :span="8" v-for="group in filteredGroups" :key="group.id">
          <el-card class="group-card" @click="viewGroupDetail(group)">
            <div class="group-header">
              <div class="group-avatar">
                <el-avatar :size="60" :src="group.avatar"></el-avatar>
              </div>
              <div class="group-info">
                <h3 class="group-name">{{ group.name }}</h3>
                <div class="group-category">{{ group.categoryName }}</div>
                <div class="group-stats">
                  <span>{{ group.memberCount }}成员</span>
                  <span>{{ group.postCount }}帖子</span>
                </div>
              </div>
            </div>
            <div class="group-description">{{ group.description }}</div>
            <div class="group-tags">
              <el-tag v-for="tag in group.tags" :key="tag" size="small">{{ tag }}</el-tag>
            </div>
            <div class="group-footer">
              <el-button 
                size="small" 
                :type="group.isJoined ? 'success' : 'primary'"
                @click.stop="handleJoinGroup(group)"
              >
                {{ group.isJoined ? '已加入' : '加入小组' }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <div class="pagination-container">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
        ></el-pagination>
      </div>
    </div>
    
    <!-- 创建小组对话框 -->
    <el-dialog
      title="创建学习小组"
      v-model="showCreateDialog"
      width="600px"
    >
      <el-form :model="groupForm" :rules="groupRules" ref="groupFormRef" label-width="80px">
        <el-form-item label="小组名称" prop="name">
          <el-input v-model="groupForm.name" placeholder="请输入小组名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="groupForm.categoryId" placeholder="选择分类" style="width: 100%;">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="小组介绍" prop="description">
          <el-input
            v-model="groupForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入小组介绍"
          ></el-input>
        </el-form-item>
        <el-form-item label="小组头像">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="groupForm.avatar" :src="groupForm.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon">
              <i class="el-icon-plus"></i>
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="groupForm.tags"
            multiple
            filterable
            allow-create
            placeholder="请选择或创建标签"
          >
            <el-option
              v-for="tag in tagOptions"
              :key="tag"
              :label="tag"
              :value="tag"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="createGroup">创建</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const router = useRouter()

// 状态
const showCreateDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(9)
const total = ref(0)
const groupFormRef = ref(null)

// 分类数据
const categories = ref([
  { id: 1, name: '前端开发' },
  { id: 2, name: '后端开发' },
  { id: 3, name: '移动开发' },
  { id: 4, name: '数据分析' },
  { id: 5, name: '人工智能' },
  { id: 6, name: '产品设计' }
])

// 标签选项
const tagOptions = ref([
  'JavaScript',
  'Python',
  'Java',
  'Vue',
  'React',
  'Node.js',
  '算法',
  '数据结构',
  '机器学习',
  '深度学习',
  '数据可视化',
  'UI/UX'
])

// 筛选条件
const filter = reactive({
  // category 为空表示全部分类
  category: undefined,
  sort: 'latest'
})

// 小组表单
const groupForm = reactive({
  name: '',
  categoryId: '',
  description: '',
  avatar: '',
  tags: []
})

// 表单验证规则
const groupRules = {
  name: [
    { required: true, message: '请输入小组名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符之间', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入小组介绍', trigger: 'blur' },
    { min: 10, max: 200, message: '长度在10到200个字符之间', trigger: 'blur' }
  ]
}

// 小组数据（从后端加载）
const groups = ref([])

// 计算属性：筛选后的小组列表
const filteredGroups = computed(() => {
  let result = groups.value

  // 分类筛选（category 为空表示不过滤）
  if (filter.category !== undefined && filter.category !== null) {
    result = result.filter(group => group.categoryId === filter.category)
  }

  // 排序
  if (filter.sort === 'members') {
    result = [...result].sort((a, b) => b.memberCount - a.memberCount)
  } else if (filter.sort === 'active') {
    result = [...result].sort((a, b) => b.postCount - a.postCount)
  } else {
    // 默认按最新排序，这里使用ID作为替代
    result = [...result].sort((a, b) => b.id - a.id)
  }

  return result
})

// 方法
const handlePageChange = (page) => {
  currentPage.value = page
  // 这里应该调用API重新加载数据
}

const viewGroupDetail = (group) => {
  router.push(`/group/${group.id}`)
}

const handleJoinGroup = (group) => {
  if (group.isJoined) {
    // 已加入，询问是否退出
    // 实际项目中应使用确认框
    group.isJoined = false
    group.memberCount--
    ElMessage.success('已退出小组')
  } else {
    // 加入小组
    group.isJoined = true
    group.memberCount++
    ElMessage.success('加入小组成功')
  }
}

const beforeAvatarUpload = (file) => {
  // 检查文件类型和大小
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('头像图片只能是JPG或PNG格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过2MB!')
    return false
  }

  // 模拟上传，实际项目中应调用上传API
  const reader = new FileReader()
  reader.readAsDataURL(file)
  reader.onload = () => {
    groupForm.avatar = reader.result
  }
  
  return false
}

const createGroup = async () => {
  if (!groupFormRef.value) return
  
  try {
    await groupFormRef.value.validate()
    
    // 调用后端创建小组
    const res = await request.post('/groups', {
      name: groupForm.name,
      description: groupForm.description
      // 当前后端未使用分类/标签/头像，可后续扩展
    })

    const g = res.data
    const newGroup = {
      id: g.id,
      name: g.name,
      categoryId: groupForm.categoryId || null,
      categoryName: categories.value.find(c => c.id === groupForm.categoryId)?.name || '',
      description: g.description,
      avatar: groupForm.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      tags: groupForm.tags,
      memberCount: 1,
      postCount: 0,
      isJoined: true
    }

    groups.value.unshift(newGroup)
    total.value = groups.value.length

    // 重置表单和对话框
    groupForm.name = ''
    groupForm.categoryId = ''
    groupForm.description = ''
    groupForm.avatar = ''
    groupForm.tags = []
    showCreateDialog.value = false

    ElMessage.success('创建小组成功')

    // 跳转到新建小组详情页
    router.push(`/group/${newGroup.id}`)
  } catch (error) {
    console.error('创建失败:', error)
  }
}

// 生命周期钩子
onMounted(async () => {
  try {
    const res = await request.get('/groups')
    const list = res.data || []
    groups.value = list.map(g => ({
      id: g.id,
      name: g.name,
      // 当前后端未存分类/标签等，先用默认值
      categoryId: null,
      categoryName: '',
      description: g.description,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      tags: [],
      memberCount: 0,
      postCount: 0,
      isJoined: true
    }))
    total.value = groups.value.length
  } catch (e) {
    console.error('加载小组列表失败', e)
    ElMessage.error('加载小组列表失败')
  }
})
</script>

<style lang="scss" scoped>
.group-list-page {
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
  
  .filter-card {
    margin-bottom: 20px;
    
    .filter-container {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
  
  .group-list {
    .group-card {
      margin-bottom: 20px;
      height: 100%;
      transition: all 0.3s;
      cursor: pointer;
      
      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .group-header {
        display: flex;
        margin-bottom: 15px;
        
        .group-avatar {
          margin-right: 15px;
        }
        
        .group-info {
          flex: 1;
          
          .group-name {
            margin: 0 0 5px 0;
            font-size: 16px;
          }
          
          .group-category {
            padding: 2px 8px;
            background-color: #f0f9eb;
            color: #67c23a;
            border-radius: 4px;
            font-size: 12px;
            display: inline-block;
            margin-bottom: 5px;
          }
          
          .group-stats {
            font-size: 12px;
            color: #909399;
            
            span {
              margin-right: 10px;
            }
          }
        }
      }
      
      .group-description {
        margin-bottom: 15px;
        color: #606266;
        font-size: 14px;
        line-height: 1.5;
        height: 60px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
      }
      
      .group-tags {
        margin-bottom: 15px;
        min-height: 24px;
        
        .el-tag {
          margin-right: 5px;
          margin-bottom: 5px;
        }
      }
      
      .group-footer {
        text-align: right;
      }
    }
    
    .pagination-container {
      text-align: center;
      margin-top: 20px;
      margin-bottom: 20px;
    }
  }
  
  // 上传组件样式
  .avatar-uploader {
    text-align: center;
    
    .avatar {
      width: 100px;
      height: 100px;
      border-radius: 50%;
    }
    
    .avatar-uploader-icon {
      width: 100px;
      height: 100px;
      border: 1px dashed #d9d9d9;
      border-radius: 50%;
      display: flex;
      justify-content: center;
      align-items: center;
      color: #8c939d;
      font-size: 28px;
    }
  }
}
</style> 