import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: false,
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),
  
  getters: {
    isAdmin: (state) => {
      return state.userInfo.roles?.includes('ADMIN') || false
    },
    isTeacher: (state) => {
      return state.userInfo.roles?.includes('TEACHER') || false
    },
    isStudent: (state) => {
      return state.userInfo.roles?.includes('STUDENT') || false
    },
    isTeacherOrAdmin: (state) => {
      return state.userInfo.roles?.includes('ADMIN') || state.userInfo.roles?.includes('TEACHER') || false
    },
    isLoggedIn: (state) => {
      return !!state.token
    }
  },
  
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    
    logout() {
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})
