<template>
  <el-container class="layout-container">
    <!-- 侧边导航栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <h3 v-show="!isCollapse">作业管理系统</h3>
        <h3 v-show="isCollapse">作业</h3>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <!-- 通用菜单 -->
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon><span>仪表盘</span>
        </el-menu-item>

        <!-- 学生菜单 -->
        <template v-if="userStore.isStudent">
          <el-menu-item index="/student/homeworks">
            <el-icon><Document /></el-icon><span>我的作业</span>
          </el-menu-item>
          <el-menu-item index="/student/submissions">
            <el-icon><Upload /></el-icon><span>我的提交</span>
          </el-menu-item>
          <el-menu-item index="/student/scores">
            <el-icon><Trophy /></el-icon><span>我的成绩</span>
          </el-menu-item>
          <el-menu-item index="/student/enroll">
            <el-icon><Plus /></el-icon><span>选课中心</span>
          </el-menu-item>
        </template>

        <!-- 教师/管理员菜单 -->
        <template v-if="userStore.isTeacher || userStore.isAdmin">
          <el-sub-menu index="teach-manage">
            <template #title><el-icon><Notebook /></el-icon><span>教学管理</span></template>
            <el-menu-item index="/teacher/courses">课程管理</el-menu-item>
            <el-menu-item index="/teacher/homeworks">作业管理</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/teacher/stats">
            <el-icon><PieChart /></el-icon><span>成绩统计</span>
          </el-menu-item>
          <el-menu-item index="/teacher/matrix">
            <el-icon><Grid /></el-icon><span>成绩详情</span>
          </el-menu-item>
        </template>

        <!-- 管理员专属 -->
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon><span>用户管理</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag :type="roleTagType" size="small" style="margin-right:12px">{{ roleText }}</el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo.avatar" style="margin-right:8px">
                {{ (userStore.userInfo.realName || '用').charAt(0) }}
              </el-avatar>
              {{ userStore.userInfo.realName || '用户' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>账号: {{ userStore.userInfo.username }}</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from '@/store/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const roleText = computed(() =>
  ({ 0: '管理员', 1: '教师', 2: '学生' }[userStore.userInfo.role] || '未知')
)
const roleTagType = computed(() =>
  ({ 0: 'danger', 1: 'warning', 2: '' }[userStore.userInfo.role] || 'info')
)

function handleCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout-container { height: 100vh; }
.aside {
  background-color: #304156;
  transition: width .3s;
  overflow-x: hidden;
}
.logo {
  height: 60px; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 16px; border-bottom: 1px solid rgba(255,255,255,.1);
  white-space: nowrap; overflow: hidden;
}
.el-menu { border-right: none !important; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,.08); z-index: 10; padding: 0 20px;
  background: #fff; height: 60px;
}
.collapse-btn { font-size: 20px; cursor: pointer; margin-right: 16px; }
.user-info { cursor: pointer; display: flex; align-items: center; }
.main-content {
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
}
</style>
