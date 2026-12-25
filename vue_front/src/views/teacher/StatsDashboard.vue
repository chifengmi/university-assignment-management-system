<template>
  <div>
    <div class="page-header"><h2>成绩统计与分析</h2></div>

    <!-- 课程筛选 -->
    <el-card style="margin-bottom:16px">
      <el-select v-model="selectedCourseId" placeholder="选择课程查看统计" clearable
                 style="width:280px" @change="loadAllStats">
        <el-option v-for="c in courseOptions" :key="c.course_id" :label="c.course_name"
                   :value="c.course_id" />
      </el-select>
    </el-card>

    <el-row :gutter="20" style="margin-bottom:20px">
      <!-- 课程级别统计 -->
      <el-col :span="12">
        <el-card header="课程整体统计" v-loading="loading">
          <el-descriptions :column="2" border v-if="courseStat" size="small">
            <el-descriptions-item label="总作业数">{{ courseStat.total_homeworks || 0 }}</el-descriptions-item>
            <el-descriptions-item label="班级人数">{{ courseStat.total_students || 0 }}</el-descriptions-item>
            <el-descriptions-item label="总提交数">{{ courseStat.total_submissions || 0 }}</el-descriptions-item>
            <el-descriptions-item label="完成率">
              <el-progress :percentage="Number(courseStat.completion_rate)||0" :stroke-width="14"
                          :color="getRateColor(courseStat.completion_rate)" style="width:160px"/>
            </el-descriptions-item>
            <el-descriptions-item label="平均分">
              <span class="big-num" :style="{color:getScoreColor(courseStat.avg_score)}">
                {{ formatScore(courseStat.avg_score) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="最高/最低分">
              {{ courseStat.max_score || '--' }} / {{ courseStat.min_score || '--' }}
            </el-descriptions-item>
          </el-descriptions>
          <el-empty v-if="!courseStat && !loading" description="暂无数据" />
        </el-card>
      </el-col>

      <!-- 作业级别统计 -->
      <el-col :span="12">
        <el-card header="各作业提交情况" v-loading="loading">
          <el-empty v-if="!hwStats.length && !loading" description="暂无作业数据" />
          <el-table :data="hwStats" stripe size="small" max-height="360" v-else>
            <el-table-column property="title" label="作业名称" min-width="140" show-overflow-tooltip />
            <el-table-column label="提交率" width="85" align="center">
              <template #default="{ row }">{{ row.submit_rate }}%</template>
            </el-table-column>
            <el-table-column label="平均分" width="75" align="center">
              <template #default="{ row }">
                <span :class="'score-'+getLevel(row.avg_score)">
                  {{ formatScore(row.avg_score) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="已交/未交" width="85" align="center">
              <template #default="{ row }">
                <span>{{ row.submitted_count }}/{{ row.not_submitted_count }}</span>
              </template>
            </el-table-column>
            <el-table-column label="及格率" width="80" align="center">
              <template #default="{ row }">
                {{ row.submitted_count ? ((row.pass_count/row.submitted_count*100)||0).toFixed(0)+'%' : '-' }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 班级排名 -->
    <el-card header="班级成绩排名" style="margin-bottom:20px" v-loading="loadingRanking">
      <el-table :data="rankings" stripe size="default">
        <el-table-column label="#" width="60" align="center">
          <template #default="{ $index }">
            <el-tag :type="$index===0?'danger':$index<3?'warning':'info'" size="small" round>
              {{ $index+1 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="student_no" label="学号" width="110" />
        <el-table-column prop="student_name" label="姓名" width="90" />
        <el-table-column label="平均分" width="95" align="center" sortable sort-by="avg_score">
          <template #default="{ row }">
            <strong :class="'score-'+getLevel(row.avg_score)">{{ formatScore(row.avg_score) }}</strong>
          </template>
        </el-table-column>
        <el-table-column property="graded_count" label="已批数" width="80" align="center" />
        <el-table-column label="最高/最低" width="110" align="center">
          <template #default="{ row }">{{ row.best_score }}/{{ row.worst_score }}</template>
        </el-table-column>
        <el-table-column label="及格门数" width="85" align="center">
          <template #default="{ row }">{{ row.pass_count }}/{{ row.graded_count }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!rankings.length && !loadingRanking" description="暂无排名数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCourseStats, getHomeworkStats, getClassRanking, getMyCourses } from '@/api'

const loading = ref(false)
const loadingRanking = ref(false)
const selectedCourseId = ref(null)
const courseOptions = ref([])
const courseStat = ref(null)
const hwStats = ref([])
const rankings = ref([])

onMounted(async () => {
  // 加载课程选项
  try {
    const courses = (await getMyCourses()).data || []
    courseOptions.value = courses.map(c=>({course_id:c.id,course_name:c.courseName}))
    if (courses.length) selectedCourseId.value = courses[0].id
  } catch {}
  loadAllStats()
})

async function loadAllStats() {
  loading.value = true; loadingRanking.value = true
  try {
    const [csRes, hwRes, rkRes] = await Promise.all([
      getCourseStats(selectedCourseId.value),
      getHomeworkStats(selectedCourseId.value),
      getClassRanking(selectedCourseId.value)
    ])
    const csList = csRes.data || []
    courseStat.value = csList[0] || null
    hwStats.value = hwRes.data || []
    rankings.value = rkRes.data || []
  } finally {
    loading.value=false; loadingRanking.value=false
  }
}

function getRateColor(rate){
  if(rate>=90)return'#67c23a';if(rate>=70)return'#409eff';if(rate>=50)return'#e6a23c';return'#f56c6c'
}
function getScoreColor(s){
  const v = Number(s)
  if (Number.isNaN(v) || v <= 0) return '#909399'
  if(v>=85)return'#67c23a';if(v>=70)return'#409eff';if(v>=60)return'#e6a23c';return'#f56c6c'
}
function getLevel(s){
  const v = Number(s)
  if (Number.isNaN(v)) return 'fail'
  if(v>=90)return'excellent';if(v>=80)return'good';if(v>=60)return'pass';return'fail'
}
function formatScore(s) {
  if (s == null || s === '' || Number.isNaN(Number(s))) return '0.0'
  return Number(s).toFixed(1)
}
</script>

<style scoped>.page-header{margin-bottom:20px}
.big-num{font-size:28px;font-weight:bold}
.score-excellent{color:#67c23a}.score-good{color:#409eff}.score-pass{color:#e6a23c}.score-fail{color:#f56c6c}
</style>