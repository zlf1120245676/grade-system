import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/login',
    children: [
      {
        path: 'admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '数据看板', icon: 'DataAnalysis', roles: ['ADMIN'] }
      },
      {
        path: 'admin/warnings',
        name: 'AdminWarnings',
        component: () => import('../views/common/RiskWarnings.vue'),
        meta: { title: '学业预警', icon: 'Warning', roles: ['ADMIN'] }
      },
      {
        path: 'admin/base',
        name: 'AdminBase',
        component: () => import('../views/admin/BaseData.vue'),
        meta: { title: '专业班级', icon: 'OfficeBuilding', roles: ['ADMIN'] }
      },
      {
        path: 'admin/students',
        name: 'AdminStudents',
        component: () => import('../views/admin/Students.vue'),
        meta: { title: '学生管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'admin/teachers',
        name: 'AdminTeachers',
        component: () => import('../views/admin/Teachers.vue'),
        meta: { title: '教师管理', icon: 'Avatar', roles: ['ADMIN'] }
      },
      {
        path: 'admin/courses',
        name: 'AdminCourses',
        component: () => import('../views/admin/Courses.vue'),
        meta: { title: '课程管理', icon: 'Reading', roles: ['ADMIN'] }
      },
      {
        path: 'admin/teachings',
        name: 'AdminTeachings',
        component: () => import('../views/admin/Teachings.vue'),
        meta: { title: '开课安排', icon: 'Calendar', roles: ['ADMIN'] }
      },
      {
        path: 'teacher/courses',
        name: 'TeacherCourses',
        component: () => import('../views/teacher/MyCourses.vue'),
        meta: { title: '我的授课与成绩', icon: 'EditPen', roles: ['TEACHER'] }
      },
      {
        path: 'teacher/warnings',
        name: 'TeacherWarnings',
        component: () => import('../views/common/RiskWarnings.vue'),
        meta: { title: '课程预警', icon: 'Warning', roles: ['TEACHER'] }
      },
      {
        path: 'student/electives',
        name: 'StudentElectives',
        component: () => import('../views/student/Electives.vue'),
        meta: { title: '公选课选课', icon: 'ShoppingCart', roles: ['STUDENT'] }
      },
      {
        path: 'student/scores',
        name: 'StudentScores',
        component: () => import('../views/student/MyScores.vue'),
        meta: { title: '我的成绩', icon: 'Document', roles: ['STUDENT'] }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function homePath(role) {
  if (role === 'ADMIN') return '/admin/dashboard'
  if (role === 'TEACHER') return '/teacher/courses'
  if (role === 'STUDENT') return '/student/scores'
  return '/login'
}

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('grade_token')
  const user = JSON.parse(localStorage.getItem('grade_user') || 'null')

  if (to.meta.public) {
    if (token && to.path === '/login') {
      next(homePath(user?.role))
    } else {
      next()
    }
    return
  }
  if (!token) {
    next('/login')
    return
  }
  const roles = to.meta.roles
  if (roles && user && !roles.includes(user.role)) {
    next(homePath(user.role))
    return
  }
  next()
})

export { homePath }
export default router
