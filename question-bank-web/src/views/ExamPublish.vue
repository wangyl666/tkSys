<template>
  <div class="exam-publish-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>发布考试</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            发布新考试
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="考试标题"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable @change="handleSearch">
            <el-option label="未发布" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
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
        <el-table-column prop="title" label="考试标题" min-width="200" />
        <el-table-column prop="examPaperTitle" label="试卷名称" width="180" />
        <el-table-column prop="publishUserName" label="发布人" width="120" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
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
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 0" 
              type="primary" 
              link 
              size="small" 
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button 
              v-if="scope.row.status === 0" 
              type="success" 
              link 
              size="small" 
              @click="handlePublish(scope.row)"
            >
              发布
            </el-button>
            <el-button 
              v-if="scope.row.status === 1" 
              type="warning" 
              link 
              size="small" 
              @click="handleEndExam(scope.row)"
            >
              结束考试
            </el-button>
            <el-button 
              type="primary" 
              link 
              size="small" 
              @click="handleViewRecords(scope.row)"
            >
              查看成绩
            </el-button>
            <el-button 
              v-if="scope.row.status === 0" 
              type="danger" 
              link 
              size="small" 
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="考试标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入考试标题" />
        </el-form-item>
        <el-form-item label="选择试卷" prop="examPaperId">
          <el-select v-model="form.examPaperId" placeholder="请选择试卷" style="width: 100%">
            <el-option
              v-for="item in examPaperList"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="考试描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入考试描述（可选）"
          />
        </el-form-item>
        <el-form-item label="考试时长" prop="duration">
          <el-input-number v-model="form.duration" :min="1" :max="480" />
          <span style="margin-left: 10px; color: #909399">分钟</span>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间（可选，不填则立即开始）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="recordsDialogVisible" title="考试成绩" width="900px">
      <el-table :data="examRecords" stripe v-loading="recordsLoading">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="questionCount" label="题目数" width="100" />
        <el-table-column prop="correctCount" label="正确数" width="100" />
        <el-table-column prop="score" label="得分" width="100">
          <template #default="scope">
            <span :style="{ color: (scope.row.score || 0) >= (scope.row.totalScore || 100) * 0.6 ? '#67c23a' : '#f56c6c' }">
              {{ scope.row.score || 0 }}/{{ scope.row.totalScore || 100 }}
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
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 2 ? 'success' : 'warning'">
              {{ scope.row.status === 2 ? '已完成' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="recordsPagination.pageNum"
        v-model:page-size="recordsPagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="recordsPagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchExamRecords"
        @current-change="fetchExamRecords"
        style="margin-top: 20px; justify-content: flex-end"
      />
      
      <el-empty v-if="examRecords.length === 0 && !recordsLoading" description="暂无考试记录" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getExamPublishPage, saveExamPublish, updateExamPublish, deleteExamPublish, publishExam, endExam } from '@/api/examPublish'
import { getExamRecordsByPublishId } from '@/api/studentExam'
import { getExamPaperPage } from '@/api/examPaper'

const loading = ref(false)
const recordsLoading = ref(false)
const tableData = ref([])
const examPaperList = ref([])
const examRecords = ref([])
const dialogVisible = ref(false)
const recordsDialogVisible = ref(false)
const dialogTitle = ref('发布新考试')
const currentExamPublishId = ref(null)

const searchForm = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const recordsPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formRef = ref(null)
const form = reactive({
  id: null,
  title: '',
  examPaperId: null,
  description: '',
  duration: 60,
  startTime: null,
  endTime: null
})

const rules = {
  title: [
    { required: true, message: '请输入考试标题', trigger: 'blur' }
  ],
  examPaperId: [
    { required: true, message: '请选择试卷', trigger: 'change' }
  ]
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const getStatusText = (status) => {
  const statusMap = {
    0: '未发布',
    1: '已发布',
    2: '已结束'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return typeMap[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getExamPublishPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword,
      status: searchForm.status
    })
    const records = res.data?.records || []
    tableData.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取考试发布列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchExamPaperList = async () => {
  try {
    const res = await getExamPaperPage({
      pageNum: 1,
      pageSize: 1000
    })
    const records = res.data?.records || []
    examPaperList.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  }
}

const fetchExamRecords = async () => {
  if (!currentExamPublishId.value) return
  
  recordsLoading.value = true
  try {
    const res = await getExamRecordsByPublishId(currentExamPublishId.value, {
      pageNum: recordsPagination.pageNum,
      pageSize: recordsPagination.pageSize
    })
    const records = res.data?.records || []
    examRecords.value = Array.isArray(records) ? records.filter(item => item !== null && item !== undefined) : []
    recordsPagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取考试记录失败:', error)
  } finally {
    recordsLoading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.status = null
  pagination.pageNum = 1
  fetchData()
}

const resetForm = () => {
  form.id = null
  form.title = ''
  form.examPaperId = null
  form.description = ''
  form.duration = 60
  form.startTime = null
  form.endTime = null
}

const handleAdd = () => {
  dialogTitle.value = '发布新考试'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑考试'
  form.id = row.id
  form.title = row.title
  form.examPaperId = row.examPaperId
  form.description = row.description || ''
  form.duration = row.duration || 60
  form.startTime = row.startTime || null
  form.endTime = row.endTime || null
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateExamPublish(form)
        } else {
          await saveExamPublish(form)
        }
        ElMessage.success(form.id ? '编辑成功' : '发布成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('提交失败:', error)
      }
    }
  })
}

const handlePublish = (row) => {
  ElMessageBox.confirm(`确定要发布考试「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await publishExam(row.id)
      ElMessage.success('发布成功')
      fetchData()
    } catch (error) {
      console.error('发布失败:', error)
    }
  }).catch(() => {})
}

const handleEndExam = (row) => {
  ElMessageBox.confirm(`确定要结束考试「${row.title}」吗？结束后学生将无法参加考试。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await endExam(row.id)
      ElMessage.success('考试已结束')
      fetchData()
    } catch (error) {
      console.error('结束考试失败:', error)
    }
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该考试吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteExamPublish(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleViewRecords = (row) => {
  currentExamPublishId.value = row.id
  recordsPagination.pageNum = 1
  examRecords.value = []
  recordsDialogVisible.value = true
  fetchExamRecords()
}

onMounted(() => {
  fetchExamPaperList()
  fetchData()
})
</script>

<style scoped>
.exam-publish-container {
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
