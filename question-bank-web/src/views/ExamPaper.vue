<template>
  <div class="exam-paper-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>试卷管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增试卷
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="科目">
          <el-select v-model="searchForm.subjectId" placeholder="请选择科目" clearable>
            <el-option
              v-for="item in subjectList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="试卷标题"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="试卷标题" min-width="200" />
        <el-table-column prop="subjectName" label="科目" width="120" />
        <el-table-column prop="questionCount" label="题目数" width="100" />
        <el-table-column prop="totalScore" label="总分" width="100" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="passScore" label="及格分" width="100" />
        <el-table-column prop="createUserName" label="创建人" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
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
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="试卷标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入试卷标题" />
        </el-form-item>
        <el-form-item label="试卷描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入试卷描述"
          />
        </el-form-item>
        <el-form-item label="科目" prop="subjectId">
          <el-select v-model="form.subjectId" placeholder="请选择科目" style="width: 100%">
            <el-option
              v-for="item in subjectList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="总分" prop="totalScore">
          <el-input-number v-model="form.totalScore" :min="0" :max="1000" />
          <span v-if="selectedQuestions.length > 0" style="margin-left: 10px; color: #909399">
            （当前选择题目总分：<span :style="selectedQuestionsTotalScore !== form.totalScore ? 'color: #f56c6c' : 'color: #67c23a'">{{ selectedQuestionsTotalScore }}</span> 分）
          </span>
        </el-form-item>
        <el-form-item label="时长(分钟)" prop="duration">
          <el-input-number v-model="form.duration" :min="1" :max="480" />
        </el-form-item>
        <el-form-item label="及格分" prop="passScore">
          <el-input-number v-model="form.passScore" :min="0" :max="form.totalScore" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="添加题目">
          <el-button type="primary" @click="handleSelectQuestions">
            <el-icon><Plus /></el-icon>
            选择题目
          </el-button>
          <span style="margin-left: 10px; color: #909399">已选择 {{ selectedQuestions.length }} 道题</span>
        </el-form-item>
        <el-form-item label="题目列表">
          <el-table :data="selectedQuestions" size="small" border>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
            <el-table-column prop="score" label="分值" width="80" align="center" />
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" link size="small" @click="handleRemoveQuestion(scope.$index)">
                  移除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="questionDialogVisible" title="选择题目" width="900px" append-to-body>
      <el-form :inline="true" :model="questionSearchForm" class="search-form">
        <el-form-item label="科目">
          <el-select v-model="questionSearchForm.subjectId" placeholder="请选择科目" clearable style="width: 220px">
            <el-option
              v-for="item in subjectList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="questionSearchForm.questionTypeId" placeholder="请选择题型" clearable style="width: 220px">
            <el-option
              v-for="item in questionTypeList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="() => fetchQuestionList(1)">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="questionList" v-loading="questionLoading" @selection-change="handleQuestionSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="questionTypeName" label="题型" width="100" />
        <el-table-column prop="subjectName" label="科目" width="100" />
      </el-table>
      
      <el-pagination
        v-model:current-page="questionPagination.pageNum"
        v-model:page-size="questionPagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="questionPagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="(size) => fetchQuestionList(undefined, size)"
        @current-change="(page) => fetchQuestionList(page)"
        style="margin-top: 15px; justify-content: flex-end"
      />
      <template #footer>
        <el-button @click="questionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmQuestions">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="viewDialogVisible" title="试卷详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="试卷标题">{{ viewPaper.title }}</el-descriptions-item>
        <el-descriptions-item label="科目">{{ viewPaper.subjectName }}</el-descriptions-item>
        <el-descriptions-item label="总分">{{ viewPaper.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="时长">{{ viewPaper.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="及格分">{{ viewPaper.passScore }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewPaper.status === 1 ? 'success' : 'danger'">
            {{ viewPaper.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="试卷描述" :span="2">
          {{ viewPaper.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider>题目列表</el-divider>
      
      <el-table :data="viewPaperQuestions" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="questionTypeName" label="题型" width="100" />
        <el-table-column prop="correctAnswer" label="正确答案" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getExamPaperPage, saveExamPaper, updateExamPaper, deleteExamPaper, updateExamPaperStatus, getExamPaperQuestions } from '@/api/examPaper'
import { getSubjectList } from '@/api/subject'
import { getQuestionTypeList } from '@/api/questionType'
import { getQuestionPage } from '@/api/question'

const loading = ref(false)
const tableData = ref([])
const subjectList = ref([])
const questionTypeList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增试卷')
const questionDialogVisible = ref(false)
const viewDialogVisible = ref(false)

const searchForm = reactive({
  subjectId: null,
  keyword: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formRef = ref(null)
const form = reactive({
  id: null,
  title: '',
  description: '',
  subjectId: null,
  totalScore: 100,
  duration: 60,
  passScore: 60,
  status: 1,
  questionIds: [],
  questionScores: []
})

const selectedQuestions = ref([])

const selectedQuestionsTotalScore = computed(() => {
  return selectedQuestions.value.reduce((sum, q) => {
    return sum + (q.score || 0)
  }, 0)
})

const rules = {
  title: [
    { required: true, message: '请输入试卷标题', trigger: 'blur' }
  ],
  totalScore: [
    { required: true, message: '请输入试卷总分', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (selectedQuestions.value.length > 0 && value !== selectedQuestionsTotalScore.value) {
          callback(new Error(`试卷总分必须与选择题目的总分一致（当前题目总分：${selectedQuestionsTotalScore.value}分）`))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const questionLoading = ref(false)
const questionList = ref([])
const tempSelectedQuestions = ref([])

const questionSearchForm = reactive({
  subjectId: null,
  questionTypeId: null
})

const questionPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const viewPaper = ref({})
const viewPaperQuestions = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getExamPaperPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      subjectId: searchForm.subjectId,
      keyword: searchForm.keyword
    })
    const records = res.data?.records || []
    tableData.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  } finally {
    loading.value = false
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
    questionTypeList.value = Array.isArray(data) ? data.filter(item => item !== null && item !== undefined) : []
  } catch (error) {
    console.error('获取题型列表失败:', error)
  }
}

const fetchQuestionList = async (pageNum, pageSize) => {
  if (pageNum !== undefined && typeof pageNum === 'number') {
    questionPagination.pageNum = pageNum
  }
  if (pageSize !== undefined && typeof pageSize === 'number') {
    questionPagination.pageSize = pageSize
  }
  
  questionLoading.value = true
  try {
    const res = await getQuestionPage({
      pageNum: questionPagination.pageNum,
      pageSize: questionPagination.pageSize,
      subjectId: questionSearchForm.subjectId,
      questionTypeId: questionSearchForm.questionTypeId
    })
    const records = res.data?.records || []
    questionList.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
    questionPagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取题目列表失败:', error)
    ElMessage.error('获取题目列表失败: ' + (error.message || '未知错误'))
  } finally {
    questionLoading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.subjectId = null
  searchForm.keyword = ''
  pagination.pageNum = 1
  fetchData()
}

const resetForm = () => {
  form.id = null
  form.title = ''
  form.description = ''
  form.subjectId = null
  form.totalScore = 100
  form.duration = 60
  form.passScore = 60
  form.status = 1
  form.questionIds = []
  form.questionScores = []
  selectedQuestions.value = []
}

const handleAdd = () => {
  dialogTitle.value = '新增试卷'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑试卷'
  form.id = row.id
  form.title = row.title
  form.description = row.description || ''
  form.subjectId = row.subjectId
  form.totalScore = row.totalScore
  form.duration = row.duration
  form.passScore = row.passScore
  form.status = row.status
  selectedQuestions.value = []
  
  try {
    const res = await getExamPaperQuestions(row.id)
    selectedQuestions.value = res.data || []
  } catch (error) {
    console.error('获取试卷题目失败:', error)
  }
  
  dialogVisible.value = true
}

const handleSelectQuestions = () => {
  tempSelectedQuestions.value = [...selectedQuestions.value]
  questionSearchForm.subjectId = form.subjectId
  questionPagination.pageNum = 1
  questionDialogVisible.value = true
  fetchQuestionList()
}

const handleQuestionSelectionChange = (selection) => {
  tempSelectedQuestions.value = selection
}

const handleConfirmQuestions = () => {
  const existingIds = selectedQuestions.value.map(q => q.id)
  const newQuestions = tempSelectedQuestions.value.filter(q => !existingIds.includes(q.id))
  selectedQuestions.value = [...selectedQuestions.value, ...newQuestions]
  questionDialogVisible.value = false
}

const handleRemoveQuestion = (index) => {
  selectedQuestions.value.splice(index, 1)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  if (selectedQuestions.value.length > 0 && form.totalScore !== selectedQuestionsTotalScore.value) {
    ElMessage.error(`试卷总分必须与选择题目的总分一致（当前题目总分：${selectedQuestionsTotalScore.value}分）`)
    return
  }
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      form.questionIds = selectedQuestions.value.map(q => q.id)
      form.questionScores = selectedQuestions.value.map(q => q.score || 0)
      
      try {
        if (form.id) {
          await updateExamPaper(form)
        } else {
          await saveExamPaper(form)
        }
        ElMessage.success(form.id ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('提交失败:', error)
      }
    }
  })
}

const handleView = async (row) => {
  viewPaper.value = row
  try {
    const res = await getExamPaperQuestions(row.id)
    viewPaperQuestions.value = res.data || []
  } catch (error) {
    console.error('获取试卷题目失败:', error)
  }
  viewDialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该试卷吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteExamPaper(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleStatusChange = async (row) => {
  try {
    await updateExamPaperStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
  }
}

onMounted(() => {
  fetchSubjectList()
  fetchQuestionTypeList()
  fetchData()
})
</script>

<style scoped>
.exam-paper-container {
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
