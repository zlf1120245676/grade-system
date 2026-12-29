<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="姓名/工号" clearable style="width:220px" @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button type="success" :icon="Plus" @click="openDialog()" style="margin-left:auto">新增教师</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="64" align="center" />
        <el-table-column prop="teacherNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="title" label="职称" width="110" />
        <el-table-column prop="department" label="所属院系" min-width="170" />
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教师' : '新增教师'" width="500px">
      <el-form :model="form" label-width="92px">
        <el-form-item label="工号"><el-input v-model="form.teacherNo" :disabled="!!form.id" placeholder="同时作为登录账号" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width:100%">
            <el-option v-for="t in ['教授', '副教授', '讲师', '助教']" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属院系"><el-input v-model="form.department" /></el-form-item>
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
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const form = ref({})

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/admin/teachers', { params: query })
    list.value = res.data.records
    total.value = Number(res.data.total)
  } finally {
    loading.value = false
  }
}
function openDialog(row) {
  form.value = row
    ? { ...row }
    : { teacherNo: '', name: '', gender: '男', title: '讲师', department: '信息工程学院', phone: '' }
  dialogVisible.value = true
}
async function save() {
  const f = form.value
  if (!f.teacherNo || !f.name) return ElMessage.warning('请填写工号和姓名')
  if (f.id) await request.put('/admin/teachers', f)
  else await request.post('/admin/teachers', f)
  ElMessage.success('保存成功，初始密码为 123456')
  dialogVisible.value = false
  loadData()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除教师「${row.name}」及其登录账号吗？`, '提示', { type: 'warning' })
  await request.delete(`/admin/teachers/${row.id}`)
  ElMessage.success('删除成功')
  loadData()
}
async function resetPwd(row) {
  await ElMessageBox.confirm(`将「${row.name}」的密码重置为 123456？`, '提示', { type: 'warning' })
  await request.put(`/admin/users/${row.userId}/reset-password`)
  ElMessage.success('密码已重置为 123456')
}
onMounted(loadData)
</script>
