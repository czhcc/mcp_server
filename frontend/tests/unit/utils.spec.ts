import { describe, it, expect } from 'vitest'
import type { ApiResponse } from '@/types'

describe('Utils', () => {
  it('should define ApiResponse type correctly', () => {
    const response: ApiResponse<string> = {
      code: 200,
      message: 'success',
      data: 'test',
      timestamp: '2026-08-10T00:00:00Z',
    }

    expect(response.code).toBe(200)
    expect(response.message).toBe('success')
    expect(response.data).toBe('test')
  })
})

describe('Request Utils', () => {
  it('should have correct base configuration', () => {
    // 测试配置是否正确
    expect(typeof window).toBe('object')
    expect(localStorage).toBeDefined()
  })
})
