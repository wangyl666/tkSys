<template>
  <div class="import-page">
    <el-card class="upload-card">
      <template #header>
        <span class="card-title">导入题目</span>
      </template>
      
      <el-form :inline="true" class="subject-select-form" style="margin-bottom: 20px;">
        <el-form-item label="选择科目" required>
          <el-select
            v-model="selectedSubjectId"
            placeholder="请先选择导入的科目"
            style="width: 300px"
            clearable
          >
            <el-option
              v-for="item in subjectList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-alert
            type="info"
            :closable="false"
            show-icon
            style="max-width: 400px"
          >
            <template #title>
              导入的题目将默认归属到所选科目
            </template>
          </el-alert>
        </el-form-item>
      </el-form>
      
      <el-upload
        ref="uploadRef"
        class="upload-demo"
        drag
        :auto-upload="false"
        :on-change="handleFileChange"
        :limit="1"
        accept=".docx,.pdf"
        :on-exceed="handleExceed"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 .docx 格式的Word文件和 .pdf 格式的PDF文件，文件大小不超过20MB
          </div>
        </template>
      </el-upload>
      
      <div class="upload-actions" v-if="currentFile">
        <el-tag>{{ currentFile.name }}</el-tag>
        <el-button type="primary" @click="handlePreview" :loading="previewLoading">
          预览导入
        </el-button>
        <el-button @click="clearFile">清除</el-button>
      </div>
    </el-card>

    <el-card class="format-card">
      <template #header>
        <span class="card-title">文件格式说明</span>
      </template>
      
      <el-alert type="info" :closable="false" style="margin-bottom: 20px;">
        <template #title>
          Word文档和PDF文件都需要按照以下格式编写
        </template>
      </el-alert>
      
      <div class="format-example">
        <pre><code>【题目类型】：单选题
【科目】：Java
【题目内容】：以下哪个是Java的关键字？
【选项】：
A. main
B. String
C. static
D. System
【正确答案】：C
【解析】：static是Java的关键字，用于声明静态变量和方法。

---

【题目类型】：多选题
【科目】：数学
【题目内容】：以下哪些是质数？
【选项】：
A. 2
B. 4
C. 7
D. 9
【正确答案】：A, C
【解析】：质数是指在大于1的自然数中，除了1和它本身以外不再有其他因数的自然数。

---

【题目类型】：判断题
【科目】：计算机基础
【题目内容】：CPU的全称是中央处理器。
【正确答案】：对
【解析】：CPU（Central Processing Unit）的全称是中央处理器。

---

【题目类型】：简答题
【科目】：Java
【题目内容】：请简述Java的面向对象特性。
【参考答案】：Java的面向对象特性包括封装、继承、多态和抽象。
【解析】：封装是将数据和方法包装在一个类中；继承是子类继承父类的属性和方法。

---

【题目类型】：填空题
【科目】：Java
【题目内容】：Java中用于声明常量的关键字是______。
【参考答案】：final
【解析】：final关键字用于声明常量，表示该变量的值不可修改。</code></pre>
      </div>
      
      <div class="format-notes">
        <h4>注意事项：</h4>
        <ul>
          <li>题目之间使用 <code>---</code> 分隔</li>
          <li>【题目类型】和【题目内容】为必填项</li>
          <li>支持的题型：单选题、多选题、判断题、简答题、填空题</li>
          <li>选择题和判断题需要提供【选项】和【正确答案】</li>
          <li>简答题和填空题使用【参考答案】</li>
          <li>如果导入的科目或题型不存在，系统会自动创建</li>
        </ul>
      </div>
    </el-card>

    <el-dialog v-model="previewVisible" title="导入预览" width="90%">
      <div v-if="previewData">
        <div class="preview-stats">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="题目总数" :value="previewData.totalCount" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="科目数量" :value="Object.keys(previewData.subjectCounts || {}).length" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="题型数量" :value="Object.keys(previewData.typeCounts || {}).length" />
            </el-col>
          </el-row>
        </div>
        
        <el-divider>统计详情</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <h4>科目分布：</h4>
            <el-table :data="subjectStats" size="small" border>
              <el-table-column prop="name" label="科目名称" />
              <el-table-column prop="count" label="题目数量" width="120">
                <template #default="scope">
                  <el-tag type="primary">{{ scope.row.count }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-col>
          <el-col :span="12">
            <h4>题型分布：</h4>
            <el-table :data="typeStats" size="small" border>
              <el-table-column prop="name" label="题型名称" />
              <el-table-column prop="count" label="题目数量" width="120">
                <template #default="scope">
                  <el-tag type="success">{{ scope.row.count }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-col>
        </el-row>
        
        <el-divider>题目列表</el-divider>
        
        <el-table :data="previewData.questions" border stripe max-height="400">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="subjectName" label="科目" width="120" />
          <el-table-column prop="questionTypeName" label="题型" width="120" />
          <el-table-column prop="content" label="题目内容" min-width="300" :show-overflow-tooltip="true" />
          <el-table-column prop="correctAnswer" label="答案" width="100" :show-overflow-tooltip="true" />
        </el-table>
      </div>
      
      <template #footer>
        <el-button @click="previewVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirm" :loading="importLoading">
          确认导入
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resultVisible" title="导入结果" width="600px">
      <el-result
        :icon="importResult.failCount > 0 ? 'warning' : 'success'"
        :title="importResult.failCount > 0 ? '导入完成（部分失败）' : '导入完成'"
        :sub-title="`成功：${importResult.successCount} 条，失败：${importResult.failCount} 条`"
      />
      
      <el-table v-if="importResult.failDetails && importResult.failDetails.length > 0" 
                :data="importResult.failDetails" border style="margin-top: 20px;">
        <el-table-column prop="index" label="序号" width="80" />
        <el-table-column prop="questionTitle" label="题目" :show-overflow-tooltip="true" />
        <el-table-column prop="errorMsg" label="错误原因" :show-overflow-tooltip="true" />
      </el-table>
      
      <template #footer>
        <el-button type="primary" @click="resultVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { previewImport, confirmImport } from '@/api/question'
import { getSubjectList } from '@/api/subject'

const uploadRef = ref(null)
const currentFile = ref(null)
const previewLoading = ref(false)
const importLoading = ref(false)
const previewVisible = ref(false)
const resultVisible = ref(false)
const previewData = ref(null)
const importResult = ref({
  successCount: 0,
  failCount: 0,
  failDetails: []
})

const subjectList = ref([])
const selectedSubjectId = ref(null)

const subjectStats = computed(() => {
  if (!previewData.value?.subjectCounts) return []
  return Object.entries(previewData.value.subjectCounts).map(([name, count]) => ({ name, count }))
})

const typeStats = computed(() => {
  if (!previewData.value?.typeCounts) return []
  return Object.entries(previewData.value.typeCounts).map(([name, count]) => ({ name, count }))
})

const handleFileChange = (file) => {
  const name = file.name.toLowerCase()
  const isDocx = name.endsWith('.docx')
  const isPdf = name.endsWith('.pdf')
  
  if (!isDocx && !isPdf) {
    ElMessage.error('仅支持 .docx 格式的Word文件和 .pdf 格式的PDF文件')
    return
  }
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过20MB')
    return
  }
  currentFile.value = file.raw
}

const handleExceed = () => {
  ElMessage.warning('只能上传一个文件')
}

const clearFile = () => {
  currentFile.value = null
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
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

const handlePreview = async () => {
  if (!currentFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  
  if (!selectedSubjectId.value) {
    ElMessage.warning('请先选择科目')
    return
  }
  
  previewLoading.value = true
  try {
    const res = await previewImport(currentFile.value, selectedSubjectId.value)
    previewData.value = res.data
    previewVisible.value = true
  } catch (error) {
    console.error('预览失败:', error)
  } finally {
    previewLoading.value = false
  }
}

const handleConfirm = async () => {
  if (!previewData.value?.questions?.length) {
    ElMessage.warning('没有可导入的题目')
    return
  }
  
  importLoading.value = true
  try {
    const res = await confirmImport(previewData.value.questions, selectedSubjectId.value)
    importResult.value = res.data
    previewVisible.value = false
    resultVisible.value = true
    clearFile()
  } catch (error) {
    console.error('导入失败:', error)
  } finally {
    importLoading.value = false
  }
}

onMounted(() => {
  fetchSubjectList()
})
</script>

<style scoped>
.import-page {
  min-height: 100%;
}

.upload-card {
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
}

.upload-demo {
  margin-bottom: 20px;
}

.upload-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.format-card {
  margin-bottom: 20px;
}

.format-example {
  background: #f5f7fa;
  border-radius: 4px;
  padding: 20px;
  margin-bottom: 20px;
  overflow-x: auto;
}

.format-example pre {
  margin: 0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.format-notes h4 {
  margin-bottom: 10px;
  color: #303133;
}

.format-notes ul {
  padding-left: 20px;
  margin: 0;
}

.format-notes li {
  margin-bottom: 8px;
  color: #606266;
}

.format-notes code {
  background: #f0f9eb;
  color: #67c23a;
  padding: 2px 6px;
  border-radius: 3px;
}

.preview-stats {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
