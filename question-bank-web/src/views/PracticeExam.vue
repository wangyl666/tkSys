<template>
  <div class="practice-exam-container">
    <el-card v-if="!practiceComplete">
      <template #header>
        <div class="card-header">
          <span>做题练习</span>
          <div class="exam-info">
            <span>第 {{ currentIndex + 1 }} / {{ questions.length }} 题</span>
          </div>
        </div>
      </template>
      
      <div class="question-container" v-if="questions.length > 0">
        <div class="question-header">
          <el-tag :type="getQuestionTypeTag(question.questionTypeCode)">
            {{ question.questionTypeName || '未知题型' }}
          </el-tag>
          <span class="question-subject">{{ question.subjectName || '' }}</span>
        </div>
        
        <div class="question-content">
          <span class="question-index">{{ currentIndex + 1 }}.</span>
          <span>{{ question.content }}</span>
        </div>
        
        <div class="question-options" v-if="question.options">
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
            提交答案
          </el-button>
        </div>
      </div>
      
      <el-empty v-else description="暂无题目" />
    </el-card>
    
    <el-card v-else>
      <template #header>
        <span>练习完成</span>
      </template>
      
      <div class="result-summary">
        <el-result
          :icon="resultIcon"
          :title="resultTitle"
          :sub-title="`共 ${questions.length} 道题，正确 ${correctCount} 道，错误 ${questions.length - correctCount} 道`"
        >
          <template #extra>
            <el-button type="primary" @click="handleViewResult">查看详情</el-button>
            <el-button @click="handleBack">返回</el-button>
          </template>
        </el-result>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { startPractice, submitPractice } from '@/api/practice'

const route = useRoute()
const router = useRouter()

const questions = ref([])
const currentIndex = ref(0)
const userAnswers = ref({})
const practiceRecordId = ref(null)
const practiceComplete = ref(false)
const correctCount = ref(0)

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

const resultIcon = computed(() => {
  const accuracy = correctCount.value / questions.value.length
  if (accuracy >= 0.8) return 'success'
  if (accuracy >= 0.6) return 'warning'
  return 'error'
})

const resultTitle = computed(() => {
  const accuracy = correctCount.value / questions.value.length
  if (accuracy >= 0.8) return '练习完成，表现优秀！'
  if (accuracy >= 0.6) return '练习完成，继续加油！'
  return '练习完成，需要加强练习'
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

const handleSubmit = () => {
  ElMessageBox.confirm('确定要提交答案吗？提交后不能修改。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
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
      
      const res = await submitPractice({
        practiceRecordId: practiceRecordId.value,
        answers
      })
      
      correctCount.value = res.data.correctCount || 0
      practiceComplete.value = true
      
      ElMessage.success('提交成功')
    } catch (error) {
      console.error('提交失败:', error)
    }
  }).catch(() => {})
}

const handleViewResult = () => {
  router.push({
    path: '/practice/result',
    query: {
      practiceRecordId: practiceRecordId.value
    }
  })
}

const handleBack = () => {
  router.push('/practice')
}

onMounted(async () => {
  const { practiceType, examPaperId, subjectId, questionTypeId, questionCount } = route.query
  
  try {
    const params = {
      practiceType
    }
    
    if (practiceType === 'EXAM_PAPER') {
      params.examPaperId = Number(examPaperId)
    } else {
      if (subjectId) params.subjectId = Number(subjectId)
      if (questionTypeId) params.questionTypeId = Number(questionTypeId)
      if (questionCount) params.questionCount = Number(questionCount)
    }
    
    const res = await startPractice(params)
    const data = res.data || []
    questions.value = Array.isArray(data) 
      ? data.filter(q => q !== null && q !== undefined && q.id !== null && q.id !== undefined) 
      : []
    
    if (questions.value.length === 0) {
      ElMessage.warning('没有找到符合条件的题目')
      router.push('/practice')
      return
    }
    
    const firstQuestion = questions.value[0]
    if (firstQuestion && firstQuestion.practiceRecordId) {
      practiceRecordId.value = firstQuestion.practiceRecordId
    }
  } catch (error) {
    console.error('开始练习失败:', error)
    ElMessage.error('开始练习失败')
    router.push('/practice')
  }
})
</script>

<style scoped>
.practice-exam-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-info {
  color: #909399;
  font-size: 14px;
}

.question-container {
  padding: 20px;
}

.question-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.question-subject {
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
