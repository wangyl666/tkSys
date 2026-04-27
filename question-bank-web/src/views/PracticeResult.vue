<template>
  <div class="practice-result-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>练习结果</span>
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
        </div>
      </template>
      
      <div class="result-summary" v-if="practiceRecord">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="题目总数" :value="practiceRecord.questionCount || 0" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="正确数量" :value="practiceRecord.correctCount || 0">
              <template #suffix>
                <span style="color: #67C23A">道</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="错误数量" :value="(practiceRecord.questionCount || 0) - (practiceRecord.correctCount || 0)">
              <template #suffix>
                <span style="color: #F56C6C">道</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="正确率">
              <template #default>
                <span :style="{ color: accuracyColor }">{{ accuracy }}%</span>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
        
        <el-divider>练习详情</el-divider>
        
        <div class="question-list">
          <div
            v-for="(detail, index) in practiceDetails"
            :key="detail.id"
            class="question-item"
            :class="{ 'correct': detail.isCorrect, 'wrong': !detail.isCorrect }"
          >
            <div class="question-header">
              <div class="question-index">
                <el-tag :type="detail.isCorrect ? 'success' : 'danger'" size="small">
                  {{ index + 1 }}
                </el-tag>
                <span class="question-type">
                  {{ getQuestionTypeName(detail.question?.questionTypeCode) }}
                </span>
              </div>
              <div class="question-status">
                <el-tag v-if="detail.isCorrect" type="success">正确</el-tag>
                <el-tag v-else type="danger">错误</el-tag>
              </div>
            </div>
            
            <div class="question-content">
              {{ detail.question?.content }}
            </div>
            
            <div class="question-options" v-if="detail.question?.options">
              <div
                v-for="(option, optIndex) in parsedOptions(detail.question?.options)"
                :key="optIndex"
                class="option-item"
                :class="{
                  'user-selected': isUserSelected(detail, option, optIndex),
                  'correct-option': isCorrectOption(detail.question, option, optIndex)
                }"
              >
                {{ option }}
              </div>
            </div>
            
            <div class="question-answers">
              <div class="answer-item">
                <span class="answer-label">您的答案：</span>
                <span class="answer-value user-answer">
                  {{ detail.userAnswer || '未作答' }}
                </span>
              </div>
              <div class="answer-item">
                <span class="answer-label">正确答案：</span>
                <span class="answer-value correct-answer">
                  {{ detail.question?.correctAnswer || '-' }}
                </span>
              </div>
            </div>
            
            <div class="question-analysis">
              <el-divider content-position="left">解析</el-divider>
              <div class="analysis-content">
                {{ detail.question?.analysis || '暂无解析' }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="暂无练习记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getPracticeRecord, getPracticeDetails } from '@/api/practice'

const route = useRoute()
const router = useRouter()

const practiceRecord = ref(null)
const practiceDetails = ref([])

const accuracy = computed(() => {
  if (!practiceRecord.value) return 0
  const questionCount = Number(practiceRecord.value.questionCount) || 0
  const correctCount = Number(practiceRecord.value.correctCount) || 0
  if (questionCount === 0) return 0
  return Math.round((correctCount / questionCount) * 100)
})

const accuracyColor = computed(() => {
  if (accuracy.value >= 80) return '#67C23A'
  if (accuracy.value >= 60) return '#E6A23C'
  return '#F56C6C'
})

const getQuestionTypeName = (code) => {
  const typeMap = {
    'SINGLE_CHOICE': '单选题',
    'MULTIPLE_CHOICE': '多选题',
    'TRUE_FALSE': '判断题',
    'SHORT_ANSWER': '简答题',
    'FILL_BLANK': '填空题'
  }
  return typeMap[code] || '未知题型'
}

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

const isUserSelected = (detail, option, index) => {
  if (!detail.userAnswer) return false
  const key = getOptionKey(option, index)
  return detail.userAnswer.split(/[,，\s]+/).includes(key)
}

const isCorrectOption = (question, option, index) => {
  if (!question || !question.correctAnswer) return false
  const key = getOptionKey(option, index)
  return question.correctAnswer.split(/[,，\s]+/).includes(key)
}

const handleBack = () => {
  router.push('/practice')
}

const fetchData = async () => {
  const { practiceRecordId } = route.query
  
  if (!practiceRecordId) {
    return
  }
  
  try {
    const [recordRes, detailsRes] = await Promise.all([
      getPracticeRecord(practiceRecordId),
      getPracticeDetails(practiceRecordId)
    ])
    
    practiceRecord.value = recordRes.data
    practiceDetails.value = detailsRes.data || []
  } catch (error) {
    console.error('获取练习结果失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.practice-result-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-summary {
  padding: 10px 0;
}

.question-list {
  margin-top: 20px;
}

.question-item {
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.question-item.correct {
  border-left: 4px solid #67C23A;
}

.question-item.wrong {
  border-left: 4px solid #F56C6C;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.question-index {
  display: flex;
  align-items: center;
  gap: 10px;
}

.question-type {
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
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: #fff;
  transition: all 0.3s;
}

.option-item.user-selected {
  background-color: #ecf5ff;
  border-color: #409EFF;
}

.option-item.correct-option {
  background-color: #f0f9eb;
  border-color: #67C23A;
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
  margin-bottom: 10px;
}

.answer-item:last-child {
  margin-bottom: 0;
}

.answer-label {
  font-weight: 600;
  margin-right: 10px;
  color: #606266;
}

.answer-value {
  font-size: 15px;
}

.answer-value.user-answer {
  color: #409EFF;
}

.answer-value.correct-answer {
  color: #67C23A;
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
