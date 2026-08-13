import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Tool, ToolRequest, ToolTestResult, ApiResponse } from '@/types'
import request from '@/utils/request'

export const useToolStore = defineStore('tool', () => {
  const tools = ref<Tool[]>([])
  const loading = ref(false)
  const error = ref<string>('')

  const fetchByEndpoint = async (endpointId: number): Promise<void> => {
    loading.value = true
    error.value = ''
    try {
      const response = await request.get<ApiResponse<Tool[]>>(`/endpoints/${endpointId}/tools`)
      if (response.data.code === 200) {
        tools.value = response.data.data
      }
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取工具列表失败'
    } finally {
      loading.value = false
    }
  }

  const getById = async (toolId: number): Promise<Tool | null> => {
    try {
      const response = await request.get<ApiResponse<Tool>>(`/tools/${toolId}`)
      if (response.data.code === 200) {
        return response.data.data
      }
      return null
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取工具详情失败'
      return null
    }
  }

  const create = async (endpointId: number, data: ToolRequest): Promise<Tool | null> => {
    try {
      const response = await request.post<ApiResponse<Tool>>(`/endpoints/${endpointId}/tools`, data)
      if (response.data.code === 200) {
        await fetchByEndpoint(endpointId)
        return response.data.data
      }
      error.value = response.data.message
      return null
    } catch (err: any) {
      error.value = err.response?.data?.message || '创建工具失败'
      return null
    }
  }

  const update = async (toolId: number, endpointId: number, data: ToolRequest): Promise<Tool | null> => {
    try {
      const response = await request.put<ApiResponse<Tool>>(`/tools/${toolId}`, data)
      if (response.data.code === 200) {
        await fetchByEndpoint(endpointId)
        return response.data.data
      }
      error.value = response.data.message
      return null
    } catch (err: any) {
      error.value = err.response?.data?.message || '更新工具失败'
      return null
    }
  }

  const remove = async (toolId: number, endpointId: number): Promise<boolean> => {
    try {
      const response = await request.delete<ApiResponse<void>>(`/tools/${toolId}`)
      if (response.data.code === 200) {
        await fetchByEndpoint(endpointId)
        return true
      }
      return false
    } catch (err: any) {
      error.value = err.response?.data?.message || '删除工具失败'
      return false
    }
  }

  const publishVersion = async (toolId: number, versionId: number): Promise<Tool | null> => {
    try {
      const response = await request.post<ApiResponse<Tool>>(`/tools/${toolId}/publish`, { versionId })
      if (response.data.code === 200) {
        return response.data.data
      }
      error.value = response.data.message
      return null
    } catch (err: any) {
      error.value = err.response?.data?.message || '发布工具版本失败'
      return null
    }
  }

  const unpublish = async (toolId: number): Promise<Tool | null> => {
    try {
      const response = await request.post<ApiResponse<Tool>>(`/tools/${toolId}/unpublish`)
      if (response.data.code === 200) {
        return response.data.data
      }
      error.value = response.data.message
      return null
    } catch (err: any) {
      error.value = err.response?.data?.message || '撤销工具发布失败'
      return null
    }
  }

  const test = async (
    toolId: number,
    versionId: number | null,
    arguments_: Record<string, unknown>
  ): Promise<ToolTestResult | null> => {
    try {
      const response = await request.post<ApiResponse<ToolTestResult>>(`/tools/${toolId}/test`, {
        versionId,
        arguments: arguments_,
      })
      if (response.data.code === 200) {
        return response.data.data
      }
      return {
        success: false,
        errorMessage: response.data.message,
      }
    } catch (err: any) {
      return {
        success: false,
        errorMessage: err.response?.data?.message || '测试失败',
      }
    }
  }

  const deleteVersion = async (toolId: number, versionId: number, endpointId: number): Promise<boolean> => {
    try {
      const response = await request.delete<ApiResponse<void>>(`/tools/${toolId}/versions/${versionId}`)
      if (response.data.code === 200) {
        await fetchByEndpoint(endpointId)
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: unknown) {
      const axiosErr = err as { response?: { data?: { message?: string } } }
      error.value = axiosErr.response?.data?.message || '删除版本失败'
      return false
    }
  }

  return {
    tools,
    loading,
    error,
    fetchByEndpoint,
    getById,
    create,
    update,
    remove,
    publishVersion,
    unpublish,
    test,
    deleteVersion,
  }
})
