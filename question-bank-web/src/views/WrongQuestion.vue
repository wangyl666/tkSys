<template>
  <div class="wrong-question-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>错题本</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="科目">
          <el-select v-model="searchForm.subjectId" placeholder="全部科目" clearable style="width: 150px">
            <el-option
              v-for="item in subjectList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="searchForm.questionTypeId" placeholder="全部题型" clearable style="width: 150px">
            <el-option
              v-for="item in questionTypeList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.isMastered" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="未掌握" :value="'0'" />
            <el-option label="已掌握" :value="'1'" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchWrongQuestions">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <div class="wrong-question-list" v-loading="loading">
        <div
          v-for="(item, index) in wrongQuestionList"
          :key="item.id"
          class="wrong-question-item"
        >
          <div class="question-header">
            <div class="question-info">
              <el-tag :type="item.isMastered === 1 ? 'success' : 'danger'" size="small">
                {{ item.isMastered === 1 ? '已掌握' : '未掌握' }}
              </el-tag>
              <span class="question-subject">{{ item.subjectName || '-' }}</span>
              <span class="question-type">{{ item.questionTypeName || '-' }}</span>
              <span class="wrong-count">错误 {{ item.wrongCount }} 次</span>
            </div>
            <div class="question-actions">
              <el-button 
                v-if="item.isMastered !== 1" 
                type="primary" 
                link 
                @click="handleMarkMastered(item)"
              >
                标记掌握
              </el-button>
              <el-button 
                v-else 
                type="warning" 
                link 
                @click="handleUnmarkMastered(item)"
              >
                取消掌握
              </el-button>
            </div>
          </div>
          
          <div class="question-content">
            <span class="question-index">{{ (pagination.pageNum - 1) * pagination.pageSize + index + 1 }}.</span>
            <span>{{ item.content || '-' }}</span>
          </div>
          
          <div class="question-options" v-if="item.options">
            <div
              v-for="(option, optIndex) in parsedOptions(item.options)"
              :key="optIndex"
              class="option-item"
            >
              {{ option }}
            </div>
          </div>
          
          <div class="question-answers">
            <div class="answer-item">
              <span class="answer-label">正确答案：</span>
              <span class="answer-value correct-answer">
                {{ item.correctAnswer || '-' }}
              </span>
            </div>
          </div>
          
          <div class="question-analysis">
            <el-divider content-position="left">解析</el-divider>
            <div class="analysis-content">
              {{ item.analysis || '暂无解析' }}
            </div>
          </div>
        </div>
      </div>
      
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchWrongQuestions"
        @current-change="fetchWrongQuestions"
        style="margin-top: 20px; justify-content: flex-end"
      />
      
      <el-empty v-if="wrongQuestionList.length === 0 && !loading" description="暂无错题记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getSubjectList } from '@/api/subject'
import { getQuestionTypeList } from '@/api/questionType'
import { getWrongQuestions, markAsMastered } from '@/api/wrongQuestion'

const loading = ref(false)
const subjectList = ref([])
const questionTypeList = ref([])
const wrongQuestionList = ref([])

const searchForm = reactive({
  subjectId: null,
  questionTypeId: null,
  isMastered: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const parsedOptions = (options) => {
  if (!options) return []
  try {
    const opts = JSON.parse(options)
    return opts
  } catch {
    return options.split('\n').filter(o => o.trim())
  }
}

const fetchSubjectList = async () => {
  try {
    const res = await getSubjectList()
    const data = res.data || []
    subjectList.value = Array.isArray(data) ? data.filter(item => item !== null && item !== undefined) : []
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

const fetchWrongQuestions = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (searchForm.subjectId) {
      params.subjectId = searchForm.subjectId
    }
    if (searchForm.questionTypeId) {
      params.questionTypeId = searchForm.questionTypeId
    }
    if (searchForm.isMastered === '0' || searchForm.isMastered === '1') {
      params.isMastered = searchForm.isMastered === '1'
    }
    
    const res = await getWrongQuestions(params)
    wrongQuestionList.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取错题列表失败:', error)
    ElMessage.error('获取错题列表失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.subjectId = null
  searchForm.questionTypeId = null
  searchForm.isMastered = null
  pagination.pageNum = 1
  fetchWrongQuestions()
}

const handleMarkMastered = (row) => {
  ElMessageBox.confirm('确定要将此题标记为已掌握吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await markAsMastered(row.questionId)
      ElMessage.success('标记成功')
      fetchWrongQuestions()
    } catch (error) {
      console.error('标记失败:', error)
      ElMessage.error('标记失败')
    }
  }).catch(() => {})
}

const handleUnmarkMastered = (row) => {
  ElMessage.warning('取消掌握功能需要后端支持，暂未实现')
}

onMounted(() => {
  fetchSubjectList()
  fetchQuestionTypeList()
  fetchWrongQuestions()
})
</script>

<style scoped>
.wrong-question-container {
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

.wrong-question-list {
  margin-top: 20px;
}

.wrong-question-item {
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #fff;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.question-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.question-subject,
.question-type {
  color: #909399;
  font-size: 14px;
}

.wrong-count {
  color: #f56c6c;
  font-size: 14px;
}

.question-content {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 15px;
  color: #303133;
}

.question-index {
  font-weight: 600;
  margin-right: 5px;
}

.question-options {
  margin-bottom: 15px;
}

.option-item {
  padding: 8px 15px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.question-answers {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 10px;
}

.answer-item {
  display: flex;
  align-items: center;
}

.answer-label {
  font-weight: 600;
  margin-right: 10px;
  color: #606266;
}

.answer-value {
  font-size: 15px;
}

.answer-value.correct-answer {
  color: #67c23a;
}

.question-analysis {
  margin-top: 10px;
}

.analysis-content {
  padding: 10px;
  color: #606266;
  line-height: 1.8;
}
</style>
