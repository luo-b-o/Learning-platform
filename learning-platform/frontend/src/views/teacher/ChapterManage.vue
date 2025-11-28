<template>
  <div class="chapter-manage-page">
    <div class="page-header">
      <h2 class="title">章节管理</h2>
      <div class="course-info" v-if="course">
        <span class="course-name">{{ course.name }}</span>
      </div>
      <div class="actions">
        <el-button @click="goBack">返回课程管理</el-button>
      </div>
    </div>
    
    <el-card v-loading="loading">
      <div class="chapter-tools">
        <el-button type="primary" @click="addChapter">
          <el-icon><Plus /></el-icon> 添加章节
        </el-button>
      </div>
      
      <div v-if="chapters.length === 0 && !loading" class="empty-tip">
        <el-empty description="暂无章节，点击添加章节按钮开始创建"></el-empty>
      </div>
      
      <el-collapse v-model="activeNames" v-if="chapters.length > 0">
        <el-collapse-item v-for="(chapter, chapterIndex) in chapters" :key="chapter.id" :name="chapter.id">
          <template #title>
            <div class="chapter-title">
              <div class="chapter-index">第{{ chapterIndex + 1 }}章</div>
              <div class="chapter-name">{{ chapter.name }}</div>
            </div>
          </template>
          
          <div class="chapter-content">
            <div class="chapter-description" v-if="chapter.description">
              {{ chapter.description }}
            </div>
            
            <div class="chapter-actions">
              <el-button type="text" @click.stop="editChapter(chapter)">
                <el-icon><Edit /></el-icon> 编辑章节
              </el-button>
              <el-button type="text" @click.stop="addSection(chapter)">
                <el-icon><Plus /></el-icon> 添加小节
              </el-button>
              <el-popconfirm
                title="确定删除该章节吗？"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="deleteChapter(chapter)"
              >
                <template #reference>
                  <el-button type="text" class="delete-btn" @click.stop>
                    <el-icon><Delete /></el-icon> 删除章节
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
            
            <div class="sections-container">
              <draggable
                v-model="chapter.sections"
                item-key="id"
                group="sections"
                handle=".drag-handle"
                @end="updateSectionsOrder(chapter)"
                ghost-class="ghost-section"
                animation="300"
              >
                <template #item="{ element: section, index }">
                  <div class="section-item">
                    <div class="section-drag">
                      <el-icon class="drag-handle"><Rank /></el-icon>
                    </div>
                    <div class="section-index">{{ chapterIndex + 1 }}.{{ index + 1 }}</div>
                    <div class="section-info">
                      <div class="section-name">{{ section.name }}</div>
                      <div class="section-type">
                        <el-tag size="small" :type="getSectionTypeTag(section.type)">
                          {{ getSectionTypeName(section.type) }}
                        </el-tag>
                        <span class="section-duration" v-if="section.duration">
                          {{ section.duration }}分钟
                        </span>
                      </div>
                    </div>
                    <div class="section-actions">
                      <el-tooltip content="编辑小节" placement="top">
                        <el-button 
                          size="small" 
                          circle 
                          @click.stop="editSection(chapter, section)"
                        >
                          <el-icon><Edit /></el-icon>
                        </el-button>
                      </el-tooltip>
                      <el-tooltip content="删除小节" placement="top">
                        <el-popconfirm
                          title="确定删除该小节吗？"
                          confirm-button-text="确定"
                          cancel-button-text="取消"
                          @confirm="deleteSection(chapter, section)"
                        >
                          <template #reference>
                            <el-button size="small" circle type="danger" @click.stop>
                              <el-icon><Delete /></el-icon>
                            </el-button>
                          </template>
                        </el-popconfirm>
                      </el-tooltip>
                    </div>
                  </div>
                </template>
              </draggable>
              
              <div v-if="chapter.sections.length === 0" class="empty-sections">
                <el-empty description="暂无小节内容" :image-size="80"></el-empty>
              </div>
            </div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>
    
    <!-- 章节编辑对话框 -->
    <el-dialog
      :title="isEditingChapter ? '编辑章节' : '添加章节'"
      v-model="chapterDialogVisible"
      width="600px"
    >
      <el-form ref="chapterFormRef" :model="chapterForm" :rules="chapterRules" label-width="100px">
        <el-form-item label="章节名称" prop="name">
          <el-input v-model="chapterForm.name" placeholder="请输入章节名称"></el-input>
        </el-form-item>
        <el-form-item label="章节描述">
          <el-input
            v-model="chapterForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入章节描述（选填）"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="chapterDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitChapterForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 小节编辑对话框 -->
    <el-dialog
      :title="isEditingSection ? '编辑小节' : '添加小节'"
      v-model="sectionDialogVisible"
      width="600px"
    >
      <el-form ref="sectionFormRef" :model="sectionForm" :rules="sectionRules" label-width="100px">
        <el-form-item label="小节名称" prop="name">
          <el-input v-model="sectionForm.name" placeholder="请输入小节名称"></el-input>
        </el-form-item>
        <el-form-item label="内容类型" prop="type">
          <el-select v-model="sectionForm.type" placeholder="请选择内容类型" style="width: 100%">
            <el-option label="视频" value="video"></el-option>
            <el-option label="文章" value="article"></el-option>
            <el-option label="练习" value="exercise"></el-option>
            <el-option label="附件" value="attachment"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="学习时长" v-if="sectionForm.type === 'video' || sectionForm.type === 'article'">
          <el-input-number v-model="sectionForm.duration" :min="1" :max="999" placeholder="分钟"></el-input-number>
        </el-form-item>
        <el-form-item label="资源链接" v-if="sectionForm.type === 'video' || sectionForm.type === 'attachment'">
          <el-input v-model="sectionForm.resourceUrl" placeholder="请输入资源链接"></el-input>
        </el-form-item>
        <el-form-item label="内容" v-if="sectionForm.type === 'article'">
          <el-input
            v-model="sectionForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="sectionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitSectionForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Rank } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { getCourseOutline } from '@/api/courseOutline'
import { getChaptersByCourse, createChapter, updateChapter, deleteChapter as apiDeleteChapter } from '@/api/chapter'

const route = useRoute()
const router = useRouter()
const courseId = computed(() => route.params.courseId)

// 状态
const loading = ref(true)
const course = ref(null)
const chapters = ref([])
const activeNames = ref([])

// 章节对话框
const chapterDialogVisible = ref(false)
const chapterFormRef = ref(null)
const isEditingChapter = ref(false)
const editingChapterIndex = ref(-1)
const chapterForm = reactive({
  name: '',
  description: ''
})

// 小节对话框
const sectionDialogVisible = ref(false)
const sectionFormRef = ref(null)
const isEditingSection = ref(false)
const editingChapter = ref(null)
const editingSectionIndex = ref(-1)
const sectionForm = reactive({
  name: '',
  type: 'video',
  duration: 10,
  resourceUrl: '',
  content: ''
})

// 验证规则
const chapterRules = {
  name: [
    { required: true, message: '请输入章节名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符之间', trigger: 'blur' }
  ]
}

const sectionRules = {
  name: [
    { required: true, message: '请输入小节名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符之间', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择内容类型', trigger: 'change' }
  ]
}

// 方法
const fetchCourseData = async () => {
  loading.value = true

  try {
    // 课程基本信息 + 章节&小节，大纲接口已经包含
    const outlineRes = await getCourseOutline(courseId.value)
    const outline = outlineRes.data
    if (outline) {
      course.value = {
        id: outline.id,
        name: outline.name,
        coverImg: outline.cover,
        description: outline.description
      }

      const rawChapters = outline.chapters || []
      chapters.value = rawChapters.map(ch => ({
        id: ch.id,
        name: ch.title,
        description: '',
        sections: (ch.sections || []).map(sec => ({
          id: sec.id,
          name: sec.title,
          type: 'video',
          duration: sec.duration ? Math.round(sec.duration / 60) : null,
          resourceUrl: sec.videoUrl || ''
        }))
      }))
    } else {
      chapters.value = []
    }

    if (chapters.value.length > 0) {
      activeNames.value = [chapters.value[0].id]
    }
  } catch (e) {
    console.error('加载课程/章节数据失败', e)
    ElMessage.error('加载课程或章节数据失败')
  } finally {
    loading.value = false
  }
}

const getSectionTypeName = (type) => {
  const typeMap = {
    'video': '视频',
    'article': '文章',
    'exercise': '练习',
    'attachment': '附件'
  }
  return typeMap[type] || '未知类型'
}

const getSectionTypeTag = (type) => {
  const typeTagMap = {
    'video': 'primary',
    'article': 'success',
    'exercise': 'warning',
    'attachment': 'info'
  }
  return typeTagMap[type] || ''
}

const goBack = () => {
  router.push('/teacher/courses')
}

// 章节操作
const addChapter = () => {
  isEditingChapter.value = false
  editingChapterIndex.value = -1
  
  // 重置表单
  chapterForm.name = ''
  chapterForm.description = ''
  
  chapterDialogVisible.value = true
  
  // 等待DOM更新后设置焦点
  nextTick(() => {
    if (chapterFormRef.value) {
      chapterFormRef.value.resetFields()
    }
  })
}

const editChapter = (chapter) => {
  isEditingChapter.value = true
  editingChapterIndex.value = chapters.value.findIndex(c => c.id === chapter.id)
  
  // 填充表单
  chapterForm.name = chapter.name
  chapterForm.description = chapter.description || ''
  
  chapterDialogVisible.value = true
}

const submitChapterForm = async () => {
  if (!chapterFormRef.value) return
  
  try {
    await chapterFormRef.value.validate()

    if (!courseId.value) {
      ElMessage.error('缺少课程ID，无法保存章节')
      return
    }

    if (isEditingChapter.value && editingChapterIndex.value >= 0) {
      // 更新章节：调用后台接口
      const current = chapters.value[editingChapterIndex.value]
      await updateChapter(current.id, {
        courseId: Number(courseId.value),
        title: chapterForm.name,
        sort: editingChapterIndex.value
      })
      current.name = chapterForm.name
      current.description = chapterForm.description

      ElMessage.success('章节更新成功')
    } else {
      // 新增章节：调用后台接口
      const created = await createChapter({
        courseId: Number(courseId.value),
        title: chapterForm.name,
        sort: chapters.value.length
      })

      const newChapter = {
        id: created.data.id,
        name: chapterForm.name,
        description: chapterForm.description,
        sections: []
      }

      chapters.value.push(newChapter)
      activeNames.value.push(newChapter.id)

      ElMessage.success('章节添加成功')
    }
    
    chapterDialogVisible.value = false
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const deleteChapter = async (chapter) => {
  try {
    await apiDeleteChapter(chapter.id)

    const index = chapters.value.findIndex(c => c.id === chapter.id)
    if (index !== -1) {
      chapters.value.splice(index, 1)

      const activeIndex = activeNames.value.indexOf(chapter.id)
      if (activeIndex !== -1) {
        activeNames.value.splice(activeIndex, 1)
      }
    }

    ElMessage.success('章节删除成功')
  } catch (e) {
    console.error('章节删除失败', e)
    ElMessage.error('章节删除失败')
  }
}

// 小节操作
const addSection = (chapter) => {
  // 只有在章节已经有真实ID时才允许添加小节
  if (!chapter || !chapter.id) {
    ElMessage.error('请先保存章节后再添加小节')
    return
  }

  // 跳转到小节编辑页，进行详细配置（新建小节，id 为空）
  router.push({
    name: 'SectionEdit',
    params: {
      courseId: courseId.value,
      chapterId: chapter.id,
      id: ''
    }
  })
}

const editSection = (chapter, section) => {
  // 编辑已有小节，必须有章节ID和小节ID
  if (!chapter || !chapter.id || !section || !section.id) {
    ElMessage.error('小节信息不完整，无法编辑')
    return
  }

  router.push({
    name: 'SectionEdit',
    params: {
      courseId: courseId.value,
      chapterId: chapter.id,
      id: section.id
    }
  })
}

const submitSectionForm = async () => {
  if (!sectionFormRef.value || !editingChapter.value) return
  
  try {
    await sectionFormRef.value.validate()
    
    const newSection = {
      name: sectionForm.name,
      type: sectionForm.type
    }
    
    // 根据类型添加不同的属性
    if (sectionForm.type === 'video' || sectionForm.type === 'article') {
      newSection.duration = sectionForm.duration
    }
    
    if (sectionForm.type === 'video' || sectionForm.type === 'attachment') {
      newSection.resourceUrl = sectionForm.resourceUrl
    }
    
    if (sectionForm.type === 'article' || sectionForm.type === 'exercise') {
      newSection.content = sectionForm.content
    }
    
    if (isEditingSection.value && editingSectionIndex.value >= 0) {
      // 更新小节
      newSection.id = editingChapter.value.sections[editingSectionIndex.value].id
      editingChapter.value.sections.splice(editingSectionIndex.value, 1, newSection)
      
      ElMessage.success('小节更新成功')
    } else {
      // 添加小节
      newSection.id = Date.now() // 模拟ID
      editingChapter.value.sections.push(newSection)
      
      ElMessage.success('小节添加成功')
    }
    
    sectionDialogVisible.value = false
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const deleteSection = (chapter, section) => {
  const index = chapter.sections.findIndex(s => s.id === section.id)
  if (index !== -1) {
    chapter.sections.splice(index, 1)
    ElMessage.success('小节删除成功')
  }
}

const updateSectionsOrder = (chapter) => {
  // 在实际项目中，这里应该调用API更新小节顺序
  console.log('更新小节顺序:', chapter.sections)
  ElMessage.success('小节顺序已更新')
}

// 生命周期钩子
onMounted(() => {
  fetchCourseData()
})
</script>

<style lang="scss" scoped>
.chapter-manage-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 24px;
      margin: 0;
    }
    
    .course-info {
      margin-left: auto;
      margin-right: 20px;
      
      .course-name {
        font-size: 16px;
        font-weight: bold;
        color: #409EFF;
      }
    }
  }
  
  .chapter-tools {
    margin-bottom: 20px;
  }
  
  .empty-tip {
    padding: 30px 0;
  }
  
  /* 章节相关样式 */
  :deep(.el-collapse-item__header) {
    font-size: 16px;
    height: 50px;
    
    .chapter-title {
      display: flex;
      align-items: center;
      
      .chapter-index {
        width: 80px;
        font-weight: bold;
      }
      
      .chapter-name {
        font-weight: bold;
      }
    }
  }
  
  .chapter-content {
    padding: 10px 20px;
    
    .chapter-description {
      color: #666;
      margin-bottom: 15px;
    }
    
    .chapter-actions {
      margin-bottom: 15px;
      
      .delete-btn {
        color: #F56C6C;
      }
    }
  }
  
  /* 小节相关样式 */
  .sections-container {
    background-color: #f9f9f9;
    border-radius: 4px;
    padding: 10px;
  }
  
  .section-item {
    display: flex;
    align-items: center;
    background-color: #fff;
    border-radius: 4px;
    padding: 10px 15px;
    margin-bottom: 10px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-drag {
      margin-right: 10px;
      cursor: move;
      color: #909399;
    }
    
    .section-index {
      width: 40px;
      font-weight: bold;
      margin-right: 10px;
    }
    
    .section-info {
      flex: 1;
      
      .section-name {
        font-size: 14px;
        margin-bottom: 5px;
      }
      
      .section-type {
        display: flex;
        align-items: center;
        
        .section-duration {
          font-size: 12px;
          color: #909399;
          margin-left: 10px;
        }
      }
    }
    
    .section-actions {
      .el-button {
        margin-left: 5px;
      }
    }
  }
  
  .empty-sections {
    padding: 20px 0;
  }
  
  /* 拖拽样式 */
  .ghost-section {
    opacity: 0.5;
    background: #c8ebfb;
  }
  
  /* 对话框样式 */
  :deep(.el-dialog__body) {
    padding-top: 10px;
  }
}
</style> 