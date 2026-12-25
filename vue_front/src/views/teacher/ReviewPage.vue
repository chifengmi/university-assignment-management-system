<template>
  <div>
    <div class="page-header">
      <h2>
        批改作业
        <span v-if="homework"> - {{ homework.title }}</span>
      </h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <!-- 作业信息 -->
    <el-card shadow="never" style="margin-bottom:16px" v-loading="loadingHw">
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="所属课程">{{ homework.courseName }}</el-descriptions-item>
        <el-descriptions-item label="满分">{{ homework.totalScore }}分</el-descriptions-item>
        <el-descriptions-item label="已提交">{{ stats.submitted }}人</el-descriptions-item>
        <el-descriptions-item label="未提交">{{ stats.unsubmitted }}人</el-descriptions-item>
      </el-descriptions>

      <!-- 批改进度条 -->
      <div style="margin-top:14px">
        <div style="display:flex;justify-content:space-between;margin-bottom:4px">
          <span style="font-size:12px;color:#909399">批改进度</span>
          <span style="font-size:12px;color:#409eff;font-weight:600">
            {{ stats.graded }}/{{ stats.submitted }} 已批改
          </span>
        </div>
        <el-progress
          :percentage="stats.submitted ? Math.round(stats.graded / stats.submitted * 100) : 0"
          :stroke-width="16"
          :color="stats.submitted && stats.graded === stats.submitted ? '#67c23a' : '#409eff'"
        />
      </div>
    </el-card>

    <!-- 提交列表 + 批改面板 -->
    <el-table :data="submissions" stripe v-loading="loading" empty-text="暂无学生提交" size="default">
      <el-table-column prop="studentNo" label="学号" width="110" />
      <el-table-column prop="studentName" label="姓名" width="90" />
      <el-table-column label="提交时间" width="170">
        <template #default="{ row }">{{ formatTime(row.submitTime) }}</template>
      </el-table-column>
      <el-table-column prop="content" label="提交内容" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status===2?'success':'warning'" size="small">
            {{ row.status===2?'已批':'待改' }}
          </el-tag>
        </template>
      </el-table-column>

      <!-- 批改操作列 -->
      <el-table-column label="打分" width="260" fixed="right">
        <template #default="{ row }">
          <!-- 已批改：显示分数 -->
          <template v-if="row.gradeInfo">
            <el-tag type="success" size="large">{{ row.gradeInfo.score }}分</el-tag>
            <el-button type="primary" link size="small"
              @click="openGradeDialog(row)">修改</el-button>
          </template>
          <!-- 待批改：显示输入框 -->
          <template v-else>
            <el-input-number v-model="row.tempScore" :min="0" :max="homework.totalScore||100"
                              :step="1" size="small" controls-position="right"
                              placeholder="分" style="width:100px;margin-right:8px" />
            <el-input v-model="row.tempComment" placeholder="评语(选填)" size="small"
                      style="width:120px;margin-right:8px" maxlength="200" />
            <el-button type="primary" size="small" @click="doGrade(row)" :loading="grading">批改</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <!-- 修改成绩弹窗 -->
    <el-dialog v-model="gradeDialogVisible" title="修改成绩" width="480px" destroy-on-close @closed="resetGradeForm">
      <el-form ref="gradeFormRef" :model="gradeForm" :rules="gradeRules" label-width="70px">
        <el-form-item label="学生">
          <span>{{ currentRow?.studentName }} ({{ currentRow?.studentNo }})</span>
        </el-form-item>
        <el-form-item label="分数" prop="score">
          <el-slider v-model.number="gradeForm.score" :max="homework.totalScore||100" show-stops :step="1" />
          <div style="text-align:center;font-size:24px;font-weight:bold;color:#409eff">
            {{ gradeForm.score }} 分
          </div>
        </el-form-item>
        <el-form-item label="评语" prop="comment">
          <el-input v-model="gradeForm.comment" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="doUpdateGrade">保存修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getHomeworkDetail, getSubmissionsByHomework, getGradesByHomework,
         gradeSubmission } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const loadingHw = ref(false)
const loading = ref(false)
const grading = ref(false)
const homework = ref({})
const submissions = ref([])
const gradeDialogVisible = ref(false)
const currentRow = ref(null)
const gradeFormRef = ref(null)

const gradeForm = reactive({ score: 0, comment: '' })
const gradeRules = {
  score: [
    { required: true, message: '请输入分数', trigger: 'blur' },
    { type: 'number', min: 0, message: '分数不能小于0', trigger: 'blur' }
  ],
  comment: [{ max: 500, message: '评语不超过500字', trigger: 'blur' }]
}

// 统计信息
const stats = computed(() => {
  const submitted = submissions.value.length
  const graded = submissions.value.filter(s => s.status === 2 || s.gradeInfo).length
  const total = homework.value?.studentCount || homework.value?.totalStudents || submitted
  return {
    submitted,
    unsubmitted: Math.max(0, total - submitted),
    graded,
    pending: submitted - graded
  }
})

onMounted(async () => {
  const hwId = route.params.homeworkId
  loadingHw.value=true;loading.value=true
  try {
    const [hwRes, subRes, gradeRes] = await Promise.all([
      getHomeworkDetail(hwId), getSubmissionsByHomework(hwId), getGradesByHomework(hwId)
    ])
    homework.value = hwRes.data || {}
    submissions.value = (subRes.data || []).map(s => {
      const g = (gradeRes.data || []).find(gg => gg.submissionId === s.id)
      return { ...s, gradeInfo: g || null, tempScore: null, tempComment: '' }
    })
  } finally { loadingHw.value=false; loading.value=false }
})

/** 快速批改（表格内直接打分）*/
async function doGrade(row) {
  if (!row.tempScore && row.tempScore !== 0) { ElMessage.warning('请输入分数'); return }
  grading.value = true
  try {
    await gradeSubmission({
      submissionId: row.id,
      score: Number(row.tempScore),
      comment: row.tempComment || ''
    })
    ElMessage.success(`已给 ${row.studentName} 打 ${row.tempScore} 分`)
    // 刷新数据
    location.reload()
  } finally { grading.value = false }
}

function openGradeDialog(row) {
  currentRow.value = row
  gradeForm.score = Number(row.gradeInfo?.score || 0)
  gradeForm.comment = row.gradeInfo?.comment || ''
  gradeDialogVisible.value = true
}

async function doUpdateGrade() {
  if (!gradeFormRef.value) return
  const valid = await gradeFormRef.value.validate().catch(() => false)
  if (!valid) return
  await gradeSubmission({ submissionId: currentRow.value.id, score: gradeForm.score, comment: gradeForm.comment })
  ElMessage.success('修改成功')
  gradeDialogVisible.value=false;location.reload()
}

function resetGradeForm() {
  gradeForm.score = 0
  gradeForm.comment = ''
}

function formatTime(t){return t?new Date(t).toLocaleString('zh-CN').replace(/\//g,'-'):''}
</script>

<style scoped>.page-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:20px}</style>