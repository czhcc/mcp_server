import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { LoginRequest, LoginResponse, ApiResponse } from '@/types'
import request from '@/utils/request'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const username = ref<string>(localStorage.getItem('username') || '')
  const loading = ref(false)
  const error = ref<string>('')

  const isAuthenticated = computed(() => !!token.value)

  const login = async (credentials: LoginRequest): Promise<boolean> => {
    loading.value = true
    error.value = ''
    
    try {
      const response = await request.post<ApiResponse<LoginResponse>>('/auth/login', credentials)
      
      if (response.data.code === 200) {
        token.value = response.data.data.token
        username.value = response.data.data.username
        localStorage.setItem('token', token.value)
        localStorage.setItem('username', username.value)
        return true
      } else {
        error.value = response.data.message
        return false
      }
    } catch (err: any) {
      error.value = err.response?.data?.message || '登录失败'
      return false
    } finally {
      loading.value = false
    }
  }

  const logout = () => {
    token.value = ''
    username.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
  }

  return {
    token,
    username,
    loading,
    error,
    isAuthenticated,
    login,
    logout,
  }
})
