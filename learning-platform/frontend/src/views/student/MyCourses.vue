<template>
  <div class="my-courses">
    <div class="page-header">
      <h2 class="title">我的课程</h2>
      <p class="description">查看你已经报名并在学习的课程</p>
    </div>

    <el-card v-loading="loading">
      <div v-if="courses.length > 0" class="course-list">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="course in courses" :key="course.id">
            <el-card class="course-card" @click="goToCourse(course)">
              <div class="course-cover">
                <img :src="course.cover || defaultCover" :alt="course.name" />
              </div>
              <div class="course-info">
                <div class="course-title">{{ course.name }}</div>
                <div class="course-meta">
                  <span>{{ course.teacherName }}</span>
                  <span>进度：{{ course.progress }}%</span>
                </div>
                <el-progress :percentage="course.progress" :stroke-width="4" />
                <div class="course-footer">
                  <span class="last-study">最近学习：{{ formatDate(course.lastStudyTime) }}</span>
                  <el-button type="primary" size="small" @click.stop="continueLearning(course)">
                    继续学习
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="暂无已报名课程" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/request'
import defaultCover from '@/assets/learn-image/3.jpg'

const router = useRouter()

const loading = ref(false)
const courses = ref([])

const formatDate = (dateString) => {
  if (!dateString) return '—'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadMyCourses = async () => {
  loading.value = true
  try {
    const res = await request.get('/progress')
    const data = res.data || {}
    const list = data.courses || []

    courses.value = list.map(item => ({
      id: item.courseId,
      name: item.courseName,
      cover: item.cover || defaultCover,
      teacherName: item.teacherName || '',
      progress: item.progress || 0,
      duration: item.duration || 0,
      lastStudyTime: item.lastStudyTime,
      lastSectionId: item.lastSectionId
    }))
  } catch (e) {
    console.error('加载我的课程失败', e)
  } finally {
    loading.value = false
  }
}

const goToCourse = (course) => {
  router.push(`/course/${course.id}`)
}

const continueLearning = (course) => {
  if (course.lastSectionId) {
    router.push(`/learning/${course.id}/${course.lastSectionId}`)
  } else {
    router.push(`/course/${course.id}`)
  }
}

onMounted(() => {
  loadMyCourses()
})
</script>

<style lang="scss" scoped>
.my-courses {
  .page-header {
    margin-bottom: 20px;

    .title {
      font-size: 24px;
      margin: 0 0 10px 0;
    }

    .description {
      color: #666;
      margin: 0;
    }
  }

  .course-list {
    .course-card {
      margin-bottom: 20px;
      cursor: pointer;
      transition: transform 0.2s, box-shadow 0.2s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
      }

      .course-cover {
        height: 150px;
        overflow: hidden;
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }

      .course-info {
        padding-top: 10px;

        .course-title {
          font-size: 16px;
          font-weight: bold;
          margin-bottom: 6px;
        }

        .course-meta {
          display: flex;
          justify-content: space-between;
          font-size: 13px;
          color: #909399;
          margin-bottom: 8px;
        }

        .course-footer {
          margin-top: 8px;
          display: flex;
          justify-content: space-between;
          align-items: center;

          .last-study {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
  }
}
</style>
