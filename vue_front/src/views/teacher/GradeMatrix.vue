<template>
  <div>
    <div class="page-header">
      <h2>成绩详情</h2>
      <div style="display:flex;gap:10px;align-items:center">
        <el-select v-model="selectedCourseId" placeholder="选择课程" style="width:240px"
                   @change="loadMatrix">
          <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id"/>
        </el-select>
        <el-button v-if="matrix" type="success" icon="Download" @click="exportExcel">导出Excel</el-button>
      </div>
    </div>

    <el-empty v-if="!selectedCourseId" description="请选择课程查看成绩详情" />

    <div v-if="matrix && selectedCourseId" v-loading="loading">
      <!-- 统计卡片 -->
      <el-row :gutter="16" style="margin-bottom:20px">
        <el-col :span="6">
          <el-card shadow="hover" class="mini-stat">
            <div class="mini-num">{{ matrix.students?.length || 0 }}</div>
            <div class="mini-label">学生总数</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="mini-stat">
            <div class="mini-num">{{ matrix.homeworks?.length || 0 }}</div>
            <div class="mini-label">作业数</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="mini-stat">
            <div class="mini-num" style="color:#67c23a">{{ gradedCount }}</div>
            <div class="mini-label">已批改人次</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="mini-stat">
            <div class="mini-num" style="color:#e6a23c">{{ ungradedCount }}</div>
            <div class="mini-label">待批改人次</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 成绩表格 -->
      <el-card shadow="never" class="matrix-card">
        <div class="table-wrapper">
          <table class="matrix-table">
            <thead>
              <tr>
                <th class="fixed-col" style="width:60px">#</th>
                <th class="fixed-col" style="width:100px">学号</th>
                <th class="fixed-col" style="width:80px">姓名</th>
                <th v-for="hw in matrix.homeworks" :key="hw.id" class="hw-col">
                  <div class="hw-title">{{ hw.title }}</div>
                  <div class="hw-score">满分{{ hw.totalScore }}</div>
                </th>
                <th class="fixed-col-right">平均分</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(stu, idx) in matrix.students" :key="stu.studentId">
                <td class="fixed-col rank">{{ idx + 1 }}</td>
                <td class="fixed-col">{{ stu.studentNo }}</td>
                <td class="fixed-col">{{ stu.studentName }}</td>
                <td v-for="hw in matrix.homeworks" :key="hw.id" :class="getCellClass(stu, hw.id)">
                  {{ getCellText(stu, hw.id) }}
                </td>
                <td class="fixed-col-right avg-cell" :class="getAvgClass(stu.avgScore)">
                  {{ stu.avgScore || '--' }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </el-card>

      <!-- 图例 -->
      <div class="legend" style="margin-top:12px;display:flex;gap:20px">
        <span class="legend-item"><span class="dot green"></span> 优秀(≥80)</span>
        <span class="legend-item"><span class="dot blue"></span> 及格(60-79)</span>
        <span class="legend-item"><span class="dot red"></span> 不及格(&lt;60)</span>
        <span class="legend-item"><span class="dot gray"></span> 未提交/待批改</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyCourses, getGradeMatrix } from '@/api'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const courses = ref([])
const selectedCourseId = ref(null)
const matrix = ref(null)

// 计算已批改/待批改人次
const gradedCount = computed(() => {
  if (!matrix.value) return 0
  let count = 0
  matrix.value.students.forEach(s => {
    Object.values(s.scores).forEach(v => { if (v !== null && v.score !== null) count++ })
  })
  return count
})
const ungradedCount = computed(() => {
  if (!matrix.value) return 0
  let count = 0
  matrix.value.students.forEach(s => {
    Object.values(s.scores).forEach(v => {
      if (v !== null && v.score === null) count++
    })
  })
  return count
})

onMounted(async () => {
  try {
    courses.value = (await getMyCourses()).data || []
    if (courses.value.length) {
      selectedCourseId.value = courses.value[0].id
      loadMatrix()
    }
  } catch {}
})

async function loadMatrix() {
  if (!selectedCourseId.value) return
  loading.value = true
  try {
    const res = await getGradeMatrix(selectedCourseId.value)
    matrix.value = res.data
  } catch {
    matrix.value = null
  } finally {
    loading.value = false
  }
}

async function exportExcel() {
  if (!selectedCourseId.value) return
  try {
    const res = await request.get('/grade/export', {
      params: { courseId: selectedCourseId.value },
      responseType: 'blob'
    })
    // 从响应头获取文件名，或使用默认名
    const disposition = res.headers?.['content-disposition'] || res.headers?.get?.('content-disposition')
    let filename = '成绩表.xlsx'
    if (disposition) {
      const match = disposition.match(/filename\*=UTF-8''(.+)/)
      if (match) filename = decodeURIComponent(match[1])
    }
    // 创建下载链接
    const blob = res.data instanceof Blob ? res.data : new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = filename
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}

function getCellText(stu, hwId) {
  const key = 'hw_' + hwId
  const entry = stu.scores[key]
  if (!entry) return '未交'
  if (entry.score === null || entry.score === undefined) return '待批'
  return entry.score + '分'
}

function getCellClass(stu, hwId) {
  const key = 'hw_' + hwId
  const entry = stu.scores[key]
  if (!entry) return 'cell-no-submit'
  if (entry.score === null || entry.score === undefined) return 'cell-pending'
  const s = Number(entry.score)
  if (s >= 80) return 'cell-excellent'
  if (s >= 60) return 'cell-pass'
  return 'cell-fail'
}

function getAvgClass(score) {
  if (!score || score < 60) return 'avg-low'
  if (score >= 80) return 'avg-high'
  return 'avg-mid'
}
</script>

<style scoped>
.page-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:20px}
.mini-stat{text-align:center;padding:8px 0}
.mini-num{font-size:28px;font-weight:bold;color:#303133}
.mini-label{font-size:13px;color:#909399;margin-top:6px}
.matrix-card{padding:0}
.table-wrapper{overflow-x:auto;max-height:520px;overflow-y:auto}
.matrix-table{border-collapse:collapse;width:100%;min-width:800px;font-size:13px}
.matrix-table th,.matrix-table td{border:1px solid #ebeef5;padding:8px 10px;text-align:center;white-space:nowrap}
.matrix-table thead th{background:#f5f7fa;font-weight:600;color:#606266;position:sticky;top:0;z-index:2}
.hw-col{min-width:90px;max-width:120px}
.hw-title{font-size:12px;font-weight:500}
.hw-score{font-size:11px;color:#909399;font-weight:normal}
.fixed-col{position:sticky;left:0;background:#fff;z-index:1}
.fixed-col-right{position:sticky;right:0;background:#fff;z-index:1}
.matrix-table thead .fixed-col{background:#f5f7fa;z-index:3}
.matrix-table thead .fixed-col-right{background:#f5f7fa;z-index:3}
.rank{color:#909399;font-weight:600}

/* 颜色标记 */
.cell-excellent{background:#f0f9eb;color:#67c23a;font-weight:600}
.cell-pass{background:#ecf5ff;color:#409eff}
.cell-fail{background:#fef0f0;color:#f56c6c}
.cell-no-submit{background:#fafafa;color:#c0c4cc;font-style:italic}
.cell-pending{background:#fdf6ec;color:#e6a23c}

.avg-cell{font-weight:bold;min-width:65px}
.avg-high{color:#67c23a}.avg-mid{color:#409eff}.avg-low{color:#f56c6c}

.legend-item{display:flex;align-items:center;gap:6px;font-size:12px;color:#909399}
.dot{width:12px;height:12px;border-radius:3px}
.dot.green{background:#f0f9eb;border:1px solid #67c23a}
.dot.blue{background:#ecf5ff;border:1px solid #409eff}
.dot.red{background:#fef0f0;border:1px solid #f56c6c}
.dot.gray{background:#fafafa;border:1px solid #c0c4cc}
</style>