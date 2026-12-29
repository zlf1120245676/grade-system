<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <span style="font-weight:600">我的授课（{{ semester }}）</span>
      </template>
      <el-table :data="courses" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="courseName" label="课程" min-width="190" />
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column label="上课班级" width="150">
          <template #default="{ row }">{{ row.className || '跨班公选课' }}</template>
        </el-table-column>
        <el-table-column prop="scheduleTime" label="时间" width="150" />
        <el-table-column prop="classroom" label="教室" width="110" />
        <el-table-column label="人数" width="90" align="center">
          <template #default="{ row }">{{ row.enrolledCount }}人</template>
        </el-table-column>
        <el-table-column label="成绩状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.scoreStatus === 1 ? 'success' : 'warning'">
              {{ row.scoreStatus === 1 ? '已提交' : '待录入' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEntry(row)">
              {{ row.scoreStatus === 1 ? '查看成绩' : '录入成绩' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-drawer v-model="drawerVisible" size="72%" :title="entryTitle">
      <div style="margin-bottom:14px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px">
        <el-space>
          <el-tag>平时占比 {{ current.usualWeight }}%</el-tag>
          <el-tag>期末占比 {{ current.examWeight }}%</el-tag>
          <el-tag type="info">共 {{ rows.length }} 名学生</el-tag>
        </el-space>
        <div v-if="current.scoreStatus !== 1">
          <el-button @click="save(false)">保存草稿</el-button>
          <el-button type="primary" @click="save(true)">提交并锁定</el-button>
        </div>
      </div>

      <el-table :data="rows" border max-height="56vh">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="studentNo" label="学号" width="150" />
        <el-table-column prop="studentName" label="姓名" width="120" />
        <el-table-column label="平时成绩" width="170">
          <template #default="{ row }">
            <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1"
              :disabled="locked" size="small" controls-position="right" style="width:140px" />
          </template>
        </el-table-column>
        <el-table-column label="期末成绩" width="170">
          <template #default="{ row }">
            <el-input-number v-model="row.examScore" :min="0" :max="100" :precision="1"
              :disabled="locked" size="small" controls-position="right" style="width:140px" />
          </template>
        </el-table-column>
        <el-table-column label="总评(自动)" width="110" align="center">
          <template #default="{ row }">
            <span :style="{ color: total(row) < 60 ? '#f56c6c' : '#303133', fontWeight: 600 }">
              {{ total(row) ?? '—' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="level(row)" :type="levelType(row)">{{ level(row) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-card v-if="locked" shadow="never" style="margin-top:18px">
        <template #header>成绩分布</template>
        <div ref="distChart" class="chart-box"></div>
      </el-card>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const semester = '2026-2027-1'
const loading = ref(false)
const courses = ref([])
const drawerVisible = ref(false)
const current = ref({})
const rows = ref([])
const distChart = ref()
let chart = null

const locked = computed(() => current.value.scoreStatus === 1)
const entryTitle = computed(() =>
  `${current.value.courseName || ''} - 成绩录入（${current.value.className || '公选课'}）`
)

function calcTotal(row) {
  if (row.usualScore == null || row.examScore == null) return null
  const t = Number(row.usualScore) * current.value.usualWeight / 100
    + Number(row.examScore) * current.value.examWeight / 100
  return Math.round(t * 10) / 10
}
function total(row) {
  // 已保存的以库中总评为准，编辑中实时计算
  if (!locked.value) return calcTotal(row)
  return row.totalScore != null ? Number(row.totalScore) : calcTotal(row)
}
function level(row) {
  const t = total(row)
  if (t == null) return ''
  if (t >= 90) return '优秀'
  if (t >= 80) return '良好'
  if (t >= 70) return '中等'
  if (t >= 60) return '及格'
  return '不及格'
}
function levelType(row) {
  const l = level(row)
  return { 优秀: 'success', 良好: '', 中等: 'warning', 及格: 'info', 不及格: 'danger' }[l] || ''
}

async function loadCourses() {
  loading.value = true
  try {
    courses.value = (await request.get('/teacher/teachings')).data
  } finally {
    loading.value = false
  }
}

async function openEntry(row) {
  current.value = row
  const res = await request.get(`/teacher/teachings/${row.id}/roster`)
  rows.value = res.data.students.map((s) => ({
    enrollmentId: s.enrollmentId,
    studentNo: s.studentNo,
    studentName: s.studentName,
    usualScore: s.usualScore != null ? Number(s.usualScore) : null,
    examScore: s.examScore != null ? Number(s.examScore) : null,
    totalScore: s.totalScore != null ? Number(s.totalScore) : null
  }))
  drawerVisible.value = true
  if (row.scoreStatus === 1) {
    await nextTick()
    renderDist(row.id)
  }
}

async function renderDist(id) {
  const d = (await request.get(`/teacher/teachings/${id}/distribution`)).data
  await nextTick()
  if (!distChart.value) return
  chart = echarts.init(distChart.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['优秀', '良好', '中等', '及格', '不及格'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar', barWidth: '46%',
      data: [d.excellent, d.good, d.medium, d.pass, d.fail].map((v) => Number(v || 0)),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#e6a23c' }, { offset: 1, color: '#f3d19e' }
        ]),
        borderRadius: [6, 6, 0, 0]
      },
      label: { show: true, position: 'top' }
    }]
  })
}

async function save(submit) {
  const items = rows.value
    .filter((r) => r.usualScore != null || r.examScore != null)
    .map((r) => ({
      enrollmentId: r.enrollmentId,
      usualScore: r.usualScore,
      examScore: r.examScore
    }))
  if (items.length === 0) {
    ElMessage.warning('请至少填写一名学生成绩')
    return
  }
  if (submit) {
    await ElMessageBox.confirm('提交后成绩将锁定，学生可查询总评与绩点。确认提交？', '提交确认', {
      type: 'warning', confirmButtonText: '确认提交'
    })
  }
  await request.post(`/teacher/teachings/${current.value.id}/scores`, { submit, items })
  ElMessage.success(submit ? '成绩已提交锁定' : '草稿已保存')
  drawerVisible.value = false
  loadCourses()
}

onBeforeUnmount(() => chart && chart.dispose())
loadCourses()
</script>
