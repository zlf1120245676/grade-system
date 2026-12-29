<template>
  <el-container class="layout-root">
    <el-aside :width="collapsed ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <el-icon size="22"><School /></el-icon>
        <span v-show="!collapsed" class="logo-text">成绩管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        router
        background-color="#1f2d3d"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" size="20" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <span class="page-title">{{ currentTitle }}</span>
        </div>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            <el-icon><UserFilled /></el-icon>
            <span class="user-name">{{ userStore.realName || '用户' }}</span>
            <el-tag size="small" :type="roleTagType" effect="dark" class="role-tag">
              {{ roleText }}
            </el-tag>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog v-model="pwdVisible" title="修改密码" width="400px">
      <el-form label-width="90px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '../router'
import { useUserStore } from '../store/user'
import request from '../utils/request'

const route = useRoute()
const navRouter = useRouter()
const userStore = useUserStore()

const collapsed = ref(false)
const pwdVisible = ref(false)
const pwdLoading = ref(false)
const pwdForm = ref({ oldPassword: '', newPassword: '' })

const allMenus = router.options.routes.find((r) => r.path === '/').children
const menus = computed(() =>
  allMenus.filter((m) => m.meta?.roles?.includes(userStore.role))
    .map((m) => ({ path: '/' + m.path, title: m.meta.title, icon: m.meta.icon }))
)

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')

const roleText = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[userStore.role] || ''))
const roleTagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role] || 'info'))

function onResize() {
  collapsed.value = window.innerWidth < 768
}
onMounted(() => {
  onResize()
  window.addEventListener('resize', onResize)
})
onBeforeUnmount(() => window.removeEventListener('resize', onResize))

async function onCommand(command) {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    userStore.logout()
    navRouter.push('/login')
  } else if (command === 'password') {
    pwdForm.value = { oldPassword: '', newPassword: '' }
    pwdVisible.value = true
  }
}

async function submitPassword() {
  if (!pwdForm.value.oldPassword || !pwdForm.value.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  pwdLoading.value = true
  try {
    await request.post('/auth/password', pwdForm.value)
    ElMessage.success('密码修改成功，请重新登录')
    pwdVisible.value = false
    userStore.logout()
    navRouter.push('/login')
  } finally {
    pwdLoading.value = false
  }
}
</script>

<style scoped>
.layout-root {
  height: 100%;
}
.layout-aside {
  background-color: #1f2d3d;
  transition: width 0.25s;
  overflow-x: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-weight: 700;
  white-space: nowrap;
}
.logo-text {
  font-size: 16px;
}
.layout-aside :deep(.el-menu) {
  border-right: none;
}
.layout-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}
.collapse-btn {
  cursor: pointer;
  color: #5a5e66;
}
.page-title {
  font-size: 16px;
  font-weight: 600;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #303133;
}
.user-name {
  font-size: 14px;
}
.role-tag {
  margin: 0 4px;
}
.layout-main {
  background: #f0f2f5;
  padding: 0;
}
@media (max-width: 768px) {
  .user-name {
    display: none;
  }
}
</style>
