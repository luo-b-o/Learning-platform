<template>
  <div class="category-manage-page">
    <div class="page-header">
      <h2 class="title">分类管理</h2>
      <div class="actions">
        <el-button type="primary" @click="showAddCategoryDialog">
          <el-icon><Plus /></el-icon> 添加分类
        </el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <el-table :data="categories" style="width: 100%">
        <el-table-column type="index" width="80"></el-table-column>
        <el-table-column prop="id" label="ID" width="120"></el-table-column>
        <el-table-column prop="name" label="分类名称"></el-table-column>
        <el-table-column prop="courseCount" label="课程数量" width="120" align="center"></el-table-column>
        <el-table-column label="排序" width="120" align="center">
          <template #default="{ row }">
            <div class="sort-controls">
              <el-button circle size="small" @click="moveUp(row)" :disabled="isFirst(row)">
                <el-icon><ArrowUp /></el-icon>
              </el-button>
              <el-button circle size="small" @click="moveDown(row)" :disabled="isLast(row)">
                <el-icon><ArrowDown /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small"
              @click="editCategory(row)"
            >
              编辑
            </el-button>
            <el-popconfirm
              title="确定删除该分类吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="deleteCategory(row)"
            >
              <template #reference>
                <el-button 
                  type="danger" 
                  size="small"
                  :disabled="row.courseCount > 0"
                >
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 分类编辑对话框 -->
    <el-dialog
      :title="isEdit ? '编辑分类' : '添加分类'"
      v-model="categoryDialogVisible"
      width="500px"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入分类描述"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="图标" prop="icon">
          <el-select v-model="categoryForm.icon" placeholder="请选择图标" style="width: 100%">
            <el-option
              v-for="icon in iconOptions"
              :key="icon.value"
              :label="icon.label"
              :value="icon.value"
            >
              <div class="icon-option">
                <el-icon><component :is="icon.value" /></el-icon>
                <span>{{ icon.label }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="categoryDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCategoryForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Plus, 
  ArrowUp, 
  ArrowDown, 
  Monitor, 
  Connection, 
  Cellphone, 
  DataAnalysis, 
  SetUp,
  Reading,
  Document,
  Histogram,
  Management,
  Opportunity
} from '@element-plus/icons-vue'

const loading = ref(false)
const categoryDialogVisible = ref(false)
const isEdit = ref(false)
const categoryFormRef = ref(null)

// 图标选项
const iconOptions = [
  { label: '显示器', value: 'Monitor' },
  { label: '连接', value: 'Connection' },
  { label: '移动设备', value: 'Cellphone' },
  { label: '数据分析', value: 'DataAnalysis' },
  { label: '设置', value: 'SetUp' },
  { label: '阅读', value: 'Reading' },
  { label: '文档', value: 'Document' },
  { label: '图表', value: 'Histogram' },
  { label: '管理', value: 'Management' },
  { label: '机会', value: 'Opportunity' }
]

// 分类表单
const categoryForm = reactive({
  id: null,
  name: '',
  description: '',
  icon: 'Monitor'
})

// 验证规则
const categoryRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符之间', trigger: 'blur' }
  ],
  icon: [
    { required: true, message: '请选择图标', trigger: 'change' }
  ]
}

// 分类列表
const categories = ref([
  {
    id: 1,
    name: '前端开发',
    description: '前端开发相关课程，包括HTML、CSS、JavaScript等',
    icon: 'Monitor',
    courseCount: 12,
    sort: 1
  },
  {
    id: 2,
    name: '后端开发',
    description: '后端开发相关课程，包括Java、Python、Node.js等',
    icon: 'Connection',
    courseCount: 8,
    sort: 2
  },
  {
    id: 3,
    name: '移动开发',
    description: '移动开发相关课程，包括Android、iOS、React Native等',
    icon: 'Cellphone',
    courseCount: 5,
    sort: 3
  },
  {
    id: 4,
    name: '数据分析',
    description: '数据分析相关课程，包括数据挖掘、机器学习、统计分析等',
    icon: 'DataAnalysis',
    courseCount: 3,
    sort: 4
  },
  {
    id: 5,
    name: '人工智能',
    description: '人工智能相关课程，包括深度学习、自然语言处理、计算机视觉等',
    icon: 'SetUp',
    courseCount: 0,
    sort: 5
  }
])

// 判断是否为第一项
const isFirst = (category) => {
  return category.sort === 1
}

// 判断是否为最后一项
const isLast = (category) => {
  return category.sort === categories.value.length
}

// 上移分类
const moveUp = (category) => {
  if (isFirst(category)) return
  
  const index = categories.value.findIndex(item => item.id === category.id)
  const prevIndex = categories.value.findIndex(item => item.sort === category.sort - 1)
  
  if (index !== -1 && prevIndex !== -1) {
    // 交换排序值
    categories.value[index].sort--
    categories.value[prevIndex].sort++
    
    // 重新排序数组
    categories.value.sort((a, b) => a.sort - b.sort)
    
    ElMessage.success('分类顺序已更新')
  }
}

// 下移分类
const moveDown = (category) => {
  if (isLast(category)) return
  
  const index = categories.value.findIndex(item => item.id === category.id)
  const nextIndex = categories.value.findIndex(item => item.sort === category.sort + 1)
  
  if (index !== -1 && nextIndex !== -1) {
    // 交换排序值
    categories.value[index].sort++
    categories.value[nextIndex].sort--
    
    // 重新排序数组
    categories.value.sort((a, b) => a.sort - b.sort)
    
    ElMessage.success('分类顺序已更新')
  }
}

// 显示添加分类对话框
const showAddCategoryDialog = () => {
  isEdit.value = false
  categoryForm.id = null
  categoryForm.name = ''
  categoryForm.description = ''
  categoryForm.icon = 'Monitor'
  
  categoryDialogVisible.value = true
  
  // 等待DOM更新后重置表单验证
  setTimeout(() => {
    if (categoryFormRef.value) {
      categoryFormRef.value.resetFields()
    }
  }, 0)
}

// 编辑分类
const editCategory = (category) => {
  isEdit.value = true
  
  // 填充表单
  categoryForm.id = category.id
  categoryForm.name = category.name
  categoryForm.description = category.description
  categoryForm.icon = category.icon
  
  categoryDialogVisible.value = true
  
  // 等待DOM更新后重置表单验证
  setTimeout(() => {
    if (categoryFormRef.value) {
      categoryFormRef.value.resetFields()
    }
  }, 0)
}

// 提交分类表单
const submitCategoryForm = async () => {
  if (!categoryFormRef.value) return
  
  try {
    await categoryFormRef.value.validate()
    
    if (isEdit.value) {
      // 更新分类
      const index = categories.value.findIndex(item => item.id === categoryForm.id)
      if (index !== -1) {
        categories.value[index].name = categoryForm.name
        categories.value[index].description = categoryForm.description
        categories.value[index].icon = categoryForm.icon
      }
      
      ElMessage.success('分类更新成功')
    } else {
      // 添加分类
      const newCategory = {
        id: categories.value.length + 1,
        name: categoryForm.name,
        description: categoryForm.description,
        icon: categoryForm.icon,
        courseCount: 0,
        sort: categories.value.length + 1
      }
      
      categories.value.push(newCategory)
      
      ElMessage.success('分类添加成功')
    }
    
    categoryDialogVisible.value = false
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 删除分类
const deleteCategory = (category) => {
  if (category.courseCount > 0) {
    ElMessage.warning('该分类下有课程，不能删除')
    return
  }
  
  const index = categories.value.findIndex(item => item.id === category.id)
  if (index !== -1) {
    // 获取当前排序值
    const currentSort = category.sort
    
    // 删除分类
    categories.value.splice(index, 1)
    
    // 更新后面分类的排序值
    categories.value.forEach(item => {
      if (item.sort > currentSort) {
        item.sort--
      }
    })
    
    ElMessage.success('分类删除成功')
  }
}

// 生命周期钩子
onMounted(() => {
  // 加载数据
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
})
</script>

<style lang="scss" scoped>
.category-manage-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
  }
  
  .sort-controls {
    display: flex;
    justify-content: center;
    gap: 5px;
  }
  
  .icon-option {
    display: flex;
    align-items: center;
    
    .el-icon {
      margin-right: 8px;
    }
  }
}
</style> 