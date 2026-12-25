<template>
  <div>
    <div class="page-header">
      <h2>课程管理</h2>
      <el-button type="primary" icon="Plus" @click="openDialog()">新建课程</el-button>
    </div>

    <el-table :data="courses" stripe v-loading="loading" empty-text="暂无课程数据">
      <el-table-column prop="courseName" label="课程名称" min-width="160" />
      <el-table-column property="courseCode" label="课程编号" width="120" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="teacherName" label="任课教师" width="100" />
      <el-table-column prop="studentCount" label="学生数" width="80" align="center">
        <template #default="{ row }">{{ row.studentCount || 0 }} 人</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status===1 ? 'success':'info'" size="small">
            {{ row.status===1?'进行中':'已结课' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small"
            @click="$router.push(`/teacher/homeworks/${row.id}`)">作业</el-button>
          <el-button type="success" link size="small" @click="openStudentDialog(row)">学生</el-button>
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑课程' : '新建课程'" width="540px"
                destroy-on-close @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="如：Java程序设计" maxlength="50" />
        </el-form-item>
        <el-form-item label="课程编号" prop="courseCode">
          <el-input v-model="form.courseCode" placeholder="如：CS301" maxlength="20" />
        </el-form-item>
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="如：软件工程2301班" maxlength="50" />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="form.semester" placeholder="如：2025-2026-2" maxlength="30" />
        </el-form-item>
        <el-form-item v-if="userStore.isAdmin" label="任课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="选择任课教师" style="width:100%">
            <el-option v-for="t in teacherList" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 学生管理弹窗 -->
    <el-dialog v-model="studentDialogVisible" :title="`学生管理 - ${studentCourse?.courseName || ''}`"
               width="600px" destroy-on-close @closed="resetStudentDialog">
      <!-- 已选学生列表 -->
      <el-card header="已选学生" style="margin-bottom:16px" shadow="never">
        <el-table :data="enrolledStudents" stripe size="small" empty-text="暂无学生" max-height="240">
          <el-table-column prop="studentNo" label="学号" width="110" />
          <el-table-column prop="realName" label="姓名" width="100" />
          <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row }">
              <el-button type="danger" link size="small" @click="handleRemoveStudent(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 添加学生 -->
      <el-card header="添加学生" shadow="never" style="margin-bottom:16px">
        <el-select v-model="selectedStudentId" placeholder="选择要添加的学生" filterable
                   style="width:260px;margin-right:10px"
                   :disabled="!availableStudents.length"
                   :no-data-text="'没有可选学生'">
          <el-option v-for="s in availableStudents" :key="s.id"
                     :label="`${s.studentNo || '--'} ${s.realName}`"
                     :value="s.id" />
        </el-select>
        <el-button type="primary" @click="handleAddStudent"
                   :disabled="!selectedStudentId" :loading="adding">添加</el-button>
      </el-card>

      <!-- 退课审批 -->
      <el-card v-if="pendingWithdraws.length" header="退课审批" shadow="never">
        <el-table :data="pendingWithdraws" stripe size="small" empty-text="暂无待审批的退课申请" max-height="200">
          <el-table-column prop="studentNo" label="学号" width="110" />
          <el-table-column prop="studentName" label="姓名" width="100" />
          <el-table-column prop="reason" label="申请理由" min-width="160" show-overflow-tooltip>
            <template #default="{ row }">{{ row.reason || '无' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center">
            <template #default="{ row }">
              <el-button type="success" link size="small" @click="handleReviewWithdraw(row, 1)">同意</el-button>
              <el-button type="danger" link size="small" @click="handleReviewWithdraw(row, 2)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyCourses, createCourse, updateCourse, deleteCourse,
         getCourseStudents, getAvailableStudents,
         addStudentToCourse, removeStudentFromCourse,
         getTeacherList, getPendingWithdrawsByCourse, reviewWithdraw } from '@/api'
import useUserStore from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)
const courses = ref([])
const formRef = ref(null)

// 学生管理相关状态
const studentDialogVisible = ref(false)
const studentCourse = ref(null)
const enrolledStudents = ref([])
const availableStudents = ref([])
const selectedStudentId = ref(null)
const adding = ref(false)
const pendingWithdraws = ref([])

const teacherList = ref([])

const form = reactive({
  courseName: '', courseCode: '', className: '', semester: '', description: '',
  teacherId: null
})
const rules = {
  courseName: [
    { required: true, message: '请输入课程名称', trigger: 'blur' },
    { min: 2, max: 50, message: '课程名称长度2-50位', trigger: 'blur' }
  ],
  courseCode: [
    { required: true, message: '请输入课程编号', trigger: 'blur' },
    { max: 20, message: '课程编号不超过20位', trigger: 'blur' }
  ],
  className: [
    { required: true, message: '请输入班级名称', trigger: 'blur' },
    { max: 50, message: '班级名称不超过50位', trigger: 'blur' }
  ],
  semester: [
    { required: true, message: '请输入学期', trigger: 'blur' },
    { max: 30, message: '学期不超过30位', trigger: 'blur' }
  ],
  teacherId: [{ required: true, message: '请选择任课教师', trigger: 'change' }],
  description: [{ max: 500, message: '描述不超过500字', trigger: 'blur' }]
}

onMounted(async () => {
  loading.value = true
  try {
    courses.value = (await getMyCourses()).data || []
    if (userStore.isAdmin) {
      const res = await getTeacherList()
      teacherList.value = res.data || []
    }
  } finally { loading.value = false }
})

function openDialog(row) {
  editId.value = row?.id || null
  if (row) Object.assign(form, { courseName:row.courseName, courseCode:row.courseCode,
    className:row.className, semester:row.semester, description:row.description, teacherId:row.teacherId })
  else resetForm()
  dialogVisible.value = true
}

function resetForm() {
  form.courseName='';form.courseCode='';form.className='';form.semester='';form.description='';form.teacherId=null
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(()=>false)
  if (!valid) return
  submitting.value=true
  try {
    const data = { ...form }
    if (editId.value) {
      await updateCourse(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      await createCourse(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value=false
    courses.value=(await getMyCourses()).data||[]
  } finally{submitting.value=false}
}

async function handleDelete(row){
  await ElMessageBox.confirm(`确定删除「${row.courseName}」？此操作不可恢复！`, '警告',
    {type:'error',confirmButtonText:'确定删除',cancelButtonText:'取消'})
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  courses.value=courses.value.filter(c=>c.id!==row.id)
}

// ========== 学生管理 ==========

async function openStudentDialog(row) {
  studentCourse.value = row
  studentDialogVisible.value = true
  await loadCourseStudents(row.id)
}

async function loadCourseStudents(courseId) {
  try {
    const [enrolledRes, availableRes, withdrawRes] = await Promise.all([
      getCourseStudents(courseId),
      getAvailableStudents(courseId),
      getPendingWithdrawsByCourse(courseId).catch(() => ({ data: [] }))
    ])
    enrolledStudents.value = enrolledRes.data || []
    availableStudents.value = availableRes.data || []
    pendingWithdraws.value = withdrawRes.data || []
    selectedStudentId.value = null
  } catch (e) {
    ElMessage.error('加载学生列表失败')
  }
}

async function handleAddStudent() {
  if (!selectedStudentId.value) return
  adding.value = true
  try {
    await addStudentToCourse(studentCourse.value.id, selectedStudentId.value)
    ElMessage.success('添加成功')
    // 刷新课程列表和学生列表
    courses.value = (await getMyCourses()).data || []
    await loadCourseStudents(studentCourse.value.id)
  } catch (e) {
    ElMessage.error(e.message || '添加失败')
  } finally {
    adding.value = false
  }
}

async function handleRemoveStudent(row) {
  try {
    await ElMessageBox.confirm(`确定将「${row.realName}(${row.studentNo})」从本课程移除？`, '确认移除', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await removeStudentFromCourse(studentCourse.value.id, row.id)
    ElMessage.success('已移除')
    courses.value = (await getMyCourses()).data || []
    await loadCourseStudents(studentCourse.value.id)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('移除失败')
  }
}

async function handleReviewWithdraw(row, status) {
  const action = status === 1 ? '同意' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${action}「${row.studentName}(${row.studentNo})」的退课申请？`, '确认审批', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await reviewWithdraw({ requestId: row.id, status, comment: '' })
    ElMessage.success(status === 1 ? '已同意退课，该学生已从课程中移除' : '已拒绝退课申请')
    courses.value = (await getMyCourses()).data || []
    await loadCourseStudents(studentCourse.value.id)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

function resetStudentDialog() {
  studentCourse.value = null
  enrolledStudents.value = []
  availableStudents.value = []
  pendingWithdraws.value = []
  selectedStudentId.value = null
}
</script>

<style scoped>.page-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:20px}</style>