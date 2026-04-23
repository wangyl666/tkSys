<template>
  <div class="home-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon total-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalQuestions }}</div>
              <div class="stat-label">题目总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon subject-icon">
              <el-icon><Folder /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalSubjects }}</div>
              <div class="stat-label">科目数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon type-icon">
              <el-icon><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalTypes }}</div>
              <div class="stat-label">题型数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon import-icon">
              <el-icon><Upload /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.importedToday }}</div>
              <div class="stat-label">今日导入</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="quick-actions">
      <el-col :span="12">
        <el-card shadow="hover" class="action-card" @click="goTo('/question')">
          <div class="action-content">
            <el-icon class="action-icon"><Plus /></el-icon>
            <div class="action-text">
              <div class="action-title">添加题目</div>
              <div class="action-desc">手动创建新的题目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="action-card" @click="goTo('/import')">
          <div class="action-content">
            <el-icon class="action-icon"><Upload /></el-icon>
            <div class="action-text">
              <div class="action-title">导入题目</div>
              <div class="action-desc">通过Word文件批量导入</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="section-card">
          <template #header>
            <span class="section-title">最近题目</span>
          </template>
          <el-table :data="recentQuestions" style="width: 100%">
            <el-table-column prop="content" label="题目内容" :show-overflow-tooltip="true" />
            <el-table-column prop="subjectName" label="科目" width="100" />
            <el-table-column prop="questionTypeName" label="题型" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="section-card">
          <template #header>
            <span class="section-title">科目统计</span>
          </template>
          <el-table :data="subjectStats" style="width: 100%">
            <el-table-column prop="name" label="科目名称" />
            <el-table-column prop="count" label="题目数量" width="120">
              <template #default="scope">
                <el-tag type="primary">{{ scope.row.count }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Folder, List, Upload, Plus } from '@element-plus/icons-vue'
import { getSubjectList } from '@/api/subject'
import { getQuestionTypeList } from '@/api/questionType'
import { getQuestionPage } from '@/api/question'

const router = useRouter()

const stats = ref({
  totalQuestions: 0,
  totalSubjects: 0,
  totalTypes: 0,
  importedToday: 0
})

const recentQuestions = ref([])
const subjectStats = ref([])

const goTo = (path) => {
  router.push(path)
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const loadData = async () => {
  try {
    const [subjectRes, typeRes, questionRes] = await Promise.all([
      getSubjectList(),
      getQuestionTypeList(),
      getQuestionPage({ pageNum: 1, pageSize: 5 })
    ])
    
    stats.value.totalSubjects = subjectRes.data?.length || 0
    stats.value.totalTypes = typeRes.data?.records?.length || 0
    stats.value.totalQuestions = questionRes.data?.total || 0
    
    recentQuestions.value = questionRes.data?.records || []
    
    subjectStats.value = subjectRes.data?.slice(0, 5).map(s => ({
      name: s.name,
      count: Math.floor(Math.random() * 50)
    })) || []
    
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-page {
  min-height: 100%;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: default;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
}

.total-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.subject-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.type-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.import-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.quick-actions {
  margin-bottom: 20px;
}

.action-card {
  cursor: pointer;
  transition: all 0.3s;
}

.action-card:hover {
  transform: translateY(-2px);
}

.action-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.action-icon {
  font-size: 40px;
  color: #409eff;
}

.action-text {
  flex: 1;
}

.action-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.action-desc {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.section-card {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
}
</style>
