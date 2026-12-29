<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="姓名/学号" clearable style="width:200px" @keyup.enter="loadData" />
        <el-select v-model="query.majorId" placeholder="专业" clearable style="width:180px" @change="onMajorChange">
          <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
        </el-select>
        <el-select v-model="query.classId" placeholder="班级" clearable style="width:180px">
          <el-option v-for="c in classOptions" :key="c.id" :label="c.className" :value="c.id" />
        </el-select>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="success" :icon="Plus" @click="openDialog()" style="margin-left:auto">新增学生</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="majorName" label="专业" min-width="170" />
        <el-table-column prop="className" label="班级" width="130" />
        <el-table-column prop="enrollmentYear" label="入学年份" width="100" align="center" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column label="操作" width="210" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '新增学生'" width="520px">
      <el-form :model="form" label-width="92px">
        <el-form-item label="学号"><el-input v-model="form.studentNo" :disabled="!!form.id" placeholder="同时作为登录账号" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="form.majorId" style="width:100%" @change="form.classId = null">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="form.classId" style="width:100%">
            <el-option v-for="c in formClasses" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份"><el-input-number v-model="form.enrollmentYear" :min="2000" :max="2030" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const majors = ref([])
const allClasses = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', majorId: null, classId: null })

const classOptions = computed(() =>
  query.majorId ? allClasses.value.filter((c) => c.majorId === query.majorId) : allClasses.value
)

const dialogVisible = ref(false)
const form = ref({})
const formClasses = computed(() =>
  form.value.majorId ? allClasses.value.filter((c) => c.majorId === form.value.majorId) : []
)

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/admin/students', { params: query })
    list.value = res.data.records
    total.value = Number(res.data.total)
  } finally {
    loading.value = false
  }
}
function onMajorChange() {
  query.classId = null
  loadData()
}
function resetQuery() {
  Object.assign(query, { page: 1, keyword: '', majorId: null, classId: null })
  loadData()
}
function openDialog(row) {
  form.value = row
    ? { ...row }
    : { studentNo: '', name: '', gender: '男', majorId: null, classId: null, enrollmentYear: 2025, phone: '' }
  dialogVisible.value = true
}
async function save() {
  const f = form.value
  if (!f.studentNo || !f.name || !f.majorId || !f.classId) {
    return ElMessage.warning('请完整填写学号、姓名、专业和班级')
  }
  if (f.id) await request.put('/admin/students', f)
  else await request.post('/admin/students', f)
  ElMessage.success('保存成功，初始密码为 123456')
  dialogVisible.value = false
  loadData()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除学生「${row.name}」及其登录账号吗？`, '提示', { type: 'warning' })
  await request.delete(`/admin/students/${row.id}`)
  ElMessage.success('删除成功')
  loadData()
}
async function resetPwd(row) {
  await ElMessageBox.confirm(`将「${row.name}」的密码重置为 123456？`, '提示', { type: 'warning' })
  await request.put(`/admin/users/${row.userId}/reset-password`)
  ElMessage.success('密码已重置为 123456')
}

onMounted(async () => {
  majors.value = (await request.get('/common/majors')).data
  allClasses.value = (await request.get('/common/classes')).data
  loadData()
})
</script>
