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
          <el-select v-model="searchForm.subjectId" placeholder="全部科目" clearable>
            <el-option
              v-for="item in subjectList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="searchForm.questionTypeId" placeholder="全部题型" clearable>
            <el-option
              v-for="item in questionTypeList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.isMastered" placeholder="全部状态" clearable>
            <el-option label="未掌握" :value="false" />
            <el-option label="已掌握" :value="true" />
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
      
      <el-table :data="wrongQuestionList" stripe v-loading="loading" style="margin-top: 20px">
        <el-table-column label="序号" width="80" align="center">
          <template #default="scope">
            {{ (pagination.pageNum - 1) * pagination.pageSize + scope.$index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="subjectName" label="科目" width="100" />
        <el-table-column prop="questionTypeName" label="题型" width="100" />
        <el-table-column label="题目内容" min-width="300">
          <template #default="scope">
            <div class="question-content">
              {{ scope.row.question?.content || scope.row.questionId }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="wrongCount" label="错误次数" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.wrongCount > 2 ? 'danger' : 'warning'">
              {{ scope.row.wrongCount }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastWrongTime" label="最后错误时间" width="180">
          <template #default="scope">
            {{ scope.row.lastWrongTime ? formatTime(scope.row.lastWrongTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="isMastered" label="掌握状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.isMastered === 1 ? 'success' : 'danger'">
              {{ scope.row.isMastered === 1 ? '已掌握' : '未掌握' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button 
              v-if="scope.row.isMastered !== 1" 
              type="primary" 
              link 
              @click="handleMarkMastered(scope.row)"
            >
              标记掌握
            </el-button>
            <el-button 
              v-else 
              type="warning" 
              link 
              @click="handleUnmarkMastered(scope.row)"
            >
              取消掌握
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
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
    if (searchForm.isMastered !== null && searchForm.isMastered !== undefined) {
      params.isMastered = searchForm.isMastered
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
  ElMessageBox.confirm('确定要取消此题为已掌握状态吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const wrongQuestion = {
        ...row,
        isMastered: 0
      }
      console.log('取消掌握:', wrongQuestion)
      ElMessage.success('取消成功')
      fetchWrongQuestions()
    } catch (error) {
      console.error('取消失败:', error)
      ElMessage.error('取消失败')
    }
  }).catch(() => {})
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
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

.question-content {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
