import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { DataSource, DataSourceRequest, DataSourceTestResult, SqlExecutionResult, ApiResponse } from '@/types'
import request from '@/utils/request'

export const useDataSourceStore = defineStore('datasource', () => {
  const dataSources = ref<DataSource[]>([])
  const loading = ref(false)
  const error = ref<string>('')

  const fetchAll = async (): Promise<void> => {
    loading.value = true
    error.value = ''
    try {
      const response = await request.get<ApiResponse<DataSource[]>>('/datasources')
      if (response.data.code === 200) {
        dataSources.value = response.data.data
      }
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } }
      error.value = e.response?.data?.message || '获取数据源列表失败'
    } finally {
      loading.value = false
    }
  }

  const create = async (data: DataSourceRequest): Promise<boolean> => {
    try {
      const response = await request.post<ApiResponse<DataSource>>('/datasources', data)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } }
      error.value = e.response?.data?.message || '创建数据源失败'
      return false
    }
  }

  const update = async (id: number, data: DataSourceRequest): Promise<boolean> => {
    try {
      const response = await request.put<ApiResponse<DataSource>>(`/datasources/${id}`, data)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      error.value = response.data.message
      return false
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } }
      error.value = e.response?.data?.message || '更新数据源失败'
      return false
    }
  }

  const remove = async (id: number): Promise<boolean> => {
    try {
      const response = await request.delete<ApiResponse<void>>(`/datasources/${id}`)
      if (response.data.code === 200) {
        await fetchAll()
        return true
      }
      return false
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } }
      error.value = e.response?.data?.message || '删除数据源失败'
      return false
    }
  }

  const testConnection = async (id: number): Promise<DataSourceTestResult> => {
    try {
      const response = await request.post<ApiResponse<DataSourceTestResult>>(`/datasources/${id}/test`)
      if (response.data.code === 200) {
        return response.data.data
      }
      return { success: false, message: response.data.message }
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } }
      return { success: false, message: e.response?.data?.message || '测试失败' }
    }
  }

  const executeSql = async (id: number, sql: string): Promise<SqlExecutionResult> => {
    try {
      const response = await request.post<ApiResponse<SqlExecutionResult>>(`/datasources/${id}/execute`, { sql })
      if (response.data.code === 200) {
        return response.data.data
      }
      return { success: false, hasResultSet: false, errorMessage: response.data.message }
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } }
      return { success: false, hasResultSet: false, errorMessage: e.response?.data?.message || '执行失败' }
    }
  }

  const getById = (id: number): DataSource | undefined => {
    return dataSources.value.find((ds) => ds.id === id)
  }

  return {
    dataSources,
    loading,
    error,
    fetchAll,
    create,
    update,
    remove,
    testConnection,
    executeSql,
    getById,
  }
})
