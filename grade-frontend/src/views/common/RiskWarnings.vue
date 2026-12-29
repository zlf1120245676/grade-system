<template>
  <div class="page-container warning-page">
    <div class="summary-grid">
      <button
        v-for="card in summaryCards"
        :key="card.value"
        type="button"
        class="summary-card"
        :class="[card.tone, { active: query.level === card.level }]"
        @click="filterByLevel(card.level)"
      >
        <div>
          <div class="summary-value">{{ card.count }}</div>
          <div class="summary-label">{{ card.label }}</div>
        </div>
        <el-icon :size="24"><component :is="card.icon" /></el-icon>
      </button>
    </div>

    <el-card shadow="never">
      <div class="search-bar">
        <el-input
          v-model="query.keyword"
          placeholder="姓名/学号"
          clearable
          style="width:200px"
          @keyup.enter="handleSearch"
        />
        <template v-if="isAdmin">
          <el-select
            v-model="query.majorId"
            placeholder="专业"
            clearable
            style="width:190px"
            @change="onMajorChange"
          >
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
          <el-select v-model="query.classId" placeholder="班级" clearable style="width:170px">
            <el-option v-for="c in classOptions" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </template>
        <el-select v-model="query.level" placeholder="风险等级" clearable style="width:140px">
          <el-option label="高风险" value="HIGH" />
          <el-option label="中风险" value="MEDIUM" />
          <el-option label="低风险" value="LOW" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="RefreshLeft" @click="resetQuery">重置</el-button>
        <el-button type="success" :icon="Download" :loading="exporting" style="margin-left:auto" @click="exportCsv">
          导出CSV
        </el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="expand-detail">
              <p><span>预警原因：</span>{{ row.reasons }}</p>
              <p><span>涉及课程：</span>{{ row.riskCourses }}</p>
            </div>
          </template>
        </el-table-column>
        <el-table-column type="index" label="序号" width="56" align="center" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="80" />
        <el-table-column v-if="isAdmin" prop="majorName" label="专业" min-width="130" />
        <el-table-column prop="className" label="班级" width="112" />
        <el-table-column label="风险等级" width="92" align="center">
          <template #default="{ row }">
            <el-tag :type="levelTag(row.riskLevel)" effect="light">
              {{ row.riskLevelName || levelText(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgScore" label="平均分" width="78" align="center" />
        <el-table-column label="风险课程" width="82" align="center">
          <template #default="{ row }">
            <el-badge :value="row.riskCourseCount" :type="levelTag(row.riskLevel)" class="risk-badge" />
          </template>
        </el-table-column>
        <el-table-column label="关键指标" width="168" align="center">
          <template #default="{ row }">
            <span class="metric fail">不及格 {{ row.failCount }}</span>
            <span class="metric low">低分 {{ row.lowCount }}</span>
            <span class="metric drop">异常 {{ row.dropCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reasons" label="预警原因" min-width="190" show-overflow-tooltip />
      </el-table>

      <div class="pagination-bar">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]"
          @change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Download, RefreshLeft, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')
const basePath = isAdmin.value ? '/admin/warnings' : '/teacher/warnings'

const loading = ref(false)
const exporting = ref(false)
const list = ref([])
const total = ref(0)
const summary = ref({ total: 0, highCount: 0, mediumCount: 0, lowCount: 0 })
const majors = ref([])
const allClasses = ref([])

const query = reactive({
  page: 1,
  size: 10,
  keyword: '',
  majorId: null,
  classId: null,
  level: null
})

const classOptions = computed(() =>
  query.majorId ? allClasses.value.filter((c) => c.majorId === query.majorId) : allClasses.value
)

const summaryCards = computed(() => [
  { label: '预警学生总数', count: summary.value.total || 0, level: null, tone: 'blue', icon: 'Warning' },
  { label: '高风险', count: summary.value.highCount || 0, level: 'HIGH', tone: 'red', icon: 'CircleClose' },
  { label: '中风险', count: summary.value.mediumCount || 0, level: 'MEDIUM', tone: 'orange', icon: 'WarningFilled' },
  { label: '低风险', count: summary.value.lowCount || 0, level: 'LOW', tone: 'yellow', icon: 'InfoFilled' }
])

function levelText(level) {
  return { HIGH: '高风险', MEDIUM: '中风险', LOW: '低风险' }[level] || '待关注'
}

function levelTag(level) {
  return { HIGH: 'danger', MEDIUM: 'warning', LOW: 'info' }[level] || 'info'
}

function buildParams(includePage = true) {
  const params = {
    keyword: query.keyword || undefined,
    level: query.level || undefined
  }
  if (isAdmin.value) {
    params.majorId = query.majorId || undefined
    params.classId = query.classId || undefined
  } else {
    params.classId = query.classId || undefined
  }
  if (includePage) {
    params.page = query.page
    params.size = query.size
  }
  return params
}

async function loadData() {
  loading.value = true
  try {
    const res = await request.get(basePath, { params: buildParams() })
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

async function loadSummary() {
  const params = { keyword: query.keyword || undefined }
  if (isAdmin.value) {
    params.majorId = query.majorId || undefined
    params.classId = query.classId || undefined
  }
  const res = await request.get(`${basePath}/summary`, { params })
  summary.value = res.data
}

function handleSearch() {
  query.page = 1
  loadData()
  loadSummary()
}

function resetQuery() {
  Object.assign(query, {
    page: 1,
    keyword: '',
    majorId: null,
    classId: null,
    level: null
  })
  loadData()
  loadSummary()
}

function filterByLevel(level) {
  query.level = query.level === level ? null : level
  query.page = 1
  loadData()
}

function onMajorChange() {
  query.classId = null
  handleSearch()
}

async function exportCsv() {
  exporting.value = true
  try {
    const token = localStorage.getItem('grade_token')
    const search = new URLSearchParams()
    const params = buildParams(false)
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') search.append(key, value)
    })
    const response = await fetch(`/api${basePath}/export?${search.toString()}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    if (!response.ok) {
      let message = '导出失败'
      try {
        const body = await response.json()
        message = body.message || message
      } catch (_) {
        // 非 JSON 错误响应时使用默认提示
      }
      throw new Error(message)
    }
    const blob = await response.blob()
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    const date = new Date().toISOString().slice(0, 10)
    link.href = url
    link.download = `${isAdmin.value ? '全校' : '我的课程'}学业风险预警名单_${date}.csv`
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(url)
    ElMessage.success('CSV 已导出')
  } catch (err) {
    ElMessage.error(err.message || '导出失败')
  } finally {
    exporting.value = false
  }
}

onMounted(async () => {
  if (isAdmin.value) {
    const [m, c] = await Promise.all([
      request.get('/common/majors'),
      request.get('/common/classes')
    ])
    majors.value = m.data
    allClasses.value = c.data
  }
  loadData()
  loadSummary()
})
</script>

<style scoped>
.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.summary-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 20px;
  background: #fff;
  border: 1px solid #e8ebf0;
  border-radius: 12px;
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.summary-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 22px rgba(31, 45, 61, 0.08);
}

.summary-card.active {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.12);
}

.summary-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.summary-label {
  margin-top: 4px;
  color: #6b7280;
  font-size: 14px;
}

.summary-card.blue { color: #409eff; }
.summary-card.red { color: #e55757; }
.summary-card.orange { color: #d98a1f; }
.summary-card.yellow { color: #b8821f; }

.expand-detail {
  padding: 12px 20px;
  background: #fafbfc;
  line-height: 1.8;
  color: #4b5563;
}

.expand-detail p {
  margin: 0;
}

.expand-detail span {
  color: #1f2937;
  font-weight: 600;
}

.risk-badge {
  margin-top: 4px;
}

.metric {
  display: inline-block;
  margin: 0 4px;
  font-size: 12px;
  color: #6b7280;
}

.metric.fail {
  color: #e55757;
}

.metric.low {
  color: #d98a1f;
}

.metric.drop {
  color: #7c5cff;
}

@media (max-width: 768px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }
}
</style>
