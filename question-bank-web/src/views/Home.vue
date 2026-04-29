<template>
  <div class="home-page">
    <template v-if="isStudent">
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon total-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.totalQuestions || 0 }}</div>
                <div class="stat-label">已做题数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon correct-icon">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.correctCount || 0 }}</div>
                <div class="stat-label">正确题数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon wrong-icon">
                <el-icon><CircleClose /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.wrongCount || 0 }}</div>
                <div class="stat-label">错误题数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon rate-icon">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.accuracyRate || 0 }}%</div>
                <div class="stat-label">正确率</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="stats-row">
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon practice-icon">
                <el-icon><EditPen /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.totalPractices || 0 }}</div>
                <div class="stat-label">练习次数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon exam-icon">
                <el-icon><Tickets /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.examCount || 0 }}</div>
                <div class="stat-label">参加考试数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon avg-icon">
                <el-icon><DataAnalysis /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.avgScore || 0 }}分</div>
                <div class="stat-label">考试平均分</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="quick-actions">
        <el-col :span="8">
          <el-card shadow="hover" class="action-card" @click="goTo('/practice')">
            <div class="action-content">
              <el-icon class="action-icon"><EditPen /></el-icon>
              <div class="action-text">
                <div class="action-title">开始练习</div>
                <div class="action-desc">选择科目和题型进行练习</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="action-card" @click="goTo('/student-exam')">
            <div class="action-content">
              <el-icon class="action-icon"><Tickets /></el-icon>
              <div class="action-text">
                <div class="action-title">参加考试</div>
                <div class="action-desc">查看并参加已发布的考试</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="action-card" @click="goTo('/wrong-question')">
            <div class="action-content">
              <el-icon class="action-icon"><Warning /></el-icon>
              <div class="action-text">
                <div class="action-title">错题本</div>
                <div class="action-desc">查看和复习做错的题目</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" v-if="questionTypeStats.length > 0">
        <el-col :span="24">
          <el-card class="section-card">
            <template #header>
              <span class="section-title">题型统计</span>
            </template>
            <el-row :gutter="20">
              <el-col :span="8" v-for="(stat, index) in questionTypeStats" :key="index">
                <el-card class="type-stat-card" shadow="hover">
                  <div class="type-stat-header">
                    <el-tag :type="getQuestionTypeTag(stat.questionTypeCode)" size="large">
                      {{ stat.questionTypeName }}
                    </el-tag>
                  </div>
                  <div class="type-stat-content">
                    <div class="type-stat-item">
                      <span class="type-stat-label">已做题数</span>
                      <span class="type-stat-value">{{ stat.totalCount }}</span>
                    </div>
                    <div class="type-stat-item">
                      <span class="type-stat-label">正确题数</span>
                      <span class="type-stat-value correct">{{ stat.correctCount }}</span>
                    </div>
                    <div class="type-stat-item">
                      <span class="type-stat-label">错误题数</span>
                      <span class="type-stat-value wrong">{{ stat.wrongCount }}</span>
                    </div>
                    <div class="type-stat-item">
                      <span class="type-stat-label">正确率</span>
                      <span class="type-stat-value rate" :class="getRateClass(stat.accuracyRate)">
                        {{ stat.accuracyRate }}%
                      </span>
                    </div>
                  </div>
                  <el-progress 
                    :percentage="stat.accuracyRate" 
                    :color="getProgressColor(stat.accuracyRate)"
                    :stroke-width="8"
                  />
                </el-card>
              </el-col>
            </el-row>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" v-if="studentSubjectStats.length > 0">
        <el-col :span="24">
          <el-card class="section-card">
            <template #header>
              <span class="section-title">科目统计</span>
            </template>
            <el-row :gutter="20">
              <el-col :span="8" v-for="(stat, index) in studentSubjectStats" :key="index">
                <el-card class="type-stat-card" shadow="hover">
                  <div class="type-stat-header">
                    <el-tag type="primary" size="large">
                      {{ stat.subjectName }}
                    </el-tag>
                  </div>
                  <div class="type-stat-content">
                    <div class="type-stat-item">
                      <span class="type-stat-label">已做题数</span>
                      <span class="type-stat-value">{{ stat.totalCount }}</span>
                    </div>
                    <div class="type-stat-item">
                      <span class="type-stat-label">正确题数</span>
                      <span class="type-stat-value correct">{{ stat.correctCount }}</span>
                    </div>
                    <div class="type-stat-item">
                      <span class="type-stat-label">错误题数</span>
                      <span class="type-stat-value wrong">{{ stat.wrongCount }}</span>
                    </div>
                    <div class="type-stat-item">
                      <span class="type-stat-label">正确率</span>
                      <span class="type-stat-value rate" :class="getRateClass(stat.accuracyRate)">
                        {{ stat.accuracyRate }}%
                      </span>
                    </div>
                  </div>
                  <el-progress 
                    :percentage="stat.accuracyRate" 
                    :color="getProgressColor(stat.accuracyRate)"
                    :stroke-width="8"
                  />
                </el-card>
              </el-col>
            </el-row>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <template v-else>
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
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Document, Folder, List, Upload, Plus, EditPen, Tickets, Warning,
  CircleCheck, CircleClose, TrendCharts, DataAnalysis
} from '@element-plus/icons-vue'
import { getSubjectList } from '@/api/subject'
import { getQuestionTypeList } from '@/api/questionType'
import { getQuestionPage } from '@/api/question'
import { getMyStats } from '@/api/userStats'
import { useAppStore } from '@/store'

const router = useRouter()
const store = useAppStore()

const isStudent = computed(() => store.isStudent)

const stats = ref({
  totalQuestions: 0,
  totalSubjects: 0,
  totalTypes: 0,
  importedToday: 0,
  correctCount: 0,
  wrongCount: 0,
  accuracyRate: 0,
  totalPractices: 0,
  examCount: 0,
  avgScore: 0
})

const recentQuestions = ref([])
const subjectStats = ref([])
const questionTypeStats = ref([])
const studentSubjectStats = ref([])

const goTo = (path) => {
  router.push(path)
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const getQuestionTypeTag = (code) => {
  const tagMap = {
    'SINGLE_CHOICE': 'primary',
    'MULTIPLE_CHOICE': 'success',
    'TRUE_FALSE': 'warning',
    'SHORT_ANSWER': 'info',
    'FILL_BLANK': 'danger'
  }
  return tagMap[code] || 'info'
}

const getRateClass = (rate) => {
  if (rate >= 80) return 'excellent'
  if (rate >= 60) return 'good'
  return 'poor'
}

const getProgressColor = (rate) => {
  if (rate >= 80) return '#67c23a'
  if (rate >= 60) return '#e6a23c'
  return '#f56c6c'
}

const loadStudentStats = async () => {
  try {
    const res = await getMyStats()
    if (res.data) {
      stats.value.totalQuestions = res.data.totalQuestions || 0
      stats.value.correctCount = res.data.correctCount || 0
      stats.value.wrongCount = res.data.wrongCount || 0
      stats.value.accuracyRate = res.data.accuracyRate || 0
      stats.value.totalPractices = res.data.totalPractices || 0
      stats.value.examCount = res.data.examCount || 0
      stats.value.avgScore = res.data.avgScore || 0
      questionTypeStats.value = res.data.questionTypeStats || []
      studentSubjectStats.value = res.data.subjectStats || []
    }
  } catch (error) {
    console.error('加载学生统计失败:', error)
  }
}

const loadAdminStats = async () => {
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
  if (isStudent.value) {
    loadStudentStats()
  } else {
    loadAdminStats()
  }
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

.correct-icon {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.wrong-icon {
  background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
}

.rate-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.practice-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.exam-icon {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.avg-icon {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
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

.type-stat-card {
  margin-bottom: 20px;
  transition: all 0.3s;
}

.type-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.type-stat-header {
  margin-bottom: 16px;
}

.type-stat-content {
  margin-bottom: 16px;
}

.type-stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.type-stat-item:last-child {
  border-bottom: none;
}

.type-stat-label {
  font-size: 14px;
  color: #909399;
}

.type-stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.type-stat-value.correct {
  color: #67c23a;
}

.type-stat-value.wrong {
  color: #f56c6c;
}

.type-stat-value.rate {
  font-size: 18px;
}

.type-stat-value.rate.excellent {
  color: #67c23a;
}

.type-stat-value.rate.good {
  color: #e6a23c;
}

.type-stat-value.rate.poor {
  color: #f56c6c;
}
</style>
