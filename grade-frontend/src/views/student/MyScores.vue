<template>
  <div class="page-container">
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :xs="12" :sm="6" v-for="card in cards" :key="card.label">
        <div class="stat-card" :style="{ background: card.color, marginBottom: '12px' }">
          <div>
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <span style="font-weight:600">我的成绩单</span>
      </template>
      <el-table :data="records" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="semester" label="学期" width="130" />
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" />
        <el-table-column prop="credit" label="学分" width="80" align="center" />
        <el-table-column prop="teacherName" label="授课教师" width="110" />
        <el-table-column label="平时" width="80" align="center">
          <template #default="{ row }">{{ row.scoreStatus === 1 ? row.usualScore : '—' }}</template>
        </el-table-column>
        <el-table-column label="期末" width="80" align="center">
          <template #default="{ row }">{{ row.scoreStatus === 1 ? row.examScore : '—' }}</template>
        </el-table-column>
        <el-table-column label="总评" width="90" align="center">
          <template #default="{ row }">
            <span v-if="row.scoreStatus === 1" :style="{ fontWeight: 700, color: Number(row.totalScore) < 60 ? '#f56c6c' : '#303133' }">
              {{ row.totalScore }}
            </span>
            <el-tag v-else type="warning" size="small">待公布</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="80" align="center">
          <template #default="{ row }">{{ row.scoreStatus === 1 ? row.gradePoint : '—' }}</template>
        </el-table-column>
        <el-table-column label="等级" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.scoreStatus === 1" :type="levelType(row.gradeLevel)">{{ row.gradeLevel }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const loading = ref(false)
const records = ref([])
const summary = ref({})

const cards = ref([
  { label: '已出成绩课程', value: 0, color: 'linear-gradient(135deg,#36d1dc,#5b86e5)' },
  { label: '获得学分', value: 0, color: 'linear-gradient(135deg,#11998e,#38ef7d)' },
  { label: '平均分', value: 0, color: 'linear-gradient(135deg,#f7971e,#ffd200)' },
  { label: '平均绩点 GPA', value: 0, color: 'linear-gradient(135deg,#8e2de2,#4a00e0)' }
])

function levelType(level) {
  return { 优秀: 'success', 良好: '', 中等: 'warning', 及格: 'info', 不及格: 'danger' }[level] || ''
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await request.get('/student/scores')
    records.value = res.data.records
    summary.value = res.data.summary
    cards.value[0].value = res.data.summary.courseCount ?? 0
    cards.value[1].value = res.data.summary.earnedCredits ?? 0
    cards.value[2].value = res.data.summary.avgScore ?? 0
    cards.value[3].value = res.data.summary.gpa ?? 0
  } finally {
    loading.value = false
  }
})
</script>
