import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户状态管理
 * 管理: 登录信息、Token存储、角色判断
 */
const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  // role: 0-管理员, 1-教师, 2-学生
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  /** 是否已登录 */
  const isLoggedIn = computed(() => !!token.value)
  /** 是否管理员 */
  const isAdmin = computed(() => userInfo.value.role === 0)
  /** 是否教师 */
  const isTeacher = computed(() => userInfo.value.role === 1)
  /** 是否学生 */
  const isStudent = computed(() => userInfo.value.role === 2)

  /** 设置登录信息 */
  function setUserInfo(data) {
    token.value = data.token
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      role: data.role,
      avatar: data.avatar
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  /** 清除登录信息（登出） */
  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token, userInfo, isLoggedIn,
    isAdmin, isTeacher, isStudent,
    setUserInfo, logout
  }
})

export default useUserStore
