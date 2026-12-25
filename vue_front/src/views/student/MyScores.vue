<template>
  <div>
    <div class="page-header"><h2>我的成绩单</h2></div>

    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="平均分" :value="summary.overallAvgScore || 0" :precision="1">
            <template #suffix> / 100</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="最高分" :value="summary.highestScore || 0" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="最低分" :value="summary.lowestScore || 0" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="已批改数" :value="summary.totalGraded || 0" suffix="门" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 成绩分布 -->
    <el-card header="成绩分布" style="margin-bottom:20px" v-loading="loading">
      <el-row :gutter="12">
        <el-col :span="4" v-for="(item,i) in distribution" :key="i">
          <div class="dist-box" :style="{background:item.color}">
            <div class="dist-num">{{ item.val }}</div>
            <div class="dist-label">{{ item.label }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 详细成绩列表 -->
    <el-card header="详细成绩">
      <el-empty v-if="!grades.length && !loading" description="暂无批改成绩" />
      <el-table :data="grades" stripe v-else>
        <el-table-column prop="courseName" label="课程" width="140" />
        <el-table-column prop="homeworkTitle" label="作业" min-width="180" show-overflow-tooltip />
        <el-table-column label="分数" width="90" align="center" sortable>
          <template #default="{ row }">
            <span class="score-num" :class="getScoreClass(row.score)">{{ row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评语" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ row.comment || '--' }}</template>
        </el-table-column>
        <el-table-column label="批改时间" width="170">
          <template #default="{ row }">{{ formatTime(row.gradeTime) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyGrades, getStudentScoreSummary } from '@/api'

const loading = ref(false)
const grades = ref([])

/** 统计汇总 */
const summary = ref({})
const distribution = computed(() => [
  { val: summary.value.excellentCount||0, label: '优秀(≥90)', color: '#67c23a' },
  { val: summary.value.goodCount||0, label: '良好(80-89)', color: '#409eff' },
  { val: summary.value.mediumCount||0, label: '中等(70-79)', color: '#e6a23c' },
  { val: summary.value.passCount||0, label: '及格(60-69)', color: '#f56c6c' },
  { val: summary.value.failCount||0, label: '不及格(<60)', color: '#909399' },
  { val: summary.value.totalGraded||0, label: '总计', color: '#303133' }
])

onMounted(async () => {
  loading.value = true
  try {
    const [gradeRes, sumRes] = await Promise.all([getMyGrades(), getStudentScoreSummary()])
    grades.value = gradeRes.data || []
    summary.value = sumRes.data || {}
  } finally { loading.value = false }
})

function formatTime(t){return t?new Date(t).toLocaleString('zh-CN').replace(/\//g,'-'):''}
function getScoreClass(score){
  if(score>=90)return'score-excellent';if(score>=80)return'score-good';if(score>=60)return'score-pass';return'score-fail'
}
</script>

<style scoped>
.page-header{margin-bottom:20px}
.dist-box{text-align:center;padding:18px 10px;border-radius:8px;color:#fff;margin-bottom:8px}
.dist-num{font-size:28px;font-weight:bold;line-height:1.2}
.dist-label{font-size:12px;margin-top:4px;opacity:.9}
.score-num{font-weight:bold;font-size:15px}
.score-excellent{color:#67c23a}.score-good{color:#409eff}.score-pass{color:#e6a23c}.score-fail{color:#f56c6c}
</style>
