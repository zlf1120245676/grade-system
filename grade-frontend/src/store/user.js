import { defineStore } from 'pinia'
import request from '../utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('grade_token') || '',
    user: JSON.parse(localStorage.getItem('grade_user') || 'null')
  }),
  getters: {
    role: (state) => state.user?.role || '',
    realName: (state) => state.user?.realName || ''
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.user = {
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role
      }
      localStorage.setItem('grade_token', this.token)
      localStorage.setItem('grade_user', JSON.stringify(this.user))
    },
    async fetchInfo() {
      const res = await request.get('/auth/info')
      this.user = { ...this.user, ...res.data }
      localStorage.setItem('grade_user', JSON.stringify(this.user))
      return res.data
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('grade_token')
      localStorage.removeItem('grade_user')
    }
  }
})
