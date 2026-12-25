<template>
  <div>
    <div class="page-header">
      <h2>
        作业管理
        <span v-if="currentCourse"> - {{ currentCourse.courseName }}</span>
      </h2>
      <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
        <el-select v-if="courses.length > 1" v-model="selectedCourseId" placeholder="选择课程"
                   style="width:200px" @change="loadHomeworks">
          <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
        </el-select>
        <el-button type="primary" icon="Plus" @click="openHwDialog()">发布新作业</el-button>
      </div>
    </div>

    <el-alert v-if="!currentCourse && !selectedCourseId && courses.length===0"
              title="请先创建课程，再发布作业" type="warning" :closable="false" style="margin-bottom:16px">
      <el-button type="primary" @click="$router.push('/teacher/courses')">去创建课程</el-button>
    </el-alert>

    <!-- 课程公告区 -->
    <el-card v-if="selectedCourseId" shadow="never" style="margin-bottom:16px" class="announce-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span style="font-weight:600">📢 课程公告</span>
          <el-button type="primary" size="small" @click="openAnnounceDialog()">发布公告</el-button>
        </div>
      </template>
      <el-empty v-if="!announcements.length" description="暂无公告" :image-size="40" />
      <div v-for="a in announcements" :key="a.id" class="announce-item">
        <div class="announce-head">
          <strong>{{ a.title }}</strong>
          <span style="color:#909399;font-size:12px">{{ a.publisherName }} · {{ formatTime(a.publishTime) }}</span>
        </div>
        <div class="announce-body">{{ a.content }}</div>
      </div>
    </el-card>

    <el-table :data="homeworks" stripe v-loading="loading"
              empty-text="暂无作业数据，点击右上角发布新作业">
      <el-table-column prop="title" label="作业标题" min-width="180" show-overflow-tooltip />
      <el-table-column label="截止时间" width="170">
        <template #default="{ row }">{{ formatTime(row.deadline) }}</template>
      </el-table-column>
      <el-table-column label="满分" width="70" align="center">
        <template #default="{ row }">{{ row.totalScore }}分</template>
      </el-table-column>
      <el-table-column label="提交人数" width="90" align="center">
        <template #default="{ row }">{{ row.submitCount || 0 }}/{{ classSize }}</template>
      </el-table-column>
      <el-table-column label="状态" width="95" align="center">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type" size="small">
            {{ statusMap[row.status]?.text }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small"
            @click="$router.push(`/teacher/review/${row.id}`)">批改</el-button>
          <el-button type="success" link size="small" v-if="row.status===0"
            @click="handlePublish(row)">发布</el-button>
          <el-button type="warning" link size="small" v-if="row.status===1"
            @click="handleClose(row)">截止</el-button>
          <el-button type="info" link size="small" v-if="row.status===2"
            @click="handleArchive(row)">归档</el-button>
          <el-button type="primary" link size="small" v-if="row.status < 2"
            @click="openHwDialog(row)">编辑</el-button>
          <el-button type="danger" link size="small" v-if="row.status <= 0"
            @click="handleDeleteHw(row)">删除</el-button>
          <el-button type="primary" link size="small" v-if="row.status === 3"
            @click="handleRestore(row)">恢复</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 发布公告弹窗 -->
    <el-dialog v-model="announceDialogVisible" title="发布公告" width="480px" destroy-on-close>
      <el-form ref="announceFormRef" :model="announceForm" :rules="announceRules" label-width="80px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="announceForm.title" placeholder="请输入公告标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="announceForm.content" type="textarea" :rows="4" placeholder="请输入公告内容" maxlength="2000" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="announceDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="publishingAnnounce" @click="handlePublishAnnounce">发布</el-button>
      </template>
    </el-dialog>

    <!-- 新建/编辑作业弹窗 -->
    <el-dialog v-model="hwDialogVisible" :title="hwEditId?'编辑作业':'发布新作业'"
                width="600px" destroy-on-close @closed="resetHwForm">
      <el-form ref="hwFormRef" :model="hwForm" :rules="hwRules" label-width="90px">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="hwForm.title" placeholder="请输入作业标题" />
        </el-form-item>
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="hwForm.courseId" style="width:100%">
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id"/>
          </el-select>
        </el-form-item>
        <el-form-item label="满分分数" prop="totalScore">
          <el-input-number v-model="hwForm.totalScore" :min="10" :max="500" :step="10"/>
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker v-model="hwForm.deadline" type="datetime"
            placeholder="选择截止时间" format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%"/>
        </el-form-item>
        <el-form-item label="作业要求" prop="description">
          <el-input v-model="hwForm.description" type="textarea" :rows="5"
                    placeholder="详细描述作业要求和评分标准..." maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="立即发布">
          <el-switch v-model="hwForm.publishNow" active-text="立即发布"
                     inactive-text="保存草稿(未发布)"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hwDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="hwSubmitting" @click="handleHwSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getMyCourses, getHomeworkByCourse,
         createHomework, updateHomework, publishHomework,
         closeHomework, archiveHomework, restoreHomework,
         getAnnouncements, publishAnnouncement } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const hwSubmitting = ref(false)
const homeworks = ref([])
const courses = ref([])
// 支持从URL参数获取courseId
const selectedCourseId = ref(route.params.courseId ? Number(route.params.courseId) : null)

const currentCourse = computed(() => courses.value.find(c => c.id === selectedCourseId.value))
const classSize = computed(() => currentCourse.value?.studentCount || 5)
const statusMap = {
  0:{text:'未发布',type:'info'},1:{text:'进行中',type:'success'},
  2:{text:'已截止',type:'warning'},3:{text:'已归档',type:''}
}

const hwDialogVisible=ref(false); const hwEditId=ref(null)
const hwFormRef=ref(null)
const hwForm=reactive({title:'',courseId:null,totalScore:100,deadline:'',description:'',publishNow:true})
const hwRules={
  title:[
    { required: true, message: '请输入作业标题', trigger: 'blur' },
    { max: 100, message: '标题不超过100字', trigger: 'blur' }
  ],
  courseId:[{ required: true, message: '请选择课程', trigger: 'change' }],
  totalScore:[
    { required: true, message: '请设置满分', trigger: 'blur' },
    { type: 'number', min: 10, max: 500, message: '分数范围10-500分', trigger: 'blur' }
  ],
  deadline:[{ required: true, message: '请选择截止时间', trigger: 'change' }],
  description:[{ max: 2000, message: '作业要求不超过2000字', trigger: 'blur' }]
}

// 公告相关
const announcements = ref([])
const announceDialogVisible = ref(false)
const publishingAnnounce = ref(false)
const announceFormRef = ref(null)
const announceForm = reactive({ title: '', content: '' })
const announceRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 100, message: '公告标题不超过100字', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { max: 2000, message: '公告内容不超过2000字', trigger: 'blur' }
  ]
}

onMounted(async () => {
  const res=(await getMyCourses()).data||[]
  courses.value=res
  if(!selectedCourseId.value&&res.length)selectedCourseId.value=res[0].id
  loadHomeworks()
})

async function loadHomeworks(){
  loading.value=true
  try{
    if(selectedCourseId.value) {
      homeworks.value=(await getHomeworkByCourse(selectedCourseId.value)).data||[]
      // 同时加载公告
      announcements.value = (await getAnnouncements(selectedCourseId.value)).data || []
    }
  }
  finally{loading.value=false}
}

function openHwDialog(row){
  hwEditId.value=row?.id||null
  if(row)Object.assign(hwForm,{title:row.title,courseId:row.courseId,totalScore:row.totalScore,
    deadline:row.deadline?.toString().slice(0,19),description:row.description,publishNow:row.status>=1})
  else{resetHwForm();hwForm.courseId=selectedCourseId.value}
  hwDialogVisible.value=true
}
function resetHwForm(){hwForm.title='';hwForm.totalScore=100;hwForm.deadline='';hwForm.description='';hwForm.publishNow=true}

async function handleHwSubmit(){
  const valid=await hwFormRef.value.validate().catch(()=>false)
  if(!valid)return; hwSubmitting.value=true
  try{
    const data={...hwForm,status:hwForm.publishNow?1:0}
    if(hwEditId.value){await updateHomework(hwEditId.value,data);ElMessage.success('更新成功')}
    else{await createHomework(data);ElMessage.success(hwForm.publishNow?'发布成功':'草稿已保存')}
    hwDialogVisible.value=false;loadHomeworks()
  }finally{hwSubmitting.value=false}
}

async function handlePublish(row){await publishHomework(row.id);ElMessage.success('已发布');loadHomeworks()}
async function handleClose(row){
  await ElMessageBox.confirm('确定截止该作业？截止后学生将无法提交。','提示',{type:'warning'})
  await closeHomework(row.id);ElMessage.success('已截止');loadHomeworks()
}
async function handleArchive(row){await archiveHomework(row.id);ElMessage.success('已归档');loadHomeworks()}
async function handleRestore(row){
  await ElMessageBox.confirm('确定恢复该归档的作业为已截止状态？','提示',{type:'info'})
  await restoreHomework(row.id);ElMessage.success('已恢复');loadHomeworks()
}
async function handleDeleteHw(row){
  await ElMessageBox.confirm('确定删除该未发布的作业？','确认',{type:'warning'})
  homeworks.value=homeworks.value.filter(h=>h.id!==row.id);ElMessage.success('已删除')
}
function formatTime(t){return t?new Date(t).toLocaleString('zh-CN').replace(/\//g,'-'):''}

// 公告功能
function openAnnounceDialog() {
  announceForm.title = ''
  announceForm.content = ''
  announceDialogVisible.value = true
}
async function handlePublishAnnounce() {
  if (!announceFormRef.value) return
  const valid = await announceFormRef.value.validate().catch(() => false)
  if (!valid) return
  publishingAnnounce.value = true
  try {
    await publishAnnouncement({ courseId: selectedCourseId.value, title: announceForm.title, content: announceForm.content })
    ElMessage.success('公告已发布')
    announceDialogVisible.value = false
    announcements.value = (await getAnnouncements(selectedCourseId.value)).data || []
  } catch (e) {
    ElMessage.error('发布失败')
  } finally {
    publishingAnnounce.value = false
  }
}
</script>

<style scoped>.page-header{display:flex;align-items:center;gap:12px;margin-bottom:20px;flex-wrap:wrap}
.page-header h2{margin:0}</style>