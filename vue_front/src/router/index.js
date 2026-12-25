import { createRouter, createWebHistory } from 'vue-router'
import useUserStore from '@/store/user'

// 路由配置 - 按角色隔离访问权限
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      // 仪表盘(通用)
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      // ===== 学生路由 =====
      {
        path: 'student/enroll',
        name: 'CourseEnroll',
        component: () => import('@/views/student/CourseEnroll.vue'),
        meta: { title: '选课中心', roles: [2] }
      },
      {
        path: 'student/homeworks',
        name: 'StudentHomeworks',
        component: () => import('@/views/student/MyHomeworks.vue'),
        meta: { title: '我的作业', roles: [2] }
      },
      {
        path: 'student/submit/:id',
        name: 'SubmitHomework',
        component: () => import('@/views/student/SubmitHomework.vue'),
        meta: { title: '提交作业', roles: [2] }
      },
      {
        path: 'student/submissions',
        name: 'MySubmissions',
        component: () => import('@/views/student/MySubmissions.vue'),
        meta: { title: '我的提交', roles: [2] }
      },
      {
        path: 'student/scores',
        name: 'MyScores',
        component: () => import('@/views/student/MyScores.vue'),
        meta: { title: '我的成绩', roles: [2] }
      },
      // ===== 教师路由 =====
      {
        path: 'teacher/courses',
        name: 'TeacherCourses',
        component: () => import('@/views/teacher/CourseList.vue'),
        meta: { title: '课程管理', roles: [0, 1] }
      },
      {
        path: 'teacher/homeworks/:courseId?',
        name: 'TeacherHomeworks',
        component: () => import('@/views/teacher/HomeworkList.vue'),
        meta: { title: '作业管理', roles: [0, 1] }
      },
      {
        path: 'teacher/review/:homeworkId',
        name: 'ReviewSubmission',
        component: () => import('@/views/teacher/ReviewPage.vue'),
        meta: { title: '批改作业', roles: [0, 1] }
      },
      {
        path: 'teacher/stats',
        name: 'StatsDashboard',
        component: () => import('@/views/teacher/StatsDashboard.vue'),
        meta: { title: '成绩统计', roles: [0, 1] }
      },
      {
        path: 'teacher/matrix',
        name: 'GradeMatrix',
        component: () => import('@/views/teacher/GradeMatrix.vue'),
        meta: { title: '成绩详情', roles: [0, 1] }
      },
      // ===== 管理员路由 =====
      {
        path: 'admin/users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', roles: [0] }
      }
    ]
  },
  // 未匹配路由 -> 重定向到首页
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：认证 + 权限校验
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title
    ? `${to.meta.title} - 作业管理系统`
    : '高校课程作业提交与批改管理系统'

  const userStore = useUserStore()

  // 不需要认证的页面直接放行
  if (to.meta.requiresAuth === false) {
    if (to.path === '/login' && userStore.isLoggedIn) {
      return next('/')
    }
    return next()
  }

  // 需要认证：未登录跳转登录页
  if (!userStore.isLoggedIn) {
    return next('/login')
  }

  // 角色权限校验（如果配置了roles）
  if (to.meta.roles && !to.meta.roles.includes(userStore.userInfo.role)) {
    return next('/')  // 无权限则回退首页
  }

  next()
})

export default router
