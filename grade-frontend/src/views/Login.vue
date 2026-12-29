<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-left">
        <h1>大学成绩管理系统</h1>
        <p>University Grade Management System</p>
        <ul>
          <li>管理员：基础数据、人员、开课与统计一体化管理</li>
          <li>教师：授课花名册、成绩录入与分布分析</li>
          <li>学生：公选课选课、成绩与绩点查询</li>
        </ul>
      </div>
      <div class="login-right">
        <h2>用户登录</h2>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form>
        <div class="quick-accounts">
          <p>演示账号（密码均为 123456），点击快速填充：</p>
          <el-space wrap>
            <el-tag class="account-tag" type="danger" @click="fill('admin')">管理员 admin</el-tag>
            <el-tag class="account-tag" type="warning" @click="fill('teacher01')">教师 teacher01</el-tag>
            <el-tag class="account-tag" type="success" @click="fill('2024010101')">学生 2024010101</el-tag>
          </el-space>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { useUserStore } from '../store/user'
import { homePath } from '../router'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await request.post('/auth/login', form)
    userStore.setLogin(res.data)
    await userStore.fetchInfo()
    ElMessage.success('登录成功')
    router.push(homePath(res.data.role))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1d3557 0%, #2a5298 50%, #409eff 100%);
  padding: 20px;
}
.login-card {
  width: 880px;
  max-width: 100%;
  background: #fff;
  border-radius: 14px;
  overflow: hidden;
  display: flex;
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.28);
}
.login-left {
  flex: 1.1;
  background: linear-gradient(160deg, #16324f, #2a5298);
  color: #fff;
  padding: 44px 36px;
}
.login-left h1 {
  font-size: 26px;
  margin: 0 0 8px;
}
.login-left p {
  opacity: 0.75;
  font-size: 13px;
  margin: 0 0 28px;
}
.login-left ul {
  padding-left: 18px;
  line-height: 2.1;
  font-size: 14px;
  opacity: 0.92;
}
.login-right {
  flex: 1;
  padding: 48px 40px;
}
.login-right h2 {
  margin: 0 0 28px;
  color: #1f2d3d;
}
.login-btn {
  width: 100%;
}
.quick-accounts {
  margin-top: 26px;
  font-size: 12px;
  color: #909399;
}
.account-tag {
  cursor: pointer;
}
@media (max-width: 720px) {
  .login-left {
    display: none;
  }
  .login-right {
    padding: 36px 24px;
  }
}
</style>
