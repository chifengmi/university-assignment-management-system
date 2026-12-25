<template>
  <div>
    <div class="page-header">
      <h2>我的作业</h2>
      <el-radio-group v-model="filterStatus" size="default" @change="loadData">
        <el-radio-button value="all">全部</el-radio-button>
        <el-radio-button :value="1">进行中</el-radio-button>
        <el-radio-button :value="2">已截止</el-radio-button>
      </el-radio-group>
    </div>

    <el-table :data="filteredHomeworks" stripe v-loading="loading" empty-text="暂无作业数据">
      <el-table-column prop="title" label="作业名称" min-width="200" show-overflow-tooltip />
      <el-table-column property="courseName" label="所属课程" width="140" />
      <el-table-column label="截止时间" width="170">
        <template #default="{ row }">{{ formatTime(row.deadline) }}</template>
      </el-table-column>
      <el-table-column label="满分" width="70" align="center">
        <template #default="{ row }">{{ row.totalScore }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="info" size="small">未发布</el-tag>
          <el-tag v-else-if="row.status === 1" type="success" size="small">进行中</el-tag>
          <el-tag v-else-if="row.status === 2" type="danger" size="small">已截止</el-tag>
          <el-tag v-else-if="row.status === 3" type="info" size="small">已归档</el-tag>
          <el-tag v-else type="warning" size="small">未知</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getSubmitStatus(row).type" size="small">{{ getSubmitStatus(row).text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small"
            @click="$router.push(`/student/submit/${row.id}`)"
            :disabled="isSubmitted(row) || (isOverdue(row) && !isSubmitted(row))">
            {{ isSubmitted(row) ? '查看' : '提交' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getStudentHomeworks, getMySubmissions } from '@/api'

const loading = ref(false)
const homeworks = ref([])
const submissions = ref([])
const filterStatus = ref('all')

const filteredHomeworks = computed(() => {
  if (filterStatus.value === 'all') return homeworks.value
  return homeworks.value.filter(h => {
    if (Number(filterStatus.value) === 1) return !isOverdue(h)
    if (Number(filterStatus.value) === 2) return isOverdue(h)
    return true
  })
})

onMounted(async () => {
  loading.value = true
  try {
    const [hwRes, subRes] = await Promise.all([
      getStudentHomeworks(), getMySubmissions()
    ])
    homeworks.value = hwRes.data || []
    submissions.value = subRes.data || []
  } finally { loading.value = false }
})

function formatTime(t) { return t ? new Date(t).toLocaleString('zh-CN').replace(/\//g,'-') : '' }

function isOverdue(row) {
  if (!row.deadline) return false
  // 双重校验：时间比较 + 后端状态字段
  return new Date() > new Date(row.deadline) || row.status >= 2
}

function isSubmitted(row) {
  return submissions.value.some(s => s.homeworkId === row.id && s.status !== 0)
}

function getSubmitStatus(row) {
  if (isSubmitted(row)) {
    const s = submissions.value.find(s => s.homeworkId === row.id)
    if (s?.status === 2) return { text: '已批改', type: 'success' }
    return { text: '待批改', type: 'warning' }
  }
  if (isOverdue(row)) return { text: '逾期', type: 'danger' }
  return { text: '未提交', type: 'info' }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; }
</style>
