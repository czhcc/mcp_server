import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'
import axios from 'axios'

vi.mock('@/utils/request', () => ({
  default: {
    post: vi.fn(),
  },
}))

import request from '@/utils/request'

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('should initialize with no token', () => {
    const store = useAuthStore()
    expect(store.isAuthenticated).toBe(false)
    expect(store.token).toBe('')
  })

  it('should login successfully', async () => {
    const mockResponse = {
      data: {
        code: 200,
        data: {
          token: 'test-token',
          username: 'admin',
        },
      },
    }
    vi.mocked(request.post).mockResolvedValue(mockResponse)

    const store = useAuthStore()
    const result = await store.login({ username: 'admin', password: '123456' })

    expect(result).toBe(true)
    expect(store.token).toBe('test-token')
    expect(store.username).toBe('admin')
    expect(store.isAuthenticated).toBe(true)
  })

  it('should handle login failure', async () => {
    const mockResponse = {
      data: {
        code: 1001,
        message: '用户名或密码错误',
      },
    }
    vi.mocked(request.post).mockResolvedValue(mockResponse)

    const store = useAuthStore()
    const result = await store.login({ username: 'admin', password: 'wrong' })

    expect(result).toBe(false)
    expect(store.error).toBe('用户名或密码错误')
  })

  it('should logout and clear state', () => {
    const store = useAuthStore()
    store.token = 'test-token'
    store.username = 'admin'

    store.logout()

    expect(store.token).toBe('')
    expect(store.username).toBe('')
    expect(store.isAuthenticated).toBe(false)
  })
})
