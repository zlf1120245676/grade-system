<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="课程名称/编号" clearable style="width:220px" @keyup.enter="loadData" />
        <el-select v-model="query.courseType" placeholder="课程性质" clearable style="width:150px">
          <el-option label="必修" value="必修" />
          <el-option label="选修" value="选修" />
        </el-select>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button type="success" :icon="Plus" @click="openDialog()" style="margin-left:auto">新增课程</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="200" />
        <el-table-column prop="credit" label="学分" width="90" align="center" />
        <el-table-column prop="hours" label="学时" width="90" align="center" />
        <el-table-column prop="courseType" label="性质" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.courseType === '必修' ? 'danger' : 'success'">{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="majorName" label="开课专业" min-width="170">
          <template #default="{ row }">{{ row.majorName || '公共课程' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="500px">
      <el-form :model="form" label-width="92px">
        <el-form-item label="课程编号"><el-input v-model="form.courseNo" /></el-form-item>
        <el-form-item label="课程名称"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" /></el-form-item>
        <el-form-item label="学时"><el-input-number v-model="form.hours" :min="8" :max="120" :step="8" /></el-form-item>
        <el-form-item label="课程性质">
          <el-radio-group v-model="form.courseType">
            <el-radio value="必修">必修</el-radio>
            <el-radio value="选修">选修</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="开课专业">
          <el-select v-model="form.majorId" clearable placeholder="不选则为公共课程" style="width:100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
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
const majors = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', courseType: '' })
const dialogVisible = ref(false)
const form = ref({})

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/admin/courses', { params: query })
    list.value = res.data.records
    total.value = Number(res.data.total)
  } finally {
    loading.value = false
  }
}
function openDialog(row) {
  form.value = row
    ? { ...row }
    : { courseNo: '', courseName: '', credit: 3, hours: 48, courseType: '必修', majorId: null }
  dialogVisible.value = true
}
async function save() {
  const f = form.value
  if (!f.courseNo || !f.courseName) return ElMessage.warning('请填写课程编号和名称')
  if (f.id) await request.put('/admin/courses', f)
  else await request.post('/admin/courses', f)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除课程「${row.courseName}」吗？`, '提示', { type: 'warning' })
  await request.delete(`/admin/courses/${row.id}`)
  ElMessage.success('删除成功')
  loadData()
}
onMounted(async () => {
  majors.value = (await request.get('/common/majors')).data
  loadData()
})
</script>
