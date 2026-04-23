import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/subject',
    name: 'Subject',
    component: () => import('@/views/Subject.vue')
  },
  {
    path: '/question-type',
    name: 'QuestionType',
    component: () => import('@/views/QuestionType.vue')
  },
  {
    path: '/question',
    name: 'Question',
    component: () => import('@/views/Question.vue')
  },
  {
    path: '/import',
    name: 'Import',
    component: () => import('@/views/Import.vue')
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router
