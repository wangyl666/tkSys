<template>
  <div class="practice-container">
    <el-card>
      <template #header>
        <span class="card-title">做题练习</span>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="试卷练习" name="exam">
          <div class="practice-section">
            <h3>选择试卷</h3>
            <el-form :inline="true" :model="examSearchForm" class="search-form">
              <el-form-item label="科目">
                <el-select v-model="examSearchForm.subjectId" placeholder="请选择科目" clearable>
                  <el-option
                    v-for="item in subjectList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="fetchExamPaperList">
                  <el-icon><Search /></el-icon>
                  搜索
                </el-button>
              </el-form-item>
            </el-form>
            
            <el-table :data="examPaperList" stripe v-loading="examLoading">
              <el-table-column prop="title" label="试卷标题" min-width="200" />
              <el-table-column prop="subjectName" label="科目" width="120" />
              <el-table-column prop="questionCount" label="题目数" width="100" />
              <el-table-column prop="totalScore" label="总分" width="100" />
              <el-table-column prop="duration" label="时长(分钟)" width="100" />
              <el-table-column label="操作" width="120">
                <template #default="scope">
                  <el-button type="primary" @click="handleStartExam(scope.row)">
                    开始练习
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              v-model:current-page="examPagination.pageNum"
              v-model:page-size="examPagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="examPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchExamPaperList"
              @current-change="fetchExamPaperList"
              style="margin-top: 20px; justify-content: flex-end"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="自定义练习" name="custom">
          <div class="practice-section">
            <h3>选择练习条件</h3>
            <el-form :model="customForm" label-width="100px" style="max-width: 500px">
              <el-form-item label="科目">
                <el-select v-model="customForm.subjectId" placeholder="请选择科目" clearable style="width: 100%">
                  <el-option
                    v-for="item in subjectList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="题型">
                <el-select v-model="customForm.questionTypeId" placeholder="请选择题型" clearable style="width: 100%">
                  <el-option
                    v-for="item in questionTypeList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="题目数量">
                <el-input-number v-model="customForm.questionCount" :min="1" :max="100" />
                <span style="margin-left: 10px; color: #909399">道</span>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleStartCustom">
                  <el-icon><EditPen /></el-icon>
                  开始练习
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="错题练习" name="wrong">
          <div class="practice-section">
            <h3>错题练习条件</h3>
            <el-form :model="wrongForm" label-width="100px" style="max-width: 500px">
              <el-form-item label="科目">
                <el-select v-model="wrongForm.subjectId" placeholder="请选择科目（可选）" clearable style="width: 100%">
                  <el-option
                    v-for="item in subjectList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="题型">
                <el-select v-model="wrongForm.questionTypeId" placeholder="请选择题型（可选）" clearable style="width: 100%">
                  <el-option
                    v-for="item in questionTypeList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="题目数量">
                <el-input-number v-model="wrongForm.questionCount" :min="1" :max="100" />
                <span style="margin-left: 10px; color: #909399">道</span>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleStartWrong">
                  <el-icon><EditPen /></el-icon>
                  开始错题练习
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="练习记录" name="record">
          <div class="practice-section">
            <h3>我的练习记录</h3>
            
            <el-table :data="practiceRecordList" stripe v-loading="recordLoading">
              <el-table-column prop="practiceType" label="练习类型" width="120">
                <template #default="scope">
                  <el-tag :type="scope.row.practiceType === 'EXAM_PAPER' ? 'primary' : 'success'">
                    {{ scope.row.practiceType === 'EXAM_PAPER' ? '试卷练习' : '自定义练习' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="examPaperTitle" label="试卷/科目" min-width="150" />
              <el-table-column prop="questionCount" label="题目数" width="100" />
              <el-table-column prop="correctCount" label="正确数" width="100">
                <template #default="scope">
                  <span :style="{ color: scope.row.correctCount === scope.row.questionCount ? '#67C23A' : '#409EFF' }">
                    {{ scope.row.correctCount }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="正确率" width="120">
                <template #default="scope">
                  <el-progress 
                    :percentage="calculateAccuracy(scope.row)"
                    :stroke-width="10"
                    :color="getAccuracyColor(scope.row)"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="练习时间" width="180" />
              <el-table-column label="操作" width="120">
                <template #default="scope">
                  <el-button type="primary" link @click="handleViewResult(scope.row)">
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              v-model:current-page="recordPagination.pageNum"
              v-model:page-size="recordPagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="recordPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchPracticeRecordList"
              @current-change="fetchPracticeRecordList"
              style="margin-top: 20px; justify-content: flex-end"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search, EditPen } from '@element-plus/icons-vue'
import { getSubjectList } from '@/api/subject'
import { getQuestionTypeList } from '@/api/questionType'
import { getExamPaperPage } from '@/api/examPaper'
import { getPracticeRecords } from '@/api/practice'

const router = useRouter()

const activeTab = ref('exam')
const subjectList = ref([])
const questionTypeList = ref([])

const examLoading = ref(false)
const examPaperList = ref([])
const examSearchForm = reactive({
  subjectId: null
})
const examPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const customForm = reactive({
  subjectId: null,
  questionTypeId: null,
  questionCount: 10
})

const wrongForm = reactive({
  subjectId: null,
  questionTypeId: null,
  questionCount: 10
})

const recordLoading = ref(false)
const practiceRecordList = ref([])
const recordPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const fetchSubjectList = async () => {
  try {
    const res = await getSubjectList()
    subjectList.value = res.data || []
  } catch (error) {
    console.error('获取科目列表失败:', error)
  }
}

const fetchQuestionTypeList = async () => {
  try {
    const res = await getQuestionTypeList()
    const data = res.data || []
    questionTypeList.value = Array.isArray(data) 
      ? data.filter(item => item !== null && item !== undefined) 
      : []
  } catch (error) {
    console.error('获取题型列表失败:', error)
  }
}

const fetchExamPaperList = async () => {
  examLoading.value = true
  try {
    const res = await getExamPaperPage({
      pageNum: examPagination.pageNum,
      pageSize: examPagination.pageSize,
      subjectId: examSearchForm.subjectId
    })
    const records = res.data?.records || []
    examPaperList.value = Array.isArray(records) 
      ? records.filter(p => p !== null && p !== undefined && p.status === 1) 
      : []
    examPagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  } finally {
    examLoading.value = false
  }
}

const fetchPracticeRecordList = async () => {
  recordLoading.value = true
  try {
    const res = await getPracticeRecords({
      pageNum: recordPagination.pageNum,
      pageSize: recordPagination.pageSize
    })
    practiceRecordList.value = res.data.records || []
    recordPagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取练习记录失败:', error)
  } finally {
    recordLoading.value = false
  }
}

const handleStartExam = (row) => {
  router.push({
    path: '/practice/exam',
    query: {
      practiceType: 'EXAM_PAPER',
      examPaperId: row.id
    }
  })
}

const handleStartCustom = () => {
  router.push({
    path: '/practice/exam',
    query: {
      practiceType: 'QUESTION_SET',
      subjectId: customForm.subjectId || '',
      questionTypeId: customForm.questionTypeId || '',
      questionCount: customForm.questionCount
    }
  })
}

const handleStartWrong = () => {
  router.push({
    path: '/practice/exam',
    query: {
      practiceType: 'WRONG_QUESTIONS',
      subjectId: wrongForm.subjectId || '',
      questionTypeId: wrongForm.questionTypeId || '',
      questionCount: wrongForm.questionCount
    }
  })
}

const handleViewResult = (row) => {
  router.push({
    path: '/practice/result',
    query: {
      practiceRecordId: row.id
    }
  })
}

const calculateAccuracy = (row) => {
  if (!row) return 0
  const questionCount = Number(row.questionCount) || 0
  const correctCount = Number(row.correctCount) || 0
  if (questionCount === 0) return 0
  return Math.round((correctCount / questionCount) * 100)
}

const getAccuracyColor = (row) => {
  if (!row) return '#409EFF'
  const questionCount = Number(row.questionCount) || 0
  const correctCount = Number(row.correctCount) || 0
  if (questionCount === 0) return '#409EFF'
  return correctCount === questionCount ? '#67C23A' : '#409EFF'
}

watch(activeTab, (newVal) => {
  if (newVal === 'record') {
    fetchPracticeRecordList()
  }
})

onMounted(() => {
  fetchSubjectList()
  fetchQuestionTypeList()
  fetchExamPaperList()
  if (activeTab.value === 'record') {
    fetchPracticeRecordList()
  }
})
</script>

<style scoped>
.practice-container {
  width: 100%;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
}

.practice-section {
  padding: 10px 0;
}

.practice-section h3 {
  margin-bottom: 20px;
  font-size: 16px;
  color: #303133;
}

.search-form {
  margin-bottom: 20px;
}
</style>
