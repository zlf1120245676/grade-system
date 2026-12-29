<template>
  <div class="page-container">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 专业 -->
        <el-tab-pane label="专业管理" name="major">
          <div class="search-bar">
            <el-button type="primary" :icon="Plus" @click="openMajor()">新增专业</el-button>
          </div>
          <el-table :data="majors" border stripe v-loading="loading">
            <el-table-column type="index" label="序号" width="70" align="center" />
            <el-table-column prop="majorCode" label="专业代码" width="160" />
            <el-table-column prop="majorName" label="专业名称" min-width="200" />
            <el-table-column prop="department" label="所属院系" min-width="180" />
            <el-table-column label="操作" width="160" align="center">
              <template #default="{ row }">
                <el-button link type="primary" @click="openMajor(row)">编辑</el-button>
                <el-button link type="danger" @click="removeMajor(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 班级 -->
        <el-tab-pane label="班级管理" name="clazz">
          <div class="search-bar">
            <el-select v-model="classFilter" placeholder="按专业筛选" clearable style="width:220px" @change="loadClasses">
              <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
            </el-select>
            <el-input v-model="classKeyword" placeholder="班级名称" clearable style="width:200px" @keyup.enter="loadClasses" />
            <el-button type="primary" @click="loadClasses">查询</el-button>
            <el-button type="success" :icon="Plus" @click="openClass()" style="margin-left:auto">新增班级</el-button>
          </div>
          <el-table :data="classes" border stripe v-loading="loading">
            <el-table-column type="index" label="序号" width="70" align="center" />
            <el-table-column prop="className" label="班级名称" min-width="180" />
            <el-table-column prop="grade" label="年级" width="120" />
            <el-table-column prop="majorName" label="所属专业" min-width="200" />
            <el-table-column label="操作" width="160" align="center">
              <template #default="{ row }">
                <el-button link type="primary" @click="openClass(row)">编辑</el-button>
                <el-button link type="danger" @click="removeClass(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 专业弹窗 -->
    <el-dialog v-model="majorDialog" :title="majorForm.id ? '编辑专业' : '新增专业'" width="460px">
      <el-form :model="majorForm" label-width="90px">
        <el-form-item label="专业代码"><el-input v-model="majorForm.majorCode" /></el-form-item>
        <el-form-item label="专业名称"><el-input v-model="majorForm.majorName" /></el-form-item>
        <el-form-item label="所属院系"><el-input v-model="majorForm.department" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="majorDialog = false">取消</el-button>
        <el-button type="primary" @click="saveMajor">保存</el-button>
      </template>
    </el-dialog>

    <!-- 班级弹窗 -->
    <el-dialog v-model="classDialog" :title="classForm.id ? '编辑班级' : '新增班级'" width="460px">
      <el-form :model="classForm" label-width="90px">
        <el-form-item label="班级名称"><el-input v-model="classForm.className" placeholder="如 计科2401班" /></el-form-item>
        <el-form-item label="年级"><el-input v-model="classForm.grade" placeholder="如 2024" /></el-form-item>
        <el-form-item label="所属专业">
          <el-select v-model="classForm.majorId" style="width:100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="classDialog = false">取消</el-button>
        <el-button type="primary" @click="saveClass">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const activeTab = ref('major')
const loading = ref(false)
const majors = ref([])
const classes = ref([])
const classFilter = ref(null)
const classKeyword = ref('')

const majorDialog = ref(false)
const majorForm = ref({})
const classDialog = ref(false)
const classForm = ref({})

async function loadMajors() {
  majors.value = (await request.get('/admin/majors')).data
}
async function loadClasses() {
  loading.value = true
  try {
    classes.value = (await request.get('/admin/classes', {
      params: { majorId: classFilter.value, keyword: classKeyword.value }
    })).data
  } finally {
    loading.value = false
  }
}

function openMajor(row) {
  majorForm.value = row ? { ...row } : { majorCode: '', majorName: '', department: '信息工程学院' }
  majorDialog.value = true
}
async function saveMajor() {
  const f = majorForm.value
  if (!f.majorCode || !f.majorName) return ElMessage.warning('请填写代码和名称')
  if (f.id) await request.put('/admin/majors', f)
  else await request.post('/admin/majors', f)
  ElMessage.success('保存成功')
  majorDialog.value = false
  loadMajors()
}
async function removeMajor(row) {
  await ElMessageBox.confirm(`确定删除专业「${row.majorName}」吗？`, '提示', { type: 'warning' })
  await request.delete(`/admin/majors/${row.id}`)
  ElMessage.success('删除成功')
  loadMajors()
}

function openClass(row) {
  classForm.value = row ? { ...row } : { className: '', grade: '2025', majorId: null }
  classDialog.value = true
}
async function saveClass() {
  const f = classForm.value
  if (!f.className || !f.majorId) return ElMessage.warning('请填写班级名称并选择专业')
  if (f.id) await request.put('/admin/classes', f)
  else await request.post('/admin/classes', f)
  ElMessage.success('保存成功')
  classDialog.value = false
  loadClasses()
}
async function removeClass(row) {
  await ElMessageBox.confirm(`确定删除班级「${row.className}」吗？`, '提示', { type: 'warning' })
  await request.delete(`/admin/classes/${row.id}`)
  ElMessage.success('删除成功')
  loadClasses()
}

onMounted(async () => {
  await loadMajors()
  loadClasses()
})
</script>
