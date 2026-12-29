<template>
  <div class="page-container">
    <div class="card-row">
      <div class="card-col" v-for="card in cards" :key="card.label">
        <div class="stat-card" :style="{ background: card.color }">
          <div>
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
          <el-icon size="34" opacity="0.55"><component :is="card.icon" /></el-icon>
        </div>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <el-card shadow="never" header="各专业学生人数">
          <div ref="majorChart" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="never" header="全校成绩分段分布（已提交课程）">
          <div ref="scoreChart" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top:16px" header="各班级平均分对比">
      <div ref="classChart" class="chart-box"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

const overview = ref({})
const majorChart = ref()
const scoreChart = ref()
const classChart = ref()
let charts = []

const cards = ref([
  { label: '学生总数', value: 0, icon: 'User', color: 'linear-gradient(135deg,#36d1dc,#5b86e5)' },
  { label: '教师总数', value: 0, icon: 'Avatar', color: 'linear-gradient(135deg,#f7971e,#ffd200)' },
  { label: '课程总数', value: 0, icon: 'Reading', color: 'linear-gradient(135deg,#11998e,#38ef7d)' },
  { label: '开课班数', value: 0, icon: 'Calendar', color: 'linear-gradient(135deg,#8e2de2,#4a00e0)' },
  { label: '成绩记录', value: 0, icon: 'Document', color: 'linear-gradient(135deg,#eb3349,#f45c43)' }
])

function renderPie(data) {
  const chart = echarts.init(majorChart.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie', radius: ['42%', '68%'],
      data: data.map((d) => ({ name: d.name, value: Number(d.value) })),
      label: { formatter: '{b}: {c}人' }
    }]
  })
  charts.push(chart)
}

function renderScore(data) {
  const chart = echarts.init(scoreChart.value)
  const names = ['优秀(90+)', '良好(80-89)', '中等(70-79)', '及格(60-69)', '不及格(<60)']
  const vals = ['excellent', 'good', 'medium', 'pass', 'fail'].map((k) => Number(data[k] || 0))
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: names, axisLabel: { interval: 0, fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar', data: vals, barWidth: '48%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409eff' }, { offset: 1, color: '#79bbff' }
        ]),
        borderRadius: [6, 6, 0, 0]
      },
      label: { show: true, position: 'top' }
    }]
  })
  charts.push(chart)
}

function renderClass(data) {
  const chart = echarts.init(classChart.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 30, top: 30, bottom: 60 },
    xAxis: { type: 'category', data: data.map((d) => d.className), axisLabel: { rotate: 25 } },
    yAxis: { type: 'value', min: 60, max: 90 },
    series: [{
      type: 'bar', data: data.map((d) => Number(d.avgScore)), barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#11998e' }, { offset: 1, color: '#38ef7d' }
        ]),
        borderRadius: [6, 6, 0, 0]
      },
      label: { show: true, position: 'top', formatter: '{c}' }
    }]
  })
  charts.push(chart)
}

function resizeAll() {
  charts.forEach((c) => c.resize())
}

onMounted(async () => {
  const [o, m, s, c] = await Promise.all([
    request.get('/admin/stats/overview'),
    request.get('/admin/stats/major-distribution'),
    request.get('/admin/stats/score-distribution'),
    request.get('/admin/stats/class-average')
  ])
  overview.value = o.data
  cards.value[0].value = o.data.studentCount
  cards.value[1].value = o.data.teacherCount
  cards.value[2].value = o.data.courseCount
  cards.value[3].value = o.data.teachingCount
  cards.value[4].value = o.data.enrollmentCount
  await nextTick()
  renderPie(m.data)
  renderScore(s.data)
  renderClass(c.data)
  window.addEventListener('resize', resizeAll)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeAll)
  charts.forEach((c) => c.dispose())
})
</script>

<style scoped>
.card-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 4px;
}
.card-col {
  flex: 1 1 180px;
  min-width: 180px;
}
</style>
