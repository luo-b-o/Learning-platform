<template>
  <div class="group-detail-page">
    <div class="page-header">
      <h2 class="title">小组详情</h2>
    </div>
    
    <el-card class="group-info-card" v-if="group">
      <div class="group-header">
        <div class="group-avatar">
          <el-avatar :size="80" :src="group.avatar"></el-avatar>
        </div>
        <div class="group-info">
          <h3 class="group-name">{{ group.name }}</h3>
          <div class="group-category">{{ group.categoryName }}</div>
          <div class="group-stats">
            <span>{{ group.memberCount }}成员</span>
            <span>{{ group.postCount }}帖子</span>
            <span>创建于 {{ group.createTime }}</span>
          </div>
          <div class="group-tags">
            <el-tag v-for="tag in group.tags" :key="tag" size="small">{{ tag }}</el-tag>
          </div>
        </div>
        <div class="group-actions">
          <el-button 
            :type="group.isJoined ? 'success' : 'primary'"
            @click="handleJoinGroup"
          >
            {{ group.isJoined ? '已加入' : '加入小组' }}
          </el-button>
        </div>
      </div>
      
      <el-divider></el-divider>
      
      <div class="group-description">
        <h4>小组介绍</h4>
        <p>{{ group.description }}</p>
      </div>
    </el-card>
    
    <el-tabs v-model="activeTab" class="group-tabs">
      <el-tab-pane label="讨论区" name="discussions">
        <el-card class="discussion-card">
          <div class="discussion-header">
            <h4>小组讨论</h4>
            <el-button type="primary" @click="showPostDialog = true">发布讨论</el-button>
          </div>
          
          <div v-if="discussions.length > 0" class="discussion-list">
            <div v-for="post in discussions" :key="post.id" class="discussion-item">
              <div class="discussion-author">
                <el-avatar :size="40" :src="post.avatar"></el-avatar>
                <div class="author-info">
                  <div class="author-name">{{ post.username }}</div>
                  <div class="post-time">{{ post.time }}</div>
                </div>
              </div>
              <div class="discussion-content">
                <h5 class="discussion-title">{{ post.title }}</h5>
                <div class="discussion-text">{{ post.content }}</div>
                <div class="discussion-actions">
                  <span @click="likePost(post)">
                    <i :class="post.isLiked ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
                    {{ post.likes }}
                  </span>
                  <span @click="replyToPost(post)">
                    <i class="el-icon-chat-dot-round"></i>
                    {{ post.comments }}
                  </span>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无讨论，发起第一个话题吧"></el-empty>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="成员" name="members">
        <el-card class="members-card">
          <div class="members-header">
            <h4>小组成员</h4>
          </div>
          
          <div class="members-list">
            <div v-for="member in members" :key="member.id" class="member-item">
              <el-avatar :size="50" :src="member.avatar"></el-avatar>
              <div class="member-info">
                <div class="member-name">{{ member.username }}</div>
                <div class="member-role">{{ member.role }}</div>
                <div class="member-join-time">加入于 {{ member.joinTime }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="学习资源" name="resources">
        <el-card class="resources-card">
          <div class="resources-header">
            <h4>共享资源</h4>
            <el-button type="primary" @click="showResourceDialog = true">上传资源</el-button>
          </div>
          
          <div v-if="resources.length > 0" class="resources-list">
            <el-table :data="resources" style="width: 100%">
              <el-table-column prop="name" label="文件名"></el-table-column>
              <el-table-column prop="size" label="大小"></el-table-column>
              <el-table-column prop="uploadUser" label="上传者"></el-table-column>
              <el-table-column prop="uploadTime" label="上传时间"></el-table-column>
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button type="text" @click="downloadResource(scope.row)">下载</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else description="暂无共享资源"></el-empty>
        </el-card>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 发布讨论对话框 -->
    <el-dialog title="发布讨论" v-model="showPostDialog" width="600px">
      <el-form :model="postForm" ref="postFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入讨论标题"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入讨论内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPostDialog = false">取消</el-button>
          <el-button type="primary" @click="submitPost">发布</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 上传资源对话框 -->
    <el-dialog title="上传资源" v-model="showResourceDialog" width="500px">
      <el-upload
        action="#"
        :auto-upload="false"
        :limit="5"
        :file-list="uploadFiles"
        :on-change="handleFileChange"
      >
        <el-button type="primary">选择文件</el-button>
        <template #tip>
          <div class="el-upload__tip">单个文件不超过50MB</div>
        </template>
      </el-upload>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showResourceDialog = false">取消</el-button>
          <el-button type="primary" @click="uploadResource">上传</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const route = useRoute()
const groupId = route.params.id

// 状态
const group = ref(null)
const activeTab = ref('discussions')
const showPostDialog = ref(false)
const showResourceDialog = ref(false)
const discussions = ref([])
const members = ref([])
const resources = ref([])
const uploadFiles = ref([])

// 表单
const postFormRef = ref(null)
const postForm = reactive({
  title: '',
  content: ''
})

// 方法
const handleJoinGroup = () => {
  if (group.value.isJoined) {
    // 确认是否退出小组
    group.value.isJoined = false
    group.value.memberCount--
    ElMessage.success('已退出小组')
  } else {
    // 加入小组
    group.value.isJoined = true
    group.value.memberCount++
    ElMessage.success('加入小组成功')
  }
}

const likePost = (post) => {
  if (post.isLiked) {
    post.likes--
    post.isLiked = false
  } else {
    post.likes++
    post.isLiked = true
  }
}

const replyToPost = (post) => {
  // 实现回复功能
  console.log('回复帖子:', post.id)
}

const submitPost = async () => {
  if (!postForm.title || !postForm.content) {
    return ElMessage.warning('请填写标题和内容')
  }
  try {
    const res = await request.post('/posts', {
      title: postForm.title,
      content: postForm.content,
      type: 1,
      groupId: groupId
    })
    const item = res.data
    const newPost = {
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      time: item.createTime,
      likes: item.likeCount ?? 0,
      comments: item.commentCount ?? 0,
      isLiked: false
    }

    discussions.value.unshift(newPost)
    if (group.value) {
      group.value.postCount++
    }

    // 重置表单和关闭对话框
    postForm.title = ''
    postForm.content = ''
    showPostDialog.value = false

    ElMessage.success('发布成功')
  } catch (e) {
    console.error('发布小组讨论失败', e)
    ElMessage.error('发布小组讨论失败，请稍后重试')
  }
}

const handleFileChange = (file, fileList) => {
  uploadFiles.value = fileList
}

const uploadResource = () => {
  if (uploadFiles.value.length === 0) {
    return ElMessage.warning('请选择要上传的文件')
  }
  
  // 模拟上传
  uploadFiles.value.forEach(file => {
    resources.value.push({
      id: Date.now(),
      name: file.name,
      size: formatFileSize(file.size),
      uploadUser: '当前用户',
      uploadTime: new Date().toLocaleString()
    })
  })
  
  uploadFiles.value = []
  showResourceDialog.value = false
  
  ElMessage.success('资源上传成功')
}

const downloadResource = (resource) => {
  console.log('下载资源:', resource.name)
  ElMessage.success(`开始下载 ${resource.name}`)
}

const formatFileSize = (size) => {
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else if (size < 1024 * 1024 * 1024) {
    return (size / 1024 / 1024).toFixed(2) + ' MB'
  }
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

// 加载小组讨论列表
const loadGroupDiscussions = async () => {
  try {
    const resPosts = await request.get('/posts', {
      params: {
        type: 1,
        groupId: groupId
      }
    })
    const list = resPosts.data || []
    discussions.value = list.map(item => ({
      id: item.id,
      username: item.authorName,
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      title: item.title,
      content: item.content,
      time: item.createTime,
      likes: item.likeCount ?? 0,
      comments: item.commentCount ?? 0,
      isLiked: false
    }))
  } catch (e) {
    console.error('加载小组讨论失败', e)
    ElMessage.error('加载小组讨论失败')
  }
}

// 加载小组信息
const fetchGroupData = async () => {
  try {
    const res = await request.get(`/groups/${groupId}`)
    const g = res.data || {}
    group.value = {
      id: g.id,
      name: g.name || '学习小组',
      categoryId: g.categoryId || null,
      categoryName: g.categoryName || '',
      description: g.description || '',
      avatar: g.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      tags: g.tags || [],
      memberCount: g.memberCount || 0,
      postCount: g.postCount || 0,
      createTime: g.createTime || '',
      isJoined: g.isJoined ?? true
    }

    // 加载小组讨论列表
    await loadGroupDiscussions()

    // 加载成员（暂用模拟数据）
    members.value = [
      {
        id: 1,
        username: '用户A',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
        role: '组长',
        joinTime: '2023-02-15'
      },
      {
        id: 2,
        username: '用户B',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
        role: '成员',
        joinTime: '2023-02-16'
      },
      {
        id: 3,
        username: '当前用户',
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
        role: '成员',
        joinTime: '2023-03-01'
      }
    ]
    
    // 加载资源（暂用模拟数据）
    resources.value = [
      {
        id: 1,
        name: 'JavaScript高级程序设计(第4版).pdf',
        size: '12.5 MB',
        uploadUser: '用户A',
        uploadTime: '2023-03-10 15:20'
      },
      {
        id: 2,
        name: 'ES6入门教程.pdf',
        size: '8.3 MB',
        uploadUser: '用户B',
        uploadTime: '2023-03-15 09:45'
      }
    ]
  } catch (e) {
    console.error('加载小组信息失败', e)
    ElMessage.error('加载小组信息失败')
  }
}

// 生命周期钩子
onMounted(() => {
  fetchGroupData()
})
</script>

<style lang="scss" scoped>
.group-detail-page {
  .page-header {
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
  }
  
  .group-info-card {
    margin-bottom: 20px;
    
    .group-header {
      display: flex;
      align-items: flex-start;
      
      .group-avatar {
        margin-right: 20px;
      }
      
      .group-info {
        flex: 1;
        
        .group-name {
          font-size: 20px;
          margin: 0 0 10px 0;
        }
        
        .group-category {
          display: inline-block;
          padding: 2px 8px;
          background-color: #f0f9eb;
          color: #67c23a;
          border-radius: 4px;
          font-size: 12px;
          margin-bottom: 10px;
        }
        
        .group-stats {
          color: #666;
          font-size: 14px;
          margin-bottom: 10px;
          
          span {
            margin-right: 15px;
          }
        }
        
        .group-tags {
          .el-tag {
            margin-right: 8px;
            margin-bottom: 5px;
          }
        }
      }
      
      .group-actions {
        margin-left: 20px;
      }
    }
    
    .group-description {
      h4 {
        font-size: 16px;
        margin: 0 0 10px 0;
      }
      
      p {
        line-height: 1.6;
        margin: 0;
      }
    }
  }
  
  .group-tabs {
    margin-bottom: 20px;
    
    .discussion-card,
    .members-card,
    .resources-card {
      .discussion-header,
      .members-header,
      .resources-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
        
        h4 {
          font-size: 16px;
          margin: 0;
        }
      }
      
      .discussion-list {
        .discussion-item {
          margin-bottom: 20px;
          padding-bottom: 20px;
          border-bottom: 1px solid #ebeef5;
          
          &:last-child {
            margin-bottom: 0;
            padding-bottom: 0;
            border-bottom: none;
          }
          
          .discussion-author {
            display: flex;
            align-items: center;
            margin-bottom: 15px;
            
            .author-info {
              margin-left: 10px;
              
              .author-name {
                font-weight: bold;
              }
              
              .post-time {
                font-size: 12px;
                color: #909399;
              }
            }
          }
          
          .discussion-content {
            .discussion-title {
              font-size: 16px;
              margin: 0 0 10px 0;
            }
            
            .discussion-text {
              margin-bottom: 15px;
              line-height: 1.6;
            }
            
            .discussion-actions {
              display: flex;
              color: #909399;
              
              span {
                margin-right: 20px;
                cursor: pointer;
                display: flex;
                align-items: center;
                
                i {
                  margin-right: 5px;
                }
                
                &:hover {
                  color: #409EFF;
                }
              }
            }
          }
        }
      }
      
      .members-list {
        .member-item {
          display: flex;
          align-items: center;
          padding: 15px 0;
          border-bottom: 1px solid #ebeef5;
          
          &:last-child {
            border-bottom: none;
          }
          
          .member-info {
            margin-left: 15px;
            
            .member-name {
              font-weight: bold;
              margin-bottom: 5px;
            }
            
            .member-role {
              color: #409EFF;
              font-size: 13px;
              margin-bottom: 5px;
            }
            
            .member-join-time {
              color: #909399;
              font-size: 12px;
            }
          }
        }
      }
    }
  }
}
</style> 