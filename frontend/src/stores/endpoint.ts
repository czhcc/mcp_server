import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Endpoint, EndpointRequest, EndpointTestResult, ApiResponse } from '@/types'
import request from '@/utils/request'

export const useEndpointStore = defineStore('endpoint', () => {
  const endpoints = ref<Endpoint[]>([])
  const loading = ref(false)
  const error = ref<string>('')

  const fetchAll = async (): Promise<void> => {
    loading.value = true
    error.value = ''
    try {
      const response = await request.get<ApiResponse<Endpoint[]>>('/endpoints')
      if (response.data.code === 200) {
        endpoints.value = response.data.data
      }
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取端点列表失败'
    } finally {
      loading.value = false
    }
  }

  const create = async (data: EndpointRequest): Promise<boolean> => {
    try {
      const response = await request.post<ApiResponse<Endpoint>>('/endpoints', data)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: any) {
      error.value = err.response?.data?.message || '创建端点失败'
      return false
    }
  }

  const update = async (id: number, data: EndpointRequest): Promise<boolean> => {
    try {
      const response = await request.put<ApiResponse<Endpoint>>(`/endpoints/${id}`, data)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: any) {
      error.value = err.response?.data?.message || '更新端点失败'
      return false
    }
  }

  const remove = async (id: number): Promise<boolean> => {
    try {
      const response = await request.delete<ApiResponse<void>>(`/endpoints/${id}`)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      return false
    } catch (err: any) {
      error.value = err.response?.data?.message || '删除端点失败'
      return false
    }
  }

  const publish = async (id: number): Promise<boolean> => {
    try {
      const response = await request.post<ApiResponse<Endpoint>>(`/endpoints/${id}/publish`)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: any) {
      error.value = err.response?.data?.message || '发布端点失败'
      return false
    }
  }

  const stop = async (id: number): Promise<boolean> => {
    try {
      const response = await request.post<ApiResponse<Endpoint>>(`/endpoints/${id}/stop`)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: any) {
      error.value = err.response?.data?.message || '停止端点失败'
      return false
    }
  }

  const getById = (id: number): Endpoint | undefined => {
    return endpoints.value.find((e) => e.id === id)
  }

  const test = async (id: number): Promise<EndpointTestResult> => {
    try {
      const response = await request.post<ApiResponse<EndpointTestResult>>(`/endpoints/${id}/test`)
      if (response.data.code === 200) {
        return response.data.data
      }
      return {
        success: false,
        mcpUrl: '',
        errorMessage: response.data.message,
        tools: [],
      }
    } catch (err: any) {
      return {
        success: false,
        mcpUrl: '',
        errorMessage: err.response?.data?.message || '测试失败',
        tools: [],
      }
    }
  }

  return {
    endpoints,
    loading,
    error,
    fetchAll,
    create,
    update,
    remove,
    publish,
    stop,
    test,
    getById,
  }
})
