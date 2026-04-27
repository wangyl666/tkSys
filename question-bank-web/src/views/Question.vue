<template>
  <div class="question-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="科目">
          <el-select v-model="searchForm.subjectId" placeholder="请选择科目" clearable style="width: 150px">
            <el-option v-for="item in subjectList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="searchForm.questionTypeId" placeholder="请选择题型" clearable style="width: 150px">
            <el-option v-for="item in typeList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加题目
          </el-button>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        @selection-change="handleSelectionChange"
        border
        stripe
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="content" label="题目内容" min-width="300" :show-overflow-tooltip="true" />
        <el-table-column prop="subjectName" label="科目" width="100" align="center" />
        <el-table-column prop="questionTypeName" label="题型" width="100" align="center" />
        <el-table-column prop="score" label="分值" width="80" align="center" />
        <el-table-column prop="correctAnswer" label="正确答案" width="120" :show-overflow-tooltip="true" />
        <el-table-column prop="createTime" label="创建时间" width="180" align="center">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px; text-align: right;"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="科目" prop="subjectId">
              <el-select v-model="form.subjectId" placeholder="请选择科目" style="width: 100%">
                <el-option v-for="item in subjectList" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="题型" prop="questionTypeId">
              <el-select v-model="form.questionTypeId" placeholder="请选择题型" style="width: 100%" @change="handleTypeChange">
                <el-option v-for="item in typeList" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="题目内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="3"
            placeholder="请输入题目内容"
          />
        </el-form-item>

        <template v-if="isChoiceType">
          <el-form-item label="选项" prop="options">
            <div class="options-container">
              <div v-for="(option, index) in optionsList" :key="index" class="option-item">
                <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
                <el-input v-model="optionsList[index]" placeholder="选项内容" @input="updateOptions" />
                <el-button v-if="optionsList.length > 2" type="danger" link @click="removeOption(index)">
                  <el-icon><Close /></el-icon>
                </el-button>
              </div>
              <el-button type="primary" link @click="addOption">
                <el-icon><Plus /></el-icon>
                添加选项
              </el-button>
            </div>
          </el-form-item>
        </template>

        <el-form-item label="正确答案" prop="correctAnswer">
          <template v-if="isSingleChoice">
            <el-radio-group v-model="form.correctAnswer">
              <el-radio v-for="(option, index) in optionsList" :key="index" :label="String.fromCharCode(65 + index)">
                {{ String.fromCharCode(65 + index) }}
              </el-radio>
            </el-radio-group>
          </template>
          <template v-else-if="isMultipleChoice">
            <el-checkbox-group v-model="selectedCorrectAnswers" @change="updateMultipleAnswer">
              <el-checkbox v-for="(option, index) in optionsList" :key="index" :label="String.fromCharCode(65 + index)">
                {{ String.fromCharCode(65 + index) }}
              </el-checkbox>
            </el-checkbox-group>
          </template>
          <template v-else-if="isTrueFalse">
            <el-radio-group v-model="form.correctAnswer">
              <el-radio label="对">对</el-radio>
              <el-radio label="错">错</el-radio>
            </el-radio-group>
          </template>
          <template v-else>
            <el-input
              v-model="form.correctAnswer"
              type="textarea"
              :rows="3"
              placeholder="请输入参考答案"
            />
          </template>
        </el-form-item>

        <el-form-item label="分值" prop="score">
          <el-input-number
            v-model="form.score"
            :min="1"
            :max="100"
            placeholder="请输入题目分值"
            style="width: 150px"
          />
          <span class="score-tip">（选择题默认1分，填空题默认2分）</span>
        </el-form-item>

        <el-form-item label="解析" prop="analysis">
          <el-input
            v-model="form.analysis"
            type="textarea"
            :rows="3"
            placeholder="请输入题目解析"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="题目详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="科目">{{ currentQuestion.subjectName }}</el-descriptions-item>
        <el-descriptions-item label="题型">{{ currentQuestion.questionTypeName }}</el-descriptions-item>
        <el-descriptions-item label="分值">{{ currentQuestion.score || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentQuestion.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-descriptions :column="1" border style="margin-top: 10px">
        <el-descriptions-item label="题目内容">{{ currentQuestion.content }}</el-descriptions-item>
        <el-descriptions-item label="选项" v-if="currentQuestion.options">
          <div v-for="(opt, idx) in parseOptions(currentQuestion.options)" :key="idx">
            {{ opt }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="正确答案">{{ currentQuestion.correctAnswer }}</el-descriptions-item>
        <el-descriptions-item label="解析" v-if="currentQuestion.analysis">{{ currentQuestion.analysis }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Close } from '@element-plus/icons-vue'
import {
  getQuestionPage,
  saveQuestion,
  updateQuestion,
  deleteQuestion,
  deleteQuestionBatch
} from '@/api/question'
import { getSubjectList } from '@/api/subject'
import { getQuestionTypeList } from '@/api/questionType'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('添加题目')
const tableData = ref([])
const selectedIds = ref([])
const subjectList = ref([])
const typeList = ref([])
const currentQuestion = ref({})
const optionsList = ref(['', '', '', ''])
const selectedCorrectAnswers = ref([])

const searchForm = reactive({
  subjectId: null,
  questionTypeId: null,
  keyword: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  subjectId: null,
  questionTypeId: null,
  questionTypeCode: null,
  content: '',
  options: '',
  correctAnswer: '',
  analysis: '',
  score: null
})

const rules = {
  subjectId: [
    { required: true, message: '请选择科目', trigger: 'change' }
  ],
  questionTypeId: [
    { required: true, message: '请选择题型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入题目内容', trigger: 'blur' }
  ]
}

const isChoiceType = computed(() => {
  const code = form.questionTypeCode
  return code && ['SINGLE_CHOICE', 'MULTIPLE_CHOICE'].includes(code)
})

const isSingleChoice = computed(() => {
  return form.questionTypeCode === 'SINGLE_CHOICE'
})

const isMultipleChoice = computed(() => {
  return form.questionTypeCode === 'MULTIPLE_CHOICE'
})

const isTrueFalse = computed(() => {
  return form.questionTypeCode === 'TRUE_FALSE'
})

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const parseOptions = (options) => {
  if (!options) return []
  try {
    return JSON.parse(options)
  } catch {
    return options.split('\n').filter(o => o)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getQuestionPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      subjectId: searchForm.subjectId,
      questionTypeId: searchForm.questionTypeId,
      keyword: searchForm.keyword
    })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const loadSubjects = async () => {
  try {
    const res = await getSubjectList()
    subjectList.value = res.data || []
  } catch (error) {
    console.error('加载科目失败:', error)
  }
}

const loadTypes = async () => {
  try {
    const res = await getQuestionTypeList()
    const data = res.data || []
    typeList.value = Array.isArray(data) ? data.filter(item => item !== null && item !== undefined) : []
  } catch (error) {
    console.error('加载题型失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.subjectId = null
  searchForm.questionTypeId = null
  searchForm.keyword = ''
  pagination.pageNum = 1
  loadData()
}

const getDefaultScoreByType = (typeCode) => {
  if (typeCode === 'FILL_BLANK') {
    return 2
  }
  return 1
}

const handleTypeChange = () => {
  const selectedType = typeList.value.find(t => t.id === form.questionTypeId)
  if (selectedType) {
    form.questionTypeCode = selectedType.code
    if (form.id === null) {
      form.score = getDefaultScoreByType(selectedType.code)
    }
  }
  
  const isTrueFalseFormat = optionsList.value.includes('对') && optionsList.value.includes('错')
  
  if (isSingleChoice.value) {
    if (isTrueFalseFormat) {
      optionsList.value = ['', '', '', '']
    }
  }
  if (isMultipleChoice.value) {
    selectedCorrectAnswers.value = []
    if (isTrueFalseFormat) {
      optionsList.value = ['', '', '', '']
    }
  }
  if (isTrueFalse.value) {
    optionsList.value = ['对', '错']
  }
}

const addOption = () => {
  if (optionsList.value.length < 10) {
    optionsList.value.push('')
  }
}

const removeOption = (index) => {
  optionsList.value.splice(index, 1)
  updateOptions()
}

const updateOptions = () => {
  const validOptions = optionsList.value.filter(o => o)
  if (validOptions.length > 0) {
    form.options = JSON.stringify(validOptions.map((o, idx) => `${String.fromCharCode(65 + idx)}. ${o}`))
  } else {
    form.options = ''
  }
}

const updateMultipleAnswer = () => {
  form.correctAnswer = selectedCorrectAnswers.value.join(', ')
}

const resetForm = () => {
  form.id = null
  form.subjectId = null
  form.questionTypeId = null
  form.questionTypeCode = null
  form.content = ''
  form.options = ''
  form.correctAnswer = ''
  form.analysis = ''
  form.score = null
  optionsList.value = ['', '', '', '']
  selectedCorrectAnswers.value = []
}

const handleAdd = () => {
  dialogTitle.value = '添加题目'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑题目'
  form.id = row.id
  form.subjectId = row.subjectId
  form.questionTypeId = row.questionTypeId
  form.questionTypeCode = row.questionTypeCode
  form.content = row.content
  form.options = row.options || ''
  form.correctAnswer = row.correctAnswer || ''
  form.analysis = row.analysis || ''
  form.score = row.score || null
  
  if (row.questionTypeCode === 'TRUE_FALSE') {
    optionsList.value = ['对', '错']
  } else if (row.options) {
    try {
      const opts = JSON.parse(row.options)
      optionsList.value = opts.map(o => o.replace(/^[A-Z][.．]\s*/, ''))
    } catch {
      optionsList.value = row.options.split('\n').map(o => o.replace(/^[A-Z][.．]\s*/, ''))
    }
  } else if (row.questionTypeCode === 'SINGLE_CHOICE' || row.questionTypeCode === 'MULTIPLE_CHOICE') {
    if (optionsList.value.length < 2) {
      optionsList.value = ['', '', '', '']
    }
  }
  
  if (form.questionTypeCode === 'MULTIPLE_CHOICE' && form.correctAnswer) {
    selectedCorrectAnswers.value = form.correctAnswer.split(/[,，\s]+/).filter(a => a)
  }
  
  dialogVisible.value = true
}

const handleView = (row) => {
  currentQuestion.value = row
  detailVisible.value = true
}

const handleSubmit = async () => {
  submitLoading.value = true
  try {
    if (isChoiceType.value) {
      updateOptions()
    }
    
    if (form.id) {
      await updateQuestion(form)
      ElMessage.success('更新成功')
    } else {
      await saveQuestion(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该题目吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteQuestion(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条记录吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteQuestionBatch(selectedIds.value)
      ElMessage.success('删除成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

onMounted(() => {
  loadSubjects()
  loadTypes()
  loadData()
})
</script>

<style scoped>
.question-page {
  min-height: 100%;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  padding: 20px;
}

.options-container {
  width: 100%;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.option-label {
  font-weight: bold;
  min-width: 25px;
}

.option-item .el-input {
  flex: 1;
}
</style>
