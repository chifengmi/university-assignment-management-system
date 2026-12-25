<template>
  <div>
    <div class="page-header"><h2>我的提交记录</h2></div>
    <el-table :data="submissions" stripe v-loading="loading" empty-text="暂无提交记录">
      <el-table-column prop="homeworkTitle" label="作业名称" min-width="180" show-overflow-tooltip />
      <el-table-column property="courseName" label="所属课程" width="140" />
      <el-table-column label="提交时间" width="170">
        <template #default="{ row }">{{ formatTime(row.submitTime) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status===2 ? 'success':'warning'" size="small">
            {{ row.status === 2 ? '已批改' : '待批改' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="内容预览" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">{{ row.content?.substring(0,80) || '(无)' }}</template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMySubmissions } from '@/api'

const loading = ref(false)
const submissions = ref([])

onMounted(async () => {
  loading.value = true
  try { submissions.value = (await getMySubmissions()).data || [] }
  finally { loading.value = false }
})

function formatTime(t) { return t ? new Date(t).toLocaleString('zh-CN').replace(/\//g,'-') : '' }
</script>
<style scoped>
.page-header{margin-bottom:20px}
</style>
