<template>
  <div id="app">
    <router-view v-if="!isLoggedIn" />
    <el-container class="app-container" v-else>
      <el-header class="app-header">
        <div class="header-left">
          <span class="logo">📚</span>
          <span class="title">题库管理系统</span>
          <el-tag v-if="isAdmin" type="danger" size="small">管理员</el-tag>
          <el-tag v-else-if="isTeacher" type="warning" size="small">教师</el-tag>
          <el-tag v-else-if="isStudent" type="primary" size="small">学生</el-tag>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userInfo.nickname || userInfo.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container>
        <el-aside width="220px" class="app-aside">
          <el-menu
            :default-active="activeMenu"
            router
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF"
          >
            <el-menu-item index="/">
              <el-icon><House /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/practice">
              <el-icon><EditPen /></el-icon>
              <span>做题练习</span>
            </el-menu-item>
            <el-menu-item index="/wrong-question">
              <el-icon><Warning /></el-icon>
              <span>错题本</span>
            </el-menu-item>
            <el-menu-item index="/student-exam">
              <el-icon><Tickets /></el-icon>
              <span>考试中心</span>
            </el-menu-item>
            <template v-if="isTeacherOrAdmin">
              <el-sub-menu index="1">
                <template #title>
                  <el-icon><Collection /></el-icon>
                  <span>题库管理</span>
                </template>
                <el-menu-item index="/subject">
                  <el-icon><Folder /></el-icon>
                  <span>科目管理</span>
                </el-menu-item>
                <el-menu-item index="/question-type">
                  <el-icon><Document /></el-icon>
                  <span>题型管理</span>
                </el-menu-item>
                <el-menu-item index="/question">
                  <el-icon><List /></el-icon>
                  <span>题目管理</span>
                </el-menu-item>
                <el-menu-item index="/import">
                  <el-icon><Upload /></el-icon>
                  <span>导入题目</span>
                </el-menu-item>
              </el-sub-menu>
              <el-sub-menu index="2">
                <template #title>
                  <el-icon><Tickets /></el-icon>
                  <span>考试管理</span>
                </template>
                <el-menu-item index="/exam-paper">
                  <el-icon><Document /></el-icon>
                  <span>试卷管理</span>
                </el-menu-item>
                <el-menu-item index="/exam-publish">
                  <el-icon><Promotion /></el-icon>
                  <span>发布考试</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
            <template v-if="isAdmin">
              <el-sub-menu index="3">
                <template #title>
                  <el-icon><Setting /></el-icon>
                  <span>系统管理</span>
                </template>
                <el-menu-item index="/user">
                  <el-icon><User /></el-icon>
                  <span>用户管理</span>
                </el-menu-item>
                <el-menu-item index="/role">
                  <el-icon><UserFilled /></el-icon>
                  <span>角色管理</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </el-aside>
        <el-main class="app-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  House, Folder, Document, List, Upload, User, UserFilled, 
  Setting, Collection, EditPen, Tickets, Warning, Promotion
} from '@element-plus/icons-vue'
import { useAppStore } from '@/store'

const route = useRoute()
const router = useRouter()
const store = useAppStore()

const activeMenu = computed(() => {
  return route.path
})

const isLoggedIn = computed(() => {
  return store.isLoggedIn
})

const isAdmin = computed(() => {
  return store.isAdmin
})

const isTeacher = computed(() => {
  return store.isTeacher
})

const isStudent = computed(() => {
  return store.isStudent
})

const isTeacherOrAdmin = computed(() => {
  return store.isTeacherOrAdmin
})

const userInfo = computed(() => {
  return store.userInfo
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      store.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
}

.app-container {
  height: 100%;
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo {
  font-size: 28px;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.header-right {
  color: #fff;
  font-size: 14px;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.user-info:hover {
  color: #409EFF;
}

.app-aside {
  background-color: #304156;
}

.app-aside .el-menu {
  border-right: none;
}

.app-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
