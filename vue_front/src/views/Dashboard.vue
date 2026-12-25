<template>
  <div class="dashboard">
    <!-- 学生视图 -->
    <template v-if="userStore.isStudent">
      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6">
          <div class="stat-card card-orange">
            <div class="stat-icon"><el-icon :size="32"><Document /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ pendingCount }}</div>
              <div class="stat-label">待完成</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card card-green">
            <div class="stat-icon"><el-icon :size="32"><CircleCheck /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ mySubmissions.length }}</div>
              <div class="stat-label">已提交</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card card-blue">
            <div class="stat-icon"><el-icon :size="32"><Trophy /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ avgScoreText }}</div>
              <div class="stat-label">平均分</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card card-purple">
            <div class="stat-icon"><el-icon :size="32"><Checked /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ scoreData?.totalGraded || 0 }}</div>
              <div class="stat-label">已批改</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 最近作业 + 成绩概览 -->
      <el-row :gutter="16" style="margin-top:20px">
        <el-col :span="16">
          <el-card shadow="never" class="panel-card">
            <template #header><div class="card-title">最近作业</div></template>
            <el-table :data="recentHomeworks" stripe size="default" empty-text="暂无作业，请先在选课中心加入课程">
              <el-table-column prop="title" label="作业名称" show-overflow-tooltip min-width="160" />
              <el-table-column prop="courseName" label="所属课程" width="130" />
              <el-table-column label="截止时间" width="155">
                <template #default="{ row }">{{ formatTime(row.deadline) }}</template>
              </el-table-column>
              <el-table-column label="完成度" width="110">
                <template #default="{ row }">
                  <el-progress :percentage="row.submitted ? 100 : 0"
                               :status="row.submitted ? 'success' : ''"
                               :stroke-width="12" :show-text="false" style="width:80px" />
                </template>
              </el-table-column>
              <el-table-column label="状态" width="85" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.submitted ? 'success' : (new Date()>new Date(row.deadline) ? 'danger' : 'warning')" size="small">
                    {{ row.submitted ? '已提交' : (new Date()>new Date(row.deadline) ? '已截止' : '进行中') }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" fixed="right">
                <template #default="{ row }">
                  <el-button v-if="!row.submitted" type="primary" link size="small"
                    @click="$router.push(`/student/submit/${row.id}`)">提交</el-button>
                  <el-tag v-else type="success" size="small">已完成</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never" class="panel-card">
            <template #header><div class="card-title">成绩概览</div></template>
            <div class="score-overview" v-if="scoreData">
              <div class="big-score" :style="{color:getScoreColor(scoreData.overallAvgScore)}">
                {{ avgScoreText }}
              </div>
              <p>当前平均分</p>
              <el-progress :percentage="Number(scoreData.overallAvgScore) || 0"
                          :color="getScoreColor(scoreData.overallAvgScore)" :stroke-width="16"
                          :format="()=>''" />
              <el-divider />
              <div class="score-detail">
                <div class="sd-item"><span>{{ scoreData.totalGraded || 0 }}</span><label>已批</label></div>
                <div class="sd-item"><span>{{ scoreData.highestScore || '--' }}</span><label>最高</label></div>
                <div class="sd-item"><span>{{ scoreData.lowestScore || '--' }}</span><label>最低</label></div>
                <div class="sd-item"><span>{{ scoreData.courseCount || 0 }}</span><label>课程</label></div>
              </div>
            </div>
            <el-empty v-else description="暂无成绩" :image-size="80" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 课程公告（学生视图） -->
      <el-row v-if="announcements.length" style="margin-top:20px">
        <el-col :span="24">
          <el-card shadow="never" class="panel-card announce-panel">
            <template #header>
              <div class="card-title">📢 课程公告</div>
            </template>
            <el-timeline>
              <el-timeline-item
                v-for="a in announcements"
                :key="a.id"
                :timestamp="formatTime(a.publishTime)"
                placement="top"
                :color="a.priorityColor || '#409eff'"
              >
                <el-card shadow="hover" size="small">
                  <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
                    <strong>{{ a.title }}</strong>
                    <el-tag size="small" type="info">{{ a.courseName }}</el-tag>
                  </div>
                  <div style="color:#606266;white-space:pre-wrap;line-height:1.6">{{ a.content }}</div>
                  <div style="color:#c0c4cc;font-size:12px;margin-top:6px">
                    发布者：{{ a.publisherName }}
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 教师/管理员视图 -->
    <template v-if="userStore.isTeacher || userStore.isAdmin">
      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="4">
          <div class="stat-card card-blue">
            <div class="stat-icon"><el-icon :size="32"><Notebook /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ courseStats.length }}</div>
              <div class="stat-label">课程总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="stat-card card-green">
            <div class="stat-icon"><el-icon :size="32"><User /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ totalStudents }}</div>
              <div class="stat-label">学生总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="stat-card card-orange">
            <div class="stat-icon"><el-icon :size="32"><Document /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ totalHomeworks }}</div>
              <div class="stat-label">发布作业数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="stat-card card-red">
            <div class="stat-icon"><el-icon :size="32"><Clock /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ pendingGrading }}</div>
              <div class="stat-label">待批改</div>
            </div>
          </div>
        </el-col>
        <el-col :span="5">
          <div class="stat-card card-purple">
            <div class="stat-icon"><el-icon :size="32"><PieChart /></el-icon></div>
            <div class="stat-body">
              <div class="stat-num">{{ avgCompletion }}%</div>
              <div class="stat-label">平均完成率</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 课程概览 + 快捷操作 -->
      <el-row :gutter="16" style="margin-top:20px">
        <el-col :span="16">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title">课程概览</div>
            </template>
            <el-table :data="courseStats" stripe size="default" v-loading="loadingStats" empty-text="暂无课程数据">
              <el-table-column prop="course_name" label="课程名称" min-width="140" />
              <el-table-column label="作业数" width="80" align="center">
                <template #default="{ row }">{{ row.total_homeworks || 0 }}</template>
              </el-table-column>
              <el-table-column label="学生数" width="80" align="center">
                <template #default="{ row }">{{ row.total_students || 0 }}</template>
              </el-table-column>
              <el-table-column label="完成率" width="120" align="center">
                <template #default="{ row }">
                  <el-progress :percentage="Number(row.completion_rate)||0" :stroke-width="14"
                              :color="getRateColor(row.completion_rate)" />
                </template>
              </el-table-column>
              <el-table-column label="平均分" width="80" align="center">
                <template #default="{ row }">
                  <span :style="{color:getScoreColor(row.avg_score),fontWeight:'bold'}">
                    {{ formatScore(row.avg_score) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link size="small"
                    @click="$router.push(`/teacher/homeworks/${row.course_id}`)">作业</el-button>
                  <el-button type="success" link size="small"
                    @click="$router.push('/teacher/stats')">统计</el-button>
                  <el-button type="warning" link size="small"
                    @click="$router.push('/teacher/matrix')">详情</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never" class="panel-card">
            <template #header><div class="card-title">快捷操作</div></template>
            <div class="quick-actions">
              <div class="quick-btn qb-primary" @click="$router.push('/teacher/courses')">
                <el-icon><Plus /></el-icon> 新建课程
              </div>
              <div class="quick-btn qb-success" @click="$router.push('/teacher/homeworks')">
                <el-icon><EditPen /></el-icon> 发布作业
              </div>
              <div class="quick-btn qb-warning" @click="$router.push('/teacher/stats')">
                <el-icon><PieChart /></el-icon> 查看统计
              </div>
              <div class="quick-btn qb-info" @click="$router.push('/teacher/matrix')">
                <el-icon><Grid /></el-icon> 成绩详情
              </div>
            </div>
          </el-card>

          <!-- 公告区（教师/管理员视图） -->
          <el-card v-if="teacherAnnouncements.length" shadow="never" class="panel-card" style="margin-top:16px">
            <template #header>
              <div class="card-title">📢 最新公告</div>
            </template>
            <div v-for="a in teacherAnnouncements" :key="a.id" style="margin-bottom:12px;padding-bottom:12px;border-bottom:1px solid #ebeef5">
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:4px">
                <strong>{{ a.title }}</strong>
                <el-tag size="small">{{ a.courseName }}</el-tag>
              </div>
              <div style="color:#909399;font-size:12px">{{ a.publisherName }} · {{ formatTime(a.publishTime) }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import useUserStore from '@/store/user'
import { getStudentHomeworks, getMySubmissions, getCourseStats, getStudentScoreSummary, getMyCourses, getAnnouncements } from '@/api'

const userStore = useUserStore()
const loadingStats = ref(false)
const recentHomeworks = ref([])
const mySubmissions = ref([])
const courseStats = ref([])
const scoreData = ref(null)
const announcements = ref([])
const teacherAnnouncements = ref([])

const pendingCount = computed(() => {
  const subIds = new Set(mySubmissions.value.map(s => s.homeworkId))
  return recentHomeworks.value.filter(h => !subIds.has(h.id)).length
})
const avgScoreText = computed(() => {
  const v = scoreData.value?.overallAvgScore
  if (v == null || Number.isNaN(Number(v))) return '0.0'
  return Number(v).toFixed(1)
})

// 教师统计计算属性
const totalStudents = computed(() =>
  courseStats.value.reduce((s, c) => s + (c.total_students || 0), 0)
)
const totalHomeworks = computed(() =>
  courseStats.value.reduce((s, c) => s + (c.total_homeworks || 0), 0)
)
const pendingGrading = computed(() => {
  return courseStats.value.reduce((s, c) => {
    const submissions = c.total_submissions || 0
    // 估算：假设已批改数约等于提交数 × 完成率（简化计算）
    const estimatedGraded = Math.round(submissions * (c.completion_rate || 0) / 100)
    return s + Math.max(0, submissions - estimatedGraded)
  }, 0)
})
const avgCompletion = computed(() => {
  const total = courseStats.value.reduce((s, c) => s + Number(c.completion_rate || 0), 0)
  return courseStats.value.length > 0 ? (total / courseStats.value.length).toFixed(1) : '0'
})

onMounted(async () => {
  if (userStore.isStudent) {
    recentHomeworks.value = (await getStudentHomeworks()).data || []
    mySubmissions.value = (await getMySubmissions()).data || []
    try { scoreData.value = (await getStudentScoreSummary()).data } catch {}
    // 加载所有已选课程的公告
    try {
      const courses = (await getMyCourses()).data || []
      const allAnnouncements = []
      for (const c of courses) {
        try {
          const anns = (await getAnnouncements(c.id)).data || []
          anns.forEach(a => { a.courseName = c.courseName; a.priorityColor = getAnnounceColor(a) })
          allAnnouncements.push(...anns)
        } catch {}
      }
      announcements.value = allAnnouncements.sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime)).slice(0, 10)
    } catch {}
  } else if (userStore.isTeacher || userStore.isAdmin) {
    loadingStats.value = true
    try {
      courseStats.value = (await getCourseStats()).data || []
      // 加载所有课程的公告
      const courses = (await getMyCourses()).data || []
      const allAnns = []
      for (const c of courses) {
        try {
          const anns = (await getAnnouncements(c.id)).data || []
          anns.forEach(a => { a.courseName = c.courseName })
          allAnns.push(...anns)
        } catch {}
      }
      teacherAnnouncements.value = allAnns.sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime)).slice(0, 5)
    } finally { loadingStats.value = false }
  }
})

function formatTime(t) { return t ? new Date(t).toLocaleString('zh-CN').replace(/\//g,'-') : '' }
function formatScore(s) {
  if (s == null || s === '' || Number.isNaN(Number(s))) return '0.0'
  return Number(s).toFixed(1)
}
function getScoreColor(s) {
  const v = Number(s)
  if (Number.isNaN(v) || v <= 0) return '#909399'
  if (v >= 85) return '#67c23a'; if (v >= 70) return '#e6a23c'; if (v >= 60) return '#409eff'; return '#f56c6c'
}
function getRateColor(rate) {
  const r = Number(rate)
  if (Number.isNaN(r)) return '#909399'
  if (r >= 90) return '#67c23a'; if (r >= 70) return '#409eff'; if (r >= 50) return '#e6a23c'; return '#f56c6c'
}

function getAnnounceColor(a) {
  // 根据发布时间给公告分配不同颜色
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  return colors[new Date(a.publishTime).getHours() % colors.length]
}
</script>

<style scoped>
.dashboard { animation: fadeIn 0.3s ease; }
@keyframes fadeIn { from{opacity:0;transform:translateY(10px)} to{opacity:1;transform:translateY(0)} }

/* 彩色统计卡片 */
.stat-row { margin-bottom: 0; }
.stat-card {
  display: flex; align-items: center; gap: 16px; padding: 20px 18px;
  border-radius: 10px; color: #fff; box-shadow: 0 4px 14px rgba(0,0,0,0.1);
  transition: transform 0.2s; cursor: default;
}
.stat-card:hover { transform: translateY(-2px); }
.card-orange { background: linear-gradient(135deg, #f6a96e, #e8812e); }
.card-green { background: linear-gradient(135deg, #81c784, #4caf50); }
.card-blue { background: linear-gradient(135deg, #64b5f6, #2196f3); }
.card-purple { background: linear-gradient(135deg, #ba68c8, #9c27b0); }
.card-red { background: linear-gradient(135deg, #e57373, #f44336); }
.stat-icon { opacity: 0.85; flex-shrink: 0; }
.stat-body { min-width: 0; }
.stat-num { font-size: 30px; font-weight: bold; line-height: 1.1; }
.stat-label { font-size: 13px; opacity: 0.9; margin-top: 4px; }

/* 面板卡片 */
.panel-card { border-radius: 10px; border: none; box-shadow: 0 2px 10px rgba(0,0,0,0.06); }
.card-title { font-size: 16px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.card-title::before { content: ''; display: inline-block; width: 4px; height: 18px; background: #409eff; border-radius: 2px; }

/* 成绩概览 */
.score-overview { text-align: center; padding: 10px 0; }
.big-score { font-size: 52px; font-weight: bold; line-height: 1.1; }
.score-overview p { color: #909399; margin: 6px 0 14px; font-size: 14px; }
.score-detail { display: flex; justify-content: space-around; margin-top: 4px; }
.sd-item { text-align: center; }
.sd-item span { display: block; font-size: 20px; font-weight: bold; color: #303133; }
.sd-item label { font-size: 12px; color: #909399; }

/* 快捷操作按钮 */
.quick-actions { padding-top: 4px; }
.quick-btn {
  width: 100%; padding: 12px 0; margin-bottom: 12px;
  display: flex; align-items: center; justify-content: center; gap: 6px;
  border-radius: 6px; font-size: 15px; font-weight: 500;
  cursor: pointer; transition: all .2s; user-select: none;
  border: 1px solid transparent;
}
.quick-btn:last-child { margin-bottom: 0; }
.quick-btn:hover { opacity: .9; transform: translateY(-1px); }
.qb-primary  { background: #409eff; color: #fff; border-color: #409eff; }
.qb-success  { background: #67c23a; color: #fff; border-color: #67c23a; }
.qb-warning  { background: #e6a23c; color: #fff; border-color: #e6a23c; }
.qb-info     { background: #909399; color: #fff; border-color: #909399; }
</style>