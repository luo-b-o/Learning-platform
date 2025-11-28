import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../api/auth'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
  
  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const userRole = computed(() => user.value.role || '')
  
  // 用户登录
  async function login(username, password) {
    try {
      const response = await api.login(username, password)
      setAuth(response.data)
      return Promise.resolve(response.data)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  // 用户注册
  async function register(userData) {
    try {
      const response = await api.register(userData)
      return Promise.resolve(response.data)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  // 设置认证信息
  function setAuth(data) {
    token.value = data.accessToken
    user.value = data.user
    
    // 持久化存储
    localStorage.setItem('token', data.accessToken)
    localStorage.setItem('user', JSON.stringify(data.user))
  }
  
  // 用户登出
  function logout() {
    token.value = ''
    user.value = {}
    
    // 清除存储
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
  
  // 获取用户信息
  async function fetchUserInfo() {
    try {
      const response = await api.getUserInfo()
      user.value = response.data
      localStorage.setItem('user', JSON.stringify(response.data))
      return Promise.resolve(response.data)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  // 更新用户信息
  async function updateUserInfo(userData) {
    try {
      const response = await api.updateUserInfo(userData)
      user.value = { ...user.value, ...userData }
      localStorage.setItem('user', JSON.stringify(user.value))
      return Promise.resolve(response.data)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  // 修改密码
  async function changePassword(oldPassword, newPassword) {
    try {
      const response = await api.changePassword(oldPassword, newPassword)
      return Promise.resolve(response.data)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  return {
    token,
    user,
    isLoggedIn,
    userRole,
    login,
    register,
    logout,
    fetchUserInfo,
    updateUserInfo,
    changePassword
  }
}) 