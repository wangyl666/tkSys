<template>
  <div class="take-exam-container">
    <el-card v-if="!examComplete" class="main-card">
      <template #header>
        <div class="card-header">
          <span>{{ examTitle || '参加考试' }}</span>
          <div class="exam-info">
            <span>第 {{ currentIndex + 1 }} / {{ questions.length }} 题</span>
            <el-divider direction="vertical" />
            <div class="timer" :class="{ 'time-warning': timeLeft <= 300 }">
              <el-icon><Timer /></el-icon>
              <span>剩余时间: {{ formatTimeLeft }}</span>
            </div>
          </div>
        </div>
      </template>
      
      <div class="exam-layout">
        <div class="question-nav-panel">
          <div class="nav-header">
            <span class="nav-title">题目导航</span>
            <div class="nav-legend">
              <span class="legend-item">
                <span class="legend-dot answered"></span>
                <span>已作答</span>
              </span>
              <span class="legend-item">
                <span class="legend-dot unanswered"></span>
                <span>未作答</span>
              </span>
            </div>
          </div>
          
          <div class="nav-content" v-if="questionsByType.length > 0">
            <div
              v-for="(group, groupIndex) in questionsByType"
              :key="groupIndex"
              class="question-group"
            >
              <div class="group-title">
                <el-tag :type="getQuestionTypeTag(group.typeCode)" size="small">
                  {{ group.typeName }}
                </el-tag>
                <span class="group-count">({{ group.questions.length }}题)</span>
              </div>
              <div class="question-numbers">
                <button
                  v-for="item in group.questions"
                  :key="item.index"
                  class="question-number-btn"
                  :class="{
                    'answered': isAnswered(item.index),
                    'current': currentIndex === item.index
                  }"
                  @click="jumpToQuestion(item.index)"
                >
                  {{ item.index + 1 }}
                </button>
              </div>
            </div>
          </div>
          
          <el-empty v-else description="暂无题目" :image-size="60" />
        </div>
        
        <div class="question-main-panel">
          <div class="question-container" v-if="questions.length > 0">
            <div class="question-header">
              <el-tag :type="getQuestionTypeTag(question.questionTypeCode)">
                {{ question.questionTypeName || '未知题型' }}
              </el-tag>
              <span class="question-score">分值: {{ question.score || 0 }}分</span>
            </div>
            
            <div class="question-content">
              <span class="question-index">{{ currentIndex + 1 }}.</span>
              <span>{{ question.content }}</span>
            </div>
            
            <div class="question-options">
              <template v-if="isSingleChoice">
                <el-radio-group v-model="userAnswer">
                  <el-radio
                    v-for="(option, index) in parsedOptions"
                    :key="index"
                    :value="getOptionKey(option, index)"
                    class="option-radio"
                  >
                    {{ option }}
                  </el-radio>
                </el-radio-group>
              </template>
              
              <template v-else-if="isMultipleChoice">
                <el-checkbox-group v-model="userAnswer">
                  <el-checkbox
                    v-for="(option, index) in parsedOptions"
                    :key="index"
                    :label="getOptionKey(option, index)"
                    class="option-checkbox"
                  >
                    {{ option }}
                  </el-checkbox>
                </el-checkbox-group>
              </template>
              
              <template v-else-if="isTrueFalse">
                <el-radio-group v-model="userAnswer">
                  <el-radio value="对">对</el-radio>
                  <el-radio value="错">错</el-radio>
                </el-radio-group>
              </template>
              
              <template v-else>
                <el-input
                  v-model="userAnswer"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入您的答案"
                />
              </template>
            </div>
            
            <div class="question-actions">
              <el-button @click="handlePrev" :disabled="currentIndex === 0">
                上一题
              </el-button>
              <el-button v-if="currentIndex < questions.length - 1" type="primary" @click="handleNext">
                下一题
              </el-button>
              <el-button v-else type="success" @click="handleSubmit">
                提交试卷
              </el-button>
            </div>
          </div>
          
          <el-empty v-else description="暂无题目" />
        </div>
      </div>
    </el-card>
    
    <el-card v-else>
      <template #header>
        <span>考试完成</span>
      </template>
      
      <div class="result-summary">
        <el-result
          :icon="resultIcon"
          :title="resultTitle"
          :sub-title="`共 ${questions.length} 道题，正确 ${correctCount} 道，得分 ${score} 分`"
        >
          <template #extra>
            <el-button type="primary" @click="handleViewResult">查看详情</el-button>
            <el-button @click="handleBack">返回考试列表</el-button>
          </template>
        </el-result>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer } from '@element-plus/icons-vue'
import { startStudentExam, submitStudentExam } from '@/api/studentExam'
import { getExamPublishQuestions } from '@/api/examPublish'

const route = useRoute()
const router = useRouter()

const examPublishId = computed(() => route.params.examPublishId)
const questions = ref([])
const examTitle = ref('')
const currentIndex = ref(0)
const userAnswers = ref({})
const studentExamRecordId = ref(null)
const examComplete = ref(false)
const correctCount = ref(0)
const score = ref(0)
const duration = ref(60)
const timeLeft = ref(60 * 60)
const timer = ref(null)

const question = computed(() => {
  return questions.value[currentIndex.value] || {}
})

const userAnswer = computed({
  get() {
    return userAnswers.value[currentIndex.value] || (isMultipleChoice.value ? [] : '')
  },
  set(val) {
    userAnswers.value[currentIndex.value] = val
  }
})

const questionTypeCode = computed(() => {
  return question.value.questionTypeCode || ''
})

const isSingleChoice = computed(() => questionTypeCode.value === 'SINGLE_CHOICE')
const isMultipleChoice = computed(() => questionTypeCode.value === 'MULTIPLE_CHOICE')
const isTrueFalse = computed(() => questionTypeCode.value === 'TRUE_FALSE')

const parsedOptions = computed(() => {
  if (!question.value.options) return []
  try {
    const opts = JSON.parse(question.value.options)
    return opts
  } catch {
    return question.value.options.split('\n').filter(o => o.trim())
  }
})

const formatTimeLeft = computed(() => {
  const minutes = Math.floor(timeLeft.value / 60)
  const seconds = timeLeft.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

const questionsByType = computed(() => {
  if (!questions.value || questions.value.length === 0) {
    return []
  }
  
  const typeMap = {}
  const typeOrder = ['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'SHORT_ANSWER', 'FILL_BLANK']
  const typeNameMap = {
    'SINGLE_CHOICE': '单选题',
    'MULTIPLE_CHOICE': '多选题',
    'TRUE_FALSE': '判断题',
    'SHORT_ANSWER': '简答题',
    'FILL_BLANK': '填空题'
  }
  
  questions.value.forEach((q, index) => {
    const typeCode = q.questionTypeCode || 'UNKNOWN'
    if (!typeMap[typeCode]) {
      typeMap[typeCode] = {
        typeCode,
        typeName: q.questionTypeName || typeNameMap[typeCode] || '未知题型',
        questions: []
      }
    }
    typeMap[typeCode].questions.push({
      index,
      question: q
    })
  })
  
  const result = []
  typeOrder.forEach(typeCode => {
    if (typeMap[typeCode]) {
      result.push(typeMap[typeCode])
      delete typeMap[typeCode]
    }
  })
  
  Object.values(typeMap).forEach(group => {
    result.push(group)
  })
  
  return result
})

const resultIcon = computed(() => {
  const totalScore = questions.value.reduce((sum, q) => sum + (q.score || 0), 0)
  if (totalScore === 0) return 'warning'
  const accuracy = score.value / totalScore
  if (accuracy >= 0.8) return 'success'
  if (accuracy >= 0.6) return 'warning'
  return 'error'
})

const resultTitle = computed(() => {
  const totalScore = questions.value.reduce((sum, q) => sum + (q.score || 0), 0)
  if (totalScore === 0) return '考试完成'
  const accuracy = score.value / totalScore
  if (accuracy >= 0.8) return '考试完成，表现优秀！'
  if (accuracy >= 0.6) return '考试完成，继续加油！'
  return '考试完成，需要加强练习'
})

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

const getOptionKey = (option, index) => {
  const match = option.match(/^([A-Z])[.．:：]/)
  if (match) {
    return match[1]
  }
  return String.fromCharCode(65 + index)
}

const isAnswered = (index) => {
  const answer = userAnswers.value[index]
  if (answer === undefined || answer === null) return false
  if (Array.isArray(answer)) return answer.length > 0
  return answer !== ''
}

const jumpToQuestion = (index) => {
  if (index >= 0 && index < questions.value.length) {
    currentIndex.value = index
  }
}

const handlePrev = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

const handleNext = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  }
}

const doSubmit = async () => {
  try {
    const answers = []
    questions.value.forEach((q, index) => {
      const answer = userAnswers.value[index]
      if (answer !== undefined && answer !== null && answer !== '' && (Array.isArray(answer) ? answer.length > 0 : true)) {
        answers.push({
          questionId: q.id,
          userAnswer: Array.isArray(answer) ? answer.join(',') : answer
        })
      } else {
        answers.push({
          questionId: q.id,
          userAnswer: ''
        })
      }
    })
    
    const res = await submitStudentExam({
      studentExamRecordId: studentExamRecordId.value,
      answers
    })
    
    correctCount.value = res.data.correctCount || 0
    score.value = res.data.score || 0
    examComplete.value = true
    
    if (timer.value) {
      clearInterval(timer.value)
    }
    
    ElMessage.success('提交成功')
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const handleSubmit = () => {
  ElMessageBox.confirm('确定要提交试卷吗？提交后不能修改。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await doSubmit()
  }).catch(() => {})
}

const handleViewResult = () => {
  router.push({
    path: `/student-exam/result/${studentExamRecordId.value}`
  })
}

const handleBack = () => {
  router.push('/student-exam')
}

const startTimer = () => {
  timer.value = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      if (timer.value) {
        clearInterval(timer.value)
      }
      ElMessage.warning('考试时间已到，将自动提交')
      doSubmit()
    }
  }, 1000)
}

onMounted(async () => {
  if (!examPublishId.value) {
    ElMessage.error('考试ID无效')
    router.push('/student-exam')
    return
  }
  
  try {
    const [examRes, questionsRes] = await Promise.all([
      startStudentExam(examPublishId.value),
      getExamPublishQuestions(examPublishId.value)
    ])
    
    if (examRes.data) {
      studentExamRecordId.value = examRes.data.id
      examTitle.value = examRes.data.examTitle || '考试'
      if (examRes.data.status === 2) {
        examComplete.value = true
        correctCount.value = examRes.data.correctCount || 0
        score.value = examRes.data.score || 0
      } else {
        if (examRes.data.examPublish?.duration) {
          duration.value = examRes.data.examPublish.duration
          timeLeft.value = duration.value * 60
        }
        startTimer()
      }
    }
    
    const qData = questionsRes.data || []
    questions.value = Array.isArray(qData) ? qData.filter(q => q !== null && q !== undefined) : []
    
    if (questions.value.length === 0) {
      ElMessage.warning('该考试暂无题目')
    }
  } catch (error) {
    console.error('加载考试失败:', error)
    ElMessage.error('加载考试失败')
    router.push('/student-exam')
  }
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style scoped>
.take-exam-container {
  width: 100%;
}

.main-card :deep(.el-card__body) {
  padding: 0;
}

.exam-layout {
  display: flex;
  min-height: 600px;
}

.question-nav-panel {
  width: 280px;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  background-color: #fafafa;
}

.nav-header {
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  background-color: #fff;
}

.nav-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  display: block;
  margin-bottom: 10px;
}

.nav-legend {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  display: inline-block;
}

.legend-dot.answered {
  background-color: #67c23a;
}

.legend-dot.unanswered {
  background-color: #c0c4cc;
}

.nav-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.question-group {
  margin-bottom: 16px;
}

.group-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.group-count {
  font-size: 12px;
  color: #909399;
}

.question-numbers {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.question-number-btn {
  width: 32px;
  height: 32px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: #fff;
  color: #606266;
  font-size: 13px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.question-number-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.question-number-btn.answered {
  background-color: #f0f9eb;
  border-color: #67c23a;
  color: #67c23a;
}

.question-number-btn.answered:hover {
  background-color: #e1f3d8;
}

.question-number-btn.current {
  background-color: #409eff;
  border-color: #409eff;
  color: #fff;
}

.question-number-btn.current:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

.question-main-panel {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #909399;
  font-size: 14px;
}

.timer {
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 600;
}

.timer.time-warning {
  color: #f56c6c;
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.question-container {
  padding: 0;
}

.question-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.question-score {
  color: #909399;
  font-size: 14px;
}

.question-content {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 20px;
  color: #303133;
}

.question-index {
  font-weight: 600;
  margin-right: 5px;
}

.question-options {
  margin-bottom: 30px;
}

.option-radio,
.option-checkbox {
  display: block;
  margin-bottom: 15px;
  font-size: 15px;
  line-height: 1.6;
}

.question-actions {
  display: flex;
  justify-content: space-between;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.result-summary {
  text-align: center;
  padding: 40px;
}
</style>
