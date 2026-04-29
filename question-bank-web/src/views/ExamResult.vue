<template>
  <div class="exam-result-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考试结果</span>
          <el-button @click="handleBack">返回考试列表</el-button>
        </div>
      </template>
      
      <div class="result-summary" v-if="examRecord">
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-label">考试标题</div>
              <div class="stat-value">{{ examRecord.examTitle || '-' }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">题目数</div>
              <div class="stat-value">{{ examRecord.questionCount || 0 }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">正确数</div>
              <div class="stat-value text-success">{{ examRecord.correctCount || 0 }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">错误数</div>
              <div class="stat-value text-danger">{{ (examRecord.questionCount || 0) - (examRecord.correctCount || 0) }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">得分</div>
              <div class="stat-value score" :class="scoreClass">
                {{ examRecord.score || 0 }}<span class="total-score">/{{ examRecord.totalScore || 100 }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
        
        <el-divider>答题详情</el-divider>
        
        <div class="questions-list">
          <div
            v-for="(question, index) in questions"
            :key="question.id"
            class="question-item"
          >
            <div class="question-header">
              <el-tag :type="question.isCorrect === 1 ? 'success' : 'danger'" size="small">
                {{ question.isCorrect === 1 ? '正确' : '错误' }}
              </el-tag>
              <span class="question-index">{{ index + 1 }}.</span>
              <span class="question-score">
                分值: {{ question.score || 0 }}分
                <el-tag v-if="question.isCorrect === 1" type="success" size="small" style="margin-left: 10px">
                  +{{ question.score || 0 }}分
                </el-tag>
              </span>
            </div>
            
            <div class="question-content">
              {{ question.content }}
            </div>
            
            <div class="question-options" v-if="question.options">
              <div
                v-for="(option, optIndex) in parsedOptions(question.options)"
                :key="optIndex"
                class="option-item"
                :class="{
                  'correct': isCorrectOption(question, option),
                  'wrong': isWrongOption(question, option)
                }"
              >
                <el-tag v-if="isCorrectOption(question, option)" type="success" size="small" style="margin-right: 5px">
                  正确答案
                </el-tag>
                <el-tag v-if="isWrongOption(question, option)" type="danger" size="small" style="margin-right: 5px">
                  你的选择
                </el-tag>
                {{ option }}
              </div>
            </div>
            
            <div class="answer-section" v-if="!question.options || question.questionTypeCode === 'SHORT_ANSWER' || question.questionTypeCode === 'FILL_BLANK'">
              <div class="answer-row">
                <span class="answer-label">正确答案：</span>
                <span class="answer-value correct">{{ question.correctAnswer || '-' }}</span>
              </div>
              <div class="answer-row">
                <span class="answer-label">你的答案：</span>
                <span class="answer-value" :class="question.isCorrect === 1 ? 'correct' : 'wrong'">
                  {{ question.userAnswer || '(未作答)' }}
                </span>
              </div>
            </div>
            
            <div class="question-analysis" v-if="question.analysis">
              <span class="analysis-label">解析：</span>
              <span class="analysis-content">{{ question.analysis }}</span>
            </div>
          </div>
        </div>
        
        <el-empty v-if="questions.length === 0" description="暂无答题详情" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getStudentExamById, getExamQuestionsWithAnswers } from '@/api/studentExam'

const route = useRoute()
const router = useRouter()

const studentExamRecordId = computed(() => route.params.studentExamRecordId)
const examRecord = ref(null)
const questions = ref([])
const loading = ref(false)

const scoreClass = computed(() => {
  if (!examRecord.value) return ''
  const { score, totalScore } = examRecord.value
  if (!totalScore) return ''
  const rate = score / totalScore
  if (rate >= 0.8) return 'text-success'
  if (rate >= 0.6) return 'text-warning'
  return 'text-danger'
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

const getOptionKey = (option, index) => {
  const match = option.match(/^([A-Z])[.．:：]/)
  if (match) {
    return match[1]
  }
  return String.fromCharCode(65 + index)
}

const isCorrectOption = (question, option) => {
  if (!question || !question.correctAnswer) return false
  const optionKey = getOptionKey(option, parsedOptions(question.options).indexOf(option))
  const correctAnswers = question.correctAnswer.split(/[,，\s]+/).map(a => a.trim().toUpperCase())
  return correctAnswers.includes(optionKey.toUpperCase())
}

const isWrongOption = (question, option) => {
  if (!question || !question.userAnswer) return false
  const optionKey = getOptionKey(option, parsedOptions(question.options).indexOf(option))
  const userAnswers = question.userAnswer.split(/[,，\s]+/).map(a => a.trim().toUpperCase())
  return userAnswers.includes(optionKey.toUpperCase()) && !isCorrectOption(question, option)
}

const handleBack = () => {
  router.push('/student-exam')
}

const fetchData = async () => {
  if (!studentExamRecordId.value) {
    router.push('/student-exam')
    return
  }
  
  loading.value = true
  try {
    const [recordRes, questionsRes] = await Promise.all([
      getStudentExamById(studentExamRecordId.value),
      getExamQuestionsWithAnswers(studentExamRecordId.value)
    ])
    
    examRecord.value = recordRes.data || {}
    const qData = questionsRes.data || []
    questions.value = Array.isArray(qData) ? qData.filter(q => q !== null && q !== undefined) : []
  } catch (error) {
    console.error('获取考试结果失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.exam-result-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-summary {
  padding: 10px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-value.text-success {
  color: #67c23a;
}

.stat-value.text-danger {
  color: #f56c6c;
}

.stat-value.score {
  font-size: 36px;
}

.total-score {
  font-size: 18px;
  color: #909399;
}

.questions-list {
  margin-top: 20px;
}

.question-item {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #fafafa;
  border-radius: 8px;
  border-left: 4px solid #e4e7ed;
}

.question-item:last-child {
  margin-bottom: 0;
}

.question-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  gap: 10px;
}

.question-index {
  font-weight: 600;
  font-size: 16px;
}

.question-score {
  margin-left: auto;
  color: #909399;
  font-size: 14px;
}

.question-content {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 15px;
  color: #303133;
}

.question-options {
  margin-bottom: 15px;
}

.option-item {
  padding: 10px 15px;
  margin-bottom: 8px;
  border-radius: 4px;
  background-color: #fff;
  border: 1px solid #ebeef5;
}

.option-item.correct {
  background-color: #f0f9eb;
  border-color: #67c23a;
  color: #67c23a;
}

.option-item.wrong {
  background-color: #fef0f0;
  border-color: #f56c6c;
  color: #f56c6c;
  text-decoration: line-through;
}

.answer-section {
  padding: 15px;
  background-color: #fff;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  margin-bottom: 15px;
}

.answer-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 10px;
}

.answer-row:last-child {
  margin-bottom: 0;
}

.answer-label {
  font-weight: 600;
  color: #606266;
  width: 80px;
  flex-shrink: 0;
}

.answer-value {
  flex: 1;
}

.answer-value.correct {
  color: #67c23a;
}

.answer-value.wrong {
  color: #f56c6c;
}

.question-analysis {
  padding: 15px;
  background-color: #ecf5ff;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

.analysis-label {
  font-weight: 600;
  color: #409eff;
}

.analysis-content {
  color: #606266;
  line-height: 1.6;
}
</style>
