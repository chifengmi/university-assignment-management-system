import request from '@/utils/request'

// ========== 认证相关 ==========
export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', data)
}

export function getUserInfo() {
  return request.get('/auth/info')
}

export function resetPassword(data) {
  return request.post('/auth/reset-password', data)
}

// ========== 课程管理 ==========
export function getCourseList() {
  return request.get('/course/list')
}

export function getMyCourses() {
  return request.get('/course/my')
}

export function getCourseDetail(id) {
  return request.get(`/course/${id}`)
}

export function createCourse(data) {
  return request.post('/course', data)
}

export function updateCourse(id, data) {
  return request.put(`/course/${id}`, data)
}

export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}

// ========== 作业管理 ==========
export function getHomeworkDetail(id) {
  return request.get(`/homework/${id}`)
}

export function getHomeworkByCourse(courseId) {
  return request.get(`/homework/course/${courseId}`)
}

export function getMyHomeworks() {
  return request.get('/homework/my')
}

/** 学生可见的已发布作业列表 */
export function getStudentHomeworks() {
  return request.get('/homework/student/list')
}

export function createHomework(data) {
  return request.post('/homework', data)
}

export function updateHomework(id, data) {
  return request.put(`/homework/${id}`, data)
}

export function publishHomework(id) {
  return request.put(`/homework/${id}/publish`)
}

export function closeHomework(id) {
  return request.put(`/homework/${id}/close`)
}

export function archiveHomework(id) {
  return request.put(`/homework/${id}/archive`)
}

export function restoreHomework(id) {
  return request.put(`/homework/${id}/restore`)
}

// ========== 提交记录 ==========
/** 学生提交作业（支持文件上传，发送FormData） */
export function submitHomework(formData) {
  return request.post('/submission/submit', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getSubmissionsByHomework(homeworkId) {
  return request.get(`/submission/homework/${homeworkId}`)
}

export function getMySubmissions() {
  return request.get('/submission/my')
}

export function getSubmissionDetail(id) {
  return request.get(`/submission/${id}`)
}

// ========== 成绩与统计 ==========
export function gradeSubmission(data) {
  return request.post('/grade/grade', data)
}

export function getGradesByHomework(homeworkId) {
  return request.get(`/grade/homework/${homeworkId}`)
}

export function getMyGrades() {
  return request.get('/grade/my')
}

// 统计接口
export function getCourseStats(courseId = null) {
  return request.get('/grade/stats/course', { params: courseId ? { courseId } : {} })
}

export function getHomeworkStats(courseId = null) {
  return request.get('/grade/stats/homework', { params: courseId ? { courseId } : {} })
}

export function getStudentScoreSummary() {
  return request.get('/grade/stats/student')
}

export function getClassRanking(courseId = null) {
  return request.get('/grade/stats/ranking', { params: courseId ? { courseId } : {} })
}

export function getTeacherWorkload() {
  return request.get('/grade/stats/workload')
}

// ========== 管理员用户管理 ==========
export function getUserList() {
  return request.get('/admin/users')
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, { status })
}

export function updateUserRole(id, role) {
  return request.put(`/admin/users/${id}/role`, { role })
}

// ========== 课程学生管理（管理员） ==========
export function getCourseStudents(courseId) {
  return request.get(`/admin/courses/${courseId}/students`)
}

export function getAvailableStudents(courseId) {
  return request.get(`/admin/courses/${courseId}/available-students`)
}

export function addStudentToCourse(courseId, studentId) {
  return request.post(`/admin/courses/${courseId}/students/${studentId}`)
}

export function removeStudentFromCourse(courseId, studentId) {
  return request.delete(`/admin/courses/${courseId}/students/${studentId}`)
}

export function getTeacherList() {
  return request.get('/admin/teachers')
}

// ========== 学生选课 ==========
export function getEnrollableCourses() {
  return request.get('/course/enrollable')
}

export function enrollCourse(courseId) {
  return request.post(`/course/${courseId}/enroll`)
}

export function withdrawCourse(courseId) {
  return request.delete(`/course/${courseId}/withdraw`)
}

// ========== 成绩详情 ==========
export function getGradeMatrix(courseId) {
  return request.get('/grade/matrix', { params: { courseId } })
}

// ========== 公告管理 ==========
export function getAnnouncements(courseId) {
  return request.get(`/announcement/course/${courseId}`)
}

export function publishAnnouncement(data) {
  return request.post('/announcement', data)
}

export function deleteAnnouncement(id) {
  return request.delete(`/announcement/${id}`)
}

// ========== 文件/Excel ==========
export function importStudentsExcel(courseId, formData) {
  return request.post(`/admin/courses/${courseId}/import-students`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ========== 退课申请 ==========
export function applyWithdraw(data) {
  return request.post('/withdraw/apply', data)
}

export function reviewWithdraw(data) {
  return request.put('/withdraw/review', data)
}

export function getMyWithdrawRequests() {
  return request.get('/withdraw/my')
}

export function getPendingWithdrawsByCourse(courseId) {
  return request.get(`/withdraw/pending/course/${courseId}`)
}

export function getAllPendingWithdraws() {
  return request.get('/withdraw/pending/all')
}
