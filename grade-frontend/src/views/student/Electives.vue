<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <span style="font-weight:600">公选课选课（{{ semester }}）</span>
      </template>
      <el-alert type="info" :closable="false" style="margin-bottom:14px"
        title="以下为跨班公选课，可自主选课或退课；班级统一排课由教务自动加入，无需在此选择。成绩提交后不可退课。" />
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" />
        <el-table-column prop="teacherName" label="授课教师" width="110" />
        <el-table-column prop="credit" label="学分" width="80" align="center" />
        <el-table-column prop="scheduleTime" label="上课时间" width="150" />
        <el-table-column prop="classroom" label="教室" width="110" />
        <el-table-column label="选课人数" width="110" align="center">
          <template #default="{ row }">
            <span :style="{ color: row.enrolledCount >= row.capacity ? '#f56c6c' : '#303133' }">
              {{ row.enrolledCount }}/{{ row.capacity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="Number(row.selected) > 0" type="success">已选</el-tag>
            <el-tag v-else type="info">未选</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="Number(row.selected) === 0" type="primary" size="small"
              :disabled="row.enrolledCount >= row.capacity" @click="select(row)">
              选课
            </el-button>
            <el-button v-else type="danger" size="small" plain @click="drop(row)">退课</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const semester = '2026-2027-1'
const loading = ref(false)
const list = ref([])

async function load() {
  loading.value = true
  try {
    list.value = (await request.get('/student/electives')).data
  } finally {
    loading.value = false
  }
}
async function select(row) {
  await request.post(`/student/select/${row.id}`)
  ElMessage.success('选课成功')
  load()
}
async function drop(row) {
  await ElMessageBox.confirm(`确定退选「${row.courseName}」吗？`, '提示', { type: 'warning' })
  await request.delete(`/student/drop/${row.id}`)
  ElMessage.success('已退课')
  load()
}
onMounted(load)
</script>
