<template>
  <div>
    <div class="page-header">
      <h2>选课中心</h2>
      <el-tag type="info">共 {{ courses.length }} 门可选课程</el-tag>
    </div>

    <!-- 退课申请记录 -->
    <el-card v-if="withdrawRequests.length" shadow="never" class="withdraw-panel" style="margin-bottom:20px">
      <template #header>
        <div class="card-title">📋 退课申请记录</div>
      </template>
      <el-table :data="withdrawRequests" stripe size="small">
        <el-table-column prop="courseName" label="课程名称" min-width="140" />
        <el-table-column prop="reason" label="申请理由" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reason || '--' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="{0:'warning',1:'success',2:'danger'}[row.status]" size="small">
              {{ {0:'待审批',1:'已同意',2:'已拒绝'}[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" label="审批意见" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reviewComment || '--' }}</template>
        </el-table-column>
        <el-table-column label="申请时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-empty v-if="!courses.length && !loading" description="暂无可选课程" />

    <el-row :gutter="20" v-loading="loading">
      <el-col :span="8" v-for="course in courses" :key="course.id" style="margin-bottom:20px">
        <el-card shadow="hover" class="course-card" :class="{ enrolled: course.enrolled }">
          <template #header>
            <div class="card-header">
              <span class="course-name">{{ course.courseName }}</span>
              <el-tag :type="course.enrolled ? 'success' : 'info'" size="small">
                {{ course.enrolled ? '已加入' : '可选' }}
              </el-tag>
            </div>
          </template>
          <div class="course-info">
            <p><el-icon><Collection /></el-icon> 课程编号：{{ course.courseCode || '--' }}</p>
            <p><el-icon><User /></el-icon> 任课教师：{{ course.teacherName || '待定' }}</p>
            <p><el-icon><OfficeBuilding /></el-icon> 班级：{{ course.className }}</p>
            <p><el-icon><Avatar /></el-icon> 已选人数：{{ course.studentCount || 0 }} 人</p>
            <p v-if="course.description" class="desc">
              <el-icon><Reading /></el-icon> {{ course.description }}
            </p>
          </div>
          <div class="card-action">
            <!-- 已选课：显示退课按钮或申请状态 -->
            <template v-if="course.enrolled">
              <!-- 已有待审批申请 -->
              <el-tag v-if="course._withdrawStatus === 0" type="warning" size="small">退课审批中...</el-tag>
              <el-button v-else type="danger" plain size="small"
                         @click="openWithdrawDialog(course)" :loading="course._loading">
                申请退课
              </el-button>
            </template>
            <el-button v-else type="primary" size="small"
                       @click="handleEnroll(course)" :loading="course._loading">
              加入课程
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 退课申请弹窗 -->
    <el-dialog v-model="withdrawDialogVisible" title="申请退课" width="420px" destroy-on-close>
      <el-form :model="withdrawForm" label-width="80px">
        <el-form-item label="课程">
          <span style="font-weight:600">{{ currentWithdrawCourse?.courseName }}</span>
        </el-form-item>
        <el-form-item label="退课理由">
          <el-input v-model="withdrawForm.reason" type="textarea" :rows="3"
                    placeholder="请输入退课理由（选填）" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="withdrawDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="withdrawing" @click="handleWithdrawApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getEnrollableCourses, enrollCourse, applyWithdraw, getMyWithdrawRequests } from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const courses = ref([])
const withdrawRequests = ref([])
const withdrawDialogVisible = ref(false)
const withdrawing = ref(false)
const currentWithdrawCourse = ref(null)
const withdrawForm = ref({ reason: '' })

onMounted(async () => {
  await loadAll()
})

async function loadAll() {
  loading.value = true
  try {
    const [courseRes, withdrawRes] = await Promise.all([
      getEnrollableCourses(),
      getMyWithdrawRequests().catch(() => ({ data: [] }))
    ])
    withdrawRequests.value = withdrawRes.data || []
    // 标记各课程的退课申请状态
    const pendingMap = {}
    withdrawRequests.value.forEach(r => {
      if (r.status === 0) pendingMap[r.courseId] = r.status
    })
    courses.value = (courseRes.data || []).map(c => ({
      ...c,
      _loading: false,
      _withdrawStatus: pendingMap[c.id]
    }))
  } catch {
    ElMessage.error('加载课程列表失败')
  } finally {
    loading.value = false
  }
}

async function handleEnroll(course) {
  course._loading = true
  try {
    await enrollCourse(course.id)
    ElMessage.success(`已加入「${course.courseName}」`)
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '加入失败')
    course._loading = false
  }
}

function openWithdrawDialog(course) {
  currentWithdrawCourse.value = course
  withdrawForm.value = { reason: '' }
  withdrawDialogVisible.value = true
}

async function handleWithdrawApply() {
  withdrawing.value = true
  try {
    await applyWithdraw({
      courseId: currentWithdrawCourse.value.id,
      reason: withdrawForm.value.reason
    })
    ElMessage.success('退课申请已提交，请等待教师或管理员审批')
    withdrawDialogVisible.value = false
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '提交失败')
  } finally {
    withdrawing.value = false
  }
}

function formatTime(t) { return t ? new Date(t).toLocaleString('zh-CN').replace(/\//g,'-') : '' }
</script>

<style scoped>
.page-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
}
.card-title {
  font-size: 16px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px;
}
.withdraw-panel {
  border-radius: 10px; border: none; box-shadow: 0 2px 10px rgba(0,0,0,0.06);
}
.course-card {
  transition: all 0.3s;
  border-top: 3px solid #dcdfe6;
}
.course-card.enrolled {
  border-top-color: #67c23a;
  background: #f0f9eb;
}
.card-header {
  display: flex; justify-content: space-between; align-items: center;
}
.course-name {
  font-size: 16px; font-weight: bold; color: #303133;
}
.course-info p {
  display: flex; align-items: center; gap: 6px;
  margin: 8px 0; font-size: 13px; color: #606266;
}
.course-info .desc {
  color: #909399; font-size: 12px; line-height: 1.5;
  margin-top: 10px; padding-top: 8px; border-top: 1px dashed #e4e7ed;
}
.card-action {
  margin-top: 14px; text-align: center;
}
</style>
