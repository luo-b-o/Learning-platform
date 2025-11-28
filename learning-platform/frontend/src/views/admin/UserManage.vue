<template>
  <div class="user-manage-page">
    <div class="page-header">
      <h2 class="title">用户管理</h2>
      <div class="actions">
        <el-button type="primary" @click="showAddUserDialog">
          <el-icon><Plus /></el-icon> 添加用户
        </el-button>
        <el-button type="success" @click="refreshData">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <div class="filter-form">
        <el-form :inline="true" :model="filterForm">
          <el-form-item label="用户名/姓名">
            <el-input 
              v-model="filterForm.keyword" 
              placeholder="用户名/姓名" 
              clearable
              @keyup.enter="handleFilter"
            ></el-input>
          </el-form-item>
          
          <el-form-item label="角色">
            <el-select v-model="filterForm.role" placeholder="全部角色" clearable>
              <el-option label="学生" value="student"></el-option>
              <el-option label="教师" value="teacher"></el-option>
              <el-option label="管理员" value="admin"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
              <el-option label="正常" value="active"></el-option>
              <el-option label="禁用" value="disabled"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleFilter">查询</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table :data="pagedUsers" style="width: 100%">
        <el-table-column type="index" width="50"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column label="用户信息" min-width="220">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="40" :src="row.avatar"></el-avatar>
              <div class="user-text">
                <div class="username">
                  {{ row.username }}
                  <el-tag 
                    v-if="row.role === 'admin'" 
                    type="danger" 
                    size="small"
                    class="role-tag"
                  >管理员</el-tag>
                  <el-tag 
                    v-else-if="row.role === 'teacher'" 
                    type="warning" 
                    size="small"
                    class="role-tag"
                  >教师</el-tag>
                  <el-tag 
                    v-else 
                    type="success" 
                    size="small"
                    class="role-tag"
                  >学生</el-tag>
                </div>
                <div class="user-extras">
                  <span v-if="row.role === 'student'">学号：{{ row.studentId }}</span>
                  <span v-else-if="row.role === 'teacher'">工号：{{ row.teacherId }}</span>
                  <span v-else>管理员ID：{{ row.adminId }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="200"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="150"></el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
              {{ row.status === 'active' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="270" fixed="right">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small"
              @click="editUser(row)"
            >
              编辑
            </el-button>
            <el-button 
              :type="row.status === 'active' ? 'warning' : 'success'"
              size="small" 
              @click="toggleUserStatus(row)"
            >
              {{ row.status === 'active' ? '禁用' : '启用' }}
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="resetPassword(row)"
            >
              重置密码
            </el-button>
            <el-popconfirm
              v-if="row.role !== 'admin' || currentUser.id !== row.id"
              title="确定删除该用户吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="deleteUser(row)"
            >
              <template #reference>
                <el-button 
                  type="danger" 
                  size="small"
                >
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalUsers"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>
    
    <!-- 用户编辑对话框 -->
    <el-dialog
      :title="isEdit ? '编辑用户' : '添加用户'"
      v-model="userDialogVisible"
      width="500px"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userRules"
        label-width="100px"
        v-loading="formLoading"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        
        <el-form-item label="姓名" prop="name">
          <el-input v-model="userForm.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="学生" value="student"></el-option>
            <el-option label="教师" value="teacher"></el-option>
            <el-option label="管理员" value="admin"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password></el-input>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio label="active">正常</el-radio>
            <el-radio label="disabled">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="userDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUserForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 重置密码对话框 -->
    <el-dialog
      title="重置密码"
      v-model="resetPasswordDialogVisible"
      width="400px"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="新密码" prop="password">
          <el-input v-model="passwordForm.password" type="password" placeholder="请输入新密码" show-password></el-input>
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="resetPasswordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitResetPassword">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const formLoading = ref(false)
const userDialogVisible = ref(false)
const resetPasswordDialogVisible = ref(false)
const isEdit = ref(false)
const currentUser = ref({ id: 1, role: 'admin' }) // 当前登录用户

// 表单引用
const userFormRef = ref(null)
const passwordFormRef = ref(null)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)

// 过滤相关
const filterForm = reactive({
  keyword: '',
  role: '',
  status: ''
})

// 用户表单
const userForm = reactive({
  username: '',
  name: '',
  role: 'student',
  email: '',
  phone: '',
  password: '',
  status: 'active'
})

// 密码重置表单
const passwordForm = reactive({
  userId: null,
  password: '',
  confirmPassword: ''
})

// 验证规则
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在3到20个字符之间', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ]
}

const passwordRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 用户列表
const users = ref([])

// 获取用户列表
const fetchUsers = () => {
  loading.value = true
  
  // 模拟API请求
  setTimeout(() => {
    users.value = [
      {
        id: 1,
        username: 'admin',
        name: '管理员',
        role: 'admin',
        adminId: 'A001',
        email: 'admin@example.com',
        phone: '13800138000',
        status: 'active',
        avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
        createdAt: '2023-01-01T10:00:00'
      },
      {
        id: 2,
        username: 'teacher1',
        name: '张教授',
        role: 'teacher',
        teacherId: 'T001',
        email: 'teacher1@example.com',
        phone: '13800138001',
        status: 'active',
        avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
        createdAt: '2023-01-15T10:00:00'
      },
      {
        id: 3,
        username: 'teacher2',
        name: '李老师',
        role: 'teacher',
        teacherId: 'T002',
        email: 'teacher2@example.com',
        phone: '13800138002',
        status: 'active',
        avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
        createdAt: '2023-02-01T10:00:00'
      },
      {
        id: 4,
        username: 'student1',
        name: '王同学',
        role: 'student',
        studentId: 'S001',
        email: 'student1@example.com',
        phone: '13800138003',
        status: 'active',
        avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
        createdAt: '2023-03-01T10:00:00'
      },
      {
        id: 5,
        username: 'student2',
        name: '赵同学',
        role: 'student',
        studentId: 'S002',
        email: 'student2@example.com',
        phone: '13800138004',
        status: 'disabled',
        avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
        createdAt: '2023-03-15T10:00:00'
      }
    ]
    
    loading.value = false
  }, 800)
}

// 计算属性：过滤后的用户
const filteredUsers = computed(() => {
  let result = [...users.value]
  
  // 关键词过滤
  if (filterForm.keyword) {
    const keyword = filterForm.keyword.toLowerCase()
    result = result.filter(item => 
      item.username.toLowerCase().includes(keyword) || 
      item.name.toLowerCase().includes(keyword)
    )
  }
  
  // 角色过滤
  if (filterForm.role) {
    result = result.filter(item => item.role === filterForm.role)
  }
  
  // 状态过滤
  if (filterForm.status) {
    result = result.filter(item => item.status === filterForm.status)
  }
  
  return result
})

// 计算属性：分页后的用户
const pagedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredUsers.value.slice(start, end)
})

// 计算属性：总用户数
const totalUsers = computed(() => filteredUsers.value.length)

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 刷新数据
const refreshData = () => {
  fetchUsers()
}

// 处理过滤
const handleFilter = () => {
  currentPage.value = 1
}

// 重置过滤
const resetFilter = () => {
  filterForm.keyword = ''
  filterForm.role = ''
  filterForm.status = ''
  currentPage.value = 1
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

// 处理页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 显示添加用户对话框
const showAddUserDialog = () => {
  isEdit.value = false
  userForm.username = ''
  userForm.name = ''
  userForm.role = 'student'
  userForm.email = ''
  userForm.phone = ''
  userForm.password = ''
  userForm.status = 'active'
  
  userDialogVisible.value = true
  
  // 等待DOM更新后重置表单验证
  setTimeout(() => {
    if (userFormRef.value) {
      userFormRef.value.resetFields()
    }
  }, 0)
}

// 编辑用户
const editUser = (user) => {
  isEdit.value = true
  
  // 填充表单
  userForm.id = user.id
  userForm.username = user.username
  userForm.name = user.name
  userForm.role = user.role
  userForm.email = user.email
  userForm.phone = user.phone
  userForm.status = user.status
  
  userDialogVisible.value = true
  
  // 等待DOM更新后重置表单验证
  setTimeout(() => {
    if (userFormRef.value) {
      userFormRef.value.resetFields()
    }
  }, 0)
}

// 提交用户表单
const submitUserForm = async () => {
  if (!userFormRef.value) return
  
  try {
    await userFormRef.value.validate()
    
    formLoading.value = true
    
    // 模拟API请求
    setTimeout(() => {
      if (isEdit.value) {
        // 更新用户
        const index = users.value.findIndex(item => item.id === userForm.id)
        if (index !== -1) {
          users.value[index] = {
            ...users.value[index],
            username: userForm.username,
            name: userForm.name,
            role: userForm.role,
            email: userForm.email,
            phone: userForm.phone,
            status: userForm.status
          }
        }
        
        ElMessage.success('用户更新成功')
      } else {
        // 添加用户
        const newUser = {
          id: users.value.length + 1,
          username: userForm.username,
          name: userForm.name,
          role: userForm.role,
          email: userForm.email,
          phone: userForm.phone,
          status: userForm.status,
          avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
          createdAt: new Date().toISOString()
        }
        
        // 根据角色添加相应ID
        if (userForm.role === 'student') {
          newUser.studentId = `S${String(newUser.id).padStart(3, '0')}`
        } else if (userForm.role === 'teacher') {
          newUser.teacherId = `T${String(newUser.id).padStart(3, '0')}`
        } else {
          newUser.adminId = `A${String(newUser.id).padStart(3, '0')}`
        }
        
        users.value.push(newUser)
        
        ElMessage.success('用户添加成功')
      }
      
      formLoading.value = false
      userDialogVisible.value = false
    }, 800)
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 切换用户状态
const toggleUserStatus = (user) => {
  // 如果是当前登录用户且是管理员，不能禁用
  if (user.id === currentUser.value.id && user.role === 'admin') {
    ElMessage.warning('不能禁用当前登录的管理员账号')
    return
  }
  
  // 模拟API请求
  user.status = user.status === 'active' ? 'disabled' : 'active'
  
  ElMessage.success(`用户状态已${user.status === 'active' ? '启用' : '禁用'}`)
}

// 重置密码
const resetPassword = (user) => {
  passwordForm.userId = user.id
  passwordForm.password = ''
  passwordForm.confirmPassword = ''
  
  resetPasswordDialogVisible.value = true
  
  // 等待DOM更新后重置表单验证
  setTimeout(() => {
    if (passwordFormRef.value) {
      passwordFormRef.value.resetFields()
    }
  }, 0)
}

// 提交重置密码
const submitResetPassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    // 模拟API请求
    setTimeout(() => {
      ElMessage.success('密码重置成功')
      resetPasswordDialogVisible.value = false
    }, 500)
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 删除用户
const deleteUser = (user) => {
  // 如果是当前登录用户且是管理员，不能删除
  if (user.id === currentUser.value.id && user.role === 'admin') {
    ElMessage.warning('不能删除当前登录的管理员账号')
    return
  }
  
  // 模拟API请求
  const index = users.value.findIndex(item => item.id === user.id)
  if (index !== -1) {
    users.value.splice(index, 1)
    ElMessage.success('用户删除成功')
  }
}

// 生命周期钩子
onMounted(() => {
  fetchUsers()
})
</script>

<style lang="scss" scoped>
.user-manage-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
    
    .actions {
      .el-button {
        margin-left: 10px;
      }
    }
  }
  
  .filter-form {
    margin-bottom: 20px;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    
    .user-text {
      margin-left: 10px;
      
      .username {
        font-weight: bold;
        margin-bottom: 5px;
        
        .role-tag {
          margin-left: 5px;
        }
      }
      
      .user-extras {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style> 