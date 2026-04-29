import { createRouter, createWebHashHistory } from 'vue-router'
import { useAppStore } from '@/store'
import { getInfo } from '@/api/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/practice',
    name: 'Practice',
    component: () => import('@/views/Practice.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/practice/exam',
    name: 'PracticeExam',
    component: () => import('@/views/PracticeExam.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/practice/result',
    name: 'PracticeResult',
    component: () => import('@/views/PracticeResult.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/wrong-question',
    name: 'WrongQuestion',
    component: () => import('@/views/WrongQuestion.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/student-exam',
    name: 'StudentExam',
    component: () => import('@/views/StudentExam.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/student-exam/take/:examPublishId',
    name: 'TakeExam',
    component: () => import('@/views/TakeExam.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/student-exam/result/:studentExamRecordId',
    name: 'ExamResult',
    component: () => import('@/views/ExamResult.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/subject',
    name: 'Subject',
    component: () => import('@/views/Subject.vue'),
    meta: { requiresAuth: true, requiresTeacherOrAdmin: true }
  },
  {
    path: '/question-type',
    name: 'QuestionType',
    component: () => import('@/views/QuestionType.vue'),
    meta: { requiresAuth: true, requiresTeacherOrAdmin: true }
  },
  {
    path: '/question',
    name: 'Question',
    component: () => import('@/views/Question.vue'),
    meta: { requiresAuth: true, requiresTeacherOrAdmin: true }
  },
  {
    path: '/import',
    name: 'Import',
    component: () => import('@/views/Import.vue'),
    meta: { requiresAuth: true, requiresTeacherOrAdmin: true }
  },
  {
    path: '/exam-paper',
    name: 'ExamPaper',
    component: () => import('@/views/ExamPaper.vue'),
    meta: { requiresAuth: true, requiresTeacherOrAdmin: true }
  },
  {
    path: '/exam-publish',
    name: 'ExamPublish',
    component: () => import('@/views/ExamPublish.vue'),
    meta: { requiresAuth: true, requiresTeacherOrAdmin: true }
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('@/views/User.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/role',
    name: 'Role',
    component: () => import('@/views/Role.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const store = useAppStore()
  const token = store.token
  
  if (to.meta.requiresAuth === false) {
    if (token && to.path === '/login') {
      next('/')
    } else {
      next()
    }
    return
  }
  
  if (!token) {
    next('/login')
    return
  }
  
  if (!store.userInfo || !store.userInfo.id) {
    try {
      const res = await getInfo()
      store.setUserInfo(res.data)
    } catch (error) {
      store.logout()
      next('/login')
      return
    }
  }
  
  if (to.meta.requiresAdmin && !store.isAdmin) {
    next('/')
    return
  }
  
  if (to.meta.requiresTeacherOrAdmin && !store.isTeacherOrAdmin) {
    next('/')
    return
  }
  
  next()
})

export default router
