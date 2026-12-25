<template>
  <div>
    <div class="page-header"><h2>用户管理</h2></div>

    <el-table :data="users" stripe v-loading="loading" empty-text="暂无用户数据">
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column prop="studentNo" label="学号" width="110">
        <template #default="{ row }">{{ row.studentNo || '--' }}</template>
      </el-table-column>
      <el-table-column label="角色" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="{0:'danger',1:'warning',2:''}[row.role]" size="small">
            {{ {0:'管理员',1:'教师',2:'学生'}[row.role] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="性别" width="70" align="center">
        <template #default="{ row }">{{ {0:'-',1:'男',2:'女'}[row.gender]||'-' }}</template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status===1?'success':'danger'" size="small">
            {{ row.status===1?'正常':'禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" width="170">
        <template #default="{ row }">{{ formatTime(row.lastLoginTime) || '--' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center">
        <template #default="{ row }">
          <el-select v-if="row.role !== 0" :model-value="row.role"
                     size="small" style="width:80px"
                     @change="(val) => handleRoleChange(row, val)">
            <el-option :value="1" label="教师" />
            <el-option :value="2" label="学生" />
          </el-select>
          <el-button
            v-if="row.role !== 0"
            :type="row.status===1?'danger':'success'"
            size="small"
            @click="toggleStatus(row)"
            style="margin-left:4px"
          >
            {{ row.status===1?'禁用':'启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, updateUserStatus, updateUserRole } from '@/api'

const loading = ref(false)
const users = ref([])

onMounted(async () => {
  await loadUsers()
})

async function loadUsers() {
  loading.value = true
  try {
    const res = await getUserList()
    users.value = res.data || []
  } catch (e) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户「${row.realName}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`${action}成功`)
    await loadUsers()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(`${action}失败`)
    }
  }
}

async function handleRoleChange(row, newRole) {
  const roleText = newRole === 1 ? '教师' : '学生'
  try {
    await ElMessageBox.confirm(`确定将「${row.realName}」的角色改为「${roleText}」吗？`, '修改角色', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateUserRole(row.id, newRole)
    ElMessage.success('角色已修改')
    await loadUsers()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('修改失败')
    }
  }
}

function formatTime(t){return t?new Date(t).toLocaleString('zh-CN').replace(/\//g,'-'):''}
</script>

<style scoped>.page-header{margin-bottom:20px}</style>
