<template>
  <div class="student-exam-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考试中心</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="可参加考试" name="available">
          <el-table :data="availableExams" stripe v-loading="loadingAvailable">
            <el-table-column prop="title" label="考试标题" min-width="250" />
            <el-table-column prop="examPaperTitle" label="试卷名称" width="200" />
            <el-table-column prop="publishUserName" label="发布老师" width="120" />
            <el-table-column prop="duration" label="考试时长" width="100">
              <template #default="scope">
                {{ scope.row.duration }} 分钟
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="endTime" label="结束时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag type="success">可参加</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="scope">
                <el-button type="primary" size="small" @click="handleTakeExam(scope.row)">
                  参加考试
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="availablePagination.pageNum"
            v-model:page-size="availablePagination.pageSize"
            :page-sizes="[10, 20, 50]"
            :total="availablePagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchAvailableExams"
            @current-change="fetchAvailableExams"
            style="margin-top: 20px; justify-content: flex-end"
          />
          
          <el-empty v-if="availableExams.length === 0 && !loadingAvailable" description="暂无可参加的考试" />
        </el-tab-pane>
        
        <el-tab-pane label="我的考试" name="my">
          <el-form :inline="true" :model="mySearchForm" class="search-form">
            <el-form-item label="状态">
              <el-select v-model="mySearchForm.status" placeholder="全部" clearable @change="fetchMyExams">
                <el-option label="进行中" :value="1" />
                <el-option label="已完成" :value="2" />
              </el-select>
            </el-form-item>
          </el-form>
          
          <el-table :data="myExams" stripe v-loading="loadingMy">
            <el-table-column prop="examTitle" label="考试标题" min-width="250" />
            <el-table-column prop="questionCount" label="题目数" width="100" />
            <el-table-column prop="score" label="得分" width="100">
              <template #default="scope">
                <span :style="{ color: scope.row.status === 2 ? (scope.row.score >= (scope.row.totalScore * 0.6) ? '#67c23a' : '#f56c6c') : '#909399' }">
                  {{ scope.row.status === 2 ? `${scope.row.score}/${scope.row.totalScore}` : '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="submitTime" label="提交时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.submitTime) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 2 ? 'success' : 'warning'">
                  {{ scope.row.status === 2 ? '已完成' : '进行中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-button 
                  v-if="scope.row.status === 1" 
                  type="primary" 
                  size="small" 
                  @click="handleContinueExam(scope.row)"
                >
                  继续考试
                </el-button>
                <el-button 
                  v-else 
                  type="primary" 
                  link 
                  size="small" 
                  @click="handleViewResult(scope.row)"
                >
                  查看结果
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="myPagination.pageNum"
            v-model:page-size="myPagination.pageSize"
            :page-sizes="[10, 20, 50]"
            :total="myPagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchMyExams"
            @current-change="fetchMyExams"
            style="margin-top: 20px; justify-content: flex-end"
          />
          
          <el-empty v-if="myExams.length === 0 && !loadingMy" description="暂无考试记录" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPublishedExams } from '@/api/examPublish'
import { getMyExams, startStudentExam } from '@/api/studentExam'

const router = useRouter()

const activeTab = ref('available')
const loadingAvailable = ref(false)
const loadingMy = ref(false)
const availableExams = ref([])
const myExams = ref([])

const availablePagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const myPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const mySearchForm = reactive({
  status: null
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const fetchAvailableExams = async () => {
  loadingAvailable.value = true
  try {
    const res = await getPublishedExams({
      pageNum: availablePagination.pageNum,
      pageSize: availablePagination.pageSize
    })
    const records = res.data?.records || []
    availableExams.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
    availablePagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取可参加考试列表失败:', error)
  } finally {
    loadingAvailable.value = false
  }
}

const fetchMyExams = async () => {
  loadingMy.value = true
  try {
    const res = await getMyExams({
      pageNum: myPagination.pageNum,
      pageSize: myPagination.pageSize,
      status: mySearchForm.status
    })
    const records = res.data?.records || []
    myExams.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
    myPagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取我的考试列表失败:', error)
  } finally {
    loadingMy.value = false
  }
}

const handleTakeExam = (row) => {
  ElMessageBox.confirm(`确定要参加考试「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await startStudentExam(row.id)
      if (res.data) {
        router.push(`/student-exam/take/${row.id}`)
      }
    } catch (error) {
      console.error('开始考试失败:', error)
    }
  }).catch(() => {})
}

const handleContinueExam = (row) => {
  const examPublishId = row.examPublishId
  if (examPublishId) {
    router.push(`/student-exam/take/${examPublishId}`)
  }
}

const handleViewResult = (row) => {
  router.push(`/student-exam/result/${row.id}`)
}

onMounted(() => {
  fetchAvailableExams()
  fetchMyExams()
})
</script>

<style scoped>
.student-exam-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
