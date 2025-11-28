import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

// 路由配置
const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    // 学生布局
    path: '/',
    component: () => import('../views/layout/StudentLayout.vue'),
    meta: { requiresAuth: true, role: 'STUDENT' },
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('../views/student/Home.vue')
      },
      {
        path: 'courses',
        name: 'CourseList',
        component: () => import('../views/student/CourseList.vue')
      },
      {
        path: 'course/:id',
        name: 'CourseDetail',
        component: () => import('../views/student/CourseDetail.vue')
      },
      {
        path: 'learning/:courseId/:sectionId',
        name: 'Learning',
        component: () => import('../views/student/Learning.vue')
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('../views/student/Profile.vue')
      },
      {
        path: 'progress',
        name: 'StudentProgress',
        component: () => import('../views/student/Progress.vue')
      },
      {
        path: 'my-courses',
        name: 'StudentMyCourses',
        component: () => import('../views/student/MyCourses.vue')
      },
      {
        path: 'blog',
        name: 'StudentBlog',
        component: () => import('../views/student/Blog.vue')
      },
      {
        path: 'discussion/:courseId?',
        name: 'Discussion',
        component: () => import('../views/student/Discussion.vue')
      },
      {
        path: 'assignment/:id',
        name: 'StudentAssignment',
        component: () => import('../views/student/Assignment.vue')
      },
      {
        path: 'groups',
        name: 'GroupList',
        component: () => import('../views/student/GroupList.vue')
      },
      {
        path: 'group/:id',
        name: 'GroupDetail',
        component: () => import('../views/student/GroupDetail.vue')
      },
      {
        path: 'messages',
        name: 'StudentMessages',
        component: () => import('../views/student/Messages.vue')
      }
    ]
  },
  {
    // 教师布局
    path: '/teacher',
    component: () => import('../views/layout/TeacherLayout.vue'),
    meta: { requiresAuth: true, role: 'TEACHER' },
    children: [
      {
        path: 'home',
        name: 'TeacherHome',
        component: () => import('../views/teacher/Home.vue')
      },
      {
        path: 'courses',
        name: 'TeacherCourseManage',
        component: () => import('../views/teacher/CourseManage.vue')
      },
      {
        path: 'course/edit/:id?',
        name: 'CourseEdit',
        component: () => import('../views/teacher/CourseEdit.vue')
      },
      {
        path: 'chapter/:courseId',
        name: 'ChapterManage',
        component: () => import('../views/teacher/ChapterManage.vue')
      },
      {
        path: 'section/edit/:courseId/:chapterId/:id?',
        name: 'SectionEdit',
        component: () => import('../views/teacher/SectionEdit.vue')
      },
      {
        path: 'assignments',
        name: 'AssignmentManage',
        component: () => import('../views/teacher/AssignmentManage.vue')
      },
      {
        path: 'assignment/edit/:id?',
        name: 'AssignmentEdit',
        component: () => import('../views/teacher/AssignmentEdit.vue')
      },
      {
        path: 'assignment/review/:id',
        name: 'AssignmentReview',
        component: () => import('../views/teacher/AssignmentReview.vue')
      },
      {
        path: 'messages',
        name: 'TeacherMessages',
        component: () => import('../views/teacher/Messages.vue')
      },
      {
        path: 'profile',
        name: 'TeacherProfile',
        component: () => import('../views/teacher/Profile.vue')
      }
    ]
  },
  {
    // 管理员布局
    path: '/admin',
    component: () => import('../views/layout/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      {
        path: 'home',
        name: 'AdminHome',
        component: () => import('../views/admin/Home.vue')
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('../views/admin/UserManage.vue')
      },
      {
        path: 'courses',
        name: 'AdminCourseManage',
        component: () => import('../views/admin/CourseManage.vue')
      },
      {
        path: 'categories',
        name: 'CategoryManage',
        component: () => import('../views/admin/CategoryManage.vue')
      },
      {
        path: 'logs',
        name: 'LogManage',
        component: () => import('../views/admin/LogManage.vue')
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const { requiresAuth = true, role } = to.meta
  
  // 不需要认证的路由，直接通过
  if (!requiresAuth) {
    return next()
  }
  
  // 需要认证但用户未登录，重定向到登录页
  if (!userStore.isLoggedIn) {
    return next({ name: 'Login', query: { redirect: to.fullPath } })
  }
  
  // 需要特定角色
  if (role && userStore.userRole !== role) {
    // 根据用户角色重定向到对应的首页
    if (userStore.userRole === 'STUDENT') {
      return next({ name: 'StudentHome' })
    } else if (userStore.userRole === 'TEACHER') {
      return next({ name: 'TeacherHome' })
    } else if (userStore.userRole === 'ADMIN') {
      return next({ name: 'AdminHome' })
    }
    return next({ name: 'Login' })
  }
  
  next()
})

export default router 