<template>
  <div class="login-page">
    <div class="login-card">
      <h2 class="title">高校课程作业提交与批改管理系统</h2>
      <p class="subtitle">Homework Submission & Grading System</p>
      
      <el-form ref="formRef" :model="form" :rules="rules" size="large" label-position="top">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码"
                    prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
          登 录
        </el-button>
      </el-form>

      <div class="footer-link">
        <a href="#" @click.prevent="openResetDialog">忘记密码？</a>
        <span>还没有账号？<router-link to="/register">立即注册</router-link></span>
      </div>
    </div>

    <!-- 密码重置弹窗 -->
    <el-dialog v-model="resetDialogVisible" title="重置密码" width="400px" destroy-on-close @closed="onResetClosed">
      <el-form ref="resetFormRef" :model="resetForm" :rules="resetRules" label-position="top" size="large">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="resetForm.username" placeholder="请输入需要重置密码的用户名" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="resetForm.newPassword" type="password" show-password placeholder="请输入新密码（6-32位）" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="resetForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetting" @click="handleResetPassword">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login, resetPassword } from '@/api'
import useUserStore from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '仅支持字母、数字、下划线', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' },
             { min: 6, max: 32, message: '密码长度6-32位', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await login(form)
    userStore.setUserInfo(res.data)
    ElMessage.success('登录成功，欢迎回来！')
    // 根据角色跳转首页
    if (userStore.isAdmin) router.push('/')
    else if (userStore.isTeacher) router.push('/teacher/courses')
    else router.push('/student/homeworks')
  } finally {
    loading.value = false
  }
}

// ========== 忘记密码 ==========

const resetDialogVisible = ref(false)
const resetting = ref(false)
const resetFormRef = ref(null)
const resetForm = reactive({ username: '', newPassword: '', confirmPassword: '' })

const validateResetConfirm = (rule, value, callback) => {
  if (value !== resetForm.newPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const resetRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度6-32位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateResetConfirm, trigger: 'blur' }
  ]
}

function openResetDialog() {
  resetForm.username = ''
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  resetDialogVisible.value = true
}

function onResetClosed() {
  resetFormRef.value?.resetFields()
}

async function handleResetPassword() {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) return
  resetting.value = true
  try {
    await resetPassword(resetForm)
    ElMessage.success('密码重置成功，请使用新密码登录')
    resetDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e.message || '重置失败')
  } finally {
    resetting.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 420px; padding: 40px; background: #fff; border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0,0,0,.15);
}
.title { text-align: center; margin-bottom: 4px; color: #303133; font-size: 22px; }
.subtitle { text-align: center; color: #909399; margin-bottom: 30px; font-size: 13px; }
.login-btn { width: 100%; letter-spacing: 6px; }
.footer-link { text-align: center; margin-top: 20px; color: #909399; font-size: 14px;
  display: flex; justify-content: center; gap: 24px; }
.footer-link a { color: #409eff; text-decoration: none; }
</style>
