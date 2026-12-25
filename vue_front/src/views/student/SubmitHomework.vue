<template>
  <div>
    <div class="page-header">
      <h2>提交作业</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-card v-loading="loading" style="max-width:800px">
      <template #header>
        <div class="card-title">
          <span>{{ homework.title || '加载中...' }}</span>
          <el-tag :type="statusTagType" size="small">{{ statusText }}</el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border style="margin-bottom:24px">
        <el-descriptions-item label="所属课程">{{ homework.courseName || '--' }}</el-descriptions-item>
        <el-descriptions-item label="满分">{{ homework.totalScore }} 分</el-descriptions-item>
        <el-descriptions-item label="截止时间" :span="2">
          <span :style="{ color: isOverdue ? '#f56c6c' : '' }">
            {{ deadlineText }}
          </span>
          <el-countdown v-if="!isOverdue && homework.deadline" :value="new Date(homework.deadline)"
                         format="DD天HH时mm分ss秒" style="margin-left:12px" />
        </el-descriptions-item>
        <el-descriptions-item label="作业要求" :span="2">
          <pre class="desc-pre">{{ homework.description || '无详细要求' }}</pre>
        </el-descriptions-item>
      </el-descriptions>

      <el-result v-if="isOverdue && !existingSubmission" icon="Warning" title="已超过截止时间"
                  sub-title="该作业已截止，无法再提交。如有特殊情况请联系任课教师。" />

      <!-- 已提交展示 -->
      <div v-else-if="existingSubmission" class="submitted-info">
        <el-alert :title="'已于 ' + formatTime(existingSubmission.submitTime) + ' 提交'"
                  :type="existingSubmission.status === 2 ? 'success' : 'warning'" :closable="false"
                  style="margin-bottom:16px" />
        <p><strong>提交内容：</strong></p>
        <div class="content-box">{{ existingSubmission.content || '(无文字内容)' }}</div>
        <el-alert v-if="existingSubmission.status === 2" title="该作业已被批改，不可重新提交"
                  type="error" :closable="false" style="margin-top:16px" />
      </div>

      <!-- 提交表单 -->
      <el-form v-else ref="formRef" :model="form" :rules="rules" label-width="90px" label-position="top">
        <el-form-item label="作业内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" maxlength="5000"
                    show-word-limit placeholder="请输入作业内容/答案..." />
        </el-form-item>

        <el-form-item label="提交附件" prop="file">
          <el-upload
            v-model:file-list="fileList"
            :auto-upload="false"
            :limit="1"
            :on-exceed="handleExceed"
            :on-remove="handleRemove"
            :before-upload="beforeUpload"
            drag
            accept=".pdf,.doc,.docx,.zip,.rar,.jpg,.jpeg,.png,.txt,.pptx"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 PDF/Word/图片/压缩包/PPT/文本等格式，单个文件不超过 20MB
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            确认提交
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getHomeworkDetail, submitHomework, getMySubmissions } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

const homework = ref({})
const form = reactive({ content: '' })
const fileList = ref([])

const rules = {
  content: [
    { required: true, message: '请输入作业内容', trigger: 'blur' },
    { min: 10, message: '作业内容至少10个字', trigger: 'blur' }
  ]
}

const isOverdue = computed(() => {
  if (!homework.value.deadline) return false
  // 双重校验：前端时间比较 + 后端状态字段
  return new Date() > new Date(homework.value.deadline) || homework.value.status >= 2
})
const statusText = computed(() =>
  isOverdue.value ? '已截止' : '进行中'
)
const statusTagType = computed(() =>
  isOverdue.value ? 'danger' : 'success'
)
const deadlineText = computed(() =>
  homework.value.deadline ? new Date(homework.value.deadline).toLocaleString('zh-CN').replace(/\//g,'-') : '不限'
)

let existingSubmission = ref(null)

onMounted(async () => {
  const id = route.params.id
  loading.value = true
  try {
    const [hwRes, subRes] = await Promise.all([getHomeworkDetail(id), getMySubmissions()])
    homework.value = hwRes.data || {}
    // 检查是否已经提交过这份作业
    existingSubmission.value = (subRes.data || []).find(s => s.homeworkId == Number(id)) || null
  } finally { loading.value = false }
})

async function handleSubmit() {
  const ok = await ElMessageBox.confirm('确定提交作业？提交后将无法修改（除非教师撤销批改）。', '确认提交',
    { confirmButtonText: '确认提交', cancelButtonText: '取消', type: 'warning' }).catch(() => false)
  if (!ok) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 使用 FormData 发送文件
    const fd = new FormData()
    fd.append('homeworkId', route.params.id)
    fd.append('content', form.content)
    if (fileList.value.length > 0) {
      fd.append('file', fileList.value[0].raw)
    }

    await submitHomework(fd)
    ElMessage.success('提交成功！')
    router.push('/student/submissions')
  } finally { submitting.value = false }
}

function handleExceed() {
  ElMessage.warning('只能上传一个文件，请先移除已有文件')
}
function handleRemove() {
  fileList.value = []
}
function beforeUpload(file) {
  const maxSize = 20 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过 20MB')
    return false
  }
  return true
}

function formatTime(t) { return t ? new Date(t).toLocaleString('zh-CN').replace(/\//g,'-') : '' }
</script>

<style scoped>
.page-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; }
.card-title { display:flex; justify-content:space-between; align-items:center; }
.desc-pre { white-space: pre-wrap; font-family: inherit; margin:0; line-height:1.6; }
.content-box { background:#f5f7fa; padding:14px; border-radius:8px;
  white-space: pre-wrap; max-height:200px; overflow-y:auto; line-height:1.6; }
.submitted-info p { margin:0 0 8px; }
</style>
