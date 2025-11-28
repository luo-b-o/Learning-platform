<template>
  <div class="blog-page">
    <div class="page-header">
      <h2 class="title">学习博客</h2>
      <p class="subtitle">分享您的学习经验和心得</p>
    </div>
    
    <el-card class="action-card">
      <div class="action-button">
        <el-button type="primary" @click="showPostDialog = true">
          <i class="el-icon-edit"></i> 发表新博客
        </el-button>
      </div>
    </el-card>
    
    <div class="blog-list">
      <el-card v-for="blog in blogs" :key="blog.id" class="blog-card">
        <div class="blog-header">
          <div class="blog-author">
            <el-avatar :size="40" :src="blog.avatar"></el-avatar>
            <div class="author-info">
              <div class="author-name">{{ blog.username }}</div>
              <div class="blog-time">{{ blog.time }}</div>
            </div>
          </div>
        </div>
        <h3 class="blog-title">{{ blog.title }}</h3>
        <div class="blog-content">{{ blog.content }}</div>
        <div class="blog-tags">
          <el-tag v-for="tag in blog.tags" :key="tag" size="small">{{ tag }}</el-tag>
        </div>
        <div class="blog-actions">
          <span class="action-item">
            <i class="el-icon-view"></i> {{ blog.views }}
          </span>
          <span class="action-item">
            <i class="el-icon-chat-dot-round"></i> {{ blog.comments }}
          </span>
          <span class="action-item">
            <i class="el-icon-star-off"></i> {{ blog.likes }}
          </span>
        </div>
      </el-card>
      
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
    
    <!-- 发表博客对话框 -->
    <el-dialog
      title="发表博客"
      v-model="showPostDialog"
      width="700px"
    >
      <el-form :model="postForm" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入博客标题"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入博客内容"
          ></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="postForm.tags"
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
          <el-button @click="showPostDialog = false">取消</el-button>
          <el-button type="primary" @click="submitBlog">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

// 状态
const showPostDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)

// 博客列表
const blogs = ref([])

// 博客表单
const postForm = reactive({
  title: '',
  content: '',
  tags: []
})

// 标签选项
const tagOptions = ref([
  'JavaScript',
  'Python',
  'Java',
  'Vue',
  'React',
  'Node.js',
  '前端',
  '后端',
  '数据库',
  '算法',
  '学习笔记',
  '项目经验'
])

// 从后端加载博客列表（type=0 表示博客）
const loadBlogs = async () => {
  try {
    const res = await request.get('/posts', {
      params: {
        type: 0
      }
    })
    const list = res.data || []
    blogs.value = list.map(item => ({
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      tags: [],
      time: item.createTime,
      views: item.viewCount ?? 0,
      comments: item.commentCount ?? 0,
      likes: item.likeCount ?? 0
    }))
    total.value = blogs.value.length
  } catch (e) {
    console.error('加载博客失败', e)
    ElMessage.error('加载博客失败')
  }
}

// 方法
const handlePageChange = (page) => {
  currentPage.value = page
}

const submitBlog = async () => {
  if (!postForm.title.trim() || !postForm.content.trim()) {
    ElMessage.warning('标题和内容不能为空')
    return
  }
  try {
    const res = await request.post('/posts', {
      title: postForm.title,
      content: postForm.content,
      type: 0
    })
    const item = res.data
    const newBlog = {
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      tags: [],
      time: item.createTime,
      views: item.viewCount ?? 0,
      comments: item.commentCount ?? 0,
      likes: item.likeCount ?? 0
    }
    blogs.value.unshift(newBlog)
    total.value = blogs.value.length

    // 重置表单和对话框
    postForm.title = ''
    postForm.content = ''
    postForm.tags = []
    showPostDialog.value = false

    ElMessage.success('博客发表成功')
  } catch (e) {
    console.error('发表博客失败', e)
    ElMessage.error('发表博客失败，请稍后重试')
  }
}

// 生命周期钩子
onMounted(() => {
  loadBlogs()
})
</script>

<style lang="scss" scoped>
.blog-page {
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
  
  .action-card {
    margin-bottom: 20px;
    
    .action-button {
      display: flex;
      justify-content: flex-end;
    }
  }
  
  .blog-list {
    .blog-card {
      margin-bottom: 20px;
      
      .blog-header {
        margin-bottom: 15px;
        
        .blog-author {
          display: flex;
          align-items: center;
          
          .author-info {
            margin-left: 10px;
            
            .author-name {
              font-weight: bold;
            }
            
            .blog-time {
              font-size: 12px;
              color: #909399;
            }
          }
        }
      }
      
      .blog-title {
        margin: 0 0 10px 0;
        font-size: 18px;
      }
      
      .blog-content {
        margin-bottom: 15px;
        color: #606266;
        line-height: 1.6;
      }
      
      .blog-tags {
        margin-bottom: 15px;
        
        .el-tag {
          margin-right: 8px;
          margin-bottom: 5px;
        }
      }
      
      .blog-actions {
        display: flex;
        color: #909399;
        
        .action-item {
          margin-right: 20px;
          display: flex;
          align-items: center;
          
          i {
            margin-right: 5px;
          }
        }
      }
    }
    
    .pagination-container {
      text-align: center;
      margin-top: 20px;
    }
  }
}
</style> 