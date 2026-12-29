<template>
  <div class="page-container dashboard-page">
    <div class="stat-grid">
      <button
        v-for="card in cards"
        :key="card.label"
        type="button"
        class="stat-card"
        @click="goPage(card.path)"
      >
        <div class="stat-main">
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-hint">
            查看详情
            <el-icon size="13"><ArrowRight /></el-icon>
          </div>
        </div>
        <div class="stat-icon" :class="`tone-${card.tone}`">
          <el-icon :size="23"><component :is="card.icon" /></el-icon>
        </div>
      </button>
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

    <el-card shadow="never" class="class-chart-card" header="各班级平均分对比">
      <div ref="classChart" class="chart-box"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import request from '../../utils/request'

const router = useRouter()
const overview = ref({})
const majorChart = ref()
const scoreChart = ref()
const classChart = ref()
let charts = []

const cards = ref([
  { label: '学生总数', value: 0, icon: 'User', tone: 'blue', path: '/admin/students' },
  { label: '教师总数', value: 0, icon: 'Avatar', tone: 'green', path: '/admin/teachers' },
  { label: '课程总数', value: 0, icon: 'Reading', tone: 'orange', path: '/admin/courses' },
  { label: '开课班数', value: 0, icon: 'Calendar', tone: 'purple', path: '/admin/teachings' },
  { label: '成绩记录', value: 0, icon: 'Document', tone: 'red', path: '/admin/teachings' }
])

function goPage(path) {
  router.push(path)
}

const axisStyle = {
  axisLine: { lineStyle: { color: '#dcdfe6' } },
  axisLabel: { color: '#606266' },
  splitLine: { lineStyle: { color: '#eef0f4' } }
}

function renderMajor(data) {
  const chart = echarts.init(majorChart.value)
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => `${params[0].name}：${params[0].value}人`
    },
    grid: { left: 16, right: 52, top: 18, bottom: 24, containLabel: true },
    xAxis: {
      type: 'value',
      minInterval: 1,
      ...axisStyle
    },
    yAxis: {
      type: 'category',
      data: data.map((d) => d.name),
      axisTick: { show: false },
      axisLine: axisStyle.axisLine,
      axisLabel: axisStyle.axisLabel
    },
    series: [{
      type: 'bar',
      data: data.map((d) => Number(d.value)),
      barWidth: 18,
      itemStyle: {
        color: '#409eff',
        borderRadius: [0, 4, 4, 0]
      },
      label: {
        show: true,
        position: 'right',
        color: '#606266',
        formatter: '{c}人'
      }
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
    grid: { left: 44, right: 24, top: 28, bottom: 56 },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { interval: 0, fontSize: 11, color: '#606266' },
      axisLine: axisStyle.axisLine,
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      ...axisStyle
    },
    series: [{
      type: 'bar',
      data: vals,
      barWidth: '46%',
      itemStyle: {
        color: '#409eff',
        borderRadius: [4, 4, 0, 0]
      },
      label: { show: true, position: 'top', color: '#606266' }
    }]
  })
  charts.push(chart)
}

function renderClass(data) {
  const chart = echarts.init(classChart.value)
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const item = params[0]
        return `${item.axisValue}<br/>平均分：${Number(item.value).toFixed(1)}`
      }
    },
    grid: { left: 64, right: 36, top: 42, bottom: 68 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.map((d) => d.className),
      axisLabel: {
        rotate: 25,
        margin: 14,
        color: '#606266',
        align: 'right',
        hideOverlap: false
      },
      axisLine: axisStyle.axisLine,
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      scale: true,
      ...axisStyle
    },
    series: [{
      name: '班级平均分',
      type: 'line',
      smooth: false,
      symbol: 'circle',
      symbolSize: 8,
      data: data.map((d) => Number(d.avgScore)),
      lineStyle: { width: 2.5, color: '#409eff' },
      itemStyle: { color: '#409eff', borderColor: '#fff', borderWidth: 2 },
      areaStyle: { color: 'rgba(64, 158, 255, 0.08)' },
      label: {
        show: true,
        position: 'top',
        color: '#606266',
        formatter: ({ value }) => Number(value).toFixed(1)
      }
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
  renderMajor(m.data)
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
.dashboard-page {
  --card-border: #e8ebf0;
  --text-main: #1f2937;
  --text-secondary: #6b7280;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.stat-card {
  width: 100%;
  padding: 18px 20px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  background: #fff;
  border: 1px solid var(--card-border);
  border-radius: 12px;
  color: var(--text-main);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.stat-card:hover {
  border-color: #b9d6ff;
  box-shadow: 0 8px 22px rgba(31, 45, 61, 0.08);
  transform: translateY(-2px);
}

.stat-card:focus-visible {
  outline: 2px solid #409eff;
  outline-offset: 2px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--text-main);
}

.stat-label {
  margin-top: 4px;
  font-size: 14px;
  color: var(--text-secondary);
}

.stat-hint {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-top: 12px;
  font-size: 12px;
  color: #9aa4b2;
  transition: color 0.18s ease;
}

.stat-card:hover .stat-hint,
.stat-card:focus-visible .stat-hint {
  color: #409eff;
}

.stat-icon {
  width: 42px;
  height: 42px;
  flex: 0 0 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
}

.tone-blue {
  color: #409eff;
  background: #ecf5ff;
}

.tone-green {
  color: #2ba471;
  background: #eaf7f0;
}

.tone-orange {
  color: #d98a1f;
  background: #fdf4e6;
}

.tone-purple {
  color: #7c5cff;
  background: #f1edff;
}

.tone-red {
  color: #e55757;
  background: #fdeeee;
}

.class-chart-card {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .stat-card {
    padding: 14px;
  }

  .stat-value {
    font-size: 24px;
  }

  .stat-icon {
    width: 36px;
    height: 36px;
    flex-basis: 36px;
  }
}
</style>
