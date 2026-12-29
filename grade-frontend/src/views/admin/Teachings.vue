<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="课程/教师/班级" clearable style="width:220px" @keyup.enter="loadData" />
        <el-input v-model="query.semester" placeholder="学期" style="width:160px" />
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button type="success" :icon="Plus" @click="openDialog()" style="margin-left:auto">新增开课</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="courseName" label="课程" min-width="180" />
        <el-table-column prop="teacherName" label="授课教师" width="110" />
        <el-table-column label="上课班级" width="140">
          <template #default="{ row }">{{ row.className || '跨班公选课' }}</template>
        </el-table-column>
        <el-table-column prop="semester" label="学期" width="130" />
        <el-table-column prop="scheduleTime" label="时间" width="140" />
        <el-table-column prop="classroom" label="教室" width="110" />
        <el-table-column label="人数" width="90" align="center">
          <template #default="{ row }">{{ row.enrolledCount }}/{{ row.capacity }}</template>
        </el-table-column>
        <el-table-column label="成绩状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.scoreStatus === 1 ? 'success' : 'info'">
              {{ row.scoreStatus === 1 ? '已提交' : '未提交' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="info" @click="viewRoster(row)">花名册</el-button>
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination background layout="total, sizes, prev, pager, next"
          :total="total" v-model:current-page="query.page" v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑开课安排' : '新增开课安排'" width="560px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" filterable style="width:100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseNo} ${c.courseName}`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师">
          <el-select v-model="form.teacherId" filterable style="width:100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.teacherNo} ${t.name}`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上课班级">
          <el-select v-model="form.classId" clearable placeholder="不选则为跨班公选课" style="width:100%">
            <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期"><el-input v-model="form.semester" /></el-form-item>
        <el-form-item label="上课时间"><el-input v-model="form.scheduleTime" placeholder="如 周一第1-2节" /></el-form-item>
        <el-form-item label="教室"><el-input v-model="form.classroom" /></el-form-item>
        <el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" :max="300" /></el-form-item>
        <el-form-item label="成绩占比">
          平时 <el-input-number v-model="form.usualWeight" :min="0" :max="100" /> %
          &nbsp;期末 <el-input-number v-model="form.examWeight" :min="0" :max="100" /> %
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 花名册只读 -->
    <el-dialog v-model="rosterVisible" title="选课花名册" width="640px">
      <el-table :data="roster" border max-height="420">
        <el-table-column type="index" width="60" />
        <el-table-column prop="studentNo" label="学号" width="140" />
        <el-table-column prop="studentName" label="姓名" width="120" />
        <el-table-column prop="usualScore" label="平时" width="90" />
        <el-table-column prop="examScore" label="期末" width="90" />
        <el-table-column prop="totalScore" label="总评" width="90" />
        <el-table-column prop="gradeLevel" label="等级" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const courses = ref([])
const teachers = ref([])
const classes = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', semester: '2026-2027-1' })

const dialogVisible = ref(false)
const form = ref({})
const rosterVisible = ref(false)
const roster = ref([])

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/admin/teachings', { params: query })
    list.value = res.data.records
    total.value = Number(res.data.total)
  } finally {
    loading.value = false
  }
}
function openDialog(row) {
  form.value = row
    ? { ...row }
    : { courseId: null, teacherId: null, classId: null, semester: '2026-2027-1',
        classroom: '', scheduleTime: '', capacity: 60, usualWeight: 30, examWeight: 70 }
  dialogVisible.value = true
}
async function save() {
  const f = form.value
  if (!f.courseId || !f.teacherId) return ElMessage.warning('请选择课程和教师')
  if (f.usualWeight + f.examWeight !== 100) return ElMessage.warning('平时与期末占比之和必须为100%')
  if (f.id) await request.put('/admin/teachings', f)
  else await request.post('/admin/teachings', f)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除「${row.courseName}」开课记录吗？其选课记录将一并删除。`, '提示', { type: 'warning' })
  await request.delete(`/admin/teachings/${row.id}`)
  ElMessage.success('删除成功')
  loadData()
}
async function viewRoster(row) {
  const res = await request.get(`/admin/teachings/${row.id}/roster`)
  roster.value = res.data.students
  rosterVisible.value = true
}
onMounted(async () => {
  const [c, t, cl] = await Promise.all([
    request.get('/common/courses'),
    request.get('/common/teachers'),
    request.get('/common/classes')
  ])
  courses.value = c.data
  teachers.value = t.data
  classes.value = cl.data
  loadData()
})
</script>
